# 앱투앱 테스트 시나리오 플로우 정리

> 호출앱: AppToApp_swift (kr.co.nicevan.apptoapp)
> 대상앱: AppPOS (kr.co.nicevan.apppos.ios)
> 호출 방식: URL Scheme (apppos://pay?...)
> 결과 반환: 콜백 URL Scheme (apptoapp2://pay)

---

## 1. AppToApp_swift 화면 분석

### 화면 구성 (스크린샷 기반)

```
┌─────────────────────────────────────┐
│  토글 스위치 영역                     │
│  카드번호 OFF  프린터 출력 OFF         │
│  사인 OFF      간소화 OFF             │
│  영수증 SHOW   자진발급 OFF           │
│  일반 취소      은련카드 OFF           │
├─────────────────────────────────────┤
│  [다중사업자] [단독사업자]  [CU 체크]  │
├─────────────────────────────────────┤
│  [결제] [취소] [조회] [CU결제]        │
│  [CUOCR] [CUO취소]                   │
├─────────────────────────────────────┤
│  [신...] [앱...] [현...] [현금...]   │
│  [NPay] [OCR] [하나]  [리더기 초기화] │
├─────────────────────────────────────┤
│  입력 필드 영역                       │
│  PRICE          CUSTOMER NO          │
│  INSTALLMENT    부가세(tax amount)    │
│  APPROVAL DATE  봉사료(service amou)  │
│  APPROVAL NO    비과세금액(taxfree)   │
│  OID(10DIGIT)   컵보증금(cupDeposit)  │
│  연결번호        할인금액(discountPri) │
│  OrgPrice                             │
├─────────────────────────────────────┤
│          [    결  제    ]             │  ← 하단 결제 버튼
│  [일반]              [포인트]         │
└─────────────────────────────────────┘
```

### 기능 버튼 매핑

| 버튼 | 기능 | gubun 값 (추정) |
|------|------|---------------|
| 결제 | 신용 결제 | 0100 |
| 취소 | 신용 취소 | 0400 |
| 조회 | 거래 조회 | - |
| CU결제 | CU 결제 | - |
| CUOCR | CU OCR | - |
| CUO취소 | CU 취소 | - |
| 신... | 신용 관련 | - |
| 앱... | 앱카드 | - |
| 현... | 현금 | - |
| 현금... | 현금영수증 | - |
| NPay | 네이버페이 | - |
| OCR | OCR 결제 | - |
| 하나 | 하나카드 | - |

---

## 2. URL Scheme 파라미터 분석

### apppos://pay 전체 파라미터

```
apppos://pay?
  gubun=0100                    # 거래구분 (0100=결제, 0400=취소)
  &price=1000                   # 결제금액
  &oid=0327163034               # 주문번호 (10자리, 날짜+시간 기반)
  &catid=1200001001             # 가맹점 CAT ID
  &appNo=                       # 승인번호 (취소 시 사용)
  &appDt=                       # 승인일자 (취소 시 사용)
  &bizno=2208115770             # 사업자번호
  &intMon=                      # 할부개월
  &returnURI=apptoapp2://pay    # ★ 콜백 URL (결과 반환 주소)
  &merchantReserved1=           # 가맹점 예비1
  &merchantReserved2=1111       # 가맹점 예비2
  &appCatid=1200002001          # 앱 CAT ID
  &printOff=                    # 프린터 출력 OFF
  &noCheckCancel=               # 취소 확인 생략
  &niceSerialNo=true            # NICE 시리얼번호 사용
  &cardNoView=                  # 카드번호 표시
  &noSign=                      # 서명 생략
  &noReceipt=                   # 영수증 생략
  &apprType=true                # 승인 타입
  &notiNo=                      # 알림 번호
  &cashSimplify=                # 현금영수증 간소화
  &overseaCup=                  # 해외 CUP
  &selfIssue=                   # 자진발급
  &customerNo=                  # 고객번호
  &giftCardNo=                  # 기프트카드 번호
  &giftCardPin=                 # 기프트카드 PIN
  &taxAmount=                   # 부가세
  &serviceAmount=               # 봉사료
  &taxfreeAmount=               # 비과세금액
  &cupDeposit=                  # 컵보증금
  &discountPrice=               # 할인금액
  &connectNo=                   # 연결번호
```

### 시나리오별 주요 파라미터 차이

| 시나리오 | gubun | price | appNo | appDt | 기타 |
|---------|-------|-------|-------|-------|------|
| 신용 결제 | 0100 | 금액 | (빈값) | (빈값) | |
| 신용 취소 | 0400 | 금액 | 승인번호 | 승인일자 | |
| 체크 결제 | 0100 | 금액 | | | (체크카드 자동인식) |
| 체크 취소 | 0400 | 금액 | 승인번호 | 승인일자 | |
| QR 결제 | (별도) | 금액 | | | 별도 gubun 코드 필요 |
| 현금영수증 발급 | (별도) | 금액 | | | cashSimplify 파라미터 |

---

## 3. 앱투앱 테스트 시나리오 상세

### 시나리오 1: 신용 결제 (1,004원)

```
Suite: "앱투앱 결제 테스트"
  │
  Scenario: "신용 결제 1,004원 (앱투앱)"
    │
    ├── Job 1: AppToApp_swift에서 결제 요청
    │   │
    │   ├── ST01  action   ACTIVATE_APP  kr.co.nicevan.apptoapp
    │   │         → AppToApp_swift 앱 포그라운드 전환
    │   │
    │   ├── ST02  action   WAIT          2000
    │   │         → 앱 로딩 대기
    │   │
    │   ├── ST03  action   TAP           "결제"
    │   │         → 기능 버튼에서 "결제" 선택 (gubun=0100)
    │   │
    │   ├── ST04  action   TAP           "PRICE" 필드
    │   │         → PRICE 입력 필드 포커스
    │   │
    │   ├── ST05  action   SEND_KEYS     "PRICE" 필드에 "1004"
    │   │         → 금액 입력
    │   │
    │   ├── ST06  assert   ELEMENT_TEXT   PRICE 필드 = "1004"
    │   │         → 입력값 확인
    │   │
    │   └── ST07  action   TAP           "결 제" (하단 큰 버튼)
    │             → URL Scheme 호출
    │             → apppos://pay?gubun=0100&price=1004&...&returnURI=apptoapp2://pay
    │
    ├── Job 2: AppPOS에서 결제 처리
    │   │
    │   ├── ST08  action   WAIT          3000
    │   │         → AppPOS 전환 + 로딩 대기
    │   │
    │   ├── ST09  assert   ELEMENT_EXISTS "결제수단 선택"
    │   │         → AppPOS 결제 화면 진입 확인
    │   │
    │   ├── ST10  action   TAP_COORDINATE "170, 146"
    │   │         → 리더기 결제 선택
    │   │
    │   ├── ST11  manual   WAIT          30000
    │   │         → ★ 카드 리딩 대기 (수동 - 실제 카드 접촉 필요)
    │   │
    │   ├── ST12  assert   ELEMENT_EXISTS "결제하기"
    │   │         → 카드 리딩 완료, 결제하기 버튼 표시 확인
    │   │
    │   ├── ST13  action   TAP           "결제하기"
    │   │         → 결제 실행
    │   │
    │   └── ST14  action   WAIT          3000
    │             → 결제 처리 + 콜백 URL Scheme 호출 대기
    │             → AppPOS가 apptoapp2://pay?result=... 호출하여 복귀
    │
    └── Job 3: AppToApp_swift 복귀 및 결과 확인
        │
        ├── ST15  action   WAIT          3000
        │         → 콜백으로 외부앱 복귀 대기
        │
        ├── ST16  assert   ELEMENT_EXISTS "승인완료" 또는 결과 표시 영역
        │         → 결제 결과 화면 확인
        │
        ├── ST17  assert   ELEMENT_TEXT   금액 영역 = "1,004" 또는 "1004"
        │         → 승인 금액 일치 확인
        │
        └── ST18  assert   ELEMENT_EXISTS APPROVAL NO 영역에 값 존재
                  → 승인번호 발급 확인 (취소 시나리오에서 사용)
```

### 시나리오 2: 신용 취소

```
  Scenario: "신용 취소 (앱투앱)"
    │
    ├── Job 1: AppToApp_swift에서 취소 요청
    │   │
    │   ├── ST01  action   ACTIVATE_APP  kr.co.nicevan.apptoapp
    │   ├── ST02  action   WAIT          2000
    │   │
    │   ├── ST03  action   TAP           "취소"
    │   │         → 기능 버튼에서 "취소" 선택 (gubun=0400)
    │   │
    │   ├── ST04  action   SEND_KEYS     "PRICE" → "1004"
    │   │         → 취소 금액 입력
    │   │
    │   ├── ST05  action   SEND_KEYS     "APPROVAL NO" → "{이전 승인번호}"
    │   │         → 취소할 거래의 승인번호 입력
    │   │
    │   ├── ST06  action   SEND_KEYS     "APPROVAL DATE" → "{승인일자}"
    │   │         → 승인일자 입력 (YYMMDD)
    │   │
    │   └── ST07  action   TAP           "결 제" (하단 버튼)
    │             → apppos://pay?gubun=0400&price=1004&appNo=xxx&appDt=xxx...
    │
    ├── Job 2: AppPOS에서 취소 처리
    │   │
    │   ├── ST08  action   WAIT          3000
    │   ├── ST09  manual   WAIT          30000         "카드 리딩 대기"
    │   ├── ST10  action   TAP           "취소하기" 또는 확인 버튼
    │   └── ST11  action   WAIT          3000
    │
    └── Job 3: 결과 확인
        │
        ├── ST12  action   WAIT          3000
        ├── ST13  assert   ELEMENT_EXISTS "취소완료" 또는 결과 영역
        └── ST14  assert   ELEMENT_TEXT   금액 = "1,004"
```

### 시나리오 3: 체크 결제

```
  Scenario: "체크 결제 1,004원 (앱투앱)"
    │
    ├── Job 1: 결제 요청 (신용결제와 동일 플로우, 체크카드는 리딩 시 자동 인식)
    │   ├── ST01~ST07: 시나리오 1과 동일
    │   │              (금액 입력 → "결 제" 버튼)
    │
    ├── Job 2: AppPOS 결제 처리 (리더기 결제 → 체크카드 리딩)
    │   ├── ST08~ST14: 시나리오 1과 동일
    │   │              (카드리딩은 체크카드로 수행)
    │
    └── Job 3: 결과 확인
        ├── ST15~ST18: 시나리오 1과 동일
```

### 시나리오 5: QR 결제

```
  Scenario: "QR 결제 (앱투앱)"
    │
    ├── Job 1: 결제 요청
    │   ├── ST01  action   ACTIVATE_APP  kr.co.nicevan.apptoapp
    │   ├── ST02  action   WAIT          2000
    │   ├── ST03  action   TAP           "결제"
    │   ├── ST04  action   SEND_KEYS     "PRICE" → "1004"
    │   └── ST05  action   TAP           "결 제"
    │
    ├── Job 2: AppPOS QR 결제 처리
    │   ├── ST06  action   WAIT          3000
    │   ├── ST07  action   TAP           QR결제 선택 (결제수단에서)
    │   ├── ST08  manual   WAIT          30000         "QR 스캔 대기 (수동)"
    │   └── ST09  action   WAIT          3000
    │
    └── Job 3: 결과 확인
        ├── ST10~ST12: 복귀 → 결과확인 → 금액확인
```

### 시나리오 7: 현금영수증 발급

```
  Scenario: "현금영수증 발급 (앱투앱)"
    │
    ├── Job 1: 발급 요청
    │   ├── ST01  action   ACTIVATE_APP  kr.co.nicevan.apptoapp
    │   ├── ST02  action   WAIT          2000
    │   ├── ST03  action   TAP           "현금..." (현금영수증 버튼)
    │   ├── ST04  action   SEND_KEYS     "PRICE" → "1004"
    │   ├── ST05  action   SEND_KEYS     "CUSTOMER NO" → "01012345678"
    │   │         → 고객 전화번호 입력
    │   └── ST06  action   TAP           "결 제"
    │
    ├── Job 2: AppPOS 현금영수증 처리
    │   ├── ST07  action   WAIT          3000
    │   ├── ST08  assert   ELEMENT_EXISTS 현금영수증 관련 화면
    │   └── ST09  action   WAIT          3000         "발급 처리 대기"
    │
    └── Job 3: 결과 확인
        ├── ST10  action   WAIT          3000
        └── ST11  assert   ELEMENT_EXISTS "발급완료"
```

---

## 4. 8개 시나리오 요약 매트릭스

| # | 시나리오 | gubun | Job 1 (외부앱) | Job 2 (AppPOS) | Job 3 (결과) |
|---|---------|-------|--------------|----------------|-------------|
| 1 | 신용 결제 | 0100 | 결제 + 금액입력 | 리더기 → 카드리딩(M) → 결제 | 승인완료 + 금액 + 승인번호 |
| 2 | 신용 취소 | 0400 | 취소 + 금액 + 승인번호 | 카드리딩(M) → 취소 | 취소완료 + 금액 |
| 3 | 체크 결제 | 0100 | 결제 + 금액입력 | 리더기 → 체크리딩(M) → 결제 | 승인완료 + 금액 + 승인번호 |
| 4 | 체크 취소 | 0400 | 취소 + 금액 + 승인번호 | 체크리딩(M) → 취소 | 취소완료 + 금액 |
| 5 | QR 결제 | (별도) | 결제 + 금액입력 | QR스캔(M) | 승인완료 + 금액 |
| 6 | QR 취소 | (별도) | 취소 + 승인번호 | QR → 취소 | 취소완료 + 금액 |
| 7 | 현금영수증 발급 | (별도) | 현금영수증 + 금액 + 전화번호 | 발급 처리 | 발급완료 |
| 8 | 현금영수증 취소 | (별도) | 현금영수증취소 + 승인번호 | 취소 처리 | 취소완료 |

> (M) = manual step (수동 개입 필요)

---

## 5. 공통 패턴 (Step 템플릿)

### 템플릿 A: 외부앱 결제 요청

```
ACTIVATE_APP(kr.co.nicevan.apptoapp)
→ WAIT(2000)
→ TAP("결제" 또는 "취소")
→ SEND_KEYS("PRICE", 금액)
→ TAP("결 제")
```

### 템플릿 B: 외부앱 취소 요청

```
ACTIVATE_APP(kr.co.nicevan.apptoapp)
→ WAIT(2000)
→ TAP("취소")
→ SEND_KEYS("PRICE", 금액)
→ SEND_KEYS("APPROVAL NO", 승인번호)
→ SEND_KEYS("APPROVAL DATE", 승인일자)
→ TAP("결 제")
```

### 템플릿 C: AppPOS 리더기 결제

```
WAIT(3000)
→ ASSERT("결제수단 선택")
→ TAP_COORDINATE(리더기 결제)
→ MANUAL(30000, 카드리딩)
→ ASSERT("결제하기")
→ TAP("결제하기")
→ WAIT(3000)
```

### 템플릿 D: 결과 확인

```
WAIT(3000)
→ ASSERT("승인완료" 또는 "취소완료")
→ ASSERT(금액 일치)
```

---

## 6. 구현 전 확인 필요 사항

| # | 항목 | 상태 | 비고 |
|---|------|------|------|
| 1 | AppToApp_swift bundleId | **확인 완료** | kr.co.nicevan.apptoapp |
| 2 | URL Scheme 전체 파라미터 | **확인 완료** | apppos://pay?gubun=0100&price=... |
| 3 | 콜백 URL Scheme | **확인 완료** | returnURI=apptoapp2://pay |
| 4 | AppToApp_swift 버튼 accessibility id | **확인 필요** | Appium Inspector로 인스펙션 |
| 5 | 입력 필드 accessibility id | **확인 필요** | PRICE, APPROVAL NO 등 필드명 |
| 6 | "결 제" 하단 버튼 accessibility id | **확인 필요** | 띄어쓰기 포함 여부 |
| 7 | QR 결제 gubun 코드 | **확인 필요** | 0100과 다른 코드인지 |
| 8 | 현금영수증 gubun 코드 | **확인 필요** | 별도 코드 확인 |
| 9 | AppPOS 취소 화면 요소 | **확인 필요** | 취소 플로우의 버튼/텍스트명 |
| 10 | 결과 화면 요소 (콜백 후) | **확인 필요** | 승인완료/취소완료 표시 요소명 |

→ **4~10번은 Appium Inspector로 앱 인스펙션하면 바로 확인 가능합니다.**

---

## 7. 구현 순서

| 순서 | 작업 | 설명 |
|------|------|------|
| 1 | ACTIVATE_APP 구현 | AppiumService에 앱 전환 기능 추가 |
| 2 | Appium Inspector로 요소 인스펙션 | AppToApp_swift + AppPOS 취소화면 요소명 확보 |
| 3 | 시나리오 1 (신용결제) 완성 | 전체 플로우 검증 |
| 4 | 시나리오 2 (신용취소) 완성 | 취소 플로우 검증 |
| 5 | 나머지 6개 시나리오 | 템플릿 재활용하여 확장 |
