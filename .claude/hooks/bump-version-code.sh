#!/usr/bin/env bash
# Bumps app/build.gradle's default versionCode by 1 and stages the file, so
# it rides along with the git commit that's about to run. Triggered by the
# PreToolUse hook on Bash "git commit*" in .claude/settings.json.
set -euo pipefail

REPO_DIR="/home/user/stadius-android-app"
BUILD_GRADLE="$REPO_DIR/app/build.gradle"

[ -f "$BUILD_GRADLE" ] || exit 0

current=$(grep -oE 'versionCode versionCodeOverride \? versionCodeOverride\.toInteger\(\) : [0-9]+' "$BUILD_GRADLE" | grep -oE '[0-9]+$' || true)
[ -n "$current" ] || exit 0

next=$((current + 1))

sed -i "s/versionCode versionCodeOverride ? versionCodeOverride.toInteger() : ${current}/versionCode versionCodeOverride ? versionCodeOverride.toInteger() : ${next}/" "$BUILD_GRADLE"

git -C "$REPO_DIR" add app/build.gradle
