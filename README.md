# Warpath Auto Bot — Android

A native Android companion project for controlled, user-configured Warpath workflows.

## Implemented in the current foundation
- Arabic Android control panel.
- Accessibility service integration.
- Floating controls shown only while the official Warpath package is in the foreground.
- Start and pause state controls.
- On-device screenshot text recognition (Latin-script OCR) for inspecting the visible game UI on Android 11+.
- Daily reminder schedules for resources, troops, daily tasks, and base development.
- WorkManager persistence for scheduled reminders.
- GitHub Actions debug APK build and prerelease publishing.

## Not yet implemented
The current build does **not** autonomously collect resources, dispatch troops, upgrade buildings, train units, or complete in-game events. The schedule currently creates daily reminders; it does not execute game actions. OCR is a screen-inspection foundation only; it does not yet identify actionable game controls or press them. Reliable task automation requires real screenshots from the target device, visual calibration for the installed game version and screen resolution, and device testing. Do not treat the current APK as a finished gameplay bot.

## Build and download
Every push to `main` runs the Android build. A successful build uploads a workflow artifact and publishes a prerelease APK.

- Open **Actions** to inspect build logs and artifacts.
- Open **Releases** to download the latest APK.

## Requirements
- Android 8.0 (API 26) or newer.
- User-granted Accessibility permission.
- User-granted display-over-other-apps permission.
- Notification permission for scheduled reminders on Android 13+.

## Safety and account integrity
The app does not request or store game credentials and does not attempt to bypass anti-cheat, CAPTCHA, account protections, or server-side restrictions. Automated gameplay may violate the game's terms; use only where permitted.
