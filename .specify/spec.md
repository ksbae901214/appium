# APP 테스트 자동화 서비스 - 제품 명세서

> Version: 1.4.1 (PPT ver 1.4 기반 + 보강사항 반영)
> Last updated: 2026-03-27
> Owner: NICE정보통신 IT본부 디지털개발실

---

## 1. 프로젝트 개요

### 1-1. 배경

NICE정보통신의 APP(AppPOS 등) 테스트를 Appium 기반으로 자동화하는 서비스.
반복 테스트의 리소스 낭비를 줄이고, OS별/기기별 테스트 다양화를 통해 품질을 향상한다.

### 1-2. 핵심 목표

- 정형화된 반복 테스트의 자동 수행 및 누락 방지
- OS 종류/버전/연동기기별 테스트 다양화
- 일괄적인 테스트 결과 확인을 통한 절차 간소화
- 휴먼 리소스는 수정사항에 대한 집중 테스트에 할당

### 1-3. 대상 사용자

- **테스트 실행자**: 디지털개발실 내 APP 개발 담당 개발자
- **QA 담당자**: 결과 확인 및 검증
- **외부 개발자**: 노트북에 테스트기기를 연결하여 테스트 수행

---

## 2. 테스트 시나리오 구조

하나의 APP을 OS 종류, OS 버전, APP 구동방식에 따라 공통된 시나리오로 테스트한다.
Android와 iOS를 하나의 스크립트 체계(One Source)로 관리한다.

### 2-1. 계층 구조

```
Test Suite
  1개 APP에 대한 전체 테스트 묶음
  OS종류/버전/구동방식에 따라 공통 시나리오 공유
  │
  ├── Scenario (시나리오)
  │     업무 단위 테스트 흐름 (예: 신용 결제)
  │     │
  │     ├── Job (작업)
  │     │     시나리오 내 세부 작업 단위 (예: 금액 입력, 결제수단 선택)
  │     │     │
  │     │     ├── Step (단계)
  │     │     │     Job 내 개별 실행 단위
  │     │     │     종류: action / assert / manual
  │     │     │
  │     │     ├── Step ...
  │     │     └── Step ...
  │     │
  │     ├── Job ...
  │     └── Job ...
  │
  ├── Scenario ...
  └── Scenario ...
```

### 2-2. Step 종류

| 종류 | 설명 | 예시 |
|------|------|------|
| **action** | 앱에 대한 실행 동작 | 버튼 탭, 텍스트 입력, 스와이프, 대기 |
| **assert** | 예상 결과 검증 | 요소 존재 확인, 텍스트 값 확인 |
| **manual** | 사용자 수동 개입 대기 | 카드 리딩 대기, 외부 기기 조작 대기 |

### 2-3. Action 세부 타입

| 타입 | 설명 | target | value |
|------|------|--------|-------|
| TAP | 요소 탭 | accessibility id 또는 요소명 | - |
| TAP_COORDINATE | 좌표 탭 | "x, y" | - |
| SEND_KEYS | 텍스트 입력 | 요소 식별자 | 입력할 텍스트 |
| SWIPE | 스와이프 | "startX, startY, endX, endY" | - |
| SCROLL | 스크롤 | 방향 | - |
| WAIT | 대기 | - | 대기시간(ms) |
| BACK | 뒤로가기 | - | - |
| LAUNCH_APP | 앱 실행 | - | bundleId 또는 package |

### 2-4. Assert 세부 타입

| 타입 | 설명 | target | expected |
|------|------|--------|----------|
| ELEMENT_EXISTS | 요소 존재 확인 | 요소 식별자 | - |
| ELEMENT_TEXT | 요소 텍스트 일치 확인 | 요소 식별자 | 기대 텍스트 |
| ELEMENT_VISIBLE | 요소 표시 확인 | 요소 식별자 | - |
| ELEMENT_ENABLED | 요소 활성화 확인 | 요소 식별자 | - |
| SCREEN_CONTAINS | 화면 내 텍스트 포함 확인 | - | 기대 텍스트 |

