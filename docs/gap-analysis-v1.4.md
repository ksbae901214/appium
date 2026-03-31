# APP 테스트 자동화 서비스 - 기획 분석 보고서

> 분석 대상: PPT 기획서 ver 1.4 (260327) + DB 스키마 (260326)
> 분석일: 2026-03-27
> 작성 기준: 현재 프로젝트 구현 상태 대비

---

## 1. 현재 구현 vs PPT 기획 비교

| 항목 | PPT 기획 | 현재 상태 | Gap |
|------|----------|-----------|-----|
| 데이터 저장 | 통합 DB (AT_* 테이블) | ConcurrentHashMap (인메모리) | DB 연동 필요 |
| 서버 구조 | 스크립트관리(9109) + 스크립트제어(9119) | 단일 서버(9090) | 분리 필요 |
| 사용자 추적 | 생성자/실행자 필드 전 테이블 | 없음 | 추가 필요 |
| ID 체계 | SU000001, SC000001 등 포맷 | UUID | 포맷 변경 필요 |
| Step 종류 | action / assert / manual 3종 | action / assert 2종만 | manual 추가 필요 |
| 플랫폼 | Android + iOS 공통 관리 | iOS만 지원 | Android 추가 필요 |
| 실행 결과 | 실행기기, 시작/종료시간, 실패 STEP 등 | 기본 결과만 | 상세화 필요 |

---

## 2. 기획이 미흡한 부분

### 2-1. DB 스키마 관련

#### Step과 Action/Assert 분리 부족

PPT Slide 7에서 "step 내 여러 개의 action, assert, manual로 구성"이라고 명시했으나,
DB 스키마의 `AT_STEP` 테이블은 단일 행에 `STEP_TYPE(action/assert/manual)` + `STEP_ACTION`만 존재한다.

- **문제**: 하나의 step에 여러 action을 담을 수 없는 1:1 구조
- **PPT 의도**: step은 action/assert/manual의 컨테이너 역할
- **현재 코드**: step 안에 `List<TestAction>` + `List<TestAssert>`로 이미 1:N 구현됨
- **제안**: AT_STEP을 step 컨테이너로 두고, AT_STEP_ACTION / AT_STEP_ASSERT 하위 테이블 분리 필요
  또는 현재 스키마대로 step 1건 = action/assert/manual 1건으로 단순화

#### Scenario-Job 관계 인덱스 누락

`AT_JOB_INFO`에 `SC_ID` FK가 있지만, 시나리오별 JOB 목록 조회를 위한 인덱스 정의가 없다.
운영 환경에서 조회 성능 저하 가능.

- **제안**: `CREATE INDEX IDX_JOB_SC_ID ON AT_JOB_INFO(SC_ID);` 추가

#### CASCADE 삭제 정책 미정

Suite 삭제 시 하위 Scenario → Job → Step 데이터 처리 방식이 명시되지 않았다.

- CASCADE DELETE: Suite 삭제 시 하위 모두 삭제
- RESTRICT: 하위 데이터가 있으면 삭제 차단
- SOFT DELETE: 실제 삭제 없이 플래그 처리

**제안**: 테스트 이력 보존을 위해 SOFT DELETE + CASCADE DELETE 병행 권장
- 실행 결과가 있는 데이터는 SOFT DELETE (USE_YN 플래그)
- 실행 결과가 없는 데이터는 CASCADE DELETE 허용

#### 실행결과 Step별 상세 없음

`AT_TEST_RESULT`에 Job 단위 결과(S/F)만 기록한다.
Step별 성공/실패/소요시간/스크린샷 기록 테이블이 없다.

- **문제**: 실패 원인 분석 시 어떤 step에서 실패했는지 DB 조회 불가
- **현재 `LAST_STEP_ID`**: 마지막 실패 step만 기록, 중간 과정 없음
- **제안**: `AT_STEP_RESULT` 테이블 추가 (아래 3-1 참조)

#### 수정일/수정자 필드 없음

모든 원장 테이블(AT_SU_INFO, AT_SC_INFO, AT_JOB_INFO, AT_STEP)에
`CREATED_AT` / `CREATED_BY`만 있고 `UPDATED_AT` / `UPDATED_BY`가 없다.

- **문제**: 스크립트 수정 이력 추적 불가
- **제안**: 전 테이블에 `UPDATED_AT TIMESTAMP`, `UPDATED_BY VARCHAR(100)` 추가

#### STEP 테이블 assert 관련 컬럼 부족

assert 타입의 step이 검증할 기대값(`STEP_EXPECTED`)이 DB 스키마에 명시되지 않았다.

