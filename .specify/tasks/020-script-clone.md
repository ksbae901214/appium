# Task 020: 스크립트 복제 기능 (Suite/Scenario)

- **Phase**: 6
- **Status**: pending
- **Priority**: medium
- **Depends on**: 014
- **Blocks**: -

## 목표

기존 Suite 또는 Scenario를 deep copy하여 새로운 스크립트를 생성한다.

## 작업 내용

### 1. ScriptService에 복제 메서드 추가

```kotlin
fun cloneSuite(suiteId: String, newName: String, createdBy: String): TestSuite?
fun cloneScenario(suiteId: String, scenarioId: String, newName: String, createdBy: String): TestSuite?
```

로직:
1. 원본 Suite 전체 조회 (Scenario → Job → Step 포함)
2. 새 ID 채번 (SU000002, SC000002, ...)
3. 모든 하위 엔티티를 새 ID로 복사
4. 새 Suite명, createdBy 설정
5. DB 저장

### 2. API

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/scripts/suites/{id}/clone | Suite 복제 |
| POST | /api/v1/scripts/suites/{suiteId}/scenarios/{scenarioId}/clone | Scenario 복제 |

Request body:
```json
{ "name": "복제된 Suite", "createdBy": "dev@nicevan.co.kr" }
```

## 검증

- Suite 복제 시 새 ID로 전체 계층 복사 확인
- 원본과 복제본이 독립적 (한쪽 수정이 다른쪽에 영향 없음)
