# Task 011: 멀티모듈 구조 생성 (common, script-management, script-control)

- **Phase**: 3-1 ~ 3-3
- **Status**: pending
- **Priority**: high
- **Depends on**: 007, 009, 010
- **Blocks**: 012, 013

## 목표

기존 단일 `server/` 모듈을 3개 모듈(common, script-management, script-control)로 분리한다.

## 작업 내용

### 1. settings.gradle.kts 변경

```kotlin
rootProject.name = "appium-local"

include("common")
include("script-management")
include("script-control")
include("appium-tests")
```

`server` 모듈 include 제거.

### 2. 루트 build.gradle.kts 변경

```kotlin
plugins {
    kotlin("jvm") version "1.9.25" apply false
    kotlin("plugin.spring") version "1.9.25" apply false
    kotlin("plugin.jpa") version "1.9.25" apply false
    id("org.springframework.boot") version "3.5.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    group = "com.example.appium"
    version = "0.0.1-SNAPSHOT"

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(17)
        }
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
```

### 3. common/build.gradle.kts

```kotlin
plugins {
    kotlin("plugin.spring")
    kotlin("plugin.jpa")
    id("io.spring.dependency-management")
}

// 라이브러리 모듈: bootJar 없음
tasks.getByName("bootJar") { enabled = false }  // bootJar 태스크 없으므로 불필요할 수 있음
tasks.getByName<Jar>("jar") { enabled = true }

dependencies {
    api("org.springframework.boot:spring-boot-starter-data-jpa")
    api("org.springframework.boot:spring-boot-starter-validation")
    api("com.fasterxml.jackson.module:jackson-module-kotlin")
    api("org.jetbrains.kotlin:kotlin-reflect")
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
```

### 4. script-management/build.gradle.kts

```kotlin
plugins {
    kotlin("plugin.spring")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":common"))
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
```

### 5. script-control/build.gradle.kts

```kotlin
plugins {
    kotlin("plugin.spring")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":common"))
    implementation("org.springframework.boot:spring-boot-starter-web")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
```

### 6. 디렉토리 생성

```bash
mkdir -p common/src/main/kotlin/com/example/appium/common/{entity,repository,model,dto,util}
mkdir -p common/src/main/resources
mkdir -p script-management/src/main/{kotlin/com/example/appium/management/{config,controller,service},resources/static,resources/db/migration}
mkdir -p script-control/src/main/{kotlin/com/example/appium/control/{config,controller,service},resources}
```

## 검증

```bash
./gradlew projects
# → 4개 서브프로젝트 출력: common, script-management, script-control, appium-tests

./gradlew :common:compileKotlin
./gradlew :script-management:compileKotlin
./gradlew :script-control:compileKotlin
```
