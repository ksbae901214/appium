package com.example.appium.service

import com.example.appium.model.*
import org.springframework.stereotype.Service
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URI

@Service
class AppiumService {

    private val appiumUrl = "http://localhost:4723"
    private var sessionId: String? = null

    fun createSession(suite: TestSuite, deviceName: String, osVersion: String): String? {
        val bundleId = suite.bundleId.ifEmpty { suite.appPackage }
        val capsJson = """
        {
            "capabilities": {
                "firstMatch": [{
                    "platformName": "iOS",
                    "appium:automationName": "XCUITest",
                    "appium:bundleId": "$bundleId",
                    "appium:udid": "00008130-001235842E38001C",
                    "appium:deviceName": "$deviceName",
                    "appium:platformVersion": "$osVersion",
                    "appium:noReset": true,
                    "appium:autoAcceptAlerts": true,
                    "appium:updatedWDABundleId": "kr.co.nicevan.WebDriverAgentRunner",
                    "appium:usePrebuiltWDA": true,
                    "appium:derivedDataPath": "/Users/kyusik/Library/Developer/Xcode/DerivedData/WebDriverAgent-gguzhtsnengoaobeozsgvpjezmcj",
                    "appium:wdaLaunchTimeout": 120000,
                    "appium:wdaConnectionTimeout": 120000
                }]
            }
        }
        """.trimIndent()

        val response = httpPost("$appiumUrl/session", capsJson)
        sessionId = extractJsonValue(response, "sessionId")
        return sessionId
    }

    fun deleteSession() {
        val sid = sessionId ?: return
        httpDelete("$appiumUrl/session/$sid")
        sessionId = null
    }

    fun executeAction(action: TestAction): Boolean {
        val sid = sessionId ?: return false
        return when (action.type) {
            ActionType.TAP -> tapElement(sid, action.target)
            ActionType.TAP_COORDINATE -> tapCoordinate(sid, action.target)
            ActionType.SEND_KEYS -> sendKeys(sid, action.target, action.value)
            ActionType.WAIT -> {
                Thread.sleep(action.value.toLongOrNull() ?: 1000)
                true
            }
            ActionType.SWIPE -> swipeGesture(sid, action.target)
            ActionType.LAUNCH_APP -> true
            else -> true
        }
    }

    fun executeAssert(assert: TestAssert): Boolean {
        val sid = sessionId ?: return false
        return when (assert.type) {
            AssertType.ELEMENT_EXISTS -> findElement(sid, assert.target) != null
            AssertType.ELEMENT_VISIBLE -> {
                val elementId = findElement(sid, assert.target)
                elementId != null
            }
            else -> true
        }
    }

    private fun swipeGesture(sessionId: String, target: String): Boolean {
        val parts = target.split(",").map { it.trim().toInt() }
        if (parts.size != 4) return false
        val (startX, startY, endX, endY) = parts
        val body = """{"actions":[{"type":"pointer","id":"finger","parameters":{"pointerType":"touch"},"actions":[{"type":"pointerMove","duration":0,"x":$startX,"y":$startY},{"type":"pointerDown","button":0},{"type":"pointerMove","duration":600,"x":$endX,"y":$endY},{"type":"pointerUp","button":0}]}]}"""
        httpPost("$appiumUrl/session/$sessionId/actions", body)
        return true
    }

    private fun tapCoordinate(sessionId: String, target: String): Boolean {
        val parts = target.split(",").map { it.trim().toInt() }
        if (parts.size != 2) return false
        val (x, y) = parts
        val body = """{"actions":[{"type":"pointer","id":"finger","parameters":{"pointerType":"touch"},"actions":[{"type":"pointerMove","duration":0,"x":$x,"y":$y},{"type":"pointerDown","button":0},{"type":"pointerUp","button":0}]}]}"""
        httpPost("$appiumUrl/session/$sessionId/actions", body)
        return true
    }

    private fun tapElement(sessionId: String, target: String): Boolean {
        val elementId = findElement(sessionId, target) ?: return false
        httpPost("$appiumUrl/session/$sessionId/element/$elementId/click", "{}")
        return true
    }

    private fun sendKeys(sessionId: String, target: String, value: String): Boolean {
        val elementId = findElement(sessionId, target) ?: return false
        val body = """{"text": "$value"}"""
        httpPost("$appiumUrl/session/$sessionId/element/$elementId/value", body)
        return true
    }

    private fun findElement(sessionId: String, target: String): String? {
        val strategies = listOf(
            "accessibility id" to target,
            "-ios class chain" to "**/XCUIElementTypeButton[`@name == '$target'`]",
            "-ios class chain" to "**/XCUIElementTypeStaticText[`@name == '$target'`]",
            "-ios class chain" to "**/XCUIElementTypeTextField[`@name == '$target'`]"
        )

        for ((strategy, selector) in strategies) {
            try {
                val body = """{"using": "$strategy", "value": "$selector"}"""
                val response = httpPost("$appiumUrl/session/$sessionId/element", body)
                val elementId = extractElementId(response)
                if (elementId != null) return elementId
            } catch (_: Exception) {
                continue
            }
        }
        return null
    }

    private fun httpPost(url: String, body: String): String {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true
        connection.connectTimeout = 30000
        connection.readTimeout = 120000

        OutputStreamWriter(connection.outputStream).use { it.write(body) }

        return try {
            BufferedReader(InputStreamReader(connection.inputStream)).readText()
        } catch (e: Exception) {
            try {
                BufferedReader(InputStreamReader(connection.errorStream)).readText()
            } catch (_: Exception) {
                """{"error": "${e.message}"}"""
            }
        }
    }

    private fun httpDelete(url: String): String {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "DELETE"
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        return try {
            BufferedReader(InputStreamReader(connection.inputStream)).readText()
        } catch (_: Exception) {
            ""
        }
    }

    private fun extractJsonValue(json: String, key: String): String? {
        val regex = """"$key"\s*:\s*"([^"]+)"""".toRegex()
        return regex.find(json)?.groupValues?.get(1)
    }

    private fun extractElementId(json: String): String? {
        val regex = """"(element-[^"]+|ELEMENT)"\s*:\s*"([^"]+)"""".toRegex()
        val match = regex.find(json)
        return match?.groupValues?.get(2)
    }
}
