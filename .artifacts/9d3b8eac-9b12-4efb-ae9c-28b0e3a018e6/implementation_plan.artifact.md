# Refactor AddCarDialog to AddCarFragment

Refactor the existing `AddCarDialog` into a full-screen `AddCarFragment` with enhanced UI, new fields for ELM327 initialization strings, and improved car brand/model selection.

## User Review Required

> [!IMPORTANT]
> The car brand list will be prioritized with a set of "Popular Brands" to avoid cluttering the UI with rarely used makes from the global API.

## Proposed Changes

### Data Layer

#### [MODIFY] [CarEntity.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/obdapp/data/db/app/entities/CarEntity.kt)
- Add `val initString: String? = null` to store the custom initialization string for each car profile.

### UI Layer - Resources

#### [NEW] [fragment_add_car.xml](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/res/layout/fragment_add_car.xml)
- New full-screen layout based on the provided mockups.
- Top section for car brand logo or car image.
- Input fields for: Make, Model, Year, Fuel Type (Dropdown), Engine Capacity/Power, VIN, Description.
- Special section for **Initialization String**:
  - `TextInputLayout` for manual editing.
  - Dropdown/Menu for selecting predefined init strings.
  - "Reset to default" button.
  - Info icon (i) leading to command/protocol reference.
- ChipGroup for additional PID sets.
- "Add/Save Car" button at the bottom.

#### [MODIFY] [strings.xml](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/res/values/strings.xml)
- Add strings: `init_string_label`, `reset_to_default`, `select_init_string`, `electric_fuel`, `at_commands_list`, `obd_protocols_list`, etc.

### UI Layer - Fragments

#### [NEW] [AddCarFragment.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/obdapp/presentation/main/garage/add_car/AddCarFragment.kt)
- Full-screen fragment implementation.
- Logic for auto-selecting brand CSVs (moved from Dialog).
- Logic for initialization strings:
  - Default value (e.g., `ATZ`).
  - Predefined list (e.g., Lada Yanvar strings, Hybrid specific strings).
- Fuel type dropdown logic (includes "Electric", disables manual typing).
- Navigation to reference screens.

#### [NEW] [InitStringInfoFragment.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/obdapp/presentation/main/garage/add_car/InitStringInfoFragment.kt)
- A simple reference screen or dialog showing common AT commands and OBD protocols.

### Domain Layer (Optional/Data)
- Add a utility class or constant list for **Popular Brands** (e.g., Toyota, VW, BMW, Ford, Nissan, Hyundai, Kia, Lada, Mercedes, Mazda, etc.).

## Verification Plan

### Manual Verification
- Deploy the app to the device.
- Open "My Garage" and click "Add Car".
- Verify the new full-screen layout.
- Check if "Electric" is in the fuel type list and if the field is non-editable.
- Test the Initialization String field: manual edit, reset, and selection from predefined list.
- Verify that selecting a brand (e.g., Lada) auto-suggests the corresponding CSV and potentially a specific init string if we add that mapping.
- Verify saving the car persists the `initString` in the database.