- **예시**: "결제하기 버튼이 표시되는지 확인" → target은 있지만 expected value 저장 불가
- **제안**: `AT_STEP`에 `STEP_EXPECTED VARCHAR(255)` 컬럼 추가

---

### 2-2. 아키텍처 관련

#### AP(사용자PC) ↔ 제어서버 통신 프로토콜 미정

PPT Slide 10에서 "json"이라고만 표기되어 있다.

- REST API인지, WebSocket인지, polling 방식인지 불명확
- 테스트 시작/중지 명령 전달 방식 미정
- AP에서 제어서버로 결과 전송 시점/주기 미정
- **제안**: REST API 기반 + SSE(Server-Sent Events)로 실시간 진행상황 전달

#### 테스트 할당 메커니즘 미정

PPT에서 "할당된 테스트 확인"이라고만 되어있다.

- 어떤 AP(PC)에 어떤 테스트를 할당하는 로직 없음
- 할당 UI/API 설계 없음
- AP가 자동으로 가져가는지, 관리자가 수동 할당하는지 미정
- **제안**: AP가 제어서버에 polling하여 미실행 테스트를 가져가는 pull 방식 권장

#### 동시 실행 관리 미정

- 여러 AP에서 동시 테스트 시 같은 기기 중복 사용 방지 방법 없음
- 같은 시나리오를 여러 기기에서 병렬 실행할 때 결과 병합 방법 없음
- **제안**: 기기별 LOCK 메커니즘 (DB 기반 비관적 잠금 또는 Redis 분산 락)

#### 실패 재시도 정책 없음

- 테스트 실패 시 자동 재시도 여부 미정
- 최대 재시도 횟수 미정
- 네트워크 오류 vs 실제 테스트 실패 구분 없음
- **제안**: 설정 가능한 재시도 정책 (기본 0회, Suite별 설정)

#### 알림/통보 체계 없음

PPT에서 "Slack, Jenkins 등 연동서비스 제외"라고 명시했으나, 대안이 없다.

- 테스트 완료/실패 시 담당자에게 알림 방법 없음
- **제안**: 1단계로 이메일 알림, 2단계로 사내 메신저 연동 고려

---

### 2-3. Manual Step 관련

#### Manual Step 동작 방식 미정

DB 스키마 예시에서 manual step은 "대기"로만 표기되어 있다.

- 사용자가 어떻게 "완료" 신호를 보내는지 미정
- 타임아웃 정책 미정 (무한 대기? 일정 시간 후 실패 처리?)
- 대기 중 테스트 상태 표시 방법 미정
- **제안**:
  - 웹 UI에서 "수동 확인 완료" 버튼 제공
  - 기본 타임아웃 300초 (Suite별 설정 가능)
  - 대기 중 상태를 "WAITING_MANUAL"로 표시

---

## 3. 추가 권장 사항

### 3-1. DB 스키마 보강 (추가 테이블)

#### AT_STEP_RESULT (Step별 실행 상세)

```
AT_STEP_RESULT
├── STEP_RESULT_ID  VARCHAR(20) PK
├── RESULT_ID       VARCHAR(20) FK → AT_TEST_RESULT
├── STEP_ID         VARCHAR(20) FK → AT_STEP
├── STEP_STATUS     VARCHAR(10)        -- S / F / E / SKIP
├── ERROR_MESSAGE   TEXT
├── SCREENSHOT_PATH VARCHAR(500)
├── DURATION_MS     BIGINT
└── EXEC_ORDER      INT
```

용도: 실패 원인 분석, Step별 소요시간 통계, 스크린샷 연결

#### AT_DEVICE_INFO (테스트 기기 관리)

```
AT_DEVICE_INFO
├── DEVICE_ID       VARCHAR(20) PK
├── DEVICE_NAME     VARCHAR(100)
├── PLATFORM        VARCHAR(10)        -- IOS / ANDROID
├── OS_VERSION      VARCHAR(20)
├── UDID            VARCHAR(100)
├── STATUS          VARCHAR(20)        -- AVAILABLE / IN_USE / OFFLINE
├── REGISTERED_AT   TIMESTAMP
└── REGISTERED_BY   VARCHAR(100)
```

용도: 연결된 기기 목록 관리, 기기 상태 추적, 실행 시 기기 선택

#### AT_EXEC_LOG (실행 로그)

```
AT_EXEC_LOG
├── LOG_ID          VARCHAR(20) PK
├── RESULT_ID       VARCHAR(20) FK → AT_TEST_RESULT
├── LOG_LEVEL       VARCHAR(10)        -- INFO / WARN / ERROR
├── LOG_MESSAGE     TEXT
├── CREATED_AT      TIMESTAMP
```