### 2-5. Manual Step 동작 방식

- 실행 엔진이 manual step에 도달하면 **WAITING_MANUAL** 상태로 전환
- 웹 UI에 "수동 확인 완료" 버튼 표시
- 사용자가 버튼을 누르면 다음 step으로 진행
- 기본 타임아웃: 300초 (Suite별 설정 가능)
- 타임아웃 초과 시 해당 step은 FAILED 처리

---

## 3. 시스템 아키텍처

### 3-1. 서비스 구성

```
[사용자 브라우저]
     │
     ▼
[스크립트 관리 서버] ──── autotest.nicevan.co.kr:9109
  스크립트 CRUD, 결과 조회, 대시보드
     │
     │  (통합 DB)
     │
[스크립트 제어 서버] ──── autotest.nicevan.co.kr:9119
  테스트 실행/중지, 기기 관리, 결과 기록
     │
     ▼
[APPIUM AP (사용자 PC)]
  Windows / Mac 각 1ea
  Appium 서버 + 테스트 기기 연결
```

### 3-2. 서버 역할 분리

| 서버 | 포트 | 역할 |
|------|------|------|
| 스크립트 관리 | 9109 | Suite/Scenario/Job/Step CRUD, 결과 조회, 대시보드, 사용자 관리 |
| 스크립트 제어 | 9119 | 테스트 실행/중지, 기기 관리, Appium 세션 제어, 결과 기록 |

### 3-3. AP(사용자PC) ↔ 제어서버 통신

| 항목 | 사양 |
|------|------|
| 프로토콜 | REST API (JSON) |
| 실시간 상태 | SSE (Server-Sent Events) - 테스트 진행 상황 실시간 전달 |
| 테스트 할당 | Pull 방식 - AP가 제어서버에 polling하여 미실행 테스트 수신 |
| 결과 전송 | Step 완료 시마다 제어서버에 POST |

### 3-4. 운영 서버 구성

```
[운영 환경]
External → 인터넷 DMZ → Internal

svapp-wa01vl (autotest.nicevan.co.kr / 211.33.136.81)
  ├── WEB (Apache)
  ├── 스크립트관리 WAS (9109)
  └── 스크립트제어 WAS (9119)

svapp-wa02vl (2중화)
  ├── 스크립트관리 WAS (9109)
  └── 스크립트제어 WAS (9119)

[개발 환경]
t-was-vl02 (autotestdev.nicevan.co.kr / 210.222.22.181 → 211.33.136.84)
  ├── 스크립트관리 WAS (9109)
  └── 스크립트제어 WAS (9119)
```

### 3-5. WAS 설정 스펙

| 항목 | 값 |
|------|-----|
| Apache 동시 세션 | 512ea (2중화) |
| Apache → WAS 타임아웃 | 60sec (외부), 10sec (내부) |
| AJP maxThread | 512ea |
| AJP connectionTimeout | 10sec |
| DB maximum-pool-size | 25 |
| DB minimum-idle | 10 |
| DB connection-timeout | 5sec |
| cachePrepStmts | true |
| prepStmtCacheSize | 250 |
| prepStmtCacheSqlLimit | 2048 |

---

## 4. 데이터베이스 스키마

### 4-1. Suite 원장 (AT_SU_INFO)

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| SU_ID | VARCHAR(20) | Suite ID | PK, 포맷: SU000001 |
| SU_NAME | VARCHAR(255) | Suite 명 | NOT NULL |
| DESCRIPTION | TEXT | 설명 | |
| APP_PACKAGE | VARCHAR(255) | Android 패키지명 | |
| APP_ACTIVITY | VARCHAR(255) | Android 시작 Activity | |
| BUNDLE_ID | VARCHAR(255) | iOS Bundle ID | |
| PLATFORM | VARCHAR(10) | 플랫폼 | IOS / ANDROID |
| CREATED_AT | TIMESTAMP | 생성일시 | DEFAULT NOW() |
| UPDATED_AT | TIMESTAMP | 수정일시 | DEFAULT NOW() |
| CREATED_BY | VARCHAR(100) | 생성자 | NOT NULL, 이메일 |
| UPDATED_BY | VARCHAR(100) | 수정자 | |

