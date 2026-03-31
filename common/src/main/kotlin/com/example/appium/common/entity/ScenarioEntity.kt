package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_SC_INFO")
class ScenarioEntity(
    @Id
    @Column(name = "SC_ID")
    val scId: String,

    @Column(name = "SC_NAME", nullable = false)
    var scName: String,

    @Column(name = "DESCRIPTION")
    var description: String = "",

    @Column(name = "PLATFORM")
    var platform: String = "IOS",

    @Column(name = "SORT_ORDER")
    var sortOrder: Int = 0,

    @Column(name = "SU_ID", insertable = false, updatable = false)
    val suId: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SU_ID", nullable = false)
    var suite: SuiteEntity? = null,

    @Column(name = "CREATED_AT")
    val createdAt: Instant = Instant.now(),

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant = Instant.now(),

    @Column(name = "CREATED_BY", nullable = false)
    val createdBy: String,

    @Column(name = "UPDATED_BY")
    var updatedBy: String? = null,

    @OneToMany(mappedBy = "scenario", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    val jobs: MutableList<JobEntity> = mutableListOf()
)
