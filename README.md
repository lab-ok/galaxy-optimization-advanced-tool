<p align="center">
  <img src="docs/branding/banner-en.png" alt="GOAT — Galaxy Optimization Advanced Tool" width="100%" />
</p>

<p align="center">
  <b>🇺🇸 English</b> · <a href="README.ko.md">🇰🇷 한국어</a>
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/github/v/release/lab-ok/galaxy-optimization-advanced-tool?label=latest&color=6E4E75&style=flat-square" alt="Latest release" /></a>
  <a href="../../releases"><img src="https://img.shields.io/github/downloads/lab-ok/galaxy-optimization-advanced-tool/total?color=6E4E75&style=flat-square" alt="Downloads" /></a>
  <img src="https://img.shields.io/badge/Android-12%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 12+" />
  <img src="https://img.shields.io/badge/One%20UI-Galaxy-1428A0?style=flat-square&logo=samsung&logoColor=white" alt="Samsung One UI" />
  <a href="LICENSE"><img src="https://img.shields.io/github/license/lab-ok/galaxy-optimization-advanced-tool?color=555&style=flat-square" alt="License" /></a>
  <a href="../../stargazers"><img src="https://img.shields.io/github/stars/lab-ok/galaxy-optimization-advanced-tool?color=E3B341&style=flat-square" alt="Stars" /></a>
</p>

<p align="center">
  GOAT changes the settings Galaxy phones hide or only allow through PC commands —<br/>
  with simple buttons and switches. <b>No root</b>, changes <b>stay after a restart</b>, <b>free with no ads</b>.
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/badge/Download%20APK-6E4E75?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" height="44" /></a>
  &nbsp;
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/lab-ok/galaxy-optimization-advanced-tool"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="44" /></a>
</p>

<p align="center">
  <img src="docs/screenshots/en/home.png" width="19%" alt="Home" />
  <img src="docs/screenshots/en/home-dark.png" width="19%" alt="Home in dark mode" />
  <img src="docs/screenshots/en/dpi.png" width="19%" alt="Advanced display scale" />
  <img src="docs/screenshots/en/anim.png" width="19%" alt="Animation speed" />
  <img src="docs/screenshots/en/doze-dark.png" width="19%" alt="Turn off Doze" />
</p>

<details>
<summary><b>▶ See it in action</b></summary>
<p align="center"><br/><img src="docs/screenshots/en/tour.gif" width="300" alt="A quick tour: home, display scale, animation speed, shake to rotate, Doze" /></p>
</details>

---

## ✨ Why GOAT

<table>
<tr>
<td width="33%" valign="top">

### 📐 Made for Fold
Text and icons look the **same size on the cover and main screen**, and stay that way when you fold, unfold or restart.

</td>
<td width="33%" valign="top">

