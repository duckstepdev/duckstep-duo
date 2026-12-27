# Contributing to DuckStep Duo

Contributions, bug fixes, dance choreography improvements, and USB dance-pad compatibility reports are welcome!

## Development Workflow

1. Fork the repository and create a feature branch from `main`.
2. Build and test locally on Windows (`.\build.ps1`) or Linux/macOS (`./build.sh`).
3. Verify your changes install cleanly via `adb install -r duckstep-duo-v1.0.0.apk` and run without crashes in `adb logcat`.
4. Never commit local signing keystores (`*.keystore`, `*.jks`), compiled APKs (`*.apk`), or personal media files.
5. Open a Pull Request describing what you changed and how you tested it.
