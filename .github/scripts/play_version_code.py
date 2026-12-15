#!/usr/bin/env python3
"""Resolve the versionCode to use against what Google Play has already seen.

Reads VERSION_CODE from version.properties (the committed "next versionCode"),
asks the Google Play Developer API for every versionCode already used for the
package (all bundles, all APKs, and every release on every track), and
resolves:

    next = max(VERSION_CODE, highest on Play + 1)

so a stale or out-of-order committed value can never produce a code Play
rejects as already used.

Modes:
  (default)  Print the resolved code and, on GitHub Actions, expose it as the
             `version_code` step output. Used by the release workflow, which
             builds with ANDROID_VERSION_CODE set to it.
  --write    Also write the resolved code back to version.properties. Used by
             the version-bump workflow on every merge to main.

If ANDROID_VERSION_CODE is set it is used as-is, but still fails unless it is
higher than everything on Play.

Needs PLAY_SERVICE_ACCOUNT_JSON and PACKAGE_NAME in the environment. Opens a
throwaway edit to read from and deletes it again, so nothing is changed on Play.
"""
import json
import os
import re
import sys

from google.auth.transport.requests import AuthorizedSession
from google.oauth2 import service_account

API = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications"
SCOPES = ["https://www.googleapis.com/auth/androidpublisher"]
VERSION_FILE = "version.properties"
VERSION_LINE = re.compile(r"^VERSION_CODE=(\d+)\s*$", re.MULTILINE)


def committed_version_code():
    with open(VERSION_FILE) as f:
        match = VERSION_LINE.search(f.read())
    if not match:
        sys.exit(f"::error file={VERSION_FILE}::No VERSION_CODE=<number> line in {VERSION_FILE}")
    return int(match.group(1))


def write_version_code(code):
    with open(VERSION_FILE) as f:
        content = f.read()
    with open(VERSION_FILE, "w") as f:
        f.write(VERSION_LINE.sub(f"VERSION_CODE={code}", content))


def play_version_codes(session, package):
    base = f"{API}/{package}/edits"
    resp = session.post(base)
    if resp.status_code == 404:
        sys.exit(
            f"::error::Google Play has no app {package} the service account can reach. Create it in the "
            "Play Console, upload its first bundle there by hand, and give the service account "
            "Release manager access to it (see android-release.yml)."
        )
    resp.raise_for_status()
    edit = f"{base}/{resp.json()['id']}"
    try:
        codes = {}
        for kind in ("bundles", "apks"):
            resp = session.get(f"{edit}/{kind}")
            resp.raise_for_status()
            for item in resp.json().get(kind, []):
                codes.setdefault(int(item["versionCode"]), f"uploaded {kind[:-1]}")
        resp = session.get(f"{edit}/tracks")
        resp.raise_for_status()
        for track in resp.json().get("tracks", []):
            for release in track.get("releases", []):
                for code in release.get("versionCodes", []):
                    codes.setdefault(int(code), f"{track['track']} track")
        return codes
    finally:
        session.delete(edit)


def set_output(name, value):
    path = os.environ.get("GITHUB_OUTPUT")
    if path:
        with open(path, "a") as f:
            f.write(f"{name}={value}\n")


def main():
    write = "--write" in sys.argv[1:]
    package = os.environ["PACKAGE_NAME"]
    committed = committed_version_code()
    print(f"Committed versionCode: {committed} (from {VERSION_FILE})")

    credentials = service_account.Credentials.from_service_account_info(
        json.loads(os.environ["PLAY_SERVICE_ACCOUNT_JSON"]), scopes=SCOPES
    )
    codes = play_version_codes(AuthorizedSession(credentials), package)
    latest = max(codes) if codes else 0
    if codes:
        print(f"Highest versionCode on Google Play: {latest} ({codes[latest]})")
    else:
        print(f"No versionCodes found on Google Play for {package}.")

    override = os.environ.get("ANDROID_VERSION_CODE")
    if override:
        resolved = int(override)
        print(f"Using ANDROID_VERSION_CODE override: {resolved}")
        if resolved <= latest:
            sys.exit(
                f"::error::ANDROID_VERSION_CODE {resolved} is not higher than the latest "
                f"versionCode on Google Play ({latest})."
            )
    else:
        resolved = max(committed, latest + 1)
        if resolved != committed:
            print(f"Committed versionCode is stale; moving it past Play to {resolved}.")

    print(f"Resolved versionCode: {resolved}")
    set_output("version_code", resolved)
    if write and resolved != committed:
        write_version_code(resolved)
        print(f"Wrote VERSION_CODE={resolved} to {VERSION_FILE}")


if __name__ == "__main__":
    main()
