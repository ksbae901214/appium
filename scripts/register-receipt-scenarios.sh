#!/bin/bash
# 영수증 재발행 시나리오 등록 (관리서버 9109)
# 사용법: bash scripts/register-receipt-scenarios.sh [SUITE_ID]
# SUITE_ID를 생략하면 새 Suite를 생성합니다.

set -e

API="http://localhost:9109/api/v1/scripts"
CT="Content-Type: application/json"
BY="system"

last_sc_id() { python3 -c "import sys,json; print(json.load(sys.stdin)['scenarios'][-1]['id'])"; }
last_job_id() { python3 -c "import sys,json; d=json.load(sys.stdin); sc=[s for s in d['scenarios'] if s['id']=='$1'][0]; print(sc['jobs'][-1]['id'])"; }

add_step() {
  local suite_id=$1 sc_id=$2 job_id=$3 data=$4
  curl -s -X POST "$API/suites/$suite_id/scenarios/$sc_id/jobs/$job_id/steps" -H "$CT" -d "$data" > /dev/null
}

echo "=== 영수증 재발행 시나리오 등록 시작 ==="

# Suite 결정 (인자로 받거나 새로 생성)
if [ -n "$1" ]; then
  SUITE_ID="$1"
  echo "기존 Suite 사용: $SUITE_ID"
else
  echo "[0] Suite 생성..."
  SUITE_ID=$(curl -s -X POST "$API/suites" -H "$CT" -d '{
    "name": "AppPOS 기본 테스트",
    "description": "AppPOS 전체 기능 테스트",
    "platform": "IOS",
    "bundleId": "kr.co.nicevan.apppos.ios",
    "createdBy": "'$BY'"
  }' | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
  echo "  Suite ID: $SUITE_ID"
fi

# ============================================================
# 시나리오 1: 영수증 SMS 전송
# ============================================================
echo ""
echo "[1/2] 시나리오: 영수증 SMS 전송 등록..."

SC1_ID=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios" -H "$CT" -d '{
  "name": "영수증 재발행 - SMS 전송",
  "description": "취소/영수증 → 거래 상세 → 영수증 재발행 → SMS 전송 → 메인 복귀",
  "platform": "IOS",
  "createdBy": "'$BY'"
}' | last_sc_id)
echo "  Scenario ID: $SC1_ID"

# --- Job 1: 취소/영수증 화면 진입 ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs" -H "$CT" -d '{
  "name": "취소/영수증 화면 진입",
  "createdBy": "'$BY'"
}' | last_job_id "$SC1_ID")
echo "  Job 1 (화면 진입): $JOB"

add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"메인 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"설정 메뉴 열기 (햄버거 버튼)","stepType":"action","actions":[{"type":"TAP_COORDINATE","target":"355, 105","description":"우측 상단 햄버거 메뉴 버튼"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"설정 메뉴 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"취소/영수증 버튼 탭","stepType":"action","actions":[{"type":"TAP","target":"취소/영수증","description":"취소/영수증 메뉴 선택"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"취소/영수증 목록 대기","stepType":"action","actions":[{"type":"WAIT","value":"2000","description":"목록 로딩 대기"}],"createdBy":"'$BY'"}'
echo "    Steps 5개 등록 완료"

# --- Job 2: 거래 상세 → 영수증 재발행 ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs" -H "$CT" -d '{
  "name": "거래 상세 및 영수증 재발행",
  "createdBy": "'$BY'"
}' | last_job_id "$SC1_ID")
echo "  Job 2 (거래 상세): $JOB"