### 4-2. 시나리오 원장 (AT_SC_INFO)

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| SC_ID | VARCHAR(20) | Scenario ID | PK, 포맷: SC000001 |
| SC_NAME | VARCHAR(255) | 시나리오명 | NOT NULL |
| DESCRIPTION | TEXT | 설명 | |
| PLATFORM | VARCHAR(10) | 플랫폼 | IOS / ANDROID |
| SORT_ORDER | INT | 정렬순서 | DEFAULT 0 |
| SU_ID | VARCHAR(20) | Suite ID | FK → AT_SU_INFO |
| CREATED_AT | TIMESTAMP | 생성일시 | |
| UPDATED_AT | TIMESTAMP | 수정일시 | |
| CREATED_BY | VARCHAR(100) | 생성자 | NOT NULL |
| UPDATED_BY | VARCHAR(100) | 수정자 | |

### 4-3. JOB 원장 (AT_JOB_INFO)

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| JOB_ID | VARCHAR(20) | Job ID | PK, 포맷: JB000001 |
| JOB_NAME | VARCHAR(255) | Job 명 | NOT NULL |
| SORT_ORDER | INT | 정렬순서 | DEFAULT 0 |
| SC_ID | VARCHAR(20) | Scenario ID | FK → AT_SC_INFO |
| CREATED_AT | TIMESTAMP | 생성일시 | |
| UPDATED_AT | TIMESTAMP | 수정일시 | |
| CREATED_BY | VARCHAR(100) | 생성자 | NOT NULL |
| UPDATED_BY | VARCHAR(100) | 수정자 | |

### 4-4. STEP 원장 (AT_STEP)

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| STEP_ID | VARCHAR(20) | Step ID | PK, 포맷: ST000001 |
| STEP_NAME | VARCHAR(255) | Step 명 | NOT NULL |
| STEP_TYPE | VARCHAR(20) | Step 종류 | action / assert / manual |
| STEP_ACTION | TEXT | 행동 설명 | action 상세 타입 포함 |
| STEP_TARGET | VARCHAR(500) | 대상 요소/좌표 | |
| STEP_VALUE | VARCHAR(500) | 입력값/대기시간 | |
| STEP_EXPECTED | VARCHAR(500) | 기대값 | assert용 |
| STEP_DESCRIPTION | TEXT | Step 설명 | |
| SORT_ORDER | INT | 실행순서 | |
| JOB_ID | VARCHAR(20) | Job ID | FK → AT_JOB_INFO |
| CREATED_AT | TIMESTAMP | 생성일시 | |
| UPDATED_AT | TIMESTAMP | 수정일시 | |
| CREATED_BY | VARCHAR(100) | 생성자 | NOT NULL |
| UPDATED_BY | VARCHAR(100) | 수정자 | |

### 4-5. 실행결과 (AT_TEST_RESULT)

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| RESULT_ID | VARCHAR(20) | 실행 ID | PK, 포맷: RS000001 |
| SU_ID | VARCHAR(20) | Suite ID | FK → AT_SU_INFO |
| SC_ID | VARCHAR(20) | Scenario ID | FK → AT_SC_INFO |
| JOB_ID | VARCHAR(20) | Job ID | FK → AT_JOB_INFO |
| RESULT_STATUS | VARCHAR(10) | 실행결과 | S (성공) / F (실패) |
| LAST_STEP_ID | VARCHAR(20) | 실패시 마지막 Step | |
| DEVICE_NAME | VARCHAR(100) | 실행기기 | |
| PLATFORM | VARCHAR(10) | 플랫폼 | |
| EXEC_DATE | DATE | 실행일 | |
| EXEC_START_TIME | TIMESTAMP | 실행 시작시간 | |
| EXEC_END_TIME | TIMESTAMP | 실행 종료시간 | |
| EXECUTED_BY | VARCHAR(100) | 실행자 | NOT NULL |

