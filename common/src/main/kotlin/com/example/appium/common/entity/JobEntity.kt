package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_JOB_INFO")
class JobEntity(
    @Id
    @Column(name = "JOB_ID")
    val jobId: String,

    @Column(name = "JOB_NAME", nullable = false)
    var jobName: String,

    @Column(name = "SORT_ORDER")
    var sortOrder: Int = 0,

    @Column(name = "SC_ID", insertable = false, updatable = false)
    val scId: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SC_ID", nullable = false)
    var scenario: ScenarioEntity? = null,

    @Column(name = "CREATED_AT")
    val createdAt: Instant = Instant.now(),

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant = Instant.now(),

    @Column(name = "CREATED_BY", nullable = false)
    val createdBy: String,

    @Column(name = "UPDATED_BY")
    var updatedBy: String? = null,

    @OneToMany(mappedBy = "job", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    val steps: MutableList<StepEntity> = mutableListOf()
)
