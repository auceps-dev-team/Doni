#!/bin/bash
# Fails unless the checked commit updates CHANGELOG.md.
# Doni rule: every commit writes its note in CHANGELOG.md before it is made
# (CONTRIBUTING.md, section 4). Run: bash scripts/doni/check-changelog.sh [repo]
set -euo pipefail

repo="${1:-.}"

# HEAD^1 is the previous commit on a push, and the base branch on a pull request
# (Actions checks out the merge commit), so one diff serves both events.
if ! git -C "$repo" rev-parse --verify --quiet 'HEAD^1' >/dev/null; then
  echo "::error::No parent commit to compare with: the checkout needs fetch-depth 2 or more."
  exit 1
fi

# Captured first: piping git into `grep -q` could end git with SIGPIPE, which
# pipefail would report as a missing note.
changed=$(git -C "$repo" diff --name-only 'HEAD^1' HEAD)
if grep -qx 'CHANGELOG.md' <<<"$changed"; then
  echo "CHANGELOG.md is updated by this commit."
else
  echo "::error::This commit does not update CHANGELOG.md: write its note there before committing (CONTRIBUTING.md, section 4)."
  exit 1
fi
