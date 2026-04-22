package com.example.appium.management.controller

import com.example.appium.common.dto.LocatorCreateRequest
import com.example.appium.common.dto.LocatorResponse
import com.example.appium.common.dto.LocatorUpdateRequest
import com.example.appium.management.service.LocatorService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/locators")
class LocatorController(private val locatorService: LocatorService) {

    @GetMapping
    fun list(@RequestParam(required = false) appId: String?): List<LocatorResponse> =
        if (appId != null) locatorService.listByApp(appId) else locatorService.listAll()

    @PostMapping
    fun create(@RequestBody req: LocatorCreateRequest): LocatorResponse = locatorService.create(req)

    @PutMapping("/{locatorId}")
    fun update(@PathVariable locatorId: String, @RequestBody req: LocatorUpdateRequest): LocatorResponse =
        locatorService.update(locatorId, req)

    @DeleteMapping("/{locatorId}")
    fun delete(@PathVariable locatorId: String) = locatorService.delete(locatorId)
}
