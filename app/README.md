# My Diary (আমার ডায়েরি) 📖🖋️

[![Android CI Build](https://github.com/aistudio/my-diary-android/actions/workflows/android_ci.yml/badge.svg)](https://github.com/aistudio/my-diary-android/actions)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-purple.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-green.svg)](https://developer.android.com/jetpack/compose)
[![Room DB](https://img.shields.io/badge/Database-Room-blue.svg)](https://developer.android.com/training/data-storage/room)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**My Diary (আমার ডায়েরি)** is a premium, 100% offline-first Android diary application designed around the tactile experience of writing on physical aged paper bound in genuine leather covers. Featuring authentic page-turning animations, handwritten signatures, professional drawing canvas, voice notes, photo memories, PDF export, Bengali date & 6-season calendar integration, and interactive Bangladesh division mapping.

---

## 🌟 Key Features

- 📖 **Authentic Paper & Leather Experience**:
  - Customizable leather cover colors (Dark Brown, Burgundy, Royal Blue, Forest Green).
  - Aged paper textures with ruled lines, margin lines, and fountain pen ink options.
  - Realistic page-turning flip animations with smooth drag gestures.

- 🖋️ **Microsoft Word-Grade Writing & Formatting**:
  - Full markdown support (Bold, Italic, Headings, Highlights, Bullet Lists, Blockquotes).
  - Dual Bangla & English support with auto-detected typography and line heights.
  - Auto-calculated date, time, day of week, weather, mood, and page numbering.

- 🎨 **Professional Sketch & Drawing Canvas**:
  - Fountain pen, calligraphy marker, translucent highlighter, textured pencil, and eraser tools.
  - Normalized stroke vector persistence that scales seamlessly across all screens.
  - Interactive canvas grid toggle, undo/redo, and color swatches.

- 📸 **Immersive Memory Attachments**:
  - Vintage Polaroid photo cards with tan tape corners.
  - Interactive voice memory player with animated sound waves and playback controls.
  - Postmark stamps for location coordinates, mood, and weather.

- 🇧🇩 **Bangladeshi Calendar & Interactive Map**:
  - Integrated 12 Bengali months (বৈশাখ - চৈত্র) and 6 Bengali seasons (গ্রীষ্ম - বসন্ত).
  - Vector canvas map of Bangladesh with river networks, division filters, and memory pins.

- 📄 **PDF Export & Offline Privacy**:
  - Instant PDF generation for the entire diary book with cover page, ruled pages, and signature.
  - Native Android `FileProvider` sharing via WhatsApp, Email, or Google Drive.
  - 100% local Room Database storage — zero cloud server tracking, total privacy.

---

## 🏗️ Architecture & Tech Stack

- **Language**: 100% Kotlin
- **UI Framework**: Jetpack Compose + Material Design 3 (M3)
- **Database**: Room Database with explicit migrations (`MIGRATION_1_2`, `MIGRATION_2_3`)
- **State Architecture**: MVVM + `StateFlow` + Clean Architecture
- **Image Loading**: Coil Compose
- **PDF Engine**: Native `android.graphics.pdf.PdfDocument`
- **Build System**: Gradle (Kotlin DSL `.gradle.kts`)

---

## 🚀 Building from Source

### Prerequisites
- Android Studio Ladybug (2024.2+) or higher
- JDK 17+
- Android SDK 34+

### Steps
1. **Clone the repository**:
   ```bash
   git clone https://github.com/aistudio/my-diary-android.git
   cd my-diary-android
   ```

2. **Build Debug APK**:
   ```bash
   gradle assembleDebug
   ```

3. **Run Local Unit Tests**:
   ```bash
   gradle testDebugUnitTest
   ```

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
