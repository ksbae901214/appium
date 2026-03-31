package com.example.appium.control.service

import com.example.appium.common.model.*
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
                    "appium:udid": "${System.getenv("APPIUM_UDID") ?: "00008130-001235842E38001C"}",
                    "appium:deviceName": "${deviceName.ifEmpty { "iPhone" }}",
                    "appium:platformVersion": "${osVersion.ifEmpty { "18.6" }}",
                    "appium:noReset": true,
                    "appium:autoAcceptAlerts": true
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
            ActionType.WAIT -> { Thread.sleep(action.value.toLongOrNull() ?: 1000); true }
            ActionType.SWIPE -> swipeGesture(sid, action.target)
            ActionType.LAUNCH_APP -> activateApp(sid, action.value.ifEmpty { action.target })
            ActionType.ACTIVATE_APP -> activateApp(sid, action.value.ifEmpty { action.target })
            ActionType.TERMINATE_APP -> terminateApp(sid, action.value.ifEmpty { action.target })
            else -> true
        }
    }

    fun executeAssert(assert: TestAssert): Boolean {
        val sid = sessionId ?: return false
        return when (assert.type) {
            AssertType.ELEMENT_EXISTS -> findElement(sid, assert.target) != null
            AssertType.ELEMENT_VISIBLE -> findElement(sid, assert.target) != null
            else -> true
        }
    }

    private fun swipeGesture(sessionId: String, target: String): Boolean {
        // 형식 1: "startX,startY,endX,endY" (절대 좌표)
        // 형식 2: "elementId:offsetX1,offsetY1,offsetX2,offsetY2" (요소 기반 - 요소 중심 기준 오프셋)
        // 형식 3: "elementId" (요소 중심에서 간단한 서명 제스처 자동 수행)
        if (target.contains(":")) {
            val splitIndex = target.indexOf(":")
            val elementTarget = target.substring(0, splitIndex)
            val offsets = target.substring(splitIndex + 1).split(",").map { it.trim().toInt() }
            val rect = getElementRect(sessionId, elementTarget) ?: return false
            val cx = rect.first; val cy = rect.second
            if (offsets.size == 4) {
                return performSwipe(sessionId, cx + offsets[0], cy + offsets[1], cx + offsets[2], cy + offsets[3])
            }
            return false
        }

        val parts = target.split(",").map { it.trim().toIntOrNull() }
        if (parts.size == 4 && parts.all { it != null }) {
            return performSwipe(sessionId, parts[0]!!, parts[1]!!, parts[2]!!, parts[3]!!)
        }

        // 요소 이름만 전달된 경우: 요소 중심에서 서명 제스처 자동 수행
        val rect = getElementRect(sessionId, target) ?: return false
        val cx = rect.first; val cy = rect.second; val hw = rect.third / 3; val hh = rect.fourth / 3
        performSwipe(sessionId, cx - hw, cy - hh, cx + hw, cy + hh)
        Thread.sleep(200)
        performSwipe(sessionId, cx + hw, cy - hh, cx - hw, cy + hh)
        return true
    }

    private fun performSwipe(sessionId: String, startX: Int, startY: Int, endX: Int, endY: Int): Boolean {
        val body = """{"actions":[{"type":"pointer","id":"finger","parameters":{"pointerType":"touch"},"actions":[{"type":"pointerMove","duration":0,"x":$startX,"y":$startY},{"type":"pointerDown","button":0},{"type":"pointerMove","duration":600,"x":$endX,"y":$endY},{"type":"pointerUp","button":0}]}]}"""
        httpPost("$appiumUrl/session/$sessionId/actions", body)
        return true
    }

    private fun getElementRect(sessionId: String, target: String): Quadruple? {
        val elementId = findElement(sessionId, target) ?: return null
        val response = httpGet("$appiumUrl/session/$sessionId/element/$elementId/rect")
        val x = extractJsonIntValue(response, "x") ?: return null
        val y = extractJsonIntValue(response, "y") ?: return null
        val w = extractJsonIntValue(response, "width") ?: return null
        val h = extractJsonIntValue(response, "height") ?: return null
        return Quadruple(x + w / 2, y + h / 2, w, h)
    }

    private data class Quadruple(val first: Int, val second: Int, val third: Int, val fourth: Int)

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
        val elementId = if (target.isBlank()) {
            getActiveElementId(sessionId)
        } else {
            findElement(sessionId, target)
        } ?: return false
        httpPost("$appiumUrl/session/$sessionId/element/$elementId/value", """{"text": "$value"}""")
        return true
    }

    private fun getActiveElementId(sessionId: String): String? {
        val response = httpPost("$appiumUrl/session/$sessionId/element/active", "{}")
        return extractElementId(response)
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
            } catch (_: Exception) { continue }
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
            try { BufferedReader(InputStreamReader(connection.errorStream)).readText() } catch (_: Exception) { """{"error": "${e.message}"}""" }
        }
    }

    private fun httpGet(url: String): String {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        return try { BufferedReader(InputStreamReader(connection.inputStream)).readText() } catch (_: Exception) { "" }
    }

    private fun httpDelete(url: String): String {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "DELETE"
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        return try { BufferedReader(InputStreamReader(connection.inputStream)).readText() } catch (_: Exception) { "" }
    }

    private fun activateApp(sessionId: String, bundleId: String): Boolean {
        val body = """{"bundleId": "$bundleId"}"""
        httpPost("$appiumUrl/session/$sessionId/appium/device/activate_app", body)
        return true
    }

    private fun terminateApp(sessionId: String, bundleId: String): Boolean {
        val body = """{"bundleId": "$bundleId"}"""
        httpPost("$appiumUrl/session/$sessionId/appium/device/terminate_app", body)
        return true
    }

    private fun extractJsonValue(json: String, key: String): String? {
        val regex = """"$key"\s*:\s*"([^"]+)"""".toRegex()
        return regex.find(json)?.groupValues?.get(1)
    }

    private fun extractJsonIntValue(json: String, key: String): Int? {
        val regex = """"$key"\s*:\s*(-?\d+)""".toRegex()
        return regex.find(json)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun extractElementId(json: String): String? {
        val regex = """"(element-[^"]+|ELEMENT)"\s*:\s*"([^"]+)"""".toRegex()
        return regex.find(json)?.groupValues?.get(2)
    }
}
