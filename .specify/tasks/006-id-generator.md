# Task 006: 포맷 ID 생성 유틸 (IdGenerator)

- **Phase**: 1-6
- **Status**: pending
- **Priority**: critical
- **Depends on**: 003, 005
- **Blocks**: 007

## 목표

DB 시퀀스 기반으로 `SU000001`, `SC000001` 등 포맷 ID를 생성하는 유틸 컴포넌트를 만든다.

## 작업 내용

### 파일: `server/src/main/kotlin/com/example/appium/util/IdGenerator.kt`

```kotlin
@Component
class IdGenerator(private val jdbcTemplate: JdbcTemplate) {

    fun nextSuiteId(): String = format("SU", "SEQ_SU")
    fun nextScenarioId(): String = format("SC", "SEQ_SC")
    fun nextJobId(): String = format("JB", "SEQ_JB")
    fun nextStepId(): String = format("ST", "SEQ_ST")
    fun nextResultId(): String = format("RS", "SEQ_RESULT")
    fun nextDeviceId(): String = format("DV", "SEQ_DEVICE")

    private fun format(prefix: String, seqName: String): String {
        val nextVal = jdbcTemplate.queryForObject(
            "SELECT nextval('$seqName')", Long::class.java
        ) ?: 1L
        return "$prefix${nextVal.toString().padStart(6, '0')}"
    }
}
```

## ID 채번 규칙 (spec.md 섹션 4-9)

| 대상 | 접두어 | 시퀀스 | 예시 |
|------|--------|--------|------|
| Suite | SU | SEQ_SU | SU000001 |
| Scenario | SC | SEQ_SC | SC000001 |
| Job | JB | SEQ_JB | JB000001 |
| Step | ST | SEQ_ST | ST000001 |
| Result | RS | SEQ_RESULT | RS000001 |
| Device | DV | SEQ_DEVICE | DV000001 |

## 검증

```bash
# 서버 기동 후 Suite 생성 API 호출
curl -X POST http://localhost:9090/api/v1/scripts/suites \
  -H "Content-Type: application/json" \
  -d '{"name":"test","createdBy":"dev@nicevan.co.kr"}'

# 응답의 id가 "SU000001" 형식인지 확인
# 두 번째 생성 시 "SU000002"
```
