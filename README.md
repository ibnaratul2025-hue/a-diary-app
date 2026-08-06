# My Diary (আমার ডায়েরি)

[![CI Pipeline](https://github.com/your-org/my-diary/actions/workflows/ci.yml/badge.svg)](https://github.com/your-org/my-diary/actions/workflows/ci.yml)
[![Release Pipeline](https://github.com/your-org/my-diary/actions/workflows/release.yml/badge.svg)](https://github.com/your-org/my-diary/actions/workflows/release.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Android MinSDK](https://img.shields.io/badge/MinSDK-24-brightgreen.svg)](app/build.gradle.kts)
[![TargetSDK](https://img.shields.io/badge/TargetSDK-36-blue.svg)](app/build.gradle.kts)

**My Diary (আমার ডায়েরি)** is an offline-first digital life book and physical diary experience built for Android. Designed to evoke the tangible texture and sentiment of a real physical journal, it seamlessly blends Bengali culture, traditional calendar systems, and modern mobile engineering.

---

## Highlights & Key Features

### 📖 Physical Journal Experience
- **Realistic Paper Surfaces**: Choose between Classic, Old Journal, Vintage, Cream, Cotton, Executive, and Minimal paper styles with custom ink hues.
- **Book Physics & Depth**: Natural paper margins, spine gradient shadows, stacked page edge depth, and realistic ruling lines.
- **Continuous Book Pagination**: Realistic chapter breaks, global page counts ("Page 184 of 1268" / "পৃষ্ঠা ১৮৪ / ১২৬৮"), and smooth page navigation.
- **Ribbon Bookmarks**: Color-coded satin ribbon bookmarks for easy reference and filtered review.

### 🇧🇩 Bengali Cultural & Calendar Integration
- **Traditional Bengali San (বঙ্গাব্দ)**: Automatic calculation of Bangla years.
- **Bengali Six-Season System (ছয় ঋতু)**: Dynamic calculation of traditional seasons (গ্রীষ্ম, বর্ষা, শরৎ, হেমন্ত, শীত, বসন্ত).
- **Bilingual Interface**: Toggle smoothly between Bangla (বাংলা) and English with zero Unicode text corruption.
- **Bangla Numeral Conversion**: Converts dates, times, and page numbers into Bengali numerals (০-৯) automatically.

### 🎨 Multimedia & Personal Reflections
- **Handwritten Signatures**: Sign your entry using a custom finger/stylus canvas or typed signature.
- **Sketch & Drawing Pad**: On-paper drawings embedded directly into story entries.
- **Voice & Photo Memories**: Attach voice recordings and polaroid-style photos to your entries.
- **Bangladesh Memory Map**: Interactive pinboard of memories tied to cities and districts across Bangladesh.
- **Life Reflections & Stats**: Word count analytics, streak tracking, mood trends, and weather reflections.

---

## Architecture & Tech Stack

- **UI Framework**: Jetpack Compose with Material Design 3 (M3)
- **Programming Language**: Kotlin (Coroutines, Flow, Sealed States)
- **Local Database**: Room DB with KSP annotation processing
- **Testing**: JUnit 4, Robolectric, Roborazzi screenshot testing
- **Build System**: Gradle Version Catalog (`libs.versions.toml`)
- **CI/CD**: GitHub Actions (CI & Automated Tag Release Pipeline)

---

## Directory Structure

```
.
├── .github/
│   ├── ISSUE_TEMPLATE/        # Standardized Bug, Feature & Bangla issue forms
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/             # CI, Release, and CodeQL workflows
├── app/
│   ├── build.gradle.kts       # App module Gradle configuration
│   ├── proguard-rules.pro     # ProGuard / R8 keep rules
│   └── src/
│       ├── main/              # Kotlin source, Compose UI, Room entities & resources
│       └── test/              # Unit, Robolectric, and Roborazzi tests
├── gradle/
│   └── libs.versions.toml     # Centralized Gradle Version Catalog
├── .editorconfig
├── .gitignore
├── CHANGELOG.md
├── CONTRIBUTING.md
├── LICENSE
├── README.md
├── RELEASE.md
└── SECURITY.md
```

---

## Development Setup

### Requirements
- JDK 21 (or JDK 17)
- Android Studio Ladybug or newer
- Android SDK API Level 36

### Build Commands

1. **Clone Repository**:
   ```bash
   git clone https://github.com/your-org/my-diary.git
   cd my-diary
   ```

2. **Assemble Debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```

3. **Run Unit Tests**:
   ```bash
   ./gradlew testDebugUnitTest
   ```

4. **Run Android Lint**:
   ```bash
   ./gradlew lintDebug
   ```

5. **Assemble Release APK**:
   ```bash
   ./gradlew assembleRelease
   ```

---

## Automated CI/CD & Release Pipeline

The repository includes a production-ready automated release workflow:

- **Continuous Integration (`ci.yml`)**: Runs lint checks, unit tests, and compiles the debug APK on every push or pull request to `main`.
- **Automated Release (`release.yml`)**: Triggered by git tags (e.g. `v1.0.0`) or manual workflow dispatch.
  1. Decodes release keystores securely in memory from GitHub Secrets.
  2. Runs full unit test suite.
  3. Assembles signed, minified release APK (`MyDiary-vX.Y.Z-release.apk`).
  4. Generates SHA-256 checksum file (`.sha256`).
  5. Publishes artifacts directly to GitHub Releases.
  6. Safely purges temporary keystores from the runner.

---

## Privacy & Security Statement

**My Diary (আমার ডায়েরি)** is **100% offline-first**. 
- No user diary entries, photos, voice notes, or signatures are transmitted to external servers.
- All data resides strictly in local Room database storage on your device.
- Keystores and secret keys are never committed to version control.

---

## License

Distributed under the [MIT License](LICENSE).
