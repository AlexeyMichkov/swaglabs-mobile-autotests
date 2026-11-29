package com.swaglabsmobileapp.tests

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

@ExtendWith(ScreenshotOnFailureExtension::class)
abstract class BaseTest {
    @BeforeEach
    fun setUp() {
        DriverFactory.createAndroidDriver()
    }

    @AfterEach
    fun tearDown(testInfo: TestInfo) {
        // Закрываем сессию Appium и обнуляем singleton драйвера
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
        // Пробрасываем исходное исключение, чтобы тест остался failed
        throw throwable
    }
}
