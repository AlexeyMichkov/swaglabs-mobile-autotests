package com.swaglabsmobileapp.tests

import com.swaglabsmobileapp.tests.config.TestRailConfig
import com.swaglabsmobileapp.tests.drivers.DriverFactory
import io.qameta.allure.Allure
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInfo
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler
import org.openqa.selenium.OutputType
import java.io.ByteArrayInputStream
import java.util.Base64

@ExtendWith(ScreenshotOnFailureExtension::class)
abstract class BaseTest {
    @BeforeEach
    fun setUp() {
        DriverFactory.createAndroidDriver()
        // Запись видео сессии
        DriverFactory.startRecording()
    }

    @AfterEach
    fun tearDown(testInfo: TestInfo) {
        // Закрываем сессию Appium и обнуляем singleton драйвера
        // TestRail skeleton: отправляется только при заданных credentials (TESTRAIL_*), иначе no-op
        if (TestRailConfig.isConfigured()) {
            // Отправка результата в TestRail.
            // Нужен mapping между тестом и case_id — например @Tag("C123") на тесте,
            // и testrail run id. См. TestRailClient.addResultForCase(...).
        }
        // Останавливаем запись (на успешном тесте видео не сохраняем); безопасно повторно
        DriverFactory.stopRecording(testInfo.displayName)
        DriverFactory.quitDriver()
    }
}

/**
 * Скриншот при падении теста.
 *
 * JUnit 5.10 не предоставляет `TestInfo.executionException`, а `ExtensionContext`
 * не инъектируется в `@AfterEach`. Поэтому факт падения ловим через
 * `TestExecutionExceptionHandler`, который вызывается ДО `@AfterEach`
 * (драйвер ещё живой), делаем скриншот + Allure-attachment и пробрасываем исключение.
 * Скриншот прикрепляется ТОЛЬКО при падении, не при успешном прохождении.
 */
class ScreenshotOnFailureExtension : TestExecutionExceptionHandler {
    override fun handleTestExecutionException(context: ExtensionContext, throwable: Throwable) {
        val testName = context.displayName
        println("Test FAILED: $testName — taking screenshot")
        try {
            val driver = DriverFactory.getDriver()
            val screenshot = driver.getScreenshotAs(OutputType.BYTES)
            Allure.addAttachment(
                "Screenshot on failure: $testName",
                "image/png",
                ByteArrayInputStream(screenshot),
                "png"
            )
        } catch (e: Exception) {
            println("Failed to take screenshot: ${e.message}")
        }
        // Video on failure
        try {
            val video = DriverFactory.stopRecording(testName)
            if (video != null) {
                val videoBytes = Base64.getDecoder().decode(video)
                Allure.addAttachment(
                    "Video on failure: $testName",
                    "video/mp4",
                    ByteArrayInputStream(videoBytes),
                    "mp4"
                )
            }
        } catch (e: Exception) {
            println("Failed to attach video: ${e.message}")
        }

        // Пробрасываем исходное исключение, чтобы тест остался failed
        throw throwable
    }
}
