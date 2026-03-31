# Task 014: 전체 빌드 검증 + 통합 테스트

- **Phase**: 검증
- **Status**: pending
- **Priority**: critical
- **Depends on**: 012, 013
- **Blocks**: 015, 016, 017, 018

## 목표

Phase 1~3 완료 후 전체 시스템이 정상 동작하는지 검증한다.

## 검증 체크리스트

### 빌드

- [ ] `./gradlew clean build` 성공 (0 errors)
- [ ] `./gradlew :common:compileKotlin` 성공
- [ ] `./gradlew :script-management:bootJar` 성공
- [ ] `./gradlew :script-control:bootJar` 성공

### DB 마이그레이션

- [ ] 서버 기동 시 Flyway 마이그레이션 성공 로그
- [ ] `psql -d appium_test -c "\dt AT_*"` → 8개 테이블
- [ ] `psql -d appium_test -c "\di IDX_*"` → 9개 인덱스
- [ ] `psql -d appium_test -c "SELECT nextval('SEQ_SU')"` → 정상

### 스크립트 관리 API (port 9109)

- [ ] `POST /api/v1/scripts/suites` → Suite 생성 (SU000001 형식 ID)
- [ ] `GET /api/v1/scripts/suites` → Suite 목록
- [ ] `GET /api/v1/scripts/suites/{id}` → Suite 상세 (하위 계층 포함)
- [ ] `PUT /api/v1/scripts/suites/{id}` → Suite 수정 (updatedBy 기록)
- [ ] `POST .../scenarios` → Scenario 추가
- [ ] `POST .../jobs` → Job 추가
- [ ] `POST .../steps` → Step 추가
- [ ] `PUT .../steps/{id}` → Step 수정
- [ ] `DELETE .../steps/{id}` → Step 삭제
- [ ] `DELETE /api/v1/scripts/suites/{id}` → Suite 삭제 (CASCADE)
- [ ] `createdBy` 필드 누락 시 400 에러

### 스크립트 제어 API (port 9119)

- [ ] `POST /api/v1/execution/run` → 실행 시작 (RS000001 형식 ID)
- [ ] `GET /api/v1/execution/results` → 결과 목록
- [ ] `GET /api/v1/execution/results/{id}` → 결과 상세
- [ ] `POST /api/v1/execution/stop/{id}` → 실행 중지
- [ ] AT_TEST_RESULT에 결과 저장 확인
- [ ] AT_STEP_RESULT에 Step별 상세 저장 확인
- [ ] `executedBy` 기록 확인

### 웹 UI

- [ ] `http://localhost:9109` → 대시보드 표시
- [ ] Suite 목록 표시
- [ ] Suite 생성/수정/삭제 동작

### DB 데이터 정합성

- [ ] Suite 삭제 시 하위 Scenario, Job, Step 함께 삭제 (CASCADE)
- [ ] 서버 재기동 후 데이터 유지 (영속화 확인)
- [ ] ID 시퀀스 재기동 후 연속 (중복 없음)
