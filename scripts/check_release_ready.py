#!/usr/bin/env python3
"""Quick pre-release safety check for Bliq. Run from the project root: python3 scripts/check_release_ready.py"""
import pathlib
import re
import sys

root = pathlib.Path(__file__).resolve().parent.parent
problems, notes = [], []

# 1. secrets must never be in the repo folder you push
for pattern in ("*.jks", "*.keystore", "keystore.properties"):
    for f in root.rglob(pattern):
        if ".git" not in f.parts:
            problems.append(f"Secret file inside project: {f.relative_to(root)} (must be in .gitignore and never pushed)")

gradle = (root / "app" / "build.gradle.kts").read_text()
app_id = re.search(r'applicationId\s*=\s*"([^"]+)"', gradle)
if app_id and app_id.group(1) == "com.bliq.display":
    problems.append('applicationId is still the default "com.bliq.display". Change it before the first Play upload.')
code = re.search(r"versionCode\s*=\s*(\d+)", gradle)
name = re.search(r'versionName\s*=\s*"([^"]+)"', gradle)
notes.append(f"versionCode={code.group(1) if code else '?'}  versionName={name.group(1) if name else '?'} (versionCode must go up with every release)")

target = re.search(r"targetSdk\s*=\s*(\d+)", gradle)
if not target or int(target.group(1)) < 36:
    problems.append("targetSdk is below 36. Google Play requires API 36 for new apps and updates from 31 Aug 2026.")

if not list((root / "app" / "schemas").rglob("*.json")):
    problems.append("app/schemas/*.json missing. Run the app once so Room creates it, then commit it.")

manifest = (root / "app" / "src" / "main" / "AndroidManifest.xml").read_text()
if "android.permission.INTERNET" in manifest:
    problems.append("INTERNET permission found: Bliq is meant to be fully offline.")

for n in notes:
    print("INFO:", n)
if problems:
    print()
    for p in problems:
        print("PROBLEM:", p)
    sys.exit(1)
print("OK: ready to release.")
