package com.swaglabsmobileapp.tests.drivers

import com.swaglabsmobileapp.tests.config.AppConfig
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.options.UiAutomator2Options
import java.net.URL

object DriverFactory {
    private var driver: AndroidDriver? = null

    fun createAndroidDriver(): AndroidDriver {
        val options = UiAutomator2Options()
        options.setPlatformName(AppConfig.PLATFORM_NAME)
        options.setDeviceName(AppConfig.DEVICE_NAME)
        options.setAutomationName(AppConfig.AUTOMATION_NAME)
        options.setAppPackage(AppConfig.APP_PACKAGE)
        options.setAppActivity(AppConfig.APP_ACTIVITY)
        options.setApp(AppConfig.APP_PATH)

        driver = AndroidDriver(URL(AppConfig.APPIUM_URL), options)
        return driver!!
    }

    fun quitDriver() {
        driver?.quit()
        driver = null
    }

    fun getDriver(): AndroidDriver = driver!!
}
