# ColorOS 17 / Discover investigation

## Version 1.2 — confirmed on the updated firmware

The owner confirmed restoration on PLR110_17.0.2.300(CN01), launcher 17.6.4 / 170060004. The Shizuku section and restore/check buttons are now always visible, including when Shizuku is stopped or permission is missing. Exact Android SDK, firmware and launcher version pins were removed from the Shizuku transaction. Model PLR110, original-CN checks, unrelated-feature comparison and rollback remain. Compatibility is determined at runtime; future firmware changes may still require adaptation. ColorOS 16's older method remains available separately on its supported configuration.

## Working result — version 1.1, 2026-12-08

**Native Discover was restored through running Shizuku and confirmed by the phone owner.** The Google DrawerOverlayService is bound by the stock launcher; swiping displays the integrated feed. This supersedes the earlier diagnostics-only result below.

Tested configuration: PLR110, `PLR110_17.0.1.200(CN01)`, Android 17 / API 37, launcher 17.5.5 / 170050005. No root or launcher replacement.

The provider rejects ordinary writes, but the vendor feature-update Binder interface accepts shell callers. An uncommitted PackageInstaller session provides a system-readable temporary XML configuration. The transaction temporarily changes CN_VERSION and OVERLAY_GOOGLE_DISCOVER for launcher initialization, then requests the original CN configuration and checks the entire AppFeature table against the saved snapshot. It abandons the staging session without committing an APK installation. No AppPlatform outage is used.

Safeguards include exact model/firmware/launcher checks, unlocked-screen checking, original-CN checking, a single-transaction lock, rejection of changes to any other AppFeature row before restarting the launcher, and detached 30-second restoration. The existing CN call-translation feature is included unchanged in the temporary configuration. Failed directory-read experiments returned the original table before proceeding.

Version 1.1 adds the official Shizuku API/provider 13.1.5, explicit permission request, ADB-mode checking and a narrow UserService offering only panel inspection and this transaction. Opening a page never starts restoration. On ColorOS 17, restoration is currently manual; restart Shizuku when required and repeat the Discover action if the panel disappears. The previous ColorOS 16 automatic watcher is not reused on Android 17. Reboot recovery and long-term stability of the new method have not yet been verified.

## Earlier 1.0.1 investigation — historical, superseded

Device inspection: 2026-12-08. OnePlus Ace 6T PLR110, `PLR110_17.0.1.200(CN01)`, Android 17 / API 37. Stock launcher `17.5.5` (`170050005`), AppPlatform `17.0.0` (`170000`). No root, launcher replacement, data clearing, or firmware edits.

## Result

**Native Discover is not restored.** Version 1.0.1 is a compatibility-diagnostics update, not a ColorOS 17 Discover fix. Pairing was present and wireless debugging was enabled; re-pairing cannot change the region gate.

Two bounded tests of the existing procedure, with only the exact launcher-version guard adjusted for local investigation, failed to bind Google's `DrawerOverlayService`. AppPlatform returned to its original default state after both tests. These probe scripts are not shipped in the app.

## Confirmed cause

The provider authority remains:

`com.oplus.customize.coreapp.configmanager.configprovider.AppFeatureProvider`

Its implementation is now `android/com.oplus.customize.appfeature.configprovider.AppFeatureProvider`, running in `system`. It was previously hosted by `com.oplus.appplatform`. Disabling AppPlatform therefore no longer removes the launcher's source of regional flags. The launcher PID changed during the test, but the Google overlay did not bind.

Local analysis of the updated launcher confirms that its native Google integration still exists. `up3.f(Context)` sets its export-region flag to the inverse of `xy.j1`, which reads `com.android.launcher.CN_VERSION`. `p18.a()` selects the Google package only through the export-region and Google-support gates. The provider query still returns the CN_VERSION row; OVERLAY_GOOGLE_DISCOVER is absent in the targeted query.

The framework manifest declares `oplus.permission.OPLUS_COMPONENT_SAFE` for writes to this provider. A write-permission probe with `WHERE 1=0` was denied for shell UID 2000; no record could change. Shizuku operating with shell privileges does not provide that missing permission.

The provider's simulation commands are guarded by `persist.sys.assert.panic`. No logging/debug mode, simulated country, SIM state, feature table, or system property was changed. The inspected feature-manager mutation API still accepts predefined memory/persistent feature lists, not arbitrary AppFeature rows. Package-manager help exposes feature queries, but no feature override command. These findings do not prove that every future rootless workaround is impossible.

## Application changes

- Resolve the provider owner before offering restoration. Report the framework migration explicitly, separately from pairing failure.
- Keep restoration restricted to the tested Android 16 / PLR110 / launcher 16.6.17 configuration with an AppPlatform-owned provider.
- Stop an unsupported restoration/watch request before opening ADB or invoking the bootstrap. Preserve the saved pairing and automatic-mode preference; do not loop through retries.
- Add an Android-version guard to the shell asset as a second check, before settings changes or package toggling.
- Keep panel-state checking available. Hide the automatic-mode enable button on unsupported configurations; an already enabled preference can still be switched off.
- Drain the package-version pipeline to prevent a spurious Broken pipe diagnostic.

No support for ColorOS 17 restoration is advertised. The camera, layout, widgets, ColorGoogle configuration, Google-app roles and data permissions were not changed during this investigation.

## Verification of the diagnostics build

`assembleDebug` and full `lintDebug` passed. The original signing certificate was retained and versionCode 13 / versionName 1.0.1 installed over the existing application. On-device checks confirmed the explanatory screen, absence of unsupported restore/enable actions, Back navigation to the preceding step and Next navigation back. Pairing and preferences remained `paired=true`, `auto=false`, `restores=4`.

Running the protected shell asset on Android 17 returned `ERROR_UNSUPPORTED_ANDROID_FEATURE_PROVIDER` / exit 1. Launcher PID was unchanged before and after the check; AppPlatform remained in default state. No ColorOS 16 device was available for a fresh regression test.

Local diagnostics APK SHA-256: `220277dc7816e460f51ffb1cfd8e58fbbeeb84ed005c8b74aafb13c06a0d30e1`. This build has not been published as a ColorOS 17 fix.
