# Task 001: Gradle 의존성 추가 (JPA, PostgreSQL, Flyway)

- **Phase**: 1-1
- **Status**: pending
- **Priority**: critical
- **Depends on**: -
- **Blocks**: 002, 003, 004, 005, 006

## 목표

`server/build.gradle.kts`에 DB 관련 의존성을 추가한다.

## 작업 내용

### 파일: `server/build.gradle.kts`

`kotlin("plugin.jpa")` 플러그인 추가:
```kotlin
plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    kotlin("plugin.jpa") version "1.9.25"       // 추가
    id("org.springframework.boot") version "3.5.0"
    id("io.spring.dependency-management") version "1.1.7"
}
```

dependencies 블록에 추가:
```kotlin
implementation("org.springframework.boot:spring-boot-starter-data-jpa")
implementation("org.flywaydb:flyway-core")
implementation("org.flywaydb:flyway-database-postgresql")
runtimeOnly("org.postgresql:postgresql")
```

## 검증

```bash
./gradlew server:dependencies | grep -E "jpa|flyway|postgresql"
```

위 3개 의존성이 모두 출력되면 성공.
