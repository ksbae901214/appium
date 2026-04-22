package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_SC_INFO")
class ScenarioEntity(
    @Id
    @Column(name = "SC_ID", length = 30)
    val scId: String,

    @Column(name = "SC_NAME", length = 50)
    var scName: String? = null,

    @Column(name = "APP_ID", nullable = false, length = 20)
    var appId: String,

    @Column(name = "DEVICE_ID", nullable = false, length = 10)
    var deviceId: String,

    // 0: android, 1: iOS
    @Column(name = "OS_TYPE")
    var osType: Int? = null,

    @Column(name = "APP_ACTIVITY", length = 30)
    var appActivity: String? = null,

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
