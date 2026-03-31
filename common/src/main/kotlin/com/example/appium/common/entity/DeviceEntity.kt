package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_DEVICE_INFO")
class DeviceEntity(
    @Id
    @Column(name = "DEVICE_ID")
    val deviceId: String,

    @Column(name = "DEVICE_NAME", nullable = false)
    var deviceName: String,

    @Column(name = "PLATFORM", nullable = false)
    var platform: String,

    @Column(name = "OS_VERSION")
    var osVersion: String = "",

    @Column(name = "UDID", unique = true)
    var udid: String? = null,

    @Column(name = "STATUS")
    var status: String = "AVAILABLE",

    @Column(name = "AP_HOST")
    var apHost: String = "",

    @Column(name = "REGISTERED_AT")
    val registeredAt: Instant = Instant.now(),

    @Column(name = "REGISTERED_BY")
    val registeredBy: String? = null
)
