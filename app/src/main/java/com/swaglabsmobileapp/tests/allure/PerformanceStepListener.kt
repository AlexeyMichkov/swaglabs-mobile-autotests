package com.swaglabsmobileapp.tests.allure

import io.qameta.allure.Allure
import io.qameta.allure.listener.StepLifecycleListener
import io.qameta.allure.model.Parameter
import io.qameta.allure.model.StepResult
import java.time.Instant
import java.util.Locale

/**
 * Автоматический замер времени выполнения каждого @Step + вывод в Allure.
 *
 * Allure 2.24 `StepResult` НЕ содержит `uuid`; длительность считаем
 * напрямую `stop - start` (StepResult.start/stop, epoch ms), которые
 * заполнены к моменту `afterStepStop`. Fallback — Instant.now().
 *
 * `Allure.parameter(...)` в `afterStepStop` кладёт параметр на текущий (родительский)
 * контекст, поэтому параметр `Duration` дополнительно добавляем в `step.parameters`,
 * чтобы он отображался именно у шага.
 */
class PerformanceStepListener : StepLifecycleListener {
    override fun afterStepStop(result: StepResult?) {
        result?.let { step ->
            val start = step.start
            val stop = step.stop ?: Instant.now().toEpochMilli()
            val duration = stop - (start ?: stop)
            val durationSec = duration / 1000.0
            val durationStr = String.format(Locale.US, "%.2f", durationSec)

            Allure.parameter("Duration", "${durationStr}s")
            step.parameters.add(Parameter().setName("Duration").setValue("${durationStr}s"))

            // Предупреждение для медленных шагов (>5 секунд)
            if (duration > 5000) {
                Allure.addAttachment(
                    "Performance warning",
                    "text/plain",
                    "Step '${step.name}' took ${durationStr}s (>5s threshold)"
                )
            }
        }
    }
}
