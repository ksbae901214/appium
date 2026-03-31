# Task 005: Spring Data JPA Repository 생성 (8개)

- **Phase**: 1-5
- **Status**: pending
- **Priority**: critical
- **Depends on**: 004
- **Blocks**: 006, 007

## 목표

각 엔티티에 대한 JpaRepository 인터페이스 8개를 생성한다.

## 작업 내용

### 패키지: `com.example.appium.repository`

| 파일 | 엔티티 | 주요 쿼리 메서드 |
|------|--------|-----------------|
| SuiteRepository.kt | SuiteEntity | findAllByOrderByCreatedAtDesc() |
| ScenarioRepository.kt | ScenarioEntity | findBySuIdOrderBySortOrder(suId) |
| JobRepository.kt | JobEntity | findByScIdOrderBySortOrder(scId) |
| StepRepository.kt | StepEntity | findByJobIdOrderBySortOrder(jobId) |
| TestResultRepository.kt | TestResultEntity | findAllByOrderByExecStartTimeDesc(), findBySuId(suId) |
| StepResultRepository.kt | StepResultEntity | findByResultIdOrderByExecOrder(resultId) |
| DeviceRepository.kt | DeviceEntity | findByStatus(status), findByUdid(udid) |
| ExecLogRepository.kt | ExecLogEntity | findByResultIdOrderByCreatedAt(resultId) |

### Repository 규칙

1. `JpaRepository<Entity, String>` 상속 (PK 타입 String)
2. Spring Data 네이밍 컨벤션으로 쿼리 자동 생성
3. 복잡한 쿼리는 `@Query` 어노테이션 사용
4. 삭제 관련: `deleteByScId()` 등 cascade 대신 명시적 삭제 메서드도 준비

### 추가 쿼리 (통계용)

```kotlin
interface TestResultRepository : JpaRepository<TestResultEntity, String> {
    // 기본 조회
    fun findAllByOrderByExecStartTimeDesc(): List<TestResultEntity>
    fun findBySuId(suId: String): List<TestResultEntity>

    // 통계용
    @Query("SELECT COUNT(r) FROM TestResultEntity r WHERE r.execDate = :date")
    fun countByExecDate(@Param("date") date: LocalDate): Long

    @Query("SELECT COUNT(r) FROM TestResultEntity r WHERE r.execDate = :date AND r.resultStatus = :status")
    fun countByExecDateAndStatus(@Param("date") date: LocalDate, @Param("status") status: String): Long
}
```

## 검증

```bash
./gradlew server:compileKotlin
# 컴파일 성공

# 서버 기동 시 Repository 빈 등록 로그 확인
```
