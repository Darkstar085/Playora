<p align="center">
  <img src=".github/assets/banner.png" alt="Playora Banner" width="100%" />
</p>

<p align="center">
  An offline video player for Android built with Jetpack Compose and AndroidX Media3.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2031%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android API 31+">
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <br>
  <img src="https://img.shields.io/github/v/release/Darkstar085/Playora?style=for-the-badge&label=Latest%20Release" alt="Latest release">
  <img src="https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/Darkstar085/Playora/main/.github/badges/downloads.json&style=for-the-badge&label=APK%20Downloads" alt="APK downloads">
  <a href="https://github.com/Darkstar085/Playora/actions/workflows/release.yml"><img src="https://img.shields.io/github/actions/workflow/status/Darkstar085/Playora/release.yml?style=for-the-badge&label=Build" alt="Build status"></a>
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" alt="MIT License">
</p>

---

## 📸 Screenshots

<p align="center">
  <img src=".github/assets/media-folders.png" width="30%" alt="Media folders" />
  <img src=".github/assets/media-videos.png" width="30%" alt="Video library" />
  <img src=".github/assets/quick-settings.png" width="30%" alt="Media quick settings" />
</p>
<p align="center">
  <img src=".github/assets/video-player-controls.png" width="30%" alt="Video player controls" />
  <img src=".github/assets/video-player.png" width="30%" alt="Video player subtitles" />
</p>
<p align="center">
  <img src=".github/assets/settings.png" width="30%" alt="App settings" />
  <img src=".github/assets/appearance-settings.png" width="30%" alt="Appearance settings" />
  <img src=".github/assets/about.png" width="30%" alt="About Playora" />
</p>

---

## ✨ Features

### 🎬 Playback Engine & Decoder Modes

- Media3 ExoPlayer and NextLib Extended with support for MP4, MKV, WebM, AVI, TS, FLV, and other common formats.
- Switch between **Auto** (codec-aware selection), **Hardware (HW)**, **Hardware Plus (HW+)**, and **Software (SW/FFmpeg)** decoders.
- Automatic decoder fallback when a codec is unsupported or fails during playback.
- Background audio playback via foreground service and Picture-in-Picture (PiP) mode.
- Aspect ratio modes (Fit, Stretch, Crop, 100%) with pinch-to-zoom feedback.
- Embedded chapter markers on the seekbar, automatic playlists, loop, and shuffle.
- Frame screenshot capture, system equalizer shortcut, playback speed control, and lockable controls.
- Open videos directly from file managers, browsers, or other apps via `ACTION_VIEW`.

### 👆 Gesture Controls

- Left-side vertical swipe for brightness and right-side swipe for volume (with optional boost).
- Horizontal swipe seeking with live timeline preview.
- Double-tap left or right to seek, or center to play/pause.
- Long press during playback for temporary speed-up.
- Pinch-to-zoom during playback.
- Hidden system bars while watching.

### 💬 Subtitles & Multi-Audio

- Embedded and external subtitle support for `.srt`, `.vtt`, `.ass`, `.ssa`, `.ttml`, and `.sub`.
- Font size, font family, bold text, background, and encoding detection settings.
- Live subtitle delay and speed controls.
- CC subtitle badge shown on videos with embedded or sidecar subtitles.
- Ordered multi-select preferred audio languages with drag-to-reorder priority and default-track fallback.
- Switch between embedded or external audio tracks with optional volume boost.

### 📁 Media Library

- Browse by **Folder Tree**, **Folders**, or flat **Videos** list.
- Switch between **List** and **Grid** layouts in Quick Settings, adapting to phones, tablets, foldables, and multi-window.
- Sort by Name, Date Modified, File Size, Duration, or Path, with instant search and folder exclusion.
- Automatic extraction of missing video thumbnails, durations, and dimensions.
- Grouped overflow menus for folders and videos, plus grouped **Media Info** and **Folder Info** dialogs with spec pills and a Copy path button.
- Multi-select items with **Play** and **Info** in the top header and share, copy, move, mark, hide, and delete actions in the bottom bar.

### 🔒 Privacy Locker (Secret Vault)

- Keep selected videos hidden from the main library and other apps.
- Unlock with biometrics (fingerprint/face) or a PBKDF2-hashed 4-digit PIN with lockout after failed attempts.
- Hide or restore videos directly from the library.

### 🎨 Material 3 UI & Theming

- Material 3 theming with Android 12+ dynamic colors, custom accent colors, Pure Black dark mode, and optional Liquid Glass powered by Vitro with an adjustable glass tint slider and live preview.
- Quick Settings sheet for view mode, layout, sorting, and field visibility.

### 🚀 Onboarding

