#!/bin/bash
# Self-tests of the Doni CI checks (scripts/doni/check-*.sh). Each check must pass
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

test_check_changelog
test_check_pending_tests
# en attente : T01 (check-version.sh comes with the 1.0.0 version of T01)
# test_check_version

exit "$FAILED"