### 4-6. Step별 실행 상세 (AT_STEP_RESULT) [보강]

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| STEP_RESULT_ID | VARCHAR(20) | Step 결과 ID | PK |
| RESULT_ID | VARCHAR(20) | 실행 ID | FK → AT_TEST_RESULT |
| STEP_ID | VARCHAR(20) | Step ID | FK → AT_STEP |
| STEP_STATUS | VARCHAR(10) | 결과 | S / F / E / SKIP |
| ERROR_MESSAGE | TEXT | 에러 메시지 | |
| SCREENSHOT_PATH | VARCHAR(500) | 스크린샷 경로 | |
| DURATION_MS | BIGINT | 소요시간(ms) | |
| EXEC_ORDER | INT | 실행 순서 | |

### 4-7. 기기 관리 (AT_DEVICE_INFO) [보강]

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| DEVICE_ID | VARCHAR(20) | 기기 ID | PK, 포맷: DV000001 |
| DEVICE_NAME | VARCHAR(100) | 기기명 | |
| PLATFORM | VARCHAR(10) | 플랫폼 | IOS / ANDROID |
| OS_VERSION | VARCHAR(20) | OS 버전 | |
| UDID | VARCHAR(100) | 기기 고유 ID | UNIQUE |
| STATUS | VARCHAR(20) | 상태 | AVAILABLE / IN_USE / OFFLINE |
| AP_HOST | VARCHAR(100) | 연결된 AP 주소 | |
| REGISTERED_AT | TIMESTAMP | 등록일시 | |
| REGISTERED_BY | VARCHAR(100) | 등록자 | |

### 4-8. 실행 로그 (AT_EXEC_LOG) [보강]

| 컬럼 | 타입 | 설명 | 비고 |
|------|------|------|------|
| LOG_ID | VARCHAR(20) | 로그 ID | PK |
| RESULT_ID | VARCHAR(20) | 실행 ID | FK → AT_TEST_RESULT |
| LOG_LEVEL | VARCHAR(10) | 로그 레벨 | INFO / WARN / ERROR |
| LOG_MESSAGE | TEXT | 메시지 | |
| CREATED_AT | TIMESTAMP | 생성일시 | |

### 4-9. ID 채번 규칙

| 대상 | 접두어 | 시퀀스 | 예시 |
|------|--------|--------|------|
| Suite | SU | SEQ_SU | SU000001, SU000002 |
| Scenario | SC | SEQ_SC | SC000001 |
| Job | JB | SEQ_JB | JB000001 |
| Step | ST | SEQ_ST | ST000001 |
| Result | RS | SEQ_RESULT | RS000001 |
| Device | DV | SEQ_DEVICE | DV000001 |

### 4-10. 인덱스

```sql
CREATE INDEX IDX_SC_SU_ID ON AT_SC_INFO(SU_ID);
CREATE INDEX IDX_JOB_SC_ID ON AT_JOB_INFO(SC_ID);
CREATE INDEX IDX_STEP_JOB_ID ON AT_STEP(JOB_ID);
CREATE INDEX IDX_RESULT_SU_ID ON AT_TEST_RESULT(SU_ID);
CREATE INDEX IDX_RESULT_SC_ID ON AT_TEST_RESULT(SC_ID);
CREATE INDEX IDX_RESULT_EXEC_DATE ON AT_TEST_RESULT(EXEC_DATE);
CREATE INDEX IDX_STEP_RESULT_RESULT_ID ON AT_STEP_RESULT(RESULT_ID);
CREATE INDEX IDX_EXEC_LOG_RESULT_ID ON AT_EXEC_LOG(RESULT_ID);
CREATE INDEX IDX_DEVICE_STATUS ON AT_DEVICE_INFO(STATUS);
```

