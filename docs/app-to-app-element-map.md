# AppToApp_swift UI 요소 매핑

> 소스: Main.storyboard + ViewController.swift + Constant.swift
> bundleId: kr.co.nicevan.apptoapp

---

## 1. 거래구분 코드 (Constant.swift)

| gubun | 코드 | 결제수단 | 기능 |
|-------|------|---------|------|
| GUBUN_AUTH_IC | 0100 | 신용카드 (IC) | 결제 |
| GUBUN_CANCEL_IC | 0400 | 신용카드 (IC) | 취소 |
| GUBUN_AUTH_CASH | 0200 | 현금영수증 | 발급 |
| GUBUN_CANCEL_CASH | 0500 | 현금영수증 | 취소 |
| GUBUN_AUTH_APP | 0300 | 앱카드 | 결제 |
| GUBUN_CANCEL_APP | 0600 | 앱카드 | 취소 |
| GUBUN_INQUIRE | 0700 | - | 조회 |
| GUBUN_CARDBIN_INQUIRE | 0800 | - | 카드빈 조회 |
| GUBUN_READER_RESET | 0900 | - | 리더기 초기화 |
| GUBUN_AUTH_MONEYIC | 1000 | 현금IC | 결제 |
| GUBUN_CANCEL_MONEYIC | 1100 | 현금IC | 취소 |
| GUBUN_AUTH_NAVERPAY | 2000 | 네이버페이 | 결제 |
| GUBUN_CANCEL_NAVERPAY | 2100 | 네이버페이 | 취소 |
| GUBUN_AUTH_OCR | 1600 | OCR | 결제 |
| GUBUN_CANCEL_OCR | 1700 | OCR | 취소 |
| GUBUN_AUTH_OQ | 1800 | 하나(OQ) | 결제 |
| GUBUN_CANCEL_OQ | 1900 | 하나(OQ) | 취소 |

---

## 2. SegmentedControl (기능 선택)

### 사업자 유형 (selectBizTapped)
| 인덱스 | 텍스트 | 값 |
|--------|-------|-----|
| 0 | 다중사업자 | BIZ_TYPE_MULTI |
| 1 | 단독사업자 | BIZ_TYPE_SINGLE |

### 거래구분 (selectGubunTapped)
| 인덱스 | 텍스트 | 값 | Appium target |
|--------|-------|-----|--------------|
| 0 | 결제 | PAY_REQ_APPROVAL | "결제" |
| 1 | 취소 | PAY_REQ_CANCEL | "취소" |
| 2 | 조회 | PAY_REQ_INQUIRY | "조회" |
| 3 | CU결제 | PAY_REQ_CU_APPROVAL | "CU결제" |
| 4 | CUOCR | PAY_REQ_CU_OCR_APPROVAL | "CUOCR" |
| 5 | CUO취소 | PAY_REQ_CU_OCR_CANCEL | "CUO취소" |

### 결제수단 (payMethodTapped)
| 인덱스 | 텍스트 | 값 | Appium target |
|--------|-------|-----|--------------|
| 0 | 신용카드 | PAY_SELECT_CREDIT | "신용카드" |
| 1 | 앱카드 | PAY_SELECT_BARCODE | "앱카드" |
| 2 | 현금영수증 | PAY_SELECT_CASH | "현금영수증" |
| 3 | 현금IC | PAY_SELECT_MONEYIC | "현금IC" |
| 4 | NPay | PAY_SELECT_NAVERPAY | "NPay" |
| 5 | OCR | PAY_SELECT_OCR | "OCR" |
| 6 | 하나 | PAY_SELECT_OQ | "하나" |

---

## 3. 입력 필드 (TextField)

| 필드 변수명 | placeholder (Appium target) | 용도 |
|-----------|---------------------------|------|
| priceField | PRICE | 결제금액 |
| installmentField | INSTALLMENT(00) | 할부개월 |
| approvalDateField | APPROVAL DATE(YYMMDD) | 승인일자 (취소 시) |
| approvalNoField | APPROVAL NO | 승인번호 (취소 시) |
| oidField | OID (10DIGIT) | 주문번호 |
| customerNoField | CUSTOMER NO | 고객번호 |
| taxAmountField | 부가세(tax amount) | 부가세 |
| serviceAmountField | 봉사료(service amount) | 봉사료 |
| taxfreeAmountField | 비과세금액(taxfree amount) | 비과세 |
| cupDepositAmountField | 컵보증금(cupDeposit amount) | 컵보증금 |
| discountPriceField | 할인금액(discountPrice) | 할인금액 |
| connectNoField | 연결번호(connectNo) | 연결번호 |
| orgPriceField | OrgPrice | 원가격 |

---

## 4. 버튼 (Button)

| tag | 텍스트 (Appium target) | 기능 |
|-----|---------------------|------|
| 0 | (이통사 멤버십) | 멤버십 |
| 1 | (카드빈 조회) | 카드빈 조회 |
| 2 | 리더기 초기화 | 리더기 초기화 |
| **3** | **결 제** | **★ 결제 실행 (URL Scheme 호출)** |
| 4 | CU 체크 | CU 카드빈 조회 |
| 5 | CU OCR | CU OCR 조회 |

---

## 5. 토글 스위치 (Switch)

