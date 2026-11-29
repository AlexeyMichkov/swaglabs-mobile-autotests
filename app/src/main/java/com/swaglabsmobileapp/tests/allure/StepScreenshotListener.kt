package com.swaglabsmobileapp.tests.allure

import com.swaglabsmobileapp.tests.drivers.DriverFactory
import io.qameta.allure.Allure
import io.qameta.allure.listener.StepLifecycleListener
import io.qameta.allure.model.Status
import io.qameta.allure.model.StepResult
import org.openqa.selenium.OutputType
import java.io.ByteArrayInputStream

/**
 * Скриншот после каждого @Step.
 *
 * Allure 2.24 `StepLifecycleListener` НЕ имеет метода `afterStep`.
 * Callback перед завершением шага — `beforeStepStop(StepResult)`.
 * Делаем скриншот только для PASSED-шагов (скриншоты падения уже
 * прикрепляются `ScreenshotOnFailureExtension` / `TestExecutionExceptionHandler`,
 * чтобы не дублировать). Если драйвер недоступен/закрыт — молча пропускаем.
 */
class StepScreenshotListener : StepLifecycleListener {
    override fun beforeStepStop(stepResult: StepResult?) {
        if (stepResult?.status == Status.PASSED) {
            try {
                val driver = DriverFactory.getDriver()
                val screenshot = driver.getScreenshotAs(OutputType.BYTES)
                Allure.addAttachment(
                    "Screenshot: ${stepResult.name}",
                    "image/png",
                    ByteArrayInputStream(screenshot),
                    "png"
                )
            } catch (e: Exception) {
                // Игнорируем ошибки скриншота (драйвер может быть уже закрыт)
            }
        }
    }
}
