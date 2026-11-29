package com.swaglabsmobileapp.tests.config

object CloudConfig {
    val provider: String = System.getenv("CLOUD_PROVIDER") ?: "" // "browserstack" | "saucelabs" | ""
    val username: String = System.getenv("CLOUD_USERNAME") ?: ""
    val accessKey: String = System.getenv("CLOUD_ACCESS_KEY") ?: ""
    val os: String = System.getenv("CLOUD_OS") ?: "android"
    val osVersion: String = System.getenv("CLOUD_OS_VERSION") ?: "13.0"
    val deviceName: String = System.getenv("CLOUD_DEVICE_NAME") ?: "Google Pixel 7"
    val appPath: String? = System.getenv("CLOUD_APP_PATH")

    fun isConfigured(): Boolean =
        provider.isNotBlank() && username.isNotBlank() && accessKey.isNotBlank()

    fun getCloudUrl(): String = when (provider.lowercase()) {
        "browserstack" -> "https://$username:$accessKey@hub-cloud.browserstack.com/wd/hub"
        "saucelabs" -> "https://$username:$accessKey@ondemand.us-west-1.saucelabs.com:443/wd/hub"
        else -> ""
    }
}
