# APP 테스트 자동화 서비스

NICE정보통신 APP(AppPOS 등) Appium 기반 테스트 자동화. PPT 기획서 ver 1.4 기반.

## 기술 스택

Kotlin 1.9.25 / Spring Boot 3.5.0 / PostgreSQL 16 / JPA + Flyway / Gradle 멀티모듈 / JDK 17

## 모듈 구조

| 모듈 | 포트 | 역할 |
|------|------|------|
| common | - | 공유 라이브러리 (엔티티 8개, 리포지토리 8개, DTO, 유틸) |
| script-management | 9109 | 웹 UI + 스크립트 CRUD + Flyway |
| script-control | 9119 | 테스트 실행/중지 + Appium 연동 |
| server | - | 레거시 (settings.gradle.kts에서 제외됨) |

## 서버 실행

```bash
brew services start postgresql@16
./scripts/start-all.sh                 # 관리(9109) + 제어(9119) 동시
./gradlew :script-management:bootRun   # 관리서버만
./gradlew :script-control:bootRun      # 제어서버만
```

## DB: appium_test (localhost:5432)

- 환경변수: `DB_USERNAME`(기본:kyusik), `DB_PASSWORD`(기본:빈값), `APPIUM_UDID`
- 8 테이블: AT_SU_INFO, AT_SC_INFO, AT_JOB_INFO, AT_STEP, AT_TEST_RESULT, AT_STEP_RESULT, AT_DEVICE_INFO, AT_EXEC_LOG
- Flyway: 관리서버에서만 실행 (V1__init_schema.sql)

## 시나리오 등록

```bash
bash scripts/register-payment-scenarios.sh   # 결제 4개 (리더기1K/54K, 현금영수증, 카메라결제)
bash scripts/register-receipt-scenarios.sh    # 영수증 2개 (SMS, 이메일)
```

## 구현 상태

- Phase 1~3 완료: DB연동, 멀티모듈, 웹UI, 시나리오 등록/실행
- Phase 4~6 미착수: Manual Step, Android, 기기관리, 스크린샷, 통계, 복제

## 상세 문서

- 개발 현황: `docs/development-status.md`
- 제품 명세: `.specify/spec.md`
- 구현 계획: `.specify/plan.md` / 태스크: `.specify/tasks/`
- Gap 분석: `docs/gap-analysis-v1.4.md`
- 기획서 PPT: `~/Downloads/00.APP테스트자동화 서비스 프로젝트_ver1.4_260327.pptx`
