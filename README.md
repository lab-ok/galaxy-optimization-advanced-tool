<p align="center">
  <img src="docs/branding/readme-banner-en.png" alt="GOAT — Galaxy Optimization Advanced Tool" width="100%" />
</p>

<p align="center">
  <b>English</b> · <a href="README.ko.md">한국어</a>
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/github/v/release/lab-ok/galaxy-goat?label=latest&color=6E4E75&style=flat-square" alt="Latest release" /></a>
  <img src="https://img.shields.io/badge/Android-12%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 12+" />
  <img src="https://img.shields.io/badge/One%20UI-Galaxy-1428A0?style=flat-square" alt="Samsung One UI" />
  <a href="LICENSE"><img src="https://img.shields.io/github/license/lab-ok/galaxy-goat?color=555&style=flat-square" alt="License" /></a>
  <a href="../../stargazers"><img src="https://img.shields.io/github/stars/lab-ok/galaxy-goat?color=E3B341&style=flat-square" alt="Stars" /></a>
</p>

**GOAT** is short for **G**alaxy **O**ptimization **A**dvanced **T**ool. The goat in the app icon comes from the abbreviation, and the repository name `galaxy-goat` means GOAT for Galaxy.

GOAT is an open-source settings utility for Samsung Galaxy devices. It provides an app interface for system settings that One UI does not expose in its Settings app, or that are normally changed only with `adb` commands. GOAT does not require root and does not modify system files; it changes the same system settings that `adb shell settings` and related shell commands change.

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/badge/Download%20APK-6E4E75?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" height="44" /></a>
  &nbsp;
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/lab-ok/galaxy-goat"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="44" /></a>
</p>

<p align="center">
  <img src="docs/screenshots/en/home.png" width="19%" alt="Home" />
  <img src="docs/screenshots/en/home-dark.png" width="19%" alt="Home in dark theme" />
  <img src="docs/screenshots/en/dpi.png" width="19%" alt="Advanced Display Scale" />
  <img src="docs/screenshots/en/anim.png" width="19%" alt="Animation Speed" />
  <img src="docs/screenshots/en/doze-dark.png" width="19%" alt="Turn Off Doze" />
</p>

<details>
<summary><b>Demo (GIF)</b></summary>
<p align="center"><br/><img src="docs/screenshots/en/tour.gif" width="300" alt="Home, Advanced Display Scale, Animation Speed, Shake to Rotate and Turn Off Doze" /></p>
</details>

## Contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Permissions](#permissions)
- [Behavior after a reboot](#behavior-after-a-reboot)
- [Privacy](#privacy)
- [Troubleshooting](#troubleshooting)
- [Releases](#releases)
- [Building from source](#building-from-source)
- [Contributors](#contributors)
- [License](#license)

## Features

Features are listed under the same groups and names used on the app's Home screen. GOAT hides a feature that the device does not support (for example, Lock Refresh Rate on a 60 Hz panel) and hides a group when none of its features apply.

### Screen Size

| Feature | Description | Requires |
|---|---|---|
| **Advanced Display Scale** | Sets the display density (DPI) so that text and icons appear the same physical size on the cover and main screens of a foldable. Both screens can also use the same value. | `WRITE_SECURE_SETTINGS` |
| **Per-App Scale** | Sets the display scale of individual apps through One UI's per-app scaling. The scale of the foreground app can also be changed from a notification. Available only on devices where One UI provides this setting. | Shizuku |
| **Lower Resolution** | Lowers the rendering resolution while keeping text the same size. The change is reverted after 15 seconds unless you tap **Keep**. Not available on foldables. | `WRITE_SECURE_SETTINGS` |

### Display

| Feature | Description | Requires |
|---|---|---|
| **Lock Refresh Rate** | Keeps the display at its maximum refresh rate or at 60 Hz. Shown only on panels faster than 60 Hz. | Shizuku |
| **Animation Speed** | Changes the window, transition and animator duration scales, together or individually. | `WRITE_SECURE_SETTINGS` |
| **Force Dark Mode** | Applies Android's force-dark rendering to apps without a dark theme. | Shizuku |

### Status Bar & Controls

| Feature | Description | Requires |
|---|---|---|
| **Status Bar** | Hides selected status bar icons (alarm, vibration, Bluetooth and others) or the entire status bar. | `WRITE_SECURE_SETTINGS`; hiding the entire bar requires Shizuku |
| **Shake to Rotate** | Keeps auto-rotate off and rotates the screen once when the device is shaken in the orientation it is held. | `WRITE_SECURE_SETTINGS` |
| **Gesture Bar Rotation Lock** | Three taps on the center of the gesture bar toggle auto-rotate, or rotate the screen once and lock it. The touch area is adjustable. See [setup and limitations](docs/gesture-bar-minimum-permissions.md). Contributed by [@Arc-Jung](https://github.com/Arc-Jung). | Display over other apps, Modify system settings |
| **Volume Button Rotation** | Remaps the volume up and down keys to follow the screen orientation. | `WRITE_SECURE_SETTINGS` (enables GOAT's accessibility service) |

### Foldable

| Feature | Description | Requires |
|---|---|---|
| **Flex Mode** | Triggers the half-folded (Flex) layout in YouTube, Camera and Gallery when the device is opened like a laptop. Shown only on the Galaxy Z Fold8 (SM-F971), which does not report the half-folded posture to apps. | Shizuku |

### Battery & Performance

| Feature | Description | Requires |
|---|---|---|
| **Turn Off GOS** | Disables the Game Optimizing Service, which throttles performance during games. The device may run hotter. | Shizuku |
| **Turn Off Doze** | Disables Doze so that notifications are delayed less while the screen is off. Standby battery drain increases significantly. | Shizuku |

### Sound & Connections

| Feature | Description | Requires |
|---|---|---|
| **Mute Camera Shutter** | Removes the forced camera shutter sound on models sold in regions that require it, so that the shutter follows the ringer mode. Shown only on devices that have this setting. | Shizuku |
| **Keep Wireless in Airplane Mode** | Keeps the selected radios (Wi‑Fi, Bluetooth, NFC) on when airplane mode is turned on. | `WRITE_SECURE_SETTINGS` |

### App Cleanup

| Feature | Description | Requires |
|---|---|---|
| **Built-in App Cleanup** | Disables preinstalled apps for the current user without uninstalling them. Disabled apps can be re-enabled at any time. | Shizuku |

### Sharing

| Feature | Description | Requires |
|---|---|---|
| **Clipboard Share** | Converts copied or shared text into a `.txt` file and shares it with another app. | — |

### Activity

| Feature | Description | Requires |
|---|---|---|
| **Usage Stats** | Shows daily screen-on time and the most frequently opened apps. Data is stored only on the device. | Usage access |

The app is available in English and Korean. Change the language in **App Settings → Language**, or in Android's per-app language settings on Android 13 and later.

## Requirements

- Android 12 (API 31) or later, `arm64-v8a`
- A Samsung Galaxy device running One UI. Most features rely on One UI settings; GOAT checks each feature on the device and hides the ones that are unavailable.
- For features marked **Shizuku**: a running [Shizuku](https://shizuku.rikka.app/) service, or the GOAT shell helper started from a PC with `adb`. From 1.61.0, GOAT also includes a built-in helper that starts over wireless debugging without Shizuku (**Connect without Shizuku**).

## Installation

1. Download `GOAT-x.x.x.apk` from [Releases](../../releases/latest), or add this repository to [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/lab-ok/galaxy-goat), and install it. Android asks you to allow installs from unknown sources the first time.
2. Open GOAT. If the required permission has not been granted, the setup guide opens automatically. You can also open it by tapping **Get Started** on the **One-time setup needed** card on Home.
3. Grant the permission with one of the following methods:
   - **Connect without Shizuku** (step-by-step guidance from 1.61.3): in Permission setup, choose **No Shizuku** and tap **Connect without Shizuku**. GOAT walks through Wi-Fi, Developer options, Wireless debugging and the pairing code, showing the current step in a notification and opening the matching Settings screen. Enter the 6-digit code shown on screen in the notification to finish. No other app or PC is needed. Once connected, GOAT grants `WRITE_SECURE_SETTINGS` and usage access to itself.
   - **PC with USB debugging** (the most reliable method):
     ```bash
     adb shell pm grant com.labok.goat android.permission.WRITE_SECURE_SETTINGS
     ```
   - **Shizuku**: install and start Shizuku, then allow GOAT when prompted. Once Shizuku is connected, GOAT grants `WRITE_SECURE_SETTINGS` and usage access to itself.

GOAT checks this repository for updates and shows an **Update Now** card on Home when a new version is available. Install updates over the existing app; uninstalling it revokes the granted permissions.

> [!IMPORTANT]
> Official builds are published only in this repository's Releases (Obtainium installs from the same releases). APK files on other sites or GitHub mirrors are not published by this project. If you obtained an APK elsewhere, compare its SHA-256 with the value shown next to the file on the release page.

## Permissions

| Permission | Used for | How it is granted |
|---|---|---|
| `WRITE_SECURE_SETTINGS` | Display density, resolution, animation scales, status bar icons, rotation, airplane mode radios, the accessibility service for volume keys | `adb shell pm grant`, or automatically through Shizuku |
| Shizuku (shell access) | Commands that must run as the `shell` user: refresh rate, force dark, Doze, GOS, shutter sound, app cleanup, per-app scale, hiding the status bar | Shizuku, or the GOAT shell helper |
| `SYSTEM_ALERT_WINDOW` (Display over other apps) | Touch area of Gesture Bar Rotation Lock; overlays used to hide the entire status bar and by Flex Mode | Android settings, on request, or automatically through Shizuku |
| `WRITE_SETTINGS` (Modify system settings) | Rotation changes by Gesture Bar Rotation Lock | Android settings, on request |
| `PACKAGE_USAGE_STATS` (Usage access) | Usage Stats and frequently used features on Home | Android settings, or automatically through Shizuku |
| `POST_NOTIFICATIONS` | Connection status, the per-app scale control and foreground services | Android permission prompt |
| `INTERNET` | Update checks and APK downloads from GitHub Releases; album artwork in the Flex Mode panel | Granted at install |
| `REQUEST_INSTALL_PACKAGES` | Installing updates downloaded by the in-app updater | Android settings, on first update |

GOAT also declares `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` and `VIBRATE` for reapplying settings at boot, background services and haptic feedback.

## Behavior after a reboot

| Feature | After a reboot or system update |
|---|---|
| Lower Resolution, Animation Speed, status bar icons, Keep Wireless in Airplane Mode, Lock Refresh Rate, Built-in App Cleanup, Per-App Scale | Stored and kept by the system. If the animation scales are reset because Developer options were turned off, GOAT restores them. |
| Advanced Display Scale | Reapplied by GOAT at boot when **Auto apply** is on. Otherwise the device's default density returns. |
| Turn Off Doze, Force Dark Mode | Reset by the system at boot. GOAT applies them again when Shizuku (or the GOAT shell helper) connects. |
| Turn Off GOS, Mute Camera Shutter | Kept by the system. GOAT checks again when Shizuku connects and reapplies them if a system update restored the default. |
| Shake to Rotate, Gesture Bar Rotation Lock, Volume Button Rotation, Flex Mode | GOAT restarts its services at boot. Flex Mode also requires a Shizuku connection. |
| Hiding the entire status bar | Not kept. The status bar is shown again after a reboot. |

## Privacy

- GOAT contains no analytics, advertising or crash-reporting SDKs.
- Network access is used to query the GitHub Releases API for updates and to download update APKs, which are verified against their SHA-256 before installation. The Flex Mode panel may also load album artwork from the URL supplied by the media app that is playing.
- Usage Stats data is stored in the app's private storage. App backup is disabled.
- **Report a Problem** creates a diagnostic file and today's log, then opens an email draft or the share sheet. Nothing is sent until you send it. The diagnostic file contains device and app state, today's usage summary, the package names of apps with a custom scale, and recent log lines from GOAT.

## Troubleshooting

<details>
<summary><b>Text or the screen is the wrong size after changing the density</b></summary>

Open **Advanced Display Scale**, then select **⋮ → Reset → Restore Default DPI**. If the app cannot be opened, run `adb shell wm density reset` on a PC.
</details>

<details>
<summary><b>Undoing a change</b></summary>

Turn the feature's switch off, or select the system default option on its screen. **Status Bar** and **Keep Wireless in Airplane Mode** have a **Restore** button. **Advanced Display Scale** and **Per-App Scale** provide **⋮ → Reset**.
</details>

<details>
<summary><b>A feature stopped working after a reboot</b></summary>

Features that require Shizuku need Shizuku to be running again after a reboot. GOAT shows a notification when the connection is lost; tap **Reconnect**.
</details>

<details>
<summary><b>Reporting a problem</b></summary>

Select **⋮ → Report a Problem**, then **Send by Email** or **Share to Another App**. You can also open an [issue](../../issues) or start a [discussion](../../discussions).
</details>

## Releases

Stable releases are marked **Latest** on the [Releases](../../releases) page and are offered through the in-app updater. Test builds are published as pre-releases with "(test)" in the title. Changes in each version are listed in the [changelog](CHANGELOG.md) (in Korean and English from 1.57.1).

## Building from source

```bash
./build-apk.sh --release      # runs unit tests, then builds the release APK
./build-apk.sh --skip-tests   # builds without running tests
```

- **Modules:** `:core` (shared UI components and settings and shell access), 16 feature modules under `:feature:*`, and `:app`, which assembles them. Feature modules depend only on `:core`.
- **Tests:** `WiringTest` checks module dependencies, manifest declarations and unused public functions. `TranslationTest` checks that every string exists in both English (`values`) and Korean (`values-ko`) with matching format arguments. `AccessibilityRulesTest` checks touch target size, labels and heading semantics of shared components.

## Contributors

- [@Arc-Jung](https://github.com/Arc-Jung): Gesture Bar Rotation Lock, first developed as a power-button shortcut and later reworked for the gesture bar ([#2](../../pull/2), [#3](../../pull/3))

## License

Copyright (C) 2026 lala5bok

GOAT is free software licensed under the [GNU General Public License v3.0](LICENSE). You may use, modify and redistribute it under the terms of that license; distributed modifications and derivative works must also be licensed under GPL-3.0 with their source code. A separate commercial license is available on request: lala5bok@gmail.com.

Third-party libraries: AndroidX and Jetpack Compose, Kotlin Coroutines, HiddenApiBypass and Haze (Apache-2.0); Shizuku API (MIT). From 1.61.0 GOAT also includes libadb-android (GPL-3.0-or-later or Apache-2.0), spake2-java (LGPL-3.0) and Bouncy Castle (MIT-style license).
