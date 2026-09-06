# Upgrade Project to Android SDK 37

This plan outlines the steps to upgrade the project's compile and target SDK versions to 37 across all modules.

## Proposed Changes

### Build Configuration

#### [MODIFY] [app/build.gradle](file:///C:/Work/Apps/AppOBD/OBDApp/app/build.gradle)
- Update `compileSdk` to 37.
- Update `targetSdk` to 37.

#### [MODIFY] [convex_bottombar/build.gradle](file:///C:/Work/Apps/AppOBD/OBDApp/convex_bottombar/build.gradle)
- Update `compileSdkVersion` to 37.
- Update `targetSdkVersion` to 37.

#### [MODIFY] [realtimeblur/build.gradle](file:///C:/Work/Apps/AppOBD/OBDApp/realtimeblur/build.gradle)
- Update `compileSdkVersion` to 37.
- Update `targetSdkVersion` to 37.

#### [MODIFY] [viewanimator/build.gradle](file:///C:/Work/Apps/AppOBD/OBDApp/viewanimator/build.gradle)
- Update `compileSdkVersion` to 37.
- Update `targetSdkVersion` to 37.

## Verification Plan

### Automated Tests
- Run `gradlew build` to ensure the project compiles with the new SDK version.
- Run `gradlew test` (unit tests) and `gradlew connectedAndroidTest` (instrumented tests) if available.

### Manual Verification
- Perform a Gradle Sync in Android Studio to verify dependency compatibility.
- Deploy the app to an emulator or device running Android 17 (if available) or the latest available preview to check for runtime issues.
