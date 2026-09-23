#!/usr/bin/env python3
"""Fail fast if app/build.gradle's versionCode isn't higher than what Play has.

Reads the versionCode the release build will use (ANDROID_VERSION_CODE if set,
otherwise the fallback in app/build.gradle), then asks the Google Play
Developer API for every versionCode already uploaded for the package (all
bundles, all APKs, and every release on every track) and exits non-zero unless
the source versionCode is strictly higher than the highest of them.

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
BUILD_GRADLE = "app/build.gradle"


def source_version_code():
    override = os.environ.get("ANDROID_VERSION_CODE")
    if override:
        return int(override), "ANDROID_VERSION_CODE"
    with open(BUILD_GRADLE) as f:
        for line in f:
            # e.g. `versionCode versionCodeOverride ? versionCodeOverride.toInteger() : 103`
            match = re.match(r"\s*versionCode\b.*?(\d+)\s*$", line)
            if match:
                return int(match.group(1)), BUILD_GRADLE
    sys.exit(f"::error::Could not find a versionCode in {BUILD_GRADLE}")


def play_version_codes(session, package):
    base = f"{API}/{package}/edits"
    resp = session.post(base)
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


def main():
    package = os.environ["PACKAGE_NAME"]
    local, origin = source_version_code()
    print(f"Source versionCode: {local} (from {origin})")

    credentials = service_account.Credentials.from_service_account_info(
        json.loads(os.environ["PLAY_SERVICE_ACCOUNT_JSON"]), scopes=SCOPES
    )
    codes = play_version_codes(AuthorizedSession(credentials), package)
    if not codes:
        print(f"No versionCodes found on Google Play for {package}; nothing to compare against.")
        return

    latest = max(codes)
    print(f"Highest versionCode on Google Play: {latest} ({codes[latest]})")
    if local <= latest:
        sys.exit(
            f"::error file={BUILD_GRADLE}::versionCode {local} is not higher than the latest "
            f"versionCode on Google Play ({latest}). Bump versionCode in {BUILD_GRADLE} "
            f"to at least {latest + 1} before releasing."
        )
    print(f"OK: {local} > {latest}")


if __name__ == "__main__":
    main()
