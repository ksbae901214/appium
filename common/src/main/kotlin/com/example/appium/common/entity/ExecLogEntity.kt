package com.example.appium.common.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "AT_EXEC_LOG")
class ExecLogEntity(
    @Id
    @Column(name = "LOG_ID")
    val logId: String,

    @Column(name = "RESULT_ID", insertable = false, updatable = false)
    val resultId: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RESULT_ID", nullable = false)
    var testResult: TestResultEntity? = null,

    @Column(name = "LOG_LEVEL")
    var logLevel: String = "INFO",

    @Column(name = "LOG_MESSAGE")
    var logMessage: String = "",

    @Column(name = "CREATED_AT")
    val createdAt: Instant = Instant.now()
)
