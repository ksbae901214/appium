package com.example.appium.control.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
class HealthController {

    @GetMapping("/api/health")
    fun health(): ResponseEntity<Map<String, Any>> =
        ResponseEntity.ok(mapOf("status" to "UP", "server" to "script-control", "timestamp" to Instant.now()))
}
