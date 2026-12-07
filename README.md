# Warpath Auto Bot (Android)

An Android accessibility-based automation companion for Warpath.

## Current status
This repository is the native Android project foundation. The first milestone provides:
- Arabic-first control panel
- Accessibility service permission flow
- Floating control overlay
- Start / pause / stop controls
- Task scheduler foundation
- Safety stop when the target app is not in the foreground

Game-specific task recognition and calibrated actions must be validated against the current Warpath UI before they are enabled. The app does not bypass anti-cheat, CAPTCHA, account protections, or server-side restrictions.

## Build
Open this repository in Android Studio, or run the GitHub Actions workflow to build a debug APK.

## Requirements
- Android 8.0+ (API 26+)
- Accessibility permission granted by the device owner
- Display-over-other-apps permission for the floating controller

## Important
Automation may be restricted by the game's terms. Use only where permitted. The app never requests your Warpath password.
