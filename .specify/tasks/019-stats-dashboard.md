# Task 019: 실행 통계 대시보드

- **Phase**: 6
- **Status**: pending
- **Priority**: medium
- **Depends on**: 014
- **Blocks**: -

## 목표

일별/주별 테스트 실행 통계와 성공/실패 추이를 대시보드에 표시한다.

## 작업 내용

### 1. StatsService (script-management)

```kotlin
@Service
class StatsService(private val testResultRepository: TestResultRepository) {

    fun dailyStats(days: Int = 7): List<DailyStat>
    fun suiteStats(): List<SuiteStat>
    fun overallStats(): OverallStat
}

data class DailyStat(val date: LocalDate, val total: Int, val passed: Int, val failed: Int)
data class SuiteStat(val suiteId: String, val suiteName: String, val totalRuns: Int, val passRate: Double)
data class OverallStat(val totalSuites: Int, val totalRuns: Int, val passRate: Double)
```

### 2. StatsController

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/stats/overview | 전체 통계 |
| GET | /api/v1/stats/daily?days=7 | 일별 통계 |
| GET | /api/v1/stats/suites | Suite별 통계 |

### 3. 웹 UI 대시보드 보강

- 기존 stat-card 3개 → DB 기반 실시간 데이터
- 일별 실행 추이 차트 (canvas 또는 간단한 bar chart)
- Suite별 성공률 목록

## 검증

- /api/v1/stats/overview 응답에 실제 DB 집계 값
- 대시보드에 통계 수치 표시
