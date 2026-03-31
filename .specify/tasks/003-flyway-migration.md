# Task 003: Flyway 마이그레이션 스크립트 (V1__init_schema.sql)

- **Phase**: 1-3
- **Status**: pending
- **Priority**: critical
- **Depends on**: 001, 002
- **Blocks**: 004, 005, 006

## 목표

spec.md 섹션 4의 DB 스키마를 Flyway SQL 마이그레이션으로 작성한다.
8개 테이블 + 6개 시퀀스 + 9개 인덱스.

## 작업 내용

### 파일: `server/src/main/resources/db/migration/V1__init_schema.sql`

생성할 테이블:

| 테이블 | 용도 | PK |
|--------|------|----|
| AT_SU_INFO | Suite 원장 | SU_ID (SU000001) |
| AT_SC_INFO | Scenario 원장 | SC_ID (SC000001) |
| AT_JOB_INFO | Job 원장 | JOB_ID (JB000001) |
| AT_STEP | Step 원장 | STEP_ID (ST000001) |
| AT_TEST_RESULT | 실행결과 | RESULT_ID (RS000001) |
| AT_STEP_RESULT | Step별 실행상세 | STEP_RESULT_ID |
| AT_DEVICE_INFO | 기기 관리 | DEVICE_ID (DV000001) |
| AT_EXEC_LOG | 실행 로그 | LOG_ID |

컬럼 상세는 spec.md 섹션 4-1 ~ 4-8 참조.

### 필수 포함 사항

1. 모든 원장 테이블에 `UPDATED_AT`, `UPDATED_BY` 컬럼 포함
2. AT_STEP에 `STEP_EXPECTED`, `STEP_DESCRIPTION` 컬럼 포함
3. FK 제약 조건: `ON DELETE CASCADE` (Suite → Scenario → Job → Step)
4. 시퀀스: SEQ_SU, SEQ_SC, SEQ_JB, SEQ_ST, SEQ_RESULT, SEQ_DEVICE
5. 인덱스: spec.md 섹션 4-10의 9개 인덱스 전부
6. AT_DEVICE_INFO.UDID에 UNIQUE 제약

## 검증

```bash
# 서버 기동 후
psql -d appium_test -c "\dt AT_*"
# → 8개 테이블 출력

psql -d appium_test -c "\di IDX_*"
# → 9개 인덱스 출력

psql -d appium_test -c "SELECT nextval('SEQ_SU')"
# → 1 출력
```
