package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_PLAN_GROUP")
class PlanGroupEntity(
    @Id
    @Column(name = "PLAN_GROUP_ID", length = 30)
    val planGroupId: String,

    @Column(name = "PLAN_GROUP_NAME", length = 50)
    var planGroupName: String? = null,

    @Column(name = "PLAN_COUNT")
    var planCount: Int? = null,

    @Column(name = "PLAN_GROUP_DESC", length = 300)
    var planGroupDesc: String? = null,

    @Column(name = "CREATED_BY", length = 8)
    var createdBy: String? = null,

    @Column(name = "CREATED_AT")
    var createdAt: Instant? = Instant.now(),

    @Column(name = "UPDATED_BY", length = 8)
    var updatedBy: String? = null,

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant? = null
)