### 4-11. 삭제 정책

| 대상 | 정책 | 조건 |
|------|------|------|
| Suite 삭제 | CASCADE | 하위 Scenario → Job → Step 모두 삭제 |
| 실행결과가 있는 데이터 | SOFT DELETE | USE_YN 플래그로 비활성화 (이력 보존) |
| 실행결과 | 보존 | 삭제 불가, 아카이브만 허용 |

---

## 5. 플랫폼 지원

### 5-1. iOS

| 항목 | 값 |
|------|-----|
| Automation Engine | XCUITest |
| 식별자 | bundleId |
| 요소 탐색 | accessibility id, iOS class chain |
| 필요 설정 | udid, deviceName, platformVersion, WebDriverAgent |

### 5-2. Android

| 항목 | 값 |
|------|-----|
| Automation Engine | UiAutomator2 |
| 식별자 | appPackage + appActivity |
| 요소 탐색 | accessibility id, UiSelector, xpath |
| 필요 설정 | udid, deviceName, platformVersion |

### 5-3. One Source 관리

동일한 시나리오를 iOS/Android에서 공통으로 사용하되,
요소 탐색 전략은 플랫폼별로 분기한다.
Suite에 platform 필드로 구분하며, Step의 target은 플랫폼별 매핑 테이블로 관리 가능.

---

## 6. 웹 UI 기능

### 6-1. 대시보드

- Test Suite 수, 총 실행 횟수, 성공률 통계
- 최근 테스트 결과 목록
- 일별/주별 실행 통계 추이 차트 [보강]
- 실패율 추이 그래프 [보강]

### 6-2. 스크립트 관리

- Suite CRUD (생성, 조회, 수정, 삭제)
- Scenario 추가/편집/삭제
- Job 추가/편집/삭제
- Step 추가/편집/삭제 (action, assert, manual)
- 스크립트 복제 (Suite/Scenario 단위) [보강]
- Step 템플릿 저장/재사용 [보강]
- 드래그 앤 드롭으로 순서 변경

### 6-3. 테스트 실행

- Suite/Scenario 선택하여 실행
- 기기 선택 (등록된 기기 목록에서)
- 실행 중 실시간 진행 상황 표시 (SSE)
- 실행 중지 기능
- Manual step 대기 시 "수동 확인 완료" 버튼
- 부분 실행: 특정 Job/Step부터 실행 [보강]

### 6-4. 결과 확인

- 실행 결과 목록 (필터: 날짜, Suite, 상태)
- 결과 상세: Step별 성공/실패, 소요시간, 에러 메시지
- 실패 Step 스크린샷 표시 [보강]
- 결과 내보내기 (Excel/PDF) [보강]

### 6-5. 기기 관리 [보강]

- 등록된 기기 목록
- 기기 상태 표시 (사용가능/사용중/오프라인)
- 시뮬레이터 부팅/앱 설치/실행/종료

---

## 7. API 명세

### 7-1. 스크립트 관리 서버 (port 9109)

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/scripts/suites | Suite 목록 조회 |
| GET | /api/v1/scripts/suites/{id} | Suite 상세 조회 |
| POST | /api/v1/scripts/suites | Suite 생성 |
| PUT | /api/v1/scripts/suites/{id} | Suite 수정 |
| DELETE | /api/v1/scripts/suites/{id} | Suite 삭제 |
| POST | /api/v1/scripts/suites/{suiteId}/scenarios | Scenario 추가 |
| PUT | /api/v1/scripts/suites/{suiteId}/scenarios/{scenarioId} | Scenario 수정 |
| DELETE | /api/v1/scripts/suites/{suiteId}/scenarios/{scenarioId} | Scenario 삭제 |
| POST | /api/v1/scripts/suites/{suiteId}/scenarios/{scenarioId}/jobs | Job 추가 |
| PUT | /api/v1/scripts/.../jobs/{jobId} | Job 수정 |
| DELETE | /api/v1/scripts/.../jobs/{jobId} | Job 삭제 |
| POST | /api/v1/scripts/.../jobs/{jobId}/steps | Step 추가 |
| PUT | /api/v1/scripts/.../steps/{stepId} | Step 수정 |
| DELETE | /api/v1/scripts/.../steps/{stepId} | Step 삭제 |
| POST | /api/v1/scripts/suites/{id}/clone | Suite 복제 [보강] |
| GET | /api/v1/results | 실행결과 목록 |
| GET | /api/v1/results/{id} | 실행결과 상세 |
| GET | /api/v1/results/{id}/steps | Step별 실행 상세 [보강] |
| GET | /api/v1/stats/daily | 일별 통계 [보강] |

