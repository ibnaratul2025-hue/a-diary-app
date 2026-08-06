# Release Process & Architecture

This document describes how releases are generated for **My Diary (আমার ডায়েরি)**.

## Release Automation Overview

The repository uses automated GitHub Actions workflows for continuous delivery.

### 1. Tag-Based Trigger
Pushing a semver Git tag (e.g. `v1.0.0`) automatically triggers `.github/workflows/release.yml`.

```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

### 2. Manual Dispatch Trigger
Releases can also be dispatched manually via GitHub Actions UI under the **Release Pipeline** workflow:
- `version`: e.g. `1.0.0`
- `release_notes`: e.g. `First major open source release`
- `release_type`: `release` or `beta`

## Key Store & Secrets Pipeline

Release builds require secure signing configurations provided as GitHub Secrets:

- `ANDROID_KEYSTORE_BASE64`: Base64 encoded `.jks` release keystore file.
- `ANDROID_KEYSTORE_PASSWORD`: Keystore store password.
- `ANDROID_KEY_ALIAS`: Key alias name (default: `upload`).
- `ANDROID_KEY_PASSWORD`: Key password.

### Key Lifecycle in CI
1. CI pipeline decodes `ANDROID_KEYSTORE_BASE64` into a temporary `release-keystore.jks` in root directory.
2. `./gradlew assembleRelease` compiles minified/optimized APK signed with the release keystore.
3. SHA-256 checksum `MyDiary-vX.Y.Z-release.apk.sha256` is generated.
4. Release artifacts are uploaded directly to the GitHub Release draft/tag.
5. `release-keystore.jks` is forcefully erased from CI storage.

## Validation Checks
Before releasing, the workflow verifies:
1. APK file exists and size is > 0 MB.
2. APK signature is valid.
3. Unit tests pass 100%.
4. Lint checks pass without fatal errors.
