# APP 테스트 자동화 서비스 - 진행 현황

## 상태: Phase 1~3 완료, Phase 4~6 미착수

## 완료된 작업

### Phase 1: PostgreSQL DB 연동 + 스키마 (완료)
- `server/build.gradle.kts` - JPA, PostgreSQL, Flyway 의존성 추가
- `application.yml` - PostgreSQL + HikariCP 설정 (PPT 스펙 준수)
- `V1__init_schema.sql` - 8개 테이블 + 6개 시퀀스 + 9개 인덱스
- JPA 엔티티 8개 (SuiteEntity ~ ExecLogEntity)
- Repository 8개 (SuiteRepository ~ ExecLogRepository)
- `IdGenerator` - SU000001 포맷 시퀀스 기반 ID 생성
- ScriptService - ConcurrentHashMap → JPA Repository 전환
- ExecutionService - DB 저장 + AT_STEP_RESULT 기록

### Phase 2: 사용자/생성자 추적 (완료)
- 모든 DTO에 createdBy/updatedBy/executedBy 필드 추가
- 모든 모델에 생성자/수정자 필드 추가
- StepType enum (ACTION/ASSERT/MANUAL), TestStatus에 WAITING_MANUAL 추가

### Phase 3: 서버 분리 (완료)
- `settings.gradle.kts` - common, script-management, script-control, appium-tests
- `common/` - 공유 라이브러리 (entity, repository, dto, model, util, service)
- `script-management/` - 스크립트 관리 서버 (port 9109, Flyway 실행)
- `script-control/` - 스크립트 제어 서버 (port 9119)
- 웹 UI에서 execution API는 CONTROL_API(9119) 호출
- 실행 스크립트: start-management.sh, start-control.sh, start-all.sh

### Phase 3.5: 시나리오 확장 + 문서화 (완료)
- 결제 시나리오 4개: 리더기(1K), 리더기(54K 서명), 현금영수증(1K), 카메라결제(1K)
- 영수증 시나리오 2개: SMS 재발행, 이메일 재발행
- 현금영수증 고객구분번호 수동 입력(8초 대기)으로 변경
- 개발 현황 문서 작성: `docs/development-status.md`
- GitHub 레포 등록: ksbae901214/appium (private)

## 풀테스트 결과: 19/19 PASS (2026-03-27)
- 서버 기동, Flyway, Suite CRUD, Scenario/Job/Step 계층, CASCADE DELETE 등 전항목 통과

## 다음 작업 (Phase 4~6)

상세 태스크: `.specify/tasks/` 참조

### Phase 4: Manual Step (Task 015)
- ExecutionService에서 step.stepType == "manual" 분기
- WAITING_MANUAL 상태 + CountDownLatch 대기 + 타임아웃 300초
- `/api/v1/execution/manual-complete/{resultId}` API
- 웹 UI에 "수동 확인 완료" 버튼

### Phase 5: Android 지원 (Task 016)
- AppiumService에 Android 세션 생성 (UiAutomator2)
- 플랫폼별 요소 탐색 전략 분리

### Phase 6: 추가 기능 (Task 017~020)
- 기기 관리 API (AT_DEVICE_INFO CRUD)
- 스크린샷 캡처 (Appium screenshot → AT_STEP_RESULT.SCREENSHOT_PATH)
- 실행 통계 대시보드 (일별/주별 추이)
- 스크립트 복제 (Suite/Scenario deep copy)

## 주요 명령어

```bash
# 서버 실행
./gradlew :script-management:bootRun   # 관리서버 9109
./gradlew :script-control:bootRun      # 제어서버 9119
./scripts/start-all.sh                 # 둘 다 + Appium

# 빌드
./gradlew :common:compileKotlin
./gradlew :script-management:compileKotlin
./gradlew :script-control:compileKotlin

# DB 확인
/opt/homebrew/opt/postgresql@16/bin/psql -U kyusik -d appium_test -c "\dt AT_*"
```
