# Project Rules

## Gradle Kotlin DSL Compile Check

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