package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_USER_INFO")
class UserEntity(
    @Id
    @Column(name = "USER_ID", length = 20)
    val userId: String,

    @Column(name = "USER_NAME", nullable = false, length = 30)
    var userName: String,

    @Column(name = "USER_KEY", nullable = false, length = 8)
    var userKey: String,

    @Column(name = "AUTH_TOKEN", length = 6)
    var authToken: String? = null,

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
