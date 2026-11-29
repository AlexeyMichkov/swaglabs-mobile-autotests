package com.swaglabsmobileapp.tests.drivers

import com.swaglabsmobileapp.tests.config.AppConfig
import com.swaglabsmobileapp.tests.config.CloudConfig
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.AndroidStartScreenRecordingOptions
import java.time.Duration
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


    // ---------- Video recording ----------
    fun startRecording() {
        try {
            getDriver().startRecordingScreen(
                AndroidStartScreenRecordingOptions()
                    .withTimeLimit(Duration.ofMinutes(2))
                    .withVideoSize("720x1280")
                    .withBitRate(1000000)
            )
        } catch (e: Exception) {
            println("Failed to start recording: ")
        }
    }

    fun stopRecording(testName: String): String? {
        return try {
            getDriver().stopRecordingScreen()
        } catch (e: Exception) {
            println("Failed to stop recording: ")
            null
        }
    }
    private fun createDriver(): AndroidDriver {
        return if (CloudConfig.isConfigured()) {
            val url = URL(CloudConfig.getCloudUrl())
            val options = UiAutomator2Options()
                .setPlatformName("Android")
                .setPlatformVersion(CloudConfig.osVersion)
                .setDeviceName(CloudConfig.deviceName)
                .setAutomationName(AppConfig.AUTOMATION_NAME)
                .setAppPackage(AppConfig.APP_PACKAGE)
                .setAppActivity(AppConfig.APP_ACTIVITY)
                .setApp(CloudConfig.appPath ?: AppConfig.appPath ?: AppConfig.APP_PATH)
            AndroidDriver(url, options)
        } else {
            // Локальный эмулятор (существующая логика)
            val url = URL(AppConfig.APPIUM_URL)
            val options = UiAutomator2Options()
                .setPlatformName(AppConfig.PLATFORM_NAME)
                .setAutomationName(AppConfig.AUTOMATION_NAME)
                .setDeviceName(AppConfig.DEVICE_NAME)
                .setAppPackage(AppConfig.APP_PACKAGE)
                .setAppActivity(AppConfig.APP_ACTIVITY)
                .setApp(AppConfig.APP_PATH)
            AndroidDriver(url, options)
        }
    }
}
