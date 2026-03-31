package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_SU_INFO")
class SuiteEntity(
    @Id
    @Column(name = "SU_ID")
    val suId: String,

    @Column(name = "SU_NAME", nullable = false)
    var suName: String,

    @Column(name = "DESCRIPTION")
    var description: String = "",

    @Column(name = "APP_PACKAGE")
    var appPackage: String = "",

    @Column(name = "APP_ACTIVITY")
    var appActivity: String = "",

    @Column(name = "BUNDLE_ID")
    var bundleId: String = "",

    @Column(name = "PLATFORM")
    var platform: String = "IOS",

    @Column(name = "CREATED_AT")
    val createdAt: Instant = Instant.now(),

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant = Instant.now(),

    @Column(name = "CREATED_BY", nullable = false)
    val createdBy: String,

    @Column(name = "UPDATED_BY")
    var updatedBy: String? = null,

    @OneToMany(mappedBy = "suite", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    val scenarios: MutableList<ScenarioEntity> = mutableListOf()
)