용도: Appium 세션 로그, 디버깅용 상세 로그 보존

---

### 3-2. 기능 보강 제안

| 우선순위 | 영역 | 제안 | 근거 |
|----------|------|------|------|
| 높음 | 기기 관리 | 연결 기기 DB 등록/상태 추적 | 현재 `xcrun simctl`로 즉석 조회만 가능. 실물폰 관리 불가. PPT에서 "노트북에 기기를 연결해서 테스트" 언급 |
| 높음 | 스크린샷 캡처 | 각 Step 실행 시 자동 스크린샷 | 실패 원인 분석에 필수. Appium 기본 지원 기능 |
| 높음 | 실행 이력 대시보드 | 일별/주별 실행 통계, 실패율 추이 | PPT에서 "결과내역 확인 플랫폼" 언급했으나 구체적 화면 설계 없음 |
| 중간 | Step 템플릿 | 자주 쓰는 Step 패턴 저장/재사용 | DB 예시에서 "1004신용", "51004신용" 등 금액만 다른 반복 패턴 다수 |
| 중간 | 스크립트 복제 | 기존 Suite/Scenario 복사 후 변형 | 유사 시나리오를 매번 처음부터 만드는 비효율 방지 |
| 중간 | 부분 실행 | 특정 Job/Step부터 실행 | 실패 지점부터 재실행, 디버깅 효율 |
| 중간 | 스크립트 버전 관리 | 변경 이력 추적 (audit trail) | 누가 언제 어떤 step을 수정했는지 추적 필요 |
| 낮음 | 실행 스케줄링 | 정해진 시간에 자동 실행 | PPT "반복 테스트 리소스 절감" 목표와 직결. 야간 배치 등 |
| 낮음 | 테스트 큐잉 | 실행 요청 대기열 관리 | 동시 실행 요청 폭주 시 안정성 확보 |
| 낮음 | 다중 기기 병렬 실행 | 같은 시나리오를 여러 기기에서 동시 | OS별/버전별 테스트 다양화 (PPT 기대효과와 연결) |

---

### 3-3. 보안/운영 보강

| 영역 | 현재 상태 | 제안 |
|------|-----------|------|
| 사용자 인증 | 없음 (createdBy를 클라이언트가 전송) | 세션/토큰 기반 인증 도입. 위조 방지 |
| API 접근 제어 | 없음 | 스크립트 삭제, 실행 중지 등 위험 API에 권한 체크 |
| 시크릿 관리 | UDID 하드코딩 (AppiumService.kt:28) | 환경변수 또는 DB 기기 정보에서 조회 |
| 헬스체크 | 서버 헬스체크만 존재 | AP의 Appium 서버 상태, 기기 연결 상태 주기적 체크 |
| 로깅 | 없음 | 구조화된 로깅 (JSON 포맷) + 로그 레벨 관리 |
| 백업/복구 | 미정 | DB 백업 정책, 스크립트 데이터 복구 절차 |

---

## 4. PPT에 없는 핵심 유저 플로우

PPT에서 다루지 않았지만 실제 운영 시 필요한 플로우:

| 플로우 | 설명 | 필요성 |
|--------|------|--------|
| 스크립트 복제 | 기존 Suite/Scenario를 복사해서 변형 | 유사 시나리오 작성 효율 |
| 테스트 부분 실행 | 특정 Job이나 Step부터 실행 | 디버깅, 실패 재확인 |
| 실패 지점 재실행 | 실패한 Step부터 이어서 실행 | 전체 재실행 시간 절약 |
| 다중 기기 동시 실행 | 같은 시나리오를 여러 기기에서 병렬 | OS버전별 호환성 테스트 |
| 테스트 큐잉 | 실행 요청 대기열 관리 | 동시 요청 폭주 대응 |
| 기기 등록/해제 | AP에 연결된 기기를 서버에 등록 | 원격 기기 관리 |
| 결과 내보내기 | 테스트 결과를 엑셀/PDF로 내보내기 | 보고서 작성용 |

---

## 5. 요약: 우선 보완이 필요한 Top 5

1. **AT_STEP_RESULT 테이블 추가** - Step별 실행 상세 없이는 실패 분석 불가
2. **AT_DEVICE_INFO 테이블 추가** - 기기 관리 없이는 다중 기기 테스트 불가
3. **수정일/수정자 필드 추가** - 변경 추적은 운영 필수
4. **AP ↔ 제어서버 통신 프로토콜 확정** - REST + SSE 또는 WebSocket
5. **Manual Step 동작 방식 확정** - 완료 신호, 타임아웃, UI 설계
