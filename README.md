# EmptyCompose

A clean, minimal starting point for Android development using **Jetpack Compose**. This project provides a boilerplate setup with modern dependencies and best practices to get you up and running quickly.

## Features

- **Jetpack Compose**: Fully declarative UI using the latest Compose libraries.
- **Material 3**: Integrated with Material Design 3 for modern, accessible styling.
- **Edge-to-Edge**: Pre-configured to support edge-to-edge display out of the box.
- **Modern Dependencies**: Uses the Compose Bill of Materials (BOM) for version management.
- **Lifecycle Awareness**: Includes ViewModel and Lifecycle Compose integrations.

## Tech Stack

- **Language**: [Kotlin 2.4.10](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose (BOM 2026.06.01)](https://developer.android.com/jetpack/compose)
- **Design System**: [Material 3](https://m3.material.io/)
- **Build System**: Gradle Kotlin DSL with Version Catalogs
- **SDK Support**:
  - Minimum SDK: 24
  - Target SDK: 37

## Project Structure

- `app/`: Main application module.
  - `src/main/java/com/nadianh/emptycompose/`: Contains the `MainActivity` and UI themes.
  - `ui/theme/`: Material 3 theme configuration (Color, Type, Theme).

## Getting Started

1. Clone the repository.
2. Open the project in **Android Studio (Ladybug or newer)**.
3. Sync Gradle and run the `app` configuration on an emulator or physical device.

## Key Dependencies

```kotlin
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // ... and more
}
```
