package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_DEVICE_INFO")
class DeviceEntity(
    @Id
    @Column(name = "DEVICE_ID", length = 10)
    val deviceId: String,

    @Column(name = "DEVICE_NAME", length = 50)
    var deviceName: String? = null,

    @Column(name = "UDID", length = 50)
    var udid: String? = null,

    // 0: android, 1: iOS
    @Column(name = "OS_TYPE")
    var osType: Int? = null,

    // 0: 폰, 1: 태블릿
    @Column(name = "DEVICE_TYPE")
    var deviceType: Int? = null,

    @Column(name = "OS_VERSION", length = 10)
    var osVersion: String? = null,

    @Column(name = "ONEUI_VERSION", length = 10)
    var oneuiVersion: String? = null,

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
