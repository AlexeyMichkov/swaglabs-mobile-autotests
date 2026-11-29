package com.swaglabsmobileapp.tests.drivers

import com.swaglabsmobileapp.tests.config.AppConfig
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.options.UiAutomator2Options
import java.net.URL

/**
 * Thread-safe DriverFactory для параллельного запуска JUnit 5.
 * Каждый поток получает СВОЮ сессию Appium (ThreadLocal).
 */
object DriverFactory {
    private val driverThreadLocal = ThreadLocal<AndroidDriver>()

    /** Создать драйвер для текущего потока и сохранить его. */
    fun createAndroidDriver(): AndroidDriver {
        val driver = createDriver()
        driverThreadLocal.set(driver)
        return driver
    }

    /** Драйвер текущего потока; если нет — создаёт и сохраняет. */
    fun getDriver(): AndroidDriver {
        return driverThreadLocal.get() ?: createDriver().also { driverThreadLocal.set(it) }
    }

    /** Закрыть сессию текущего потока и очистить ThreadLocal. */
    fun quitDriver() {
        driverThreadLocal.get()?.quit()
        driverThreadLocal.remove()
    }

    private fun createDriver(): AndroidDriver {
        val options = UiAutomator2Options()
        options.setPlatformName(AppConfig.PLATFORM_NAME)
        options.setDeviceName(AppConfig.DEVICE_NAME)
        options.setAutomationName(AppConfig.AUTOMATION_NAME)
        options.setAppPackage(AppConfig.APP_PACKAGE)
        options.setAppActivity(AppConfig.APP_ACTIVITY)
        options.setApp(AppConfig.APP_PATH)
        return AndroidDriver(URL(AppConfig.APPIUM_URL), options)
    }
}
