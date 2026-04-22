package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_APP_INFO")
class AppEntity(
    @Id
    @Column(name = "APP_ID", length = 20)
    val appId: String,

    @Column(name = "APP_NAME", length = 30)
    var appName: String? = null,

    @Column(name = "AOS_PACKAGE_NAME", length = 50)
    var aosPackageName: String? = null,

    @Column(name = "IOS_PACKAGE_NAME", length = 50)
    var iosPackageName: String? = null,

    @Column(name = "USE_YN", nullable = false, length = 1)
    var useYn: String = "Y",

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