### 7-2. 스크립트 제어 서버 (port 9119)

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/execution/run | 테스트 실행 |
| POST | /api/v1/execution/stop/{resultId} | 실행 중지 |
| POST | /api/v1/execution/manual-complete/{resultId} | Manual step 완료 [보강] |
| GET | /api/v1/execution/status/{resultId} | 실행 상태 조회 |
| GET | /api/v1/execution/results | 실행결과 목록 |
| GET | /api/v1/execution/results/{id} | 실행결과 상세 |
| GET | /api/v1/device/list | 등록 기기 목록 [보강] |
| POST | /api/v1/device/register | 기기 등록 [보강] |
| DELETE | /api/v1/device/{deviceId} | 기기 삭제 [보강] |
| GET | /api/v1/device/simulators | iOS 시뮬레이터 목록 |
| POST | /api/v1/device/simulator/boot | 시뮬레이터 부팅 |
| POST | /api/v1/device/simulator/install | 앱 설치 |
| POST | /api/v1/device/simulator/launch | 앱 실행 |
| POST | /api/v1/device/simulator/terminate | 앱 종료 |

---

## 8. 테스트 시나리오 예시

### 8-1. AppPOS 신용 결제 (1,004원 - 서명 없음)

```
Suite: AOS-갤25 (SU000001)
  Scenario: 신용 (SC000001)
    Job: 1004신용 (JB000001)
      ST000001  action   "1"을 누른다        순서:1
      ST000002  action   "0"을 누른다        순서:2
      ST000003  action   "0"을 누른다        순서:3
      ST000004  action   "4"을 누른다        순서:4
      ST000005  action   "결제" 버튼 누른다   순서:5
      ST000006  assert   결과 "확인"         순서:6
      ST000007  manual   카드 리딩 "대기"     순서:7
      ST000008  action   "영수증" 확인       순서:8
      ST000009  assert   결과 "확인"         순서:9
```

### 8-2. AppPOS 신용 결제 (51,004원 - 서명 포함)

```
    Job: 51004신용 (JB000002)
      ST000010  action   "5"을 누른다        순서:1
      ST000011  action   "1"을 누른다        순서:2
      ST000012  action   "0"을 누른다        순서:3
      ST000013  action   "0"을 누른다        순서:4
      ST000014  action   "4"을 누른다        순서:5
      ST000015  action   "결제" 버튼 누른다   순서:6
      ST000016  assert   결과 "확인"         순서:7
      ST000017  manual   카드 리딩 "대기"     순서:8
      ST000018  action   "영수증" 확인       순서:9
      ST000019  assert   결과 "확인"         순서:10
```

### 8-3. 구현된 시나리오 (2026-03-31 기준)

