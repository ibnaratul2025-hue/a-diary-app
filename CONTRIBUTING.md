# Contributing to My Diary (আমার ডায়েরি)

Thank you for your interest in contributing to **My Diary (আমার ডায়েরি)**!

## Development Setup

1. **Prerequisites**:
   - JDK 17 or JDK 21
   - Android Studio Ladybug / Koala or newer
   - Android SDK API Level 36 (minSdk 24)

2. **Clone & Build**:
   ```bash
   git clone https://github.com/your-org/my-diary.git
   cd my-diary
   ./gradlew assembleDebug
   ```

3. **Running Tests**:
   ```bash
   ./gradlew testDebugUnitTest
   ```

4. **Linting & Code Quality**:
   ```bash
   ./gradlew lintDebug
   ```

## Pull Request Guidelines

1. **Create a Feature Branch**:
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Commit Conventions**:
   - Use imperative style: `feat: add audio player controls`, `fix: correct bangla date calculation`.
   - Never commit sensitive keys, keystores, or credentials.

3. **Open Pull Request**:
   - Ensure CI passes (Linting, Unit Tests, Debug Build).
   - Fill out the PR template completely.
