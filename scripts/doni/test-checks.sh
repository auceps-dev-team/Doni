#!/bin/bash
# Self-tests of the Doni CI checks (scripts/doni/check-*). Each check must pass
# on a good input and fail on a bad one: a check never seen failing proves nothing.
# Everything runs in throwaway repos, isolated from the user's git config.
# Run: bash scripts/doni/test-checks.sh
set -u

DIR="$(cd "$(dirname "$0")" && pwd)"
TMP=$(mktemp -d) || exit 1
trap 'rm -rf "$TMP"' EXIT
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 \
       GIT_AUTHOR_NAME=test GIT_AUTHOR_EMAIL=test@example.com \
       GIT_COMMITTER_NAME=test GIT_COMMITTER_EMAIL=test@example.com
FAILED=0

# expect <pass|fail> <description> <command...>: runs the command quietly and
# records a failure when its outcome is not the expected one.
expect() {
  local want=$1 what=$2 got=pass
  shift 2
  "$@" >/dev/null 2>&1 || got=fail
  if [ "$got" = "$want" ]; then
    echo "ok   $what"
  else
    echo "FAIL $what (expected $want, got $got)"
    FAILED=1
  fi
}

# new_repo <name>: prints the path of a fresh repo holding one empty commit.
new_repo() {
  local repo="$TMP/$1"
  git init -q -b main "$repo" && git -C "$repo" commit -q --allow-empty -m base
  echo "$repo"
}

# add_commit <repo> <file> <content>: writes the file and commits it.
add_commit() {
  mkdir -p "$(dirname "$1/$2")"
  printf '%s\n' "$3" >"$1/$2"
  git -C "$1" add "$2" && git -C "$1" commit -q -m "$2"
}

test_check_changelog() {
  local repo
  repo=$(new_repo changelog-note)
  add_commit "$repo" CHANGELOG.md "note"
  expect pass "check-changelog: the commit writes a note" bash "$DIR/check-changelog.sh" "$repo"

  repo=$(new_repo changelog-none)
  add_commit "$repo" app/Code.kt "code"
  expect fail "check-changelog: the commit writes no note" bash "$DIR/check-changelog.sh" "$repo"

  repo=$(new_repo changelog-nested)
  add_commit "$repo" docs/CHANGELOG.md "note"
  expect fail "check-changelog: only the root CHANGELOG.md counts" bash "$DIR/check-changelog.sh" "$repo"

  repo="$TMP/changelog-root"
  git init -q -b main "$repo"
  add_commit "$repo" CHANGELOG.md "note"
  expect fail "check-changelog: a commit without parent cannot be checked" bash "$DIR/check-changelog.sh" "$repo"
}

test_check_pending_tests() {
  # Built at run time, so this file never carries the marker itself.
  local marker repo
  marker="en attente : T$(printf '%02d' 2)"

  repo=$(new_repo pending-none)
  add_commit "$repo" app/FooTest.kt '@Test fun foo() {}'
  expect pass "check-pending-tests: no marker" bash "$DIR/check-pending-tests.sh" "$repo"

  repo=$(new_repo pending-code)
  add_commit "$repo" app/FooTest.kt "@Disabled(\"$marker\") @Test fun foo() {}"
  expect fail "check-pending-tests: a pending Kotlin test" bash "$DIR/check-pending-tests.sh" "$repo"

  repo=$(new_repo pending-shell)
  add_commit "$repo" scripts/check.sh "# $marker"
  expect fail "check-pending-tests: a pending shell test" bash "$DIR/check-pending-tests.sh" "$repo"

  repo=$(new_repo pending-docs)
  add_commit "$repo" CONTRIBUTING.md "Example: @Disabled(\"$marker\")"
  expect pass "check-pending-tests: Markdown may quote the marker" bash "$DIR/check-pending-tests.sh" "$repo"

  expect fail "check-pending-tests: git error is not a pass" bash "$DIR/check-pending-tests.sh" "$TMP/not-a-repo"
}

