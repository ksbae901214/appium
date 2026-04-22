# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

# APP 테스트 자동화 서비스 (v0.5)

NICE정보통신 APP 테스트 자동화. v0.5 API 스펙 + Oracle 테이블 정의서(2026-04-21) 기반.

## 기술 스택

Kotlin 1.9.25 / Spring Boot 3.5.0 / Oracle(운영) + H2 MODE=Oracle(개발) / JPA + Flyway / Gradle 멀티모듈 / JDK 17

## 모듈 구조

| 모듈 | 포트 | 역할 |
|------|------|------|
| common | - | 엔티티 9 / 리포지토리 9 / DTO (Agent + Management) / ErrorCode / IdGenerator |
| script-management | 9109 | 웹 UI + CRUD (User/App/Device/Locator/Scenario/Job/Step/PlanGroup) + **Flyway 실행** |
| script-control | 9119 | v0.5 에이전트 API 5종 (**POST 전용**) |
| appium-tests | - | Appium 9.3 + Selenium 4.27 + JUnit5 E2E |

**서버 역할 재정의**: `script-control`은 더 이상 Appium을 직접 실행하지 않는다. 5개 API(`/Login`, `/getLocators`, `/fetchNextScenario`, `/startTestPlan`, `/endTestPlan`)만 제공하며, 실제 Appium 실행은 **`/Users/kyusik/autotest_agent` 별도 저장소의 에이전트(AOS/iOS 자동 감지 + Jetpack Compose 데스크톱 GUI)**가 담당한다.

## 공통 명령

```bash
./gradlew :script-management:bootRun              # 관리서버 9109 (dev 프로파일 기본값 = H2)
./gradlew :script-control:bootRun                 # 제어서버 9119
SPRING_PROFILES_ACTIVE=prod ./gradlew ...         # 운영 Oracle (ORACLE_URL/USERNAME/PASSWORD 필수)
./gradlew build -x test                           # 전체 빌드
bash scripts/register-cash-receipt.sh             # 현금영수증 1004원 시나리오 + 플랜 그룹 생성
```

헬스: `GET /api/health` → `UP`

## DB 스키마 (9 테이블)

관리서버 Flyway(`V1__init_schema.sql`) 단독 실행. 제어서버는 `flyway.enabled=false`.

| 테이블 | 역할 |
|--------|------|
| AT_USER_INFO | 사용자 + USER_KEY(에이전트 로그인) + AUTH_TOKEN |
| AT_APP_INFO | 앱 (AOS/iOS 패키지 둘 다 보관) |
| AT_DEVICE_INFO | 기기 (OS_TYPE 0:android/1:iOS, DEVICE_TYPE 0:폰/1:태블릿) |
| AT_LOCATOR_INFO | **One Source 로케이터** (AOS_VALUE + IOS_VALUE 동시 보관) |
| AT_SC_INFO | 시나리오 (App 직속, Suite 개념 없음) |
| AT_JOB_INFO | Job |
| AT_STEP_INFO | Step (STEP_TYPE: TAP/INPUT/MANUAL/CHECK, LOCATOR_ID FK) |
| AT_PLAN_GROUP | 실행 묶음 |
| AT_PLAN_STATUS | 실행 상태+결과 (init→testing→done, PLAN_RESULT S/F) |

개발 DB: `jdbc:h2:file:${user.home}/.appium-h2/appium_test;MODE=Oracle;AUTO_SERVER=TRUE`. 두 서버가 같은 파일을 공유한다 (삭제 시 관리서버 재기동 시 Flyway 재실행).

## v0.5 API (모두 POST / application/json, 제어서버)

| Endpoint | 용도 |
|----------|------|
| `/Login` | USER_KEY 검증 → AUTH_TOKEN 발급 + deviceList/appList 반환 |
| `/getLocators` | 앱별 로케이터 일괄 조회 (에이전트가 캐시) |
| `/fetchNextScenario` | 폴링. 기기 id 배열 → init 상태 플랜 1건 pop |
| `/startTestPlan` | init → testing 전이 (exeStartTime 기록) |
| `/endTestPlan` | testing → done (success Y/N, lastStep) |

Login 외 4개는 body에 `authToken` 필드 필수 (무효 시 1001). 에러코드: 1xxx 인증 / 2xxx 로케이터 / 3xxx 테스트잡 / 4xxx 테스트제어 / 9999 내부.

## 관리 UI

`http://localhost:9109/` — 단일 페이지, 탭 구조:
대시보드(실행중 플랜 3초 폴링) / 사용자 / 앱 / 기기 / **로케이터(AOS+iOS 듀얼 입력)** / 시나리오(트리 편집) / 플랜 그룹(시나리오×기기 팬아웃).

## 프로파일

- `dev` (기본): H2 MODE=Oracle, `ddl-auto: none`, H2Dialect (CHAR 검증 회피)
- `prod`: Oracle thin driver, `ddl-auto: validate`, OracleDialect. 환경변수 `ORACLE_URL/USERNAME/PASSWORD`

## 연동 저장소

- **autotest_agent** (`/Users/kyusik/autotest_agent`, 브랜치 `align/v0.5-api`): 사용자 PC에 설치하는 에이전트. v0.5 5 API를 호출한다. `core/api/v05/V05*` 클래스 참조.

## 상세 문서

- 개정 계획: `prompt_plan.md` (v0.5 재설계 5 Phase)
- 제품 명세: `.specify/spec.md` (PPT ver 1.4 기반, 일부 조항은 v0.5와 상충 — v0.5 우선)
- API 스펙: `~/Downloads/APPAUTOTEST_API_v0.5_0421_17_46_f.xlsx`
- DB 스펙: `~/Downloads/APPAUTOTEST_DB_ORACLE_테이블정의서_v0.1_260421.xlsx`
