package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_LOCATOR_INFO")
class LocatorEntity(
    @Id
    @Column(name = "LOCATOR_ID", length = 30)
    val locatorId: String,

    @Column(name = "LOCATOR_NAME", length = 50)
    var locatorName: String? = null,

    @Column(name = "APP_ID", nullable = false, length = 20)
    var appId: String,

    // 0: ID, 1: XPATH
    @Column(name = "LOCATOR_TYPE", length = 1)
    var locatorType: String? = null,

    @Column(name = "AOS_VALUE", length = 500)
    var aosValue: String? = null,

    @Column(name = "IOS_VALUE", length = 500)
    var iosValue: String? = null,

    @Column(name = "LOCATOR_DESC", length = 300)
    var locatorDesc: String? = null,

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
