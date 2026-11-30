# SMS Router (Android)

Device-local SMS keyword router, initially targeted for Android 8+ and Samsung Galaxy S25. No cloud/server.

## MVP
- Receive incoming SMS broadcasts.
- Match message body keyword/phrase and optional sender substring.
- Forward matching messages to a configured number.
- Add, enable/disable, and delete rules.
- Local log of latest 100 attempts.
- GitHub Actions builds debug APK.

## Build
Android Studio, JDK 17, Android SDK 35. Build with Gradle `assembleDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Test
Install, grant Receive SMS and Send SMS, create a rule using a non-sensitive test phrase and a number you control, then test from another phone. Samsung battery settings may need unrestricted battery usage.

## Privacy and limitations
Stored locally; no READ_SMS permission, backend or message uploads. Carrier SMS charges may apply. Do not route OTPs, banking/authentication codes or sensitive messages. This is an early MVP; test delivery and dual-SIM behavior. Not intended for Play Store distribution yet.
