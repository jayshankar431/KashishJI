# Changelog

All notable changes to **KashishJI (`com.kashishhh.app`)** are documented in this file.

## [3.2.0] - 2026-11-29 — Complete Pure Native Android Transformation

### Added
- **Original Custom Typography (`res/font/lucy_said_ok.ttf` & `NativeThemeSystem.kt`):** Bundled original `LucySaidOkPersonalUse.ttf` calligraphy font directly in Android `res/font/` and wired `KashishFonts` & `KashishTypography` into `MaterialTheme`.
- **100% Native Notifications, Profile & Settings Hub (`NativeSettingsAndNotificationsScreen.kt`):** Added live Firestore `notifications` inbox with mark-seen support, authenticated user profile + friendly device model card, real-time Android permissions health dashboard, one-tap contacts cloud backup sync, offline Audio/Art/API cache stats & clear action, and secure Sign Out with confirmation.
- **Native Voice Recording Pause & Resume (`NativeSendPicAndVoiceSheets.kt`):** Upgraded `NativeRecordVoiceSheet` with API 24+ hardware `MediaRecorder.pause()` / `resume()`, frozen pause timer, local `MediaPlayer` preview, and direct Cloudinary / Firestore chunked upload.
- **Advanced Media3 Playback Controls (`NativeMusicPlayerScreen.kt` & `NativeMusicPlayerEngine.kt`):** Added Shuffle, Repeat (`OFF` / `ALL` / `ONE`), Sleep Timer (`10m`–`60m` + `End of current track` with live countdown), and `Player.STATE_ENDED` auto-advance callback.
- **Native Cloud Actions & Admin Parity (`NativeCloudActions.kt`, `NativeCustomTabAndGates.kt`):** Direct native Firestore REST + Cloudinary sync for Hugs, Cute Pics, Voice Notes, Activity Logs, atomic `settings/stats`, 6-hour Contacts Backup, Admin Custom Tabs, and Admin Control Gates (Maintenance Mode, Mandatory APK Update, Force Lock).

### Performance
- Locked activity window to the device's highest native refresh rate (90Hz / 120Hz / 144Hz) via `enableHighestRefreshRate()`.
- Enabled Coil hardware GPU bitmaps (`.allowHardware(true)`) + 100 MB disk cache + 25% memory cache.
- Eliminated Chromium WebView instantiation on cold startup for signed-in users (~150–250 MB RAM saved) and paused WebView timers in `onPause()` / `onStop()` since Media3 ExoPlayer handles audio natively.

### Security
- Enforced strict Admin-only WebView access (`PermissionReporter.isAuthorizedAdmin` checking exact email `jayshankar431@gmail.com` + JWT `email_verified == true`) across `NativeMainShell`, `MainActivity.openWebSection`, and Intent deep links.
- Guarded sensitive `@JavascriptInterface` bridge methods in `AndroidAppInterface.kt` with `isTrustedOrigin()`, initialized `isTrustedOriginLoaded = false`, restricted `WebChromeClient.onPermissionRequest` to trusted origins, disabled WebView file access & mixed content, and blocked unsafe navigation schemes (`javascript:`, `file:`, `data:`, `content:`).
- Added `ownerUid` alignment on native contacts backup writes and full cookie/storage/token wipe on Sign Out.
