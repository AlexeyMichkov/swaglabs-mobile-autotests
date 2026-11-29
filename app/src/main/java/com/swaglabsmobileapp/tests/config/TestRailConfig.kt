package com.swaglabsmobileapp.tests.config

object TestRailConfig {
    val baseUrl: String = System.getenv("TESTRAIL_BASE_URL") ?: ""
    val username: String = System.getenv("TESTRAIL_USERNAME") ?: ""
    val apiKey: String = System.getenv("TESTRAIL_API_KEY") ?: ""
    val projectId: Int = System.getenv("TESTRAIL_PROJECT_ID")?.toIntOrNull() ?: 0

    fun isConfigured(): Boolean =
        baseUrl.isNotBlank() && username.isNotBlank() && apiKey.isNotBlank() && projectId > 0
}
