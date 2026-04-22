package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_JOB_INFO")
class JobEntity(
    @Id
    @Column(name = "JOB_ID", length = 30)
    val jobId: String,

    @Column(name = "JOB_NAME", length = 50)
    var jobName: String? = null,

    @Column(name = "SC_ID", nullable = false, length = 30)
    var scId: String,

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
