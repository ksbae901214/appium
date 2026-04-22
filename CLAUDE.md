# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

# APP 테스트 자동화 서비스

NICE정보통신 APP(AppPOS 등) Appium 기반 테스트 자동화. PPT 기획서 ver 1.4 기반.

## 기술 스택

Kotlin 1.9.25 / Spring Boot 3.5.0 / PostgreSQL 16 / JPA + Flyway / Gradle 멀티모듈 / JDK 17

## 모듈 구조 (settings.gradle.kts)

| 모듈 | 포트 | 역할 |
|------|------|------|
| common | - | 엔티티 8 / 리포지토리 8 / DTO / ScriptQueryService (모듈 간 공유) |
| script-management | 9109 | 웹 UI(`static/index.html`) + 스크립트 CRUD + **Flyway 실행 주체** |
| script-control | 9119 | 테스트 실행/중지 + Appium 연동 (AppiumService, ExecutionService) |
| appium-tests | - | Appium 9.3 + Selenium 4.27 + JUnit5 E2E 테스트 |
| server | - | **레거시 — settings.gradle.kts에서 제외됨** (수정 금지) |

두 부팅 모듈 모두 `jpa.ddl-auto=validate`. 스키마는 반드시 관리서버 Flyway로만 변경 — control은 `flyway.enabled=false`.

## 공통 명령

```bash
brew services start postgresql@16
./scripts/start-all.sh                       # Appium(4723) + 관리(9109) + 제어(9119) 일괄 기동, 로그는 /tmp/{appium,script-management,script-control}.log
./gradlew :script-management:bootRun         # 관리서버만
./gradlew :script-control:bootRun            # 제어서버만
./gradlew :script-management:test            # 모듈 단위 테스트
./gradlew :appium-tests:test -Dappium.url=http://localhost:4723 -Dserver.url=http://localhost:9109   # E2E
./gradlew build                              # 전체 빌드
```

헬스체크: `GET /api/health` → `UP` (양 서버 모두).

## DB: appium_test (localhost:5432)

- 환경변수: `DB_USERNAME`(기본:kyusik), `DB_PASSWORD`(기본:빈값), `APPIUM_UDID`
- 8 테이블: AT_SU_INFO, AT_SC_INFO, AT_JOB_INFO, AT_STEP, AT_TEST_RESULT, AT_STEP_RESULT, AT_DEVICE_INFO, AT_EXEC_LOG
- 엔티티/리포지토리는 `common` 모듈 한 곳에만. 스키마 변경 시 `script-management/src/main/resources/db/migration/V*.sql` 추가.

## 시나리오 등록

```bash
bash scripts/register-payment-scenarios.sh    # 결제 4개 (리더기1K/54K, 현금영수증, 카메라결제)
bash scripts/register-receipt-scenarios.sh    # 영수증 2개 (SMS, 이메일)
bash scripts/install-app-simulator.sh         # IPA → iOS 시뮬레이터 설치 (기본 AppPOS)
```

## 아키텍처 포인트

- **관리 ↔ 제어 분리**: 관리서버는 DB 읽기/쓰기와 UI만. 실제 Appium 세션과 실행 루프는 제어서버(`control.service.ExecutionService`)가 담당하며 같은 DB에 결과를 기록.
- **하나의 공유 서비스**: `common.service.ScriptQueryService`는 두 부팅 모듈이 모두 주입하여 쓰는 read-side. 새 조회 로직은 여기서 재사용 가능한지 먼저 확인.
- **Controller 레이아웃**: management = ScriptController / ResultController / HealthController. control = ExecutionController / DeviceController / HealthController. 역할이 겹치면 관리 측은 CRUD·조회, 제어 측은 실행·디바이스 상태로 분리.

## 구현 상태

- Phase 1~3 완료: DB연동, 멀티모듈, 웹UI, 시나리오 등록/실행
- Phase 4~6 미착수: Manual Step, Android, 기기관리, 스크린샷, 통계, 복제

## 상세 문서

- 개발 현황: `docs/development-status.md`
- 제품 명세: `.specify/spec.md`
- 구현 계획: `.specify/plan.md` / 태스크: `.specify/tasks/`
- Gap 분석: `docs/gap-analysis-v1.4.md`
- 기획서 PPT: `~/Downloads/00.APP테스트자동화 서비스 프로젝트_ver1.4_260327.pptx`
