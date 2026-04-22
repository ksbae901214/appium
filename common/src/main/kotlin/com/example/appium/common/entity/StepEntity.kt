package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_STEP_INFO")
class StepEntity(
    @Id
    @Column(name = "STEP_ID", length = 30)
    val stepId: String,

    @Column(name = "STEP_NAME", length = 50)
    var stepName: String? = null,

    @Column(name = "JOB_ID", nullable = false, length = 30)
    var jobId: String,

    // TAP / INPUT / MANUAL / CHECK
    @Column(name = "STEP_TYPE", length = 20)
    var stepType: String? = null,

    @Column(name = "LOCATOR_ID", length = 30)
    var locatorId: String? = null,

    @Column(name = "INPUT_VALUE", length = 30)
    var inputValue: String? = null,

    @Column(name = "STEP_SEQ")
    var stepSeq: Int? = null,

    @Column(name = "STEP_DESC", length = 300)
    var stepDesc: String? = null,

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
