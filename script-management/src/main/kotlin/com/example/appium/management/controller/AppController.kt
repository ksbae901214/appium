package com.example.appium.management.controller

import com.example.appium.common.dto.AppCreateRequest
import com.example.appium.common.dto.AppResponse
import com.example.appium.common.dto.AppUpdateRequest
import com.example.appium.management.service.AppService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/apps")
class AppController(private val appService: AppService) {

    @GetMapping
    fun list(): List<AppResponse> = appService.list()

    @PostMapping
    fun create(@RequestBody req: AppCreateRequest): AppResponse = appService.create(req)

    @PutMapping("/{appId}")
    fun update(@PathVariable appId: String, @RequestBody req: AppUpdateRequest): AppResponse =
        appService.update(appId, req)

    @DeleteMapping("/{appId}")
    fun delete(@PathVariable appId: String) = appService.delete(appId)
}