add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"최근 거래 내역 첫번째 항목 탭","stepType":"action","actions":[{"type":"TAP_COORDINATE","target":"200, 420","description":"최근 5건 중 첫번째 거래 내역 탭"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"상세 내역 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"1500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"영수증 재발행"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"영수증 재발행 버튼 탭","stepType":"action","actions":[{"type":"TAP","target":"영수증 재발행","description":"영수증 재발행 버튼 클릭"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"영수증 전송 메뉴 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"영수증 SMS전송"}],"createdBy":"'$BY'"}'
echo "    Steps 4개 등록 완료"

# --- Job 3: SMS 전송 ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs" -H "$CT" -d '{
  "name": "SMS 전송 확인",
  "createdBy": "'$BY'"
}' | last_job_id "$SC1_ID")
echo "  Job 3 (SMS 전송): $JOB"

add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"영수증 SMS전송 탭","stepType":"action","actions":[{"type":"TAP","target":"영수증 SMS전송","description":"SMS 전송 메뉴 선택"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"SMS 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"3000","description":"새로운 메시지 화면 로딩 대기"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"SMS 화면 확인","stepType":"assert","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"SCREEN_CONTAINS","target":"새로운 메시지","description":"SMS 작성 화면이 표시되는지 확인"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"SMS 화면 닫기 (취소)","stepType":"action","actions":[{"type":"TAP","target":"취소","description":"SMS 화면 닫기"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"영수증 전송 메뉴 복귀 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"createdBy":"'$BY'"}'
echo "    Steps 5개 등록 완료"

# --- Job 4: 메인 화면 복귀 ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs" -H "$CT" -d '{
  "name": "메인 화면 복귀",
  "createdBy": "'$BY'"
}' | last_job_id "$SC1_ID")
echo "  Job 4 (메인 복귀): $JOB"

add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"메인화면으로 이동 탭","stepType":"action","actions":[{"type":"TAP","target":"메인화면으로 이동","description":"메인화면으로 이동 메뉴 선택"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"알림 팝업 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"확인 버튼 탭","stepType":"action","actions":[{"type":"TAP","target":"확인","description":"메인화면으로 이동하시겠습니까? 확인"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC1_ID" "$JOB" '{"name":"메인 화면 복귀 확인","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off","description":"숫자 키패드 표시 확인"}],"createdBy":"'$BY'"}'
echo "    Steps 4개 등록 완료"

# ============================================================
# 시나리오 2: 영수증 이메일 전송
# ============================================================
echo ""
echo "[2/2] 시나리오: 영수증 이메일 전송 등록..."

SC2_ID=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios" -H "$CT" -d '{
  "name": "영수증 재발행 - 이메일 전송",
  "description": "취소/영수증 → 거래 상세 → 영수증 재발행 → 이메일 전송 → 메인 복귀",
  "platform": "IOS",
  "createdBy": "'$BY'"
}' | last_sc_id)
echo "  Scenario ID: $SC2_ID"

# --- Job 1: 취소/영수증 화면 진입 (동일) ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs" -H "$CT" -d '{
  "name": "취소/영수증 화면 진입",
  "createdBy": "'$BY'"
}' | last_job_id "$SC2_ID")
echo "  Job 1 (화면 진입): $JOB"

add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"메인 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"설정 메뉴 열기 (햄버거 버튼)","stepType":"action","actions":[{"type":"TAP_COORDINATE","target":"355, 105","description":"우측 상단 햄버거 메뉴 버튼"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"설정 메뉴 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"취소/영수증 버튼 탭","stepType":"action","actions":[{"type":"TAP","target":"취소/영수증","description":"취소/영수증 메뉴 선택"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"취소/영수증 목록 대기","stepType":"action","actions":[{"type":"WAIT","value":"2000","description":"목록 로딩 대기"}],"createdBy":"'$BY'"}'
echo "    Steps 5개 등록 완료"

# --- Job 2: 거래 상세 → 영수증 재발행 (동일) ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs" -H "$CT" -d '{
  "name": "거래 상세 및 영수증 재발행",
  "createdBy": "'$BY'"
}' | last_job_id "$SC2_ID")
echo "  Job 2 (거래 상세): $JOB"

add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"최근 거래 내역 첫번째 항목 탭","stepType":"action","actions":[{"type":"TAP_COORDINATE","target":"200, 420","description":"최근 5건 중 첫번째 거래 내역 탭"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"상세 내역 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"1500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"영수증 재발행"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"영수증 재발행 버튼 탭","stepType":"action","actions":[{"type":"TAP","target":"영수증 재발행","description":"영수증 재발행 버튼 클릭"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"영수증 전송 메뉴 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"영수증 메일 전송"}],"createdBy":"'$BY'"}'
echo "    Steps 4개 등록 완료"

# --- Job 3: 이메일 전송 ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs" -H "$CT" -d '{
  "name": "이메일 전송 확인",
  "createdBy": "'$BY'"
}' | last_job_id "$SC2_ID")
echo "  Job 3 (이메일 전송): $JOB"

add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"영수증 메일 전송 탭","stepType":"action","actions":[{"type":"TAP","target":"영수증 메일 전송","description":"이메일 전송 메뉴 선택"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"이메일 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"3000","description":"이메일 작성 화면 로딩 대기"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"이메일 화면 확인","stepType":"assert","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"SCREEN_CONTAINS","target":"나이스정보통신","description":"영수증 이메일 본문이 표시되는지 확인"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"이메일 화면 닫기 (취소)","stepType":"action","actions":[{"type":"TAP","target":"취소","description":"이메일 화면 닫기"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"영수증 전송 메뉴 복귀 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"createdBy":"'$BY'"}'
echo "    Steps 5개 등록 완료"

# --- Job 4: 메인 화면 복귀 (동일) ---
JOB=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs" -H "$CT" -d '{
  "name": "메인 화면 복귀",
  "createdBy": "'$BY'"
}' | last_job_id "$SC2_ID")
echo "  Job 4 (메인 복귀): $JOB"

add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"메인화면으로 이동 탭","stepType":"action","actions":[{"type":"TAP","target":"메인화면으로 이동","description":"메인화면으로 이동 메뉴 선택"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"알림 팝업 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"확인 버튼 탭","stepType":"action","actions":[{"type":"TAP","target":"확인","description":"메인화면으로 이동하시겠습니까? 확인"}],"createdBy":"'$BY'"}'
add_step "$SUITE_ID" "$SC2_ID" "$JOB" '{"name":"메인 화면 복귀 확인","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off","description":"숫자 키패드 표시 확인"}],"createdBy":"'$BY'"}'
echo "    Steps 4개 등록 완료"

echo ""
echo "=== 등록 완료 ==="
echo "Suite: $SUITE_ID"
echo "  시나리오 1 (SMS 전송): $SC1_ID - 4 Jobs, 18 Steps"
echo "  시나리오 2 (이메일 전송): $SC2_ID - 4 Jobs, 18 Steps"
echo ""
echo "웹 UI에서 확인: http://localhost:9109/"
