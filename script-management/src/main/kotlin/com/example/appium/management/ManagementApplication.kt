package com.example.appium.management

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication(scanBasePackages = ["com.example.appium"])
@EntityScan(basePackages = ["com.example.appium.common.entity"])
@EnableJpaRepositories(basePackages = ["com.example.appium.common.repository"])
class ManagementApplication

fun main(args: Array<String>) {
    runApplication<ManagementApplication>(*args)
}