### 🔓 No root
Works with a one-time permission or [Shizuku](https://shizuku.rikka.app/). GOAT only changes setting values your Galaxy already has.

</td>
<td width="33%" valign="top">

### 🆓 Free & private
No ads, no tracking. Your settings and usage stay on your phone. Open source under GPL-3.0.

</td>
</tr>
</table>

## 🧰 What it can do

#### 📏 Screen size
| Feature | What it does | Needs |
|---|---|---|
| **Advanced display scale** | Makes text and icons look the same size on a Fold's cover and main screens. Stays after folding, unfolding and restarts. You can also use exactly the same value on both screens. | One-time permission |
| **Per-app scale** | Makes each app bigger or smaller on its own. Change the current app's size right from the notification shade. | One UI 9+, Shizuku |
| **Lower resolution** | Lowers the resolution to save battery while keeping text the same size. Goes back unless you tap "Keep" within 15 seconds. | One-time permission (not on Fold) |

#### 🎨 Display
| Feature | What it does | Needs |
|---|---|---|
| **Lock refresh rate** | Keeps the screen at its smoothest (e.g. 120 Hz) or at 60 Hz to save battery. | Shizuku |
| **Animation speed** | Makes opening and closing apps faster, or turns animations off. | One-time permission |
| **Force dark mode** | Darkens apps that don't support dark mode. | Shizuku |

#### 🧭 Status bar & controls
| Feature | What it does | Needs |
|---|---|---|
| **Status bar** | Hides the whole status bar, or only the icons you pick (alarm, vibrate, Bluetooth…). | One-time permission; hiding the bar needs Shizuku |
| **Shake to rotate** | Keeps rotation locked and rotates only when you shake the phone the way you hold it. | One-time permission |
| **Triple-tap gesture bar** | Tap the center of the gesture bar three times to toggle auto-rotate or rotate once and lock. Adjustable area with preview. ([details](docs/gesture-bar-minimum-permissions.md)) | Display over other apps + Modify system settings |
| **Volume button rotation** | Volume up/down follow the screen direction when you rotate. | One-time permission |

#### 🔋 Battery & performance
| Feature | What it does | Needs |
|---|---|---|
| **Turn off Doze** | Stops notifications from arriving late while the screen is off (uses more battery). | Shizuku |
| **Turn off GOS** | Turns off the Game Optimizing Service that limits game performance. | Shizuku |
| **App cleanup** | Turns off pre-installed apps you don't use, without deleting them. Turn them back on any time. | Shizuku |

#### 📷 Sound & connections
| Feature | What it does | Needs |
|---|---|---|
| **Mute camera shutter** | Turns off the forced shutter sound on Korean Galaxy models so it follows silent/vibrate mode. | Shizuku |
| **Keep radios in airplane mode** | Keeps the Wi‑Fi, Bluetooth or NFC you choose on in airplane mode. | One-time permission |

#### 🧩 Fold & extras
| Feature | What it does | Needs |
|---|---|---|
| **Flex mode** | On Folds that don't report the half-folded state (like the Galaxy Z Fold8), standing the phone like a laptop splits YouTube, Camera and Gallery into top and bottom halves. | Fold, Shizuku |
| **Clipboard & TXT sharing** | Turns copied or shared text into a TXT file and sends it to another app. | Nothing |
| **Usage stats** | Shows how long your screen was on and which apps you opened most. The data never leaves your phone. | Usage access |

🌐 English and Korean — change it in App Settings → Language, or in Android's per-app language settings.

## 🚀 Getting started

1. **Install** — download the latest `GOAT-x.x.x.apk` from [Releases](../../releases/latest) (or add it to [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/lab-ok/galaxy-optimization-advanced-tool)). The first time, allow installing apps from unknown sources.
2. **Grant permission** — the first time you open GOAT, a setup guide walks you through it.
   - **Without a PC (recommended):** install the free app [Shizuku](https://shizuku.rikka.app/) and connect it as the guide shows (Wi‑Fi needed). If the connection drops, GOAT's notification has a **Reconnect** button.
   - **With a PC:** run this once.
     ```bash
     adb shell pm grant com.labok.goat android.permission.WRITE_SECURE_SETTINGS
     ```
3. **Turn things on** — pick a feature from Home or the ☰ menu.

GOAT checks for updates by itself and shows an **Update Now** card on Home. Update by installing over the old version — uninstalling first removes the permission.

> [!IMPORTANT]
> GOAT is only published in this repository's Releases (and through Obtainium, which reads them). Copies on other sites or GitHub mirrors are not from us. If you got the APK elsewhere, compare its SHA-256 with the one shown next to the file on the release page.

## ❓ FAQ

<details>
<summary><b>Is it safe?</b></summary>

GOAT only changes setting values Galaxy phones already have; it doesn't modify system files. Undo changes with each feature's **Restore** button or **Reset** in the ⋮ menu.
</details>

<details>
<summary><b>My screen size looks wrong. How do I undo it?</b></summary>

In Advanced display scale, open ⋮ → Reset → restore the default DPI. If you can't open the app, run `adb shell wm density reset` on a PC.
</details>

<details>
<summary><b>Does it collect my data?</b></summary>

No. Your usage data and settings stay on your phone. Only when you report a problem is a diagnostic file you chose attached to the email.
</details>

<details>
<summary><b>Something isn't working.</b></summary>

Open ⋮ → **Report a Problem**. An email with a diagnostic file attached is created for you. You can also open an [issue](../../issues) or ask in [Discussions](../../discussions).
</details>

## 📰 What's new

Every version's changes are in the [changelog](CHANGELOG.md) (Korean and English from 1.57.1). Versions ending in `.0` are stable; others are test builds marked as pre-releases.

<details>
<summary><b>🛠 For developers</b></summary>

- **Structure:** a shared `:core` module, 17 feature modules `:feature:*` (display size, per-app scale, rotation, flex, …) and `:app`, which puts them together. Feature modules depend only on `:core`; a build-time check (WiringTest) enforces this.
- **Build:** `./build-apk.sh --release` (runs unit tests). Strings live in `core/src/main/res/values` (English, default) and `values-ko` (Korean); TranslationTest checks every string has both languages with matching placeholders.
- **Testing:** real-device checks on a Galaxy Z Fold8 (Android 17).
</details>

## 📄 License

Copyright (C) 2026 lala5bok

Free software under the [GNU General Public License v3.0](LICENSE). Anyone can use, modify and redistribute it for free. If you distribute a modified version or a program that includes this code, you must publish that source under GPL-3.0 too. A separate commercial license is available for companies or products that can't meet these terms — contact lala5bok@gmail.com.

<sub>Libraries: AndroidX, Jetpack Compose, HiddenApiBypass and Haze (Apache-2.0), Shizuku-API (MIT), libadb-android (GPL-3.0-or-later or Apache-2.0), spake2-java (LGPL-3.0) and Bouncy Castle (MIT-style) — all compatible with GPL-3.0.</sub>

<p align="center"><br/>If GOAT made your Galaxy nicer to use, a ⭐ helps others find it.</p>
