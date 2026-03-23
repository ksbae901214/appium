package com.example.appium.controller

import com.example.appium.dto.ErrorResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.io.BufferedReader
import java.io.InputStreamReader

@RestController
@RequestMapping("/api/v1/device")
class DeviceController {

    @GetMapping("/simulators")
    fun listSimulators(): ResponseEntity<Any> {
        val output = runCommand("xcrun", "simctl", "list", "devices", "available", "--json")
        return ResponseEntity.ok(mapOf("raw" to output))
    }

    @PostMapping("/simulator/boot")
    fun bootSimulator(@RequestBody request: Map<String, String>): ResponseEntity<Any> {
        val udid = request["udid"]
            ?: return ResponseEntity.badRequest().body(ErrorResponse(400, "udid is required"))
        val output = runCommand("xcrun", "simctl", "boot", udid)
        return ResponseEntity.ok(mapOf("status" to "booted", "udid" to udid, "output" to output))
    }

    @PostMapping("/simulator/install")
    fun installApp(@RequestBody request: Map<String, String>): ResponseEntity<Any> {
        val udid = request["udid"]
            ?: return ResponseEntity.badRequest().body(ErrorResponse(400, "udid is required"))
        val appPath = request["appPath"]
            ?: return ResponseEntity.badRequest().body(ErrorResponse(400, "appPath is required"))
        val output = runCommand("xcrun", "simctl", "install", udid, appPath)
        return ResponseEntity.ok(mapOf("status" to "installed", "udid" to udid, "output" to output))
    }

    @PostMapping("/simulator/launch")
    fun launchApp(@RequestBody request: Map<String, String>): ResponseEntity<Any> {
        val udid = request["udid"]
            ?: return ResponseEntity.badRequest().body(ErrorResponse(400, "udid is required"))
        val bundleId = request["bundleId"]
            ?: return ResponseEntity.badRequest().body(ErrorResponse(400, "bundleId is required"))
        val output = runCommand("xcrun", "simctl", "launch", udid, bundleId)
        return ResponseEntity.ok(mapOf("status" to "launched", "bundleId" to bundleId, "output" to output))
    }

    @PostMapping("/simulator/terminate")
    fun terminateApp(@RequestBody request: Map<String, String>): ResponseEntity<Any> {
        val udid = request["udid"]
            ?: return ResponseEntity.badRequest().body(ErrorResponse(400, "udid is required"))
        val bundleId = request["bundleId"]
            ?: return ResponseEntity.badRequest().body(ErrorResponse(400, "bundleId is required"))
        val output = runCommand("xcrun", "simctl", "terminate", udid, bundleId)
        return ResponseEntity.ok(mapOf("status" to "terminated", "bundleId" to bundleId, "output" to output))
    }

    private fun runCommand(vararg command: String): String {
        return try {
            val process = ProcessBuilder(*command)
                .redirectErrorStream(true)
                .start()
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readText()
            process.waitFor()
            output
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
