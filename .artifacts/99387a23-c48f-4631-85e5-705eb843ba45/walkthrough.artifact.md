# Walkthrough - KMP Architectural Dialog & BlurryScene

Successfully implemented a KMP-friendly architectural approach for handling Dialogs and background blurring using `CompositionLocal` and a true `Dialog` window.

## Changes Made

### [NEW] [BlurryScene.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/brrrum/presentation/ui/common/BlurryScene.kt)
- Created a `BlurryScene` container that provides `LocalBlurAmount`.
- It applies `Modifier.blur()` to the entire screen content based on the value in the CompositionLocal.

### [MODIFY] [BaseComposeDialog.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/brrrum/presentation/ui/common/BaseComposeDialog.kt)
- Reverted to using a real `androidx.compose.ui.window.Dialog` window for proper ideological separation.
- Added logic to update `LocalBlurAmount` when `hasBlur` is true. This "requests" the background to blur without the dialog having a direct dependency on the screen.

### [MODIFY] [TestScreen.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/brrrum/presentation/ui/test/TestScreen.kt)
- Wrapped the UI in `BlurryScene`.
- Verified that `hasBlur` parameter correctly triggers the background blur effect.

## How to use this Architectural Pattern
1. Wrap your Screen/Activity root in `BlurryScene { ... }`.
2. Call `BaseComposeDialog` or `AppAlertDialog` anywhere inside.
3. If `hasBlur = true`, the `BlurryScene` will automatically catch this request via `CompositionLocal` and apply the blur to the screen content.

## Verification Plan
- **Manual Verification:** Open `TestScreen`.
    - "Blur Alert Dialog": Mustang image blurs, alert is a separate window.
    - "Dim Alert Dialog": Mustang stays sharp, background only dims.
    - Blur correctly animates out when the dialog is dismissed.
