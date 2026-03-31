# Task 007: ScriptService DB 연동 리팩토링

- **Phase**: 1-7 + 2
- **Status**: pending
- **Priority**: critical
- **Depends on**: 005, 006, 008
- **Blocks**: 009, 010

## 목표

ScriptService의 인메모리 저장소(ConcurrentHashMap)를 JPA Repository 호출로 교체한다.
동시에 `createdBy`/`updatedBy` 필드를 추가한다.

## 변경 대상

### 파일: `server/src/main/kotlin/com/example/appium/service/ScriptService.kt`

### 제거

```kotlin
// 제거
private val suites = ConcurrentHashMap<String, TestSuite>()
```

### 주입

```kotlin
@Service
class ScriptService(
    private val suiteRepository: SuiteRepository,
    private val scenarioRepository: ScenarioRepository,
    private val jobRepository: JobRepository,
    private val stepRepository: StepRepository,
    private val idGenerator: IdGenerator
)
```

### 메서드 변환 개요

| 기존 메서드 | 변환 내용 |
|-------------|-----------|
| findAllSuites() | suiteRepository.findAllByOrderByCreatedAtDesc() → 모델 변환 |
| findSuiteById(id) | suiteRepository.findById(id) → 모델 변환 |
| createSuite(request) | IdGenerator로 ID 생성 → Entity 생성 → save → 모델 반환 |
| updateSuite(id, request) | findById → 필드 업데이트 → save → 모델 반환 |
| deleteSuite(id) | suiteRepository.deleteById(id) (CASCADE로 하위 삭제) |
| addScenario(suiteId, request) | IdGenerator → ScenarioEntity 생성 → save |
| addJob(suiteId, scenarioId, request) | IdGenerator → JobEntity 생성 → save |
| addStep(..., request) | IdGenerator → StepEntity 생성 → save |
| updateStep(...) | findById → 필드 업데이트 → save |
| deleteStep(...) | stepRepository.deleteById(stepId) |

### Entity ↔ Model 변환

별도 확장함수 또는 매퍼로 변환:
```kotlin
// Entity → Model
fun SuiteEntity.toModel(): TestSuite = TestSuite(
    id = suId,
    name = suName,
    description = description,
    // ... 나머지 필드
    scenarios = scenarios.map { it.toModel() }
)

// 기존 API 응답 형식(TestSuite 모델) 유지로 프론트엔드 호환성 보장
```

## 주의사항

- 기존 API 응답 형식을 유지하여 프론트엔드 변경 최소화
- `@Transactional` 적용 (쓰기 메서드)
- Suite 조회 시 하위 Scenario → Job → Step을 함께 로드 (N+1 주의)
  - `@EntityGraph` 또는 fetch join 사용 검토

## 검증

```bash
# 1. Suite CRUD 전체 플로우
curl -X POST .../suites -d '{"name":"테스트","createdBy":"dev@nicevan.co.kr"}'
curl .../suites
curl .../suites/SU000001
curl -X PUT .../suites/SU000001 -d '{"name":"수정됨"}'
curl -X DELETE .../suites/SU000001

# 2. Scenario, Job, Step 추가/수정/삭제
# 3. DB에 데이터가 실제 저장되는지 psql로 확인
```
