package com.swaglabsmobileapp.tests.integration

import java.net.HttpURLConnection
import java.net.URL
import java.util.Base64

class TestRailClient(
    private val baseUrl: String,
    private val username: String,
    private val apiKey: String,
    private val projectId: Int
) {
    fun addResultForCase(runId: Int, caseId: Int, statusId: Int, comment: String = "") {
        if (!isEnabled()) {
            println("TestRail integration disabled — skipping")
            return
        }

        val data = """{"status_id": $statusId, "comment": "$comment"}"""
        val url = URL("$baseUrl/index.php?/api/v2/add_result_for_case/$runId/$caseId")
        val connection = url.openConnection() as HttpURLConnection

        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        val auth = Base64.getEncoder().encodeToString("$username:$apiKey".toByteArray())
        connection.setRequestProperty("Authorization", "Basic $auth")
        connection.doOutput = true

        connection.outputStream.write(data.toByteArray())
        val responseCode = connection.responseCode
        println("TestRail response: $responseCode")
    }

    fun isEnabled(): Boolean = baseUrl.isNotBlank() && username.isNotBlank() && apiKey.isNotBlank()
}
