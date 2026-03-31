package com.example.appium.config

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

@Component
@Profile("sample")
class SampleDataInitializer : CommandLineRunner {

    override fun run(vararg args: String?) {
        // 샘플 데이터는 DB 마이그레이션(V2__seed_sample_data.sql)으로 대체
        // --spring.profiles.active=sample 프로필 활성화 시에만 실행
        println("=== Sample profile active - use V2 migration for seed data ===")
    }
}
