# План переїзду UI на Jetpack Compose (Compose Multiplatform Ready)

Цей план описує поетапну міграцію інтерфейсу додатка OBDApp з XML на Jetpack Compose. Основна мета — підготувати UI до майбутнього портування на iOS (Kotlin Multiplatform).

## User Review Required

> [!IMPORTANT]
> **Навігація:** Ми почнемо з використання `ComposeView` всередині існуючих Fragment/Activity, щоб зберегти працездатність додатка. Повний перехід на `Compose Navigation` (який необхідний для iOS) буде зроблено на фінальному етапі міграції UI.
>
> **Бібліотеки:** Деякі існуючі бібліотеки (`convex_bottombar`, `viewanimator`, `MPAndroidChart`) не мають прямої підтримки Compose Multiplatform. Їх буде замінено на нативні Compose-реалізації або KMP-сумісні аналоги.

## Proposed Changes

### 1. Фундамент та Дизайн-система [Phase 1]

Перш ніж створювати екрани, потрібно перенести всі стилі з XML в Compose.

#### [NEW] [Theme.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/brrrum/presentation/ui/theme/Theme.kt)
Створення базової теми додатка, визначення кольорів (`Color.kt`), типографіки (`Type.kt`) та форм (`Shape.kt`).

#### [NEW] Common Components
Створення багаторазових компонентів:
*   **BrrrumButton:** Помаранчева кнопка, кнопки з обводкою.
*   **BrrrumToolbar:** Кастомний тулбар з підтримкою кнопок дій.
*   **BrrrumTextField:** Стилізовані поля введення.
*   **BrrrumCard:** Базові картки для списків.

---

### 2. Прості екрани та Навігація [Phase 2]

Почнемо з екранів, які мають мінімум бізнес-логіки, щоб відпрацювати підхід.

#### [MODIFY] [SplashActivity](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/brrrum/presentation/splash/SplashActivity.kt)
Переписування екрана завантаження на Compose.

#### [MODIFY] Onboarding
Міграція `OnboardingActivity` та `item_onboarding_page.xml`.

#### [MODIFY] Settings
Перенесення `SettingsFragment` на Compose. Це дозволить протестувати роботу зі списками та перемикачами.

---

### 3. Основні функціональні екрани [Phase 3]

Міграція екранів, що взаємодіють з БД та сервісами.

#### [MODIFY] My Garage
Міграція `MyGarageFragment` та екранів додавання автомобіля. Це потребує роботи з `Room` та `ViewModel`.

#### [MODIFY] Connection Flow
Переписування екранів вибору типу підключення (Bluetooth/WiFi) та пошуку пристроїв. Це критично важливий етап, де ми почнемо використовувати `expect/actual` або інтерфейси для майбутнього KMP.

#### [MODIFY] Diagnostics & Faults
Міграція списку помилок (`FaultListFragment`).

---

### 4. Складні компоненти та Дашборд [Phase 4]

Найскладніший етап, що включає кастомну графіку та анімації.

#### [NEW] Dashboard Widgets
Створення Compose-аналогів для віджетів:
*   Speedometer / Gauges.
*   Digital displays.
*   Monitor status.

#### [NEW] Drag & Drop Dashboard
Реалізація існуючого `dragndroppager` на чистому Compose. Це дозволить відмовитися від складних Fragment-адаптерів.

#### [NEW] Charts
Заміна `MPAndroidChart` на бібліотеку, що підтримує Compose Multiplatform.

---

### 5. AI Agent та Чат [Phase 5]

#### [MODIFY] AiAgentFragment
Переписування інтерфейсу чату з AI на Compose.

## Verification Plan

### Automated Tests
*   **Screenshot Testing:** Перевірка кожного нового Compose-компонента на відповідність існуючому дизайну.
*   **Unit Tests:** Перевірка State-машини нових Compose-екранів (чи правильно вони реагують на зміни у ViewModel).

### Manual Verification
*   Перевірка роботи Bluetooth-підключення на нових Compose-екранах.
*   Перевірка продуктивності дашборду (FPS) при активному отриманні даних через OBD.
