#!/usr/bin/env python3
"""Build the "What's new" text Google Play shows testers/users for this release.

Writes distribution/whatsnew/whatsnew-en-US, the file format
r0adkll/upload-google-play's `whatsNewDirectory` input expects (one file per
locale, named `whatsnew-<BCP 47 locale>`, containing the plain-text release
notes for that locale).

Source of the text, in order:
  1. The RELEASE_NOTES env var (the release workflow's manual "release_notes"
     dispatch input) - used verbatim if set, so a person can write their own.
  2. Otherwise, the commit subjects since the last published release, found
     via a "release/<versionCode>" git tag. The release workflow pushes one
     of these to the exact commit it published, right after every successful
     Play upload (see android-release.yml), so this is always the true
     "since we last shipped" point - not a guess based on branches or dates.
  3. If no release/* tag exists yet (first run), the last 15 commits, so we
     don't dump the entire project history into a single Play release note.

Merge commits and versionCode-bump commits are dropped as noise. The result
is capped at 500 characters, the hard limit Google Play enforces on release
notes text, by keeping whole bullet lines rather than cutting mid-sentence.

Needs the full commit history and tags available (checkout with
fetch-depth: 0) to find the release/* tags and diff against them.
"""
import os
import re
import subprocess

WHATSNEW_DIR = "distribution/whatsnew"
LOCALE_FILE = "whatsnew-en-US"
MAX_CHARS = 500  # Google Play's hard limit for release notes text
FALLBACK_NOTES = "Various improvements and bug fixes."

NOISE_PATTERNS = [
    re.compile(r"^Bump versionCode to \d+", re.IGNORECASE),
    re.compile(r"^Merge branch ", re.IGNORECASE),
]


def run(*args):
    result = subprocess.run(args, capture_output=True, text=True, check=True)
    return result.stdout


# Each app is tagged on its own: release/<versionCode> for Stadius,
# spaceplay-release/<versionCode> for Space Play (RELEASE_TAG_PREFIX, set by
# android-release.yml from its "app" input).
TAG_PREFIX = os.environ.get("RELEASE_TAG_PREFIX") or "release/"


def latest_release_tag():
    tags = [t for t in run("git", "tag", "--list", f"{TAG_PREFIX}*", "--merged", "HEAD").splitlines() if t.strip()]
    if not tags:
        return None
    return max(tags, key=lambda tag: int(tag[len(TAG_PREFIX):]))


def commit_subjects(since_tag):
    if since_tag:
        log = run("git", "log", f"{since_tag}..HEAD", "--pretty=format:%s", "--no-merges")
    else:
        # No previous release tag - don't dump the whole repo history.
        log = run("git", "log", "-n", "15", "--pretty=format:%s", "--no-merges")
    subjects = [s.strip() for s in log.splitlines() if s.strip()]
    return [s for s in subjects if not any(p.match(s) for p in NOISE_PATTERNS)]


def build_notes(subjects):
    if not subjects:
        return FALLBACK_NOTES

    lines, total = [], 0
    for subject in subjects:
        bullet = f"- {subject}"
        total_with_bullet = total + len(bullet) + (1 if lines else 0)
        if total_with_bullet > MAX_CHARS:
            break
        lines.append(bullet)
        total = total_with_bullet

    if not lines:
        # Even the first bullet alone doesn't fit - hard-truncate it.
        return subjects[0][: MAX_CHARS - 1].rstrip() + "…"
    return "\n".join(lines)


def main():
    override = os.environ.get("RELEASE_NOTES", "").strip()
    if override:
        print("Using manually supplied release notes.")
        notes = override[:MAX_CHARS]
    else:
        tag = latest_release_tag()
        print(f"Generating release notes from commits since {tag or '(no previous release tag - last 15 commits)'}.")
        notes = build_notes(commit_subjects(tag))

    os.makedirs(WHATSNEW_DIR, exist_ok=True)
    path = os.path.join(WHATSNEW_DIR, LOCALE_FILE)
    with open(path, "w") as f:
        f.write(notes)

    print(f"Wrote {path} ({len(notes)} chars):\n{notes}")

    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with open(summary_path, "a") as f:
            f.write("## What's new on Google Play\n\n")
            f.write("\n".join(f"> {line}" for line in notes.splitlines()) + "\n")


if __name__ == "__main__":
    main()
