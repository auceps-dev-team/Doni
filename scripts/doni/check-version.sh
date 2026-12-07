#!/bin/bash
# Fails unless app/build.gradle.kts and CHANGELOG.md name the same version.
# Doni rule: doniVersion in app/build.gradle.kts is the only version to edit, and
# the newest "## [x.y.z]" heading of CHANGELOG.md must match it; notes without a
# version may sit above it (CONTRIBUTING.md, section 4).
# Run: bash scripts/doni/check-version.sh [repo]
set -euo pipefail

repo="${1:-.}"
semver='[0-9][0-9]*\.[0-9][0-9]*\.[0-9][0-9]*'

# sed stops at the first match itself (q): no `| head`, whose early exit could
# end sed with SIGPIPE under pipefail.
build=$(sed -n "s/^val doniVersion = \"\($semver\)\"$/\1/p" "$repo/app/build.gradle.kts")
log=$(sed -n "/^## \[$semver\]/{s/^## \[\($semver\)\].*/\1/p;q;}" "$repo/CHANGELOG.md")

if [ -z "$build" ]; then
  echo "::error::No 'val doniVersion = \"x.y.z\"' line in app/build.gradle.kts."
  exit 1
fi
if [ -z "$log" ]; then
  echo "::error::No '## [x.y.z]' version heading in CHANGELOG.md."
  exit 1
fi
if [ "$build" != "$log" ]; then
  echo "::error::app/build.gradle.kts says $build, the newest CHANGELOG.md version is $log: bump both in the same commit."
  exit 1
fi
echo "Version $build in app/build.gradle.kts and CHANGELOG.md."
