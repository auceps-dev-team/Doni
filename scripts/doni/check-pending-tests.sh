#!/bin/bash
# Fails if a test is still marked pending ("en attente : T" + task number).
# Doni rule: a task's tests are written first on its -tests branch, disabled with
# that marker; the task branch enables them in the same commit as the code
# (CONTRIBUTING.md, section 4). The workflow skips this check on -tests branches,
# so no pending test can reach main. Markdown is left out: the docs quote the marker.
# Run: bash scripts/doni/check-pending-tests.sh [repo]
set -euo pipefail

repo="${1:-.}"
pattern='en attente : T[0-9]{2}'

# git grep exits 0 on a match, 1 on none, above 1 on an error: an error must
# fail the check, never pass as "nothing found".
status=0
pending=$(git -C "$repo" grep -nE "$pattern" -- ':(exclude)*.md') || status=$?
case "$status" in
  0)
    echo "::error::Pending tests outside a -tests branch: enable them with the code of their task."
    echo "$pending"
    exit 1
    ;;
  1)
    echo "No pending test."
    ;;
  *)
    echo "::error::git grep failed (exit $status)."
    exit "$status"
    ;;
esac
