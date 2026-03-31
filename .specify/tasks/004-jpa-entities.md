# Task 004: JPA 엔티티 클래스 생성 (8개)

- **Phase**: 1-4
- **Status**: pending
- **Priority**: critical
- **Depends on**: 003
- **Blocks**: 005, 006

## 목표

DB 테이블과 1:1 매핑되는 JPA 엔티티 8개를 생성한다.

## 작업 내용

### 패키지: `com.example.appium.entity`

| 파일 | 테이블 | 관계 |
|------|--------|------|
| SuiteEntity.kt | AT_SU_INFO | @OneToMany → ScenarioEntity |
| ScenarioEntity.kt | AT_SC_INFO | @ManyToOne → Suite, @OneToMany → Job |
| JobEntity.kt | AT_JOB_INFO | @ManyToOne → Scenario, @OneToMany → Step |
| StepEntity.kt | AT_STEP | @ManyToOne → Job |
| TestResultEntity.kt | AT_TEST_RESULT | @OneToMany → StepResult, ExecLog |
| StepResultEntity.kt | AT_STEP_RESULT | @ManyToOne → TestResult |
| DeviceEntity.kt | AT_DEVICE_INFO | 독립 (FK 없음) |
| ExecLogEntity.kt | AT_EXEC_LOG | @ManyToOne → TestResult |

### 엔티티 규칙

1. `@Table(name = "AT_SU_INFO")` 형태로 테이블명 매핑
2. `@Id @Column(name = "SU_ID")` 형태로 PK 매핑
3. ID는 `String` 타입 (포맷 ID: SU000001)
4. `@Column(name = "...")` 으로 모든 컬럼 명시적 매핑
5. JPA 요구사항: 기본 생성자 필요 → `kotlin("plugin.jpa")` 가 자동 처리
6. `@OneToMany`에 `cascade = [CascadeType.ALL]`, `orphanRemoval = true`
7. `fetch = FetchType.LAZY` 기본 (N+1 방지)

### SuiteEntity 예시

```kotlin
@Entity
@Table(name = "AT_SU_INFO")
class SuiteEntity(
    @Id
    @Column(name = "SU_ID")
    val suId: String,

    @Column(name = "SU_NAME", nullable = false)
    var suName: String,

    @Column(name = "DESCRIPTION")
    var description: String = "",

    @Column(name = "APP_PACKAGE")
    var appPackage: String = "",

    @Column(name = "APP_ACTIVITY")
    var appActivity: String = "",

    @Column(name = "BUNDLE_ID")
    var bundleId: String = "",

    @Column(name = "PLATFORM")
    var platform: String = "IOS",

    @Column(name = "CREATED_AT")
    val createdAt: Instant = Instant.now(),

    @Column(name = "UPDATED_AT")
    var updatedAt: Instant = Instant.now(),

    @Column(name = "CREATED_BY", nullable = false)
    val createdBy: String,

    @Column(name = "UPDATED_BY")
    var updatedBy: String? = null,

    @OneToMany(mappedBy = "suite", cascade = [CascadeType.ALL], orphanRemoval = true)
    val scenarios: MutableList<ScenarioEntity> = mutableListOf()
)
```

## 주의사항

- JPA 엔티티는 `var` 사용 불가피 (Hibernate 프록시). 서비스 계층에서 불변 모델로 변환
- `@OneToMany` 양방향 관계에서 연관관계 편의 메서드는 필요 시만 추가
- `toString()` 에서 순환참조 주의 — 연관 엔티티 제외

## 검증

```bash
./gradlew server:compileKotlin
# 컴파일 성공 확인

# 서버 기동 시 Hibernate validate 통과 (엔티티 ↔ 테이블 매핑 일치)
```
