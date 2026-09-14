# OBDApp Feature Roadmap

Цей документ містить план розвитку OBDApp за результатами порівняння з Car Scanner Pro.

## Поточні сильні сторони OBDApp

- Live OBD-II PID data.
- Настроюваний dashboard з gauges і charts.
- Історія сесій та історичний аналіз.
- Читання, очищення та збереження DTC.
- VIN detection і прив'язка VIN до автомобіля.
- Freeze-frame data для DTC.
- Readiness monitor status.
- AI-аналіз PID, DTC та freeze-frame даних.
- Імпорт PID-наборів через CSV.
- Експорт/поширення AI-звіту.

## План реалізації

### P0 — базова діагностична цінність

~~#### 1. DTC Knowledge Base~~

~~У локальній базі вже є приблизно 3573 записи. Масовий переклад усієї бази не потрібен.~~

~~- Використовувати `title` як основне коротке джерело.~~
~~- Використовувати `title_ru`, якщо `title` порожній або потрібен російськомовний fallback.~~
~~- Використовувати `description`, якщо воно заповнене.~~
~~- Якщо `description` порожній, використовувати `description_ru`.~~
~~- Якщо обидва описи порожні, показувати нейтральне повідомлення про відсутність опису.~~
~~- Ніколи не залишати порожній title у UI.~~
~~- Для української та інших мов показувати наявний fallback-опис, а локалізоване пояснення генерувати лише для вибраного DTC через AI.~~
~~- Не додавати окремі колонки перекладів для всіх мов без підтвердженої потреби.~~
~~- Передавати до AI код, title, description, статус і freeze-frame як структуровані дані.~~
~~- Для перекладу окремих полів підготовлено `TranslationRepository` на базі Lingva API.~~
~~- Кешувати результат перекладу локально, щоб не повторювати запити.~~
~~- Перед перекладом перевіряти, чи текст уже доступний потрібною мовою.~~

~~Рекомендована модель вибору тексту:~~

~~```text
title = title.ifBlank { title_ru }.ifBlank { code } description = description.ifBlank { description_ru }.ifBlank { localized fallback }```~~

~~Окремо потрібно виправити UI, щоб він не показував завжди тільки `fault.title`, і враховував поточну мову та fallback-ланцюжок.~~

#### 2. Mode 06 Self-Test Results

- Додати OBD-команду `06`.
- Декодувати Test ID, Component ID, мінімальне, максимальне та виміряне значення.
- Визначати `PASS`/`FAIL`.
- Показувати зрозумілий опис тесту.
- Зберігати результати в історії.
- Додавати Mode 06 до AI-аналізу.
- Додати unit-тести для типових відповідей Mode 06.

#### 3. Trip Computer

- Створення та завершення поїздки.
- Відстань, тривалість і час простою.
- Середня та максимальна швидкість.
- Миттєва та середня витрата палива.
- Використане паливо та орієнтовна вартість.
- Напруга, RPM, швидкість і температура.
- Графіки поїздки.
- Збереження trip у базі даних.
- Перегляд статистики в історії.

### P1 — конкурентні функції

#### 4. Manufacturer Profiles

Початкові профілі:

- Toyota/Lexus.
- Volkswagen/Audi/Skoda/Seat.
- Ford.
- Hyundai/Kia.
- Renault/Dacia.
- Nissan.
- Mazda.

Профіль має містити:

- Додаткові PID.
- Альтернативні команди.
- Особливості CAN-протоколу.
- Manufacturer-specific DTC.
- Обмеження сумісності.
- Підтримувані сервісні операції.

#### 5. Extended PID Editor

- Створення PID через UI без ручного редагування CSV.
- Команда запиту.
- Equation/formula.
- Одиниці вимірювання.
- Мінімальне та максимальне значення.
- Група іконка та назва.
- Перевірка формули перед збереженням.
- Імпорт/експорт PID-наборів.

#### 6. Acceleration Tests

- 0–60 і 0–100 км/год.
- 60–100 і 80–120 км/год.
- Чверть милі.
- OBD speed і GPS speed.
- Графік швидкість/час.
- Повторні заїзди та порівняння результатів.
- Фіксація умов тесту.
- Попередження про безпечне використання.

#### 7. HUD Mode

- Відображення швидкості та вибраних PID на екрані.
- Дзеркальний режим для проєкції на лобове скло.
- Налаштування яскравості та набору показників.
- Робота разом із Trip Computer.

#### 8. Покращений Readiness Center

- Окремий екран для всіх emission monitors.
- Статуси `Ready`, `Not Ready`, `Unsupported`.
- Історія змін readiness.
- Пояснення, які умови потрібні для проходження тесту.
- Попередження перед emission test.

#### 9. Adapter Health Diagnostics

- Виявлення повільного або нестабільного адаптера.
- Вимірювання latency команд.
- Втрата пакетів/відповідей.
- Перевірка ELM327-сумісності.
- Попередження про небезпечні або неякісні клони.
- Рекомендації щодо адаптера.

#### 10. Background Monitoring

- Фонове спостереження за критичними PID.
- Сповіщення про перегрів, низьку напругу, abnormal fuel trims та інші ризики.
- Безпечне завершення моніторингу при втраті з'єднання.
- Налаштування порогів.
- Збереження подій у історії.

#### 11. Report Export

- Повний PDF-звіт для DTC, PID, freeze-frame та Mode 06.
- CSV export історичної сесії.
- Графіки у звіті.
- Короткий звіт для сервісу.
- Локалізовані заголовки та одиниці вимірювання.

### P2 — складні та ризикові функції

#### 12. Service Functions

- Service reset.
- Battery registration.
- DPF service functions.
- Throttle/idle adaptation.
- Oil service reset.

Реалізовувати лише для конкретних manufacturer profiles з перевіркою сумісності.

#### 13. ECU Coding

- Приховані налаштування автомобіля.
- Керування окремими configuration bytes.
- Backup поточної конфігурації.
- Відновлення попереднього стану.
- Перевірка напруги акумулятора.
- Захист від втрати з'єднання.
- Підтвердження сумісності ECU перед записом.

Coding не слід реалізовувати як generic OBD-функцію. Потрібні vehicle-specific протоколи, security access і реальні тести на відповідних автомобілях.

## Рекомендований порядок

1. DTC Knowledge Base.
2. Mode 06.
3. Trip Computer.
4. Manufacturer Profiles.
5. Extended PID Editor.
6. Acceleration Tests.
7. Покращений Readiness Center.
8. HUD Mode.
9. Adapter Health Diagnostics.
10. Background Monitoring.
11. Report Export.
12. Service Functions.
13. ECU Coding.

## Архітектурні вимоги

- Розширити `KmpObdReader` підтримкою окремих OBD modes без змішування їх з live PID polling.
- Додати типізовані моделі для Mode 06, trip events, readiness і manufacturer profiles.
- Зберігати сирі відповіді ECU разом із декодованими значеннями.
- Додати decoder unit-тести для кожного нового OBD mode.
- Відокремити generic OBD-II логіку від manufacturer-specific команд.
- Додати capability detection перед показом функцій користувачу.
- Не виконувати service/coding-команди без перевірки сумісності та явного підтвердження.

## Джерела порівняння

- [Car Scanner official website](https://www.carscanner.info/)
- [Car Scanner on Google Play](https://play.google.com/store/apps/details?id=com.ovz.carscanner&hl=en)
- [Car Scanner FAQ](https://www.carscanner.info/faq/)
- [Car Scanner profile database changelog](https://www.carscanner.info/profile-database-changelog/)
