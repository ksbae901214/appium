package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_PLAN_STATUS")
class PlanStatusEntity(
    @Id
    @Column(name = "PLAN_ID", length = 30)
    val planId: String,

    @Column(name = "PLAN_GROUP_ID", length = 30)
    var planGroupId: String? = null,

    @Column(name = "SC_ID", length = 30)
    var scId: String? = null,

    @Column(name = "PLAN_GROUP_DESC", length = 300)
    var planGroupDesc: String? = null,

    @Column(name = "APP_ID", length = 20)
    var appId: String? = null,

    @Column(name = "DEVICE_ID", length = 10)
    var deviceId: String? = null,

    @Column(name = "JOB_ID", length = 30)
    var jobId: String? = null,

    // init / testing / done
    @Column(name = "PLAN_STATUS", length = 10)
    var planStatus: String = "init",

    // S: 성공 / F: 실패
    @Column(name = "PLAN_RESULT", length = 1)
    var planResult: String? = null,

    @Column(name = "FAIL_LAST_STEP", length = 30)
    var failLastStep: String? = null,

    @Column(name = "EXE_DATE", length = 6)
    var exeDate: String? = null,

    @Column(name = "EXE_START_TIME", length = 6)
    var exeStartTime: String? = null,

    @Column(name = "EXE_END_TIME", length = 6)
    var exeEndTime: String? = null,

    @Column(name = "PLAN_BY", length = 8)
    var planBy: String? = null,

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
