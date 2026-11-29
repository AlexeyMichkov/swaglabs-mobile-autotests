# План миграции на Kotlin Multiplatform

## Текущее состояние
- Платформа: только Android
- Фреймворк: Appium + UiAutomator2
- Язык: Kotlin (JVM)

## Целевое состояние
- Платформы: Android + iOS
- Фреймворк: Appium + UiAutomator2 (Android) + XCUITest (iOS)
- Язык: Kotlin Multiplatform (commonMain + androidMain + iosMain)

## Этапы миграции

### Этап 1: Подготовка (1-2 дня)
- [ ] Добавить KMP плагин в build.gradle.kts
- [ ] Разделить исходники на commonMain/androidMain/iosMain
- [ ] Настроить iOS симулятор

### Этап 2: Абстракция драйвера (3-5 дней)
- [ ] Создать expect/actual для DriverFactory
- [ ] AndroidMain: AndroidDriver (UiAutomator2Options)
- [ ] IosMain: IOSDriver (XCUITestOptions)
- [ ] Общий интерфейс MobileDriver

### Этап 3: Page Objects (5-7 дней)
- [ ] Перенести LoginPage в commonMain
- [ ] Абстрагировать селекторы (expect/actual)
- [ ] AndroidMain: AppiumBy.accessibilityId
- [ ] IosMain: MobileBy.AccessibilityId

### Этап 4: Тесты (3-5 дней)
- [ ] Перенести тесты в commonMain
- [ ] Настроить запуск для обеих платформ
- [ ] Добавить platform-specific аннотации

### Этап 5: CI (2-3 дня)
- [ ] GitHub Actions: Android (ubuntu-latest) + iOS (macos-latest)
- [ ] Параллельный запуск на обеих платформах
- [ ] Объединённый Allure отчёт

## Сложности
- Appium KMP поддержка ограничена (нет официального KMP клиента)
- iOS требует macOS runner (дороже в CI)
- Селекторы различаются (accessibility-id работает на обеих, но не всегда)

## Альтернативы
- Detox (React Native)
- Maestro (кроссплатформенный, но менее гибкий)
- Flutter Driver (если приложение на Flutter)

## Вывод
Для учебного проекта текущая Android-реализация достаточна. KMP имеет смысл при реальном кроссплатформенном приложении с бюджетом на macOS CI.