| # | 시나리오명 | Jobs | Steps | 플로우 |
|---|-----------|------|-------|--------|
| 1 | 리더기 결제 (1,000원) | 3 | 15 | 금액입력 → 리더기결제 → 카드리딩(30초) → 결제 → 메인복귀 |
| 2 | 리더기 결제 (54,000원 서명) | 3 | 18 | 금액입력 → 리더기결제 → 카드리딩(30초) → 결제 → 서명(4초) → 결제 → 메인복귀 |
| 3 | 현금영수증 (1,000원) | 3 | 15 | 금액입력 → 현금영수증 → 고객구분번호 수동입력(8초) → 발급 → 메인복귀 |
| 4 | 카메라 결제 (1,000원) | 3 | 17 | 금액입력 → 카메라결제 → 카드리딩(30초) → 결제하기 → 결제하기(2차) → 메인복귀 |
| 5 | 영수증 재발행 - SMS | 4 | 18 | 메뉴 → 거래내역 → 영수증재발행 → SMS발송 → 메인복귀 |
| 6 | 영수증 재발행 - 이메일 | 4 | 18 | 메뉴 → 거래내역 → 영수증재발행 → 이메일발송 → 메인복귀 |

등록 스크립트: `scripts/register-payment-scenarios.sh`, `scripts/register-receipt-scenarios.sh`

---

## 9. 실행결과 예시

| 실행ID | Suite | 시나리오 | Job | 결과 | 실패 Step | 기기 | 실행일 | 시작 | 종료 | 실행자 |
|--------|-------|----------|-----|------|-----------|------|--------|------|------|--------|
| RS000001 | AOS-갤25 | 신용 | 1004신용 | S | - | S25 | 2026-03-26 | 06:00:00 | 06:00:05 | silver58@nicevan.co.kr |

---

## 10. 보안 요구사항

| 영역 | 요구사항 |
|------|----------|
| 인증 | 세션/토큰 기반 사용자 인증 (이메일 식별) |
| 권한 | 스크립트 삭제, 실행 중지 등 위험 API 권한 분리 |
| 시크릿 | DB 패스워드, 기기 UDID 등 환경변수로 관리 (하드코딩 금지) |
| 통신 | 외부 구간 HTTPS 적용 |
| 로깅 | 구조화된 로깅 (JSON 포맷) + 감사 로그 |

---

## 11. 비기능 요구사항

| 항목 | 목표 |
|------|------|
| 동시 테스트 | AP당 1건 실행, 서버는 다수 AP 동시 관리 |
| 응답시간 | API 응답 500ms 이내 (DB 조회 기준) |
| 가용성 | WAS 2중화 (svapp-wa01vl, svapp-wa02vl) |
| DB 연결풀 | max 25, min-idle 10 (HikariCP) |
| 기기 잠금 | 동일 기기 중복 실행 방지 (DB 기반 락) |
| 데이터 보존 | 실행결과 영구 보존, 스크립트는 Soft Delete |
| 백업 | DB 일일 백업 정책 수립 필요 |

---

## 부록: [보강] 표시 항목 목록

PPT 기획서 ver 1.4에 없었으나 운영 필요성으로 추가한 항목:

1. **AT_STEP_RESULT 테이블** - Step별 실행 상세 기록
2. **AT_DEVICE_INFO 테이블** - 테스트 기기 DB 관리
3. **AT_EXEC_LOG 테이블** - 실행 로그 보존
4. **UPDATED_AT / UPDATED_BY** - 전 원장 테이블에 수정 추적 컬럼
5. **STEP_EXPECTED 컬럼** - assert step의 기대값 저장
6. **Manual Step 동작 방식** - 완료 신호, 타임아웃, UI
7. **AP ↔ 제어서버 통신 프로토콜** - REST + SSE
8. **기기 관리 API** - 등록/삭제/상태 조회
9. **스크립트 복제 기능** - Suite/Scenario 단위
10. **Step 템플릿** - 재사용 패턴 저장
11. **부분 실행** - 특정 Job/Step부터 실행
12. **실행 통계 대시보드** - 일별/주별 추이
13. **스크린샷 캡처** - 실패 원인 분석
14. **결과 내보내기** - Excel/PDF
15. **삭제 정책** - CASCADE + Soft Delete
16. **인덱스 정의** - 조회 성능 최적화