- First-launch welcome flow covering key features and storage/media permissions.

### 🔄 In-App Updates & Privacy

- Check for and install Playora releases from GitHub inside the app.
- No analytics, ads, or telemetry. Network access is used only for optional GitHub release checks and downloads.

---

## 🧰 Tech Stack

| Area                     | Technology                                                                                |
|--------------------------|-------------------------------------------------------------------------------------------|
| **Language**             | Kotlin 2.5.0, Java 17                                                                     |
| **Android Target**       | Min API 31 (Android 12), Target / Compile API 37                                          |
| **Build System**         | Gradle 9.9.4, Android Gradle Plugin 9.5.3, KSP 2.3.16                                     |
| **UI Framework**         | Jetpack Compose (BOM 2026.12.00), Material 3 1.5.0, Compose Navigation 3, Vitro (Glass)   |
| **Media Engine**         | AndroidX Media3 1.11.1 (ExoPlayer, Session, UI), NextLib Extended 1.3.0                   |
| **Dependency Injection** | Koin 4.2.2 (Core, Android, Compose ViewModel, Annotations)                                |
| **Local Persistence**    | Room 2.8.5, DataStore Core 1.3.0                                                          |
| **Concurrency**          | Kotlin Coroutines & Flow 1.11.0                                                           |
| **Image Loading**        | Coil 3.7.0 (Video Frame Decoder)                                                          |
| **Serialization**        | Kotlinx Serialization 1.13.0                                                              |

---

## 🗂️ Project Structure

```text
.
├── .github/
│   ├── assets/                         # Banner and README screenshots
│   ├── badges/                         # Release download badges
│   ├── scripts/                        # Release automation scripts
│   └── workflows/                      # CI/CD workflows (build, release, badges)
├── app/
│   ├── build.gradle.kts                # App dependencies and build settings
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── res/                    # Drawables, launcher icons, strings, themes
│       │   └── kotlin/com/sipun/playora/
│       │       ├── MainActivity.kt
│       │       ├── PlayoraApplication.kt
│       │       ├── core/
│       │       │   ├── common/         # Utilities, service bindings, context helpers
│       │       │   ├── data/           # Repositories and data mappers
│       │       │   ├── database/       # Room database, entities, and DAOs
│       │       │   ├── datastore/      # DataStore serializers and preferences
│       │       │   ├── domain/         # Media scan and sorting use cases
│       │       │   ├── media/          # MediaStore query runners & synchronizers
│       │       │   ├── model/          # Models, preference enums, and video states
│       │       │   ├── ui/             # Reusable design system components and theme
│       │       │   └── update/         # GitHub release update checker & installer
│       │       ├── feature/
│       │       │   ├── onboarding/     # First-launch welcome flow & permission wizard
│       │       │   ├── player/         # Media3 player engine, gestures, PiP, service
│       │       │   ├── settings/       # Appearance, gestures, subtitle, about screens
│       │       │   └── videopicker/    # Media browsing, search, and privacy vault
│       │       └── navigation/         # Navigation graph and transitions
│       ├── androidTest/                # Instrumented and Compose UI tests
│       └── test/                       # Unit tests
├── gradle/
│   └── libs.versions.toml              # Centralized dependency version catalog
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🚀 Quick Start

### Prerequisites

- Android Studio Ladybug / Meerkat or newer
- JDK 17
- Android SDK 37

### Building from Source

```bash
# Clone the repository
git clone https://github.com/Darkstar085/Playora.git
cd Playora

# Build Debug APK
./gradlew assembleDebug
```

The generated APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 📦 Releases

Download the latest stable APK from the [Releases](https://github.com/Darkstar085/Playora/releases)
page.

---

## 🔐 Permissions

Playora only requests permissions needed for playback, file access, and optional updates:

- `READ_MEDIA_VIDEO` / `READ_EXTERNAL_STORAGE`: scan and index local video files and folders.
- `USE_BIOMETRIC`: authenticate access to the private vault.
- `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: background audio playback and notification controls.
- `POST_NOTIFICATIONS`: playback controls in the notification shade.
- `INTERNET` and `REQUEST_INSTALL_PACKAGES`: check for and install optional in-app updates from GitHub Releases.

---

## 🙏 Inspiration & Credits

Playora takes design and architectural inspiration from:

- **[MX Player](https://www.mxplayer.in/)**.
- **[Next Player](https://github.com/anilbeesetti/nextplayer)** by **[Anil Beesetti](https://github.com/anilbeesetti)**.

---

## 📄 License

Playora is licensed under the [MIT License](LICENSE).

---

<p align="center">
  <strong>Playora</strong> &bull; Offline video playback for Android.
</p>