| tag | 기본 텍스트 | ON 텍스트 | 파라미터 |
|-----|-----------|----------|---------|
| 0 | 카드번호 OFF | 카드번호 ON | cardNoView |
| 1 | 사인 OFF | 사인 ON | noSign |
| 2 | 영수증 SHOW | 영수증 SKIP | noReceipt |
| 3 | 일반 취소 | 무카드 취소 | noCheckCancel |
| 4 | 프린터 출력 OFF | 프린터 OFF | printOff |
| 5 | 간소화 OFF | 간소화 ON | cashSimplify |
| 6 | 자진발급 OFF | 자진발급 ON | selfIssue |
| 7 | 은련카드 OFF | 은련카드 ON | overseaCup |

---

## 6. 앱투앱 시나리오 (확정, gubun 코드 포함)

### 전체 시나리오 매트릭스 (7수단 x 2기능 = 14개 + 조회 1 = 15개)

| # | 시나리오 | 거래구분 세그먼트 | 결제수단 세그먼트 | gubun |
|---|---------|---------------|---------------|-------|
| 1 | 신용카드 결제 | "결제" (idx:0) | "신용카드" (idx:0) | 0100 |
| 2 | 신용카드 취소 | "취소" (idx:1) | "신용카드" (idx:0) | 0400 |
| 3 | 앱카드 결제 | "결제" (idx:0) | "앱카드" (idx:1) | 0300 |
| 4 | 앱카드 취소 | "취소" (idx:1) | "앱카드" (idx:1) | 0600 |
| 5 | 현금영수증 발급 | "결제" (idx:0) | "현금영수증" (idx:2) | 0200 |
| 6 | 현금영수증 취소 | "취소" (idx:1) | "현금영수증" (idx:2) | 0500 |
| 7 | 현금IC 결제 | "결제" (idx:0) | "현금IC" (idx:3) | 1000 |
| 8 | 현금IC 취소 | "취소" (idx:1) | "현금IC" (idx:3) | 1100 |
| 9 | NPay 결제 | "결제" (idx:0) | "NPay" (idx:4) | 2000 |
| 10 | NPay 취소 | "취소" (idx:1) | "NPay" (idx:4) | 2100 |
| 11 | OCR 결제 | "결제" (idx:0) | "OCR" (idx:5) | 1600 |
| 12 | OCR 취소 | "취소" (idx:1) | "OCR" (idx:5) | 1700 |
| 13 | 하나 결제 | "결제" (idx:0) | "하나" (idx:6) | 1800 |
| 14 | 하나 취소 | "취소" (idx:1) | "하나" (idx:6) | 1900 |
| 15 | 거래 조회 | "조회" (idx:2) | - | 0700 |

### 시나리오 1: 신용카드 결제 (Step별 상세)

```
Job 1: AppToApp_swift 조작
  ST01  action  ACTIVATE_APP    value: "kr.co.nicevan.apptoapp"
  ST02  action  WAIT            value: "2000"
  ST03  action  TAP             target: "결제"          ← 거래구분 세그먼트 index:0
  ST04  action  TAP             target: "신용카드"      ← 결제수단 세그먼트 index:0
  ST05  action  TAP             target: "PRICE"         ← PRICE 필드 포커스
  ST06  action  SEND_KEYS       target: "PRICE"  value: "1004"
  ST07  action  TAP             target: "결 제"         ← 하단 결제 버튼 (tag:3)

Job 2: AppPOS 결제 처리
  ST08  action  WAIT            value: "3000"           ← AppPOS 전환 대기
  ST09  assert  ELEMENT_EXISTS  target: "결제수단 선택"
  ST10  action  TAP_COORDINATE  target: "170, 146"      ← 리더기 결제
  ST11  manual  WAIT            value: "30000"          ← 카드 리딩 (수동)
  ST12  assert  ELEMENT_EXISTS  target: "결제하기"
  ST13  action  TAP             target: "결제하기"
  ST14  action  WAIT            value: "3000"

Job 3: 결과 확인 (AppToApp_swift 복귀)
  ST15  action  WAIT            value: "3000"           ← 콜백 복귀 대기
  ST16  assert  ELEMENT_EXISTS  target: "PRICE"         ← 외부앱 화면 복귀 확인
```

### 시나리오 2: 신용카드 취소

```
Job 1: AppToApp_swift 조작
  ST01  action  ACTIVATE_APP    value: "kr.co.nicevan.apptoapp"
  ST02  action  WAIT            value: "2000"
  ST03  action  TAP             target: "취소"          ← 거래구분 index:1 (자동으로 이전결과 세팅)
  ST04  action  TAP             target: "신용카드"
  ST05  action  TAP             target: "결 제"

Job 2: AppPOS 취소 처리
  ST06  action  WAIT            value: "3000"
  ST07  manual  WAIT            value: "30000"          ← 카드 리딩 (수동)
  ST08  action  WAIT            value: "3000"

Job 3: 결과 확인
  ST09  action  WAIT            value: "3000"
  ST10  assert  ELEMENT_EXISTS  target: "PRICE"
```

> 참고: "취소" 세그먼트 선택 시 이전 결제 결과(승인번호, 금액, 일자)가 자동으로 필드에 세팅됨
> (ViewController.swift line 224~235)
