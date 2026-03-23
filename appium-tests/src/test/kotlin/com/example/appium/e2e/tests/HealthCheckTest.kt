package com.example.appium.e2e.tests

import com.example.appium.e2e.base.TestConfig
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import java.net.HttpURLConnection
import java.net.URI

class HealthCheckTest {

    companion object {
        private var serverReachable = false

        @JvmStatic
        @BeforeAll
        fun checkServerAvailability() {
            serverReachable = try {
                val url = URI("${TestConfig.serverUrl}/api/health").toURL()
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 2000
                connection.readTimeout = 2000
                connection.responseCode == 200
            } catch (e: Exception) {
                false
            }
        }
    }

    @Test
    fun `server health endpoint returns UP`() {
        assumeTrue(serverReachable, "Server is not running at ${TestConfig.serverUrl}")

        val url = URI("${TestConfig.serverUrl}/api/health").toURL()
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000

        try {
            val responseCode = connection.responseCode
            assertEquals(200, responseCode)

            val response = connection.inputStream.bufferedReader().readText()
            assertNotNull(response)
            assert(response.contains("UP")) { "Response should contain UP status" }
        } finally {
            connection.disconnect()
        }
    }

    @Test
    fun `server suites endpoint returns list`() {
        assumeTrue(serverReachable, "Server is not running at ${TestConfig.serverUrl}")

        val url = URI("${TestConfig.serverUrl}/api/v1/scripts/suites").toURL()
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000

        try {
            val responseCode = connection.responseCode
            assertEquals(200, responseCode)

            val response = connection.inputStream.bufferedReader().readText()
            assert(response.contains("suites")) { "Response should contain suites field" }
            assert(response.contains("total")) { "Response should contain total field" }
        } finally {
            connection.disconnect()
        }
    }
}
