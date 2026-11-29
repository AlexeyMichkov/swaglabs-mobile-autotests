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
