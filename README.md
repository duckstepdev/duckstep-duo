# DuckStep Duo

[![Build DuckStep Duo APK](https://github.com/duckstepdev/duckstep-duo/actions/workflows/build.yml/badge.svg)](https://github.com/duckstepdev/duckstep-duo/actions/workflows/build.yml)
[![Latest Release](https://img.shields.io/github/v/release/duckstepdev/duckstep-duo?label=Download%20APK&color=00d4ff)](https://github.com/duckstepdev/duckstep-duo/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-ec4899.svg)](LICENSE)

**DuckStep Duo** is an open-source, 2-player local 4-panel dance-pad rhythm game for Android, designed with first-class dual-screen support (such as the Retroid Pocket Duo and HDMI TV-out) alongside an adaptive single-screen layout for phones, tablets, and handhelds.

![DuckStep Duo 3D Nightclub Stage](docs/screenshots/home_stage.jpg)

## Screenshots

| Secondary Touch Control Deck | 3D Dancer Studio & Crowd Specials |
| :---: | :---: |
| ![Touch Control Deck](docs/screenshots/touch_deck.jpg) | ![3D Dancer Studio](docs/screenshots/dancer_studio.jpg) |

## Features

- **Dual-Screen & Single-Screen Layouts:** Full 16:9 3D nightclub stage and rhythm playfield on the primary display / TV, paired with a dedicated touch control deck, song library, and character studio on the secondary screen (automatically adapts on single-screen devices).
- **USB Dance Pad & Controller Support:** Simultaneous 2-player support for USB dance mats (L-TEK pads and generic HID gamepad/axis/keyboard mats), controllers, and multi-touch play — with an interactive per-panel calibration wizard, full pad menu navigation, pause confirmation, and accidental-step guard (3 quick `START` taps in a row on dance pads to pause).
- **Local Audio & Automatic Step Charts:** Import local audio (`MP3`, `FLAC`, `WAV`, `OGG`, `M4A`, `OPUS`, `AAC`) or load tracks directly, with onset/BPM beat detection, progressive **Lv.1–10** charts, jump-note visual linking, and library sorting (Date Added or Alphabetical).
- **3D Cel-Shaded Nightclub Stage (OpenGL ES 3.0 + 4× MSAA):**
  - **33 Preset 3D Dancers** with unique models and signature moves, an 11-slot character customizer (including selectable Solo Special, Crowd Special, and Breakdancing toggle), 8 persistent named custom slots, and 240+ unlockable trophies & wardrobe pieces.
  - **18 Unique Live Club Crowd Dancers** with onstage crowd-interaction specials, dynamic rolling dry-ice floor fog, and a **57-move cinematic camera director**.
- **Audio Engine, Sound & EQ Mixer:** Hardware VSync-locked playfield (`60 SMOOTH / 60 FULL 3D / 60 LITE`), audio latency calibrator (`-300ms..+300ms` + Auto-Sync), 4 lane orientations, adjustable lane zoom, 6 arrow skins, music/announcer volume controls, bass/treble EQ sliders, escalating 9-grade results crowd reactions, and 4,500+ toggleable Male/Female arcade announcer voice clips.

## Installing Prebuilt APK

Download the latest `duckstep-duo-v*.apk` from the **Releases** page, then either sideload it directly on Android or install via ADB:

```bash
adb install -r duckstep-duo-v1.0.0.apk
```

## Building from Source

No Gradle wrapper required — DuckStep Duo compiles directly with **JDK 17+** and **Android SDK Build-Tools 35.0.0** (`aapt2`, `d8`, `zipalign`, `apksigner`) on both **Windows** and **Linux/macOS**.

### Prerequisites
- **JDK 17+** (`JAVA_HOME` set, or pass `--jdk-home` / `-JdkHome`)
- **Android SDK** with `platforms/android-35` and `build-tools/35.0.0` (`ANDROID_HOME` or `ANDROID_SDK_ROOT` set, or pass `--android-sdk` / `-AndroidSdk`)

### Windows (PowerShell)
```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

Or specify explicit toolchain paths:
```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1 `
    -JdkHome "C:\path\to\jdk-17" `
    -AndroidSdk "C:\path\to\android-sdk" `
    -OutApk ".\duckstep-duo-v1.0.0.apk"
```

### Linux / macOS (Bash)
```bash
chmod +x ./build.sh
./build.sh
```

Or specify explicit toolchain paths:
```bash
./build.sh \
    --jdk-home /path/to/jdk-17 \
    --android-sdk /path/to/android-sdk \
    --out-apk ./duckstep-duo-v1.0.0.apk
```

> **Signing note:** If no keystore is provided, both `build.ps1` and `build.sh` automatically generate a local `duckstep-debug.keystore` (gitignored). Pass `-Keystore` / `--keystore` with your own release keystore when publishing updates so Android preserves existing app data.

## Repository Layout

```text
├── AndroidManifest.xml          # App manifest (minSdk 26, targetSdk 35)
├── build.ps1                    # Windows PowerShell APK build script
├── build.sh                     # Linux / macOS Bash APK build script
├── .github/workflows/build.yml  # GitHub Actions CI (Linux + Windows builds & tag releases)
├── src/com/ytddr/app/           # Java source (3D engine, choreography, audio, USB HID, UI)
└── res/                         # Vector launcher icon, theme styles, and OGG audio assets
```

## Notes & Disclaimer

- DuckStep Duo is an independent, non-commercial open-source project and is not affiliated with or endorsed by any hardware manufacturer or arcade brand.
- Users are responsible for ensuring they have rights to any audio files or streams they load into the app.
- Licensed under the [MIT License](LICENSE).
