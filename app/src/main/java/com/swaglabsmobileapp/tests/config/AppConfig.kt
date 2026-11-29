package com.swaglabsmobileapp.tests.config

object AppConfig {
    const val APP_PATH = "app/Android.SauceLabs.Mobile.Sample.app.2.7.1.apk"
    const val PLATFORM_NAME = "Android"
    const val DEVICE_NAME = "Android Emulator"
    const val AUTOMATION_NAME = "UiAutomator2"
    const val APP_PACKAGE = "com.swaglabsmobileapp"
    const val APP_ACTIVITY = ".MainActivity"
    const val APPIUM_URL = "http://localhost:4723"

    // URL APK в облаке (CloudConfig); если null — используется локальный APP_PATH
    val appPath: String? = System.getenv("CLOUD_APP_PATH")
}