test_check_version() {
  local repo="$TMP/version"
  local build="$repo/app/build.gradle.kts" log="$repo/CHANGELOG.md"
  mkdir -p "$repo/app"

  printf 'val doniVersion = "1.2.3"\n' >"$build"
  printf '# Log\n\n## Note - 2026-12-08 - Docs\n\n## [1.2.3] - 2026-12-07\n\n## [1.2.2] - 2026-12-01\n' >"$log"
  expect pass "check-version: same version, a note above it" bash "$DIR/check-version.sh" "$repo"

  printf 'val doniVersion = "1.2.4"\n' >"$build"
  expect fail "check-version: build ahead of CHANGELOG.md" bash "$DIR/check-version.sh" "$repo"

  printf 'val doniVersion = "1.2.2"\n' >"$build"
  expect fail "check-version: build matching an older entry" bash "$DIR/check-version.sh" "$repo"

  printf 'versionName = "1.2.3"\n' >"$build"
  expect fail "check-version: no doniVersion in the build" bash "$DIR/check-version.sh" "$repo"

  printf 'val doniVersion = "1.2.3"\n' >"$build"
  printf '# Log\n\n## Note - 2026-12-08 - Docs\n' >"$log"
  expect fail "check-version: no version in CHANGELOG.md" bash "$DIR/check-version.sh" "$repo"
}

# make_apk <path> [<entry>=<encoding>:<text>]...: writes a zip like an APK, with
# deflated entries, so a check that greps the raw file instead of reading the
# entries finds nothing.
make_apk() {
  python3 - "$@" <<'EOF'
import sys, zipfile
path, *entries = sys.argv[1:]
with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as apk:
    for entry in entries:
        name, _, spec = entry.partition("=")
        encoding, _, text = spec.partition(":")
        apk.writestr(name, text.encode(encoding))
EOF
}

test_check_apk_hosts() {
  local dir="$TMP/apk" check="$DIR/check-apk-hosts.py"
  local hosts="$dir/hosts.txt" dex="classes.dex=utf-8:const-string"
  mkdir -p "$dir"
  printf '# Removed services\nrelay.banned.test   # T00: example\nfiles-1234.cdn.test\n' >"$hosts"

  make_apk "$dir/clean.apk" "$dex https://allowed.test/" "resources.arsc=utf-8:Hello"
  expect pass "check-apk-hosts: no forbidden host" python3 "$check" "$hosts" "$dir/clean.apk"

  make_apk "$dir/dex.apk" "$dex https://relay.banned.test/connect"
  expect fail "check-apk-hosts: a host in a compressed dex" python3 "$check" "$hosts" "$dir/dex.apk"

  make_apk "$dir/utf16.apk" "$dex" "resources.arsc=utf-16-le:https://relay.banned.test"
  expect fail "check-apk-hosts: a host in UTF-16LE" python3 "$check" "$hosts" "$dir/utf16.apk"

  make_apk "$dir/upper.apk" "$dex https://RELAY.Banned.TEST"
  expect fail "check-apk-hosts: a host in capitals" python3 "$check" "$hosts" "$dir/upper.apk"

  make_apk "$dir/sub.apk" "$dex wss://eu.relay.banned.test"
  expect fail "check-apk-hosts: a subdomain of a host" python3 "$check" "$hosts" "$dir/sub.apk"

  # OkHttp's public suffix list holds bare "r2.dev" (measured on 07/12/2026): a
  # parent domain alone must not fail the check.
  make_apk "$dir/suffix.apk" "$dex" "assets/PublicSuffixDatabase.list=utf-8:cdn.test"
  expect pass "check-apk-hosts: a parent domain alone" python3 "$check" "$hosts" "$dir/suffix.apk"

  expect fail "check-apk-hosts: the second APK holds a host" \
    python3 "$check" "$hosts" "$dir/clean.apk" "$dir/dex.apk"

  make_apk "$dir/nodex.apk" "resources.arsc=utf-8:Hello"
  expect fail "check-apk-hosts: an APK without dex" python3 "$check" "$hosts" "$dir/nodex.apk"

  printf 'not a zip\n' >"$dir/broken.apk"
  expect fail "check-apk-hosts: a file that is not a zip" python3 "$check" "$hosts" "$dir/broken.apk"
  expect fail "check-apk-hosts: a missing APK" python3 "$check" "$hosts" "$dir/missing.apk"
  expect fail "check-apk-hosts: no APK given" python3 "$check" "$hosts"

  printf '# nothing yet\n\n' >"$dir/empty.txt"
  expect fail "check-apk-hosts: an empty host list" python3 "$check" "$dir/empty.txt" "$dir/clean.apk"
}

test_check_changelog
test_check_pending_tests
test_check_version
# en attente : T02 (check-apk-hosts.py comes with the code of T02)
# test_check_apk_hosts

exit "$FAILED"
