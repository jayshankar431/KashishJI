# Project Rules

## 1. Zero-Conflict In-Place APK Updates (Permanent Rule)

Every published Android APK MUST update cleanly over the already-installed app without causing an Android package conflict:

- **Locked Package ID**: Never change `applicationId = "com.kashishhh.app"` in `android-app/app/build.gradle.kts`.
- **Strictly Increasing `versionCode`**: Never lower `versionCode` (always `2000 + commit_count` via `-PversionCodeProp`).
- **Permanent Signing Certificate Only**: Never sign release builds with a debug, random, or ephemeral keystore. Every release APK MUST be signed with the permanent production keystore matching `android-app/app/kashish-signing-cert.pem` (supplied via GitHub Secret `SIGNING_KEY` or local `android-app/app/keystore/release.keystore`), and CI MUST enforce the `apksigner` SHA-256 match before publishing any APK.

## 2. Strict Feature-Only Edit Scope (Permanent Rule)

- When asked to add, modify, or fix a specific feature, **ONLY edit files directly related to that feature**.
- Do NOT modify unrelated screens, components, signing configs, workflows, or formatting outside the requested feature's scope.

## 3. Gradle Kotlin DSL Compile Check

Before finishing or pushing any change to `android-app/` or Gradle files, always run:

```bash
cd android-app
./gradlew :app:tasks --quiet
```

On Windows:
```cmd
cd android-app
gradlew.bat :app:tasks --quiet
```

This verifies `build.gradle.kts` compiles with zero errors. Exit code must be 0.