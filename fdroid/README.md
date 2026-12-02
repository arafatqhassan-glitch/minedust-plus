# F-Droid submission notes

The Android application uses package ID `org.mine.dust` and is licensed under MIT.

F-Droid's official app metadata and build recipe are maintained in the separate `fdroiddata` repository. This repository includes the store listing text under `fastlane/metadata/android/en-US/` as a starting point, but this alone does not publish the app to F-Droid.

Suggested source-build configuration for the current Android project:

- Build directory: `android`
- Gradle task: `assembleDebug`
- Root version source: `../VERSION`
- Android application ID: `org.mine.dust`
- Minimum Android SDK: 23
- Compile SDK: 35
- License: MIT

Before submitting the app to fdroiddata, create and verify a tagged source release, confirm the Gradle build is reproducible in F-Droid's build environment, and review WebView/network behavior and all bundled assets. F-Droid signs its own APKs; do not upload a privately signed APK as the F-Droid build.
