# Swag Labs Mobile Autotests

Учебный проект по автоматизации мобильного тестирования Android-приложения [Swag Labs](https://saucedemo.com/).

## 🛠 Стек технологий

- **Язык**: Kotlin
- **Фреймворк**: Appium 2.15 + UiAutomator2
- **Тест-раннер**: JUnit 5 (включая `@ParameterizedTest`)
- **Отчёты**: Allure 2.24.0
- **Сборка**: Gradle 9.6
- **IDE**: Android Studio / IntelliJ IDEA

## 🏗 Архитектура

- **Page Object Model** — каждый экран представлен классом (`LoginPage`, `ProductsPage`, `CartPage`)
- **Явные ожидания** — `WebDriverWait` вместо `Thread.sleep`
- **Allure-аннотации** — `@Step`, `@Epic`, `@Feature`, `@Story` для подробных отчётов
- **DriverFactory** — централизованное управление сессией Appium
- **BaseTest** — создание/закрытие драйвера и **скриншот при падении** теста, прикреплённый к отчёту Allure

## 📋 Тестовые сценарии

Всего **6 test cases** (3 LoginTests + 3 CartTests).

### LoginTests
Параметризованный тест `@ParameterizedTest` + `@CsvSource` — `testLogin`, 3 набора данных:

| username | ожидание |
|----------|----------|
| `standard_user` | успешный вход → экран продуктов |
| `locked_out_user` | ошибка «locked out» |
| `standard_user` (неверный пароль) | ошибка «Username and password do not match» |

### CartTests
| Тест | Описание |
|------|----------|
| `testAddToCart` | Добавление товара в корзину → проверка появления кнопки REMOVE |
| `testRemoveFromCart` | Удаление товара из корзины → проверка пустой корзины |
| `testCheckoutFlow` | Переход к оформлению заказа |

## 🚀 Запуск

### Предварительные требования
1. Установлен **Android SDK** (переменная окружения `ANDROID_HOME`)
2. Запущен **эмулятор Android** (API 34+) или подключено устройство
3. Установлен и запущен **Appium Server 2.x**:

```bash
npm install -g appium@2
appium driver install uiautomator2
appium
```

### Запуск тестов

```powershell
.\gradlew clean test
```

(На Linux/macOS: `./gradlew clean test`.)

### Отчёт Allure

```powershell
.\gradlew allureReport
allure open app\build\reports\allure-report\allureReport
```

Или сервер с автоматическим открытием браузера:

```powershell
.\gradlew allureServe
```

Подробные шаги (`@Step`), `@Epic`/`@Feature`/`@Story` и **скриншоты при падении** отображаются в отчёте.

## 🔁 CI

GitHub Actions workflow: [`.github/workflows/tests.yml`](.github/workflows/tests.yml). Сборка (`assembleDebug`) + unit-тесты, артефакты `test-results` и `allure-results`. **UI-тесты в CI без эмулятора и Appium-сервера не запускаются.**

## 📁 Структура

```
app/src/main/java/com/swaglabsmobileapp/tests/
  pages/      # LoginPage, ProductsPage, CartPage
  config/     # AppConfig
  drivers/    # DriverFactory
app/src/test/java/com/swaglabsmobileapp/tests/
  BaseTest.kt # скриншот при падении + закрытие драйвера
  ui/         # CartTests, LoginTests
```

## 🔗 TestRail Integration

**Skeleton** (без реальных credentials интеграция не работает, но ничего не ломает — *conditional execution*).

Классы:
- com.swaglabsmobileapp.tests.integration.TestRailClient — addResultForCase(runId, caseId, statusId, comment), isEnabled()
- com.swaglabsmobileapp.tests.config.TestRailConfig — читает переменные окружения; isConfigured() == true только если всё задано

### Настройка
1. Создай TestRail API key и проект; получи projectId.
2. Добавь переменные окружения (локально или в GitHub → Settings → Secrets and variables → Actions):
   - TESTRAIL_BASE_URL (например https://yourcompany.testrail.io)
   - TESTRAIL_USERNAME
   - TESTRAIL_API_KEY
   - TESTRAIL_PROJECT_ID
3. В GitHub Actions они пробрасываются в шаг Run UI tests через secrets.*.
4. Сопоставь тесты с кейсами TestRail, например @Tag("C123") на тесте плюс testrail runId, и вызови TestRailClient(...).addResultForCase(runId, caseId, statusId).

### Поведение
- BaseTest.@AfterEach делает это только если TestRailConfig.isConfigured().
- Без credentials — TestRail integration disabled, **6/6 тестов не зависят от TestRail**.

**TestRail — платный сервис.** Это *skeleton*; реальная отправка результатов не реализована до конца (нужен mapping тест→case_id и runId).

## ☁️ Облачные устройства

Проект поддерживает запуск тестов на BrowserStack и Sauce Labs (**skeleton**; без credentials ничего не ломается, локальный эмулятор используется по умолчанию). Облачные сервисы — платные.

### Настройка
1. Получи credentials на https://www.browserstack.com/ или https://saucelabs.com/
2. Установи переменные окружения:
```bash
export CLOUD_PROVIDER=browserstack      # "browserstack" | "saucelabs"
export CLOUD_USERNAME=your_username
export CLOUD_ACCESS_KEY=your_access_key
export CLOUD_OS_VERSION=13.0
export CLOUD_DEVICE_NAME="Google Pixel 7"
# при необходимости APK в облаке:
export CLOUD_APP_PATH=https://.../app.apk
```
3. Запусти тесты: `./gradlew clean test` (локально `.\gradlew clean test`).

### GitHub Actions
Добавь секреты (Settings → Secrets → Actions): `CLOUD_PROVIDER`, `CLOUD_USERNAME`, `CLOUD_ACCESS_KEY`.
```yaml
- name: Run UI tests on cloud
  if: vars.CLOUD_PROVIDER != ''
  env:
    CLOUD_PROVIDER: ${{ secrets.CLOUD_PROVIDER }}
    CLOUD_USERNAME: ${{ secrets.CLOUD_USERNAME }}
    CLOUD_ACCESS_KEY: ${{ secrets.CLOUD_ACCESS_KEY }}
  run: ./gradlew clean test
```
Без credentials тесты запускаются на локальном эмуляторе.

## 🗺️ Roadmap

- [ ] Kotlin Multiplatform (Android + iOS) — см. [план миграции](docs/KMP_MIGRATION_PLAN.md)
- [ ] Интеграция с TestRail (требует credentials)
- [ ] Облачные устройства BrowserStack/Sauce Labs (требует credentials)
