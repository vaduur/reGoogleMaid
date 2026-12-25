# re:GoogleMaid

[Русский](README.md) · [English](README.en.md)

**Version 1.2:** the Shizuku section and Discover restoration button no longer disappear after ColorOS updates. Exact firmware and launcher version restrictions were removed; runtime feature checks and restoration of the original flags remain. The owner confirmed operation on Ace 6T PLR110, firmware `17.0.2.300(CN01)`, launcher `17.6.4`. Restoration remains manual through Shizuku in ADB mode. [Verification](docs/COLOROS17.md).

A step-by-step setup wizard for Chinese ColorOS devices using Google services. It provides nine setup steps, state checks, and separate confirmation before applying changes.

[Download APK](https://github.com/vaduur/reGoogleMaid/releases/latest) · [Detailed guide (Russian)](docs/GUIDE.ru.md) · [Test report and limitations (Russian)](VERIFICATION.md)

<img src="docs/preview.png" alt="re:GoogleMaid setup wizard" width="360">

The app currently has a Russian-language interface. This page provides an English project description and setup overview.

## Compatibility

- **ColorOS 16 / Android 16:** OnePlus Ace 6T PLR110, stock launcher **16.6.17**.
- **ColorOS 17 / Android 17:** the same PLR110; confirmed on firmware **17.0.1.200(CN01)** / launcher **17.5.5** and **17.0.2.300(CN01)** / **17.6.4**. Discover restoration through Shizuku was tested; other features were not separately reverified on the new OS.
- The Shizuku section is visible on all firmware and launcher versions. Restoration checks the configuration at runtime and remains restricted to model PLR110. Menu visibility does not guarantee compatibility with every future ColorOS change. ColorOS 16 background restoration remains restricted to its previously tested configuration.
- Google services are required. Existing local ADB actions need Wi-Fi and wireless debugging; the new Discover action uses running Shizuku in ADB mode.

## Discover on ColorOS 17

1. Install APK **1.2** over the previous version to retain settings.
2. Start [Shizuku](https://shizuku.rikka.app/) through ADB or wireless debugging, without root.
3. Open **step 03 → Discover** in re:GoogleMaid, tap **«Разрешить доступ Shizuku»** (allow Shizuku access), and approve the request.
4. Tap **«Восстановить встроенный Discover»** (restore native Discover). The launcher restarts without clearing its layout.

The app temporarily changes two launcher flags, restores the original feature table, and abandons the temporary installer session without installing an APK. An independent 30-second fallback restores the original configuration. AppPlatform is not disabled on ColorOS 17.

Repeat this step if needed after a launcher restart. The ColorOS 16 automatic watcher is not used here; full reboot recovery and long-term stability of the new method have not yet been verified.

## Setup steps

| Step | Function |
| --- | --- |
| Connection | Pair with this same phone through local ADB |
| Chinese feed | Instructions for disabling news and recommendations, with manual confirmation |
| Discover | ColorOS 16: restore and monitor; ColorOS 17: check Shizuku and restore manually |
| Search | Prepare [ColorGoogle](https://github.com/joeyandu/ColorGoogle) and redirect the stock search button |
| Bottom gesture | Configure Circle to Search through ColorGoogle |
| Power button | Assign Google as the assistant and configure Google/Gemini |
| Apps | Browse 17 Google apps and choose default handlers |
| Permissions | Select each app's declared permissions separately |
| Background operation | Configure Doze exemptions and follow ColorOS autostart instructions |

Some actions use local debugging or Shizuku; others require a choice in Android or ColorGoogle. Opening a page does not grant permissions or start restoration. Previously enabled Discover monitoring applies to the tested ColorOS 16 configuration.

On **ColorOS 16**, Discover restoration may disable AppPlatform for approximately 12 seconds and restart the home screen. Normal and fallback package restoration are included. Both methods are experimental and restricted to the specified builds.

The stock camera, system gallery, and necessary ColorOS services remain installed. The built-in Google search bar below the dock is not enabled without root. A complete first-time setup, reboot recovery, and long-term operation have not been verified across all configurations.

## Installation and ColorGoogle

Download the APK from [Releases](https://github.com/vaduur/reGoogleMaid/releases). If you already use the Ace6T Discover helper, install this as an update to preserve pairing. The package name remains `dev.local.ace6tdiscover`.

Search interception and system gestures use **[ColorGoogle](https://github.com/joeyandu/ColorGoogle)**, a separate open-source project. Its official 16.3.0 APK is bundled as a dependency. The wizard verifies its SHA-256 before installation and checks the installed version and signing certificate before starting its agent. Google apps are installed through Google Play.

## Building

Install JDK 17+, Android SDK 36, and Build Tools 36.1.0. Configure the SDK through Android Studio or a local `local.properties` file.

```sh
./gradlew assembleDebug
```

On Windows, run `gradlew.bat assembleDebug`. The APK is written to `app/build/outputs/apk/debug/`.

Developer builds use a locally generated Android debug key. They cannot update a release APK signed with a different key. The release signing key is not included in this repository.

## Data, source code, and licensing

Device management uses the phone's own local ADB connection or a separately authorized Shizuku UserService. The pairing key is generated on the device, and pairing codes are not logged. The wizard does not separately enable cloud synchronization. The project includes adbclient source and the corresponding source archive for the bundled ColorGoogle version.

The code is licensed under **GPL-3.0-only**. See [LICENSE](LICENSE), [third-party notices](UPSTREAM-THIRD-PARTY-NOTICES.md), and the notices in `third_party/adbclient`. The icon and background were supplied separately by the project owner; the code license does not override rights to those illustrations.

This is an independent project, not an official Google or OPPO app.
