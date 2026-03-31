#!/bin/bash
# 리더기 결제 시나리오 일괄 등록 (관리서버 9109)
# 사용법: bash scripts/register-payment-scenarios.sh

set -e

API="http://localhost:9109/api/v1/scripts"
CT="Content-Type: application/json"
BY="system"

# 응답에서 마지막 시나리오 ID 추출 (Suite 전체가 반환됨)
last_sc_id() { python3 -c "import sys,json; print(json.load(sys.stdin)['scenarios'][-1]['id'])"; }
# 특정 시나리오의 마지막 Job ID 추출
last_job_id() { python3 -c "import sys,json; d=json.load(sys.stdin); sc=[s for s in d['scenarios'] if s['id']=='$1'][0]; print(sc['jobs'][-1]['id'])"; }

echo "=== AppPOS 리더기 결제 시나리오 등록 시작 ==="

# --- Suite 생성 ---
echo "[1/5] Suite 생성..."
SUITE_ID=$(curl -s -X POST "$API/suites" -H "$CT" -d '{
  "name": "AppPOS 기본 테스트",
  "description": "AppPOS 리더기 결제 전체 플로우",
  "platform": "IOS",
  "bundleId": "kr.co.nicevan.apppos.ios",
  "createdBy": "'$BY'"
}' | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

echo "  Suite ID: $SUITE_ID"

# ============================================================
# 시나리오 1: 리더기 결제 (1,000원)
# ============================================================
echo ""
echo "[2/5] 시나리오 1: 리더기 결제 (1,000원) 등록..."

SC1_ID=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios" -H "$CT" -d '{
  "name": "리더기 결제 시나리오 (1,000원)",
  "description": "1,000원 입력 → 리더기 결제 → 카드 리딩 → 결제 → 메인 복귀",
  "platform": "IOS",
  "createdBy": "'$BY'"
}' | last_sc_id)

echo "  Scenario 1 ID: $SC1_ID"

# --- Job 1-1: 금액 입력 ---
JOB1_1=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs" -H "$CT" -d '{
  "name": "금액 입력",
  "createdBy": "'$BY'"
}' | last_job_id "$SC1_ID")
echo "  Job 1-1 (금액 입력): $JOB1_1"

# Steps for Job 1-1
for step_data in \
  '{"name":"앱 실행 대기","stepType":"action","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 1 입력","stepType":"action","actions":[{"type":"TAP","target":"number1 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (2)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (3)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"금액 입력 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"btn next"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs/$JOB1_1/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 6개 등록 완료"

# --- Job 1-2: 결제수단 선택 ---
JOB1_2=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs" -H "$CT" -d '{
  "name": "결제수단 선택",
  "createdBy": "'$BY'"
}' | last_job_id "$SC1_ID")
echo "  Job 1-2 (결제수단 선택): $JOB1_2"

for step_data in \
  '{"name":"화살표 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"btn next"}],"createdBy":"'$BY'"}' \
  '{"name":"결제수단 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제수단 선택"}],"createdBy":"'$BY'"}' \
  '{"name":"리더기 결제 선택","stepType":"action","actions":[{"type":"TAP_COORDINATE","target":"170, 146","description":"리더기 결제 영역 탭"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs/$JOB1_2/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 3개 등록 완료"

# --- Job 1-3: 카드 리딩 및 결제 ---
JOB1_3=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs" -H "$CT" -d '{
  "name": "카드 리딩 및 결제",
  "createdBy": "'$BY'"
}' | last_job_id "$SC1_ID")
echo "  Job 1-3 (카드 리딩 및 결제): $JOB1_3"

for step_data in \
  '{"name":"카드 리딩 완료 대기","stepType":"action","actions":[{"type":"WAIT","value":"30000","description":"카드 리딩 완료까지 최대 30초 대기"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제하기","description":"결제하기 버튼 표시 확인"}],"createdBy":"'$BY'"}' \
  '{"name":"결제하기 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"결제하기"}],"createdBy":"'$BY'"}' \
  '{"name":"결제 완료 대기","stepType":"action","actions":[{"type":"WAIT","value":"3000","description":"결제 처리 대기"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 이동 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"메인 화면 이동","description":"메인으로 돌아가기"}],"createdBy":"'$BY'"}' \
  '{"name":"확인 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"확인","description":"확인 버튼 터치"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 복귀 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off","description":"숫자 키패드 표시 확인"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC1_ID/jobs/$JOB1_3/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 6개 등록 완료"

# ============================================================
# 시나리오 2: 리더기 결제 (54,000원 서명)
# ============================================================
echo ""
echo "[3/5] 시나리오 2: 리더기 결제 (54,000원 서명) 등록..."

SC2_ID=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios" -H "$CT" -d '{
  "name": "리더기 결제 시나리오 (54,000원 서명)",
  "description": "54,000원 입력 → 리더기 결제 → 카드 리딩 → 결제 → 서명 → 결제 → 메인 복귀",
  "platform": "IOS",
  "createdBy": "'$BY'"
}' | last_sc_id)

echo "  Scenario 2 ID: $SC2_ID"

# --- Job 2-1: 금액 입력 (54000) ---
JOB2_1=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs" -H "$CT" -d '{
  "name": "금액 입력",
  "createdBy": "'$BY'"
}' | last_job_id "$SC2_ID")
echo "  Job 2-1 (금액 입력): $JOB2_1"

for step_data in \
  '{"name":"앱 실행 대기","stepType":"action","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 5 입력","stepType":"action","actions":[{"type":"TAP","target":"number5 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 4 입력","stepType":"action","actions":[{"type":"TAP","target":"number4 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (2)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (3)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"금액 입력 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"btn next"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs/$JOB2_1/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 7개 등록 완료"

# --- Job 2-2: 결제수단 선택 ---
JOB2_2=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs" -H "$CT" -d '{
  "name": "결제수단 선택",
  "createdBy": "'$BY'"
}' | last_job_id "$SC2_ID")
echo "  Job 2-2 (결제수단 선택): $JOB2_2"

for step_data in \
  '{"name":"화살표 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"btn next"}],"createdBy":"'$BY'"}' \
  '{"name":"결제수단 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제수단 선택"}],"createdBy":"'$BY'"}' \
  '{"name":"리더기 결제 선택","stepType":"action","actions":[{"type":"TAP_COORDINATE","target":"170, 146","description":"리더기 결제 영역 탭"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs/$JOB2_2/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 3개 등록 완료"

# --- Job 2-3: 카드 리딩 및 서명 결제 ---
JOB2_3=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs" -H "$CT" -d '{
  "name": "카드 리딩 및 서명 결제",
  "createdBy": "'$BY'"
}' | last_job_id "$SC2_ID")
echo "  Job 2-3 (카드 리딩 및 서명 결제): $JOB2_3"

for step_data in \
  '{"name":"카드 리딩 완료 대기","stepType":"action","actions":[{"type":"WAIT","value":"30000","description":"카드 리딩 완료까지 최대 30초 대기"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제하기","description":"결제하기 버튼 표시 확인"}],"createdBy":"'$BY'"}' \
  '{"name":"결제하기 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"결제하기"}],"createdBy":"'$BY'"}' \
  '{"name":"수동 서명 대기","stepType":"action","actions":[{"type":"WAIT","value":"4000","description":"수동 서명 입력 대기 (4초 후 자동으로 결제하기 클릭)"}],"createdBy":"'$BY'"}' \
  '{"name":"서명 후 결제하기 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"결제하기","description":"수동 서명 완료 후 결제하기"}],"createdBy":"'$BY'"}' \
  '{"name":"결제 완료 대기","stepType":"action","actions":[{"type":"WAIT","value":"3000","description":"결제 처리 대기"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 이동 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"메인 화면 이동","description":"메인으로 돌아가기"}],"createdBy":"'$BY'"}' \
  '{"name":"확인 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"확인","description":"확인 버튼 터치"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 복귀 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off","description":"숫자 키패드 표시 확인"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC2_ID/jobs/$JOB2_3/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 8개 등록 완료"

# ============================================================
# 시나리오 3: 현금영수증 결제 (1,000원)
# ============================================================
echo ""
echo "[4/5] 시나리오 3: 현금영수증 결제 (1,000원) 등록..."

SC3_ID=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios" -H "$CT" -d '{
  "name": "현금영수증 결제 시나리오 (1,000원)",
  "description": "1,000원 입력 → 현금영수증 선택 → 고객구분번호 입력 → 현금영수증 발급 → 메인 복귀",
  "platform": "IOS",
  "createdBy": "'$BY'"
}' | last_sc_id)

echo "  Scenario 3 ID: $SC3_ID"

# --- Job 3-1: 금액 입력 ---
JOB3_1=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC3_ID/jobs" -H "$CT" -d '{
  "name": "금액 입력",
  "createdBy": "'$BY'"
}' | last_job_id "$SC3_ID")
echo "  Job 3-1 (금액 입력): $JOB3_1"

for step_data in \
  '{"name":"앱 실행 대기","stepType":"action","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 1 입력","stepType":"action","actions":[{"type":"TAP","target":"number1 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (2)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (3)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"금액 입력 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"btn next"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC3_ID/jobs/$JOB3_1/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 6개 등록 완료"

# --- Job 3-2: 결제수단 선택 (현금영수증) ---
JOB3_2=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC3_ID/jobs" -H "$CT" -d '{
  "name": "결제수단 선택",
  "createdBy": "'$BY'"
}' | last_job_id "$SC3_ID")
echo "  Job 3-2 (결제수단 선택): $JOB3_2"

for step_data in \
  '{"name":"화살표 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"btn next"}],"createdBy":"'$BY'"}' \
  '{"name":"결제수단 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제수단 선택"}],"createdBy":"'$BY'"}' \
  '{"name":"현금영수증 선택","stepType":"action","actions":[{"type":"TAP","target":"현금영수증","description":"현금영수증 label 탭"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC3_ID/jobs/$JOB3_2/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 3개 등록 완료"

# --- Job 3-3: 고객구분번호 입력 및 현금영수증 발급 ---
JOB3_3=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC3_ID/jobs" -H "$CT" -d '{
  "name": "고객구분번호 입력 및 발급",
  "createdBy": "'$BY'"
}' | last_job_id "$SC3_ID")
echo "  Job 3-3 (고객구분번호 입력 및 발급): $JOB3_3"

for step_data in \
  '{"name":"고객구분번호 수동 입력 대기","stepType":"action","actions":[{"type":"WAIT","value":"8000","description":"사용자가 고객구분번호를 직접 입력할 때까지 8초 대기"}],"createdBy":"'$BY'"}' \
  '{"name":"현금영수증 발급 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"현금영수증 발급","description":"현금영수증 발급 버튼 탭"}],"createdBy":"'$BY'"}' \
  '{"name":"결제 완료 대기","stepType":"action","actions":[{"type":"WAIT","value":"3000","description":"결제 처리 대기"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 이동 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"메인 화면 이동","description":"메인으로 돌아가기"}],"createdBy":"'$BY'"}' \
  '{"name":"확인 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"확인","description":"확인 버튼 터치"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 복귀 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off","description":"숫자 키패드 표시 확인"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC3_ID/jobs/$JOB3_3/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 6개 등록 완료"

# ============================================================
# 시나리오 4: 카메라 결제 (1,000원)
# ============================================================
echo ""
echo "[5/5] 시나리오 4: 카메라 결제 (1,000원) 등록..."

SC4_ID=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios" -H "$CT" -d '{
  "name": "카메라 결제 시나리오 (1,000원)",
  "description": "1,000원 입력 → 카메라 결제 → 카드 리딩 → 결제하기 → 결제하기 → 메인 복귀",
  "platform": "IOS",
  "createdBy": "'$BY'"
}' | last_sc_id)

echo "  Scenario 4 ID: $SC4_ID"

# --- Job 4-1: 금액 입력 ---
JOB4_1=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC4_ID/jobs" -H "$CT" -d '{
  "name": "금액 입력",
  "createdBy": "'$BY'"
}' | last_job_id "$SC4_ID")
echo "  Job 4-1 (금액 입력): $JOB4_1"

for step_data in \
  '{"name":"앱 실행 대기","stepType":"action","actions":[{"type":"WAIT","value":"500"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 1 입력","stepType":"action","actions":[{"type":"TAP","target":"number1 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (2)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"숫자 0 입력 (3)","stepType":"action","actions":[{"type":"TAP","target":"number0 off"}],"createdBy":"'$BY'"}' \
  '{"name":"금액 입력 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"btn next"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC4_ID/jobs/$JOB4_1/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 6개 등록 완료"

# --- Job 4-2: 결제수단 선택 (카메라 결제) ---
JOB4_2=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC4_ID/jobs" -H "$CT" -d '{
  "name": "결제수단 선택",
  "createdBy": "'$BY'"
}' | last_job_id "$SC4_ID")
echo "  Job 4-2 (결제수단 선택): $JOB4_2"

for step_data in \
  '{"name":"화살표 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"btn next"}],"createdBy":"'$BY'"}' \
  '{"name":"결제수단 화면 대기","stepType":"action","actions":[{"type":"WAIT","value":"1000"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제수단 선택"}],"createdBy":"'$BY'"}' \
  '{"name":"카메라 결제 선택","stepType":"action","actions":[{"type":"TAP","target":"카메라 결제","description":"카메라 결제 label 탭"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC4_ID/jobs/$JOB4_2/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 3개 등록 완료"

# --- Job 4-3: 카드 리딩 및 결제 ---
JOB4_3=$(curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC4_ID/jobs" -H "$CT" -d '{
  "name": "카드 리딩 및 결제",
  "createdBy": "'$BY'"
}' | last_job_id "$SC4_ID")
echo "  Job 4-3 (카드 리딩 및 결제): $JOB4_3"

for step_data in \
  '{"name":"카드 리딩 완료 대기","stepType":"action","actions":[{"type":"WAIT","value":"30000","description":"카메라로 카드 리딩 완료까지 최대 30초 대기"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제하기","description":"결제하기 버튼 표시 확인"}],"createdBy":"'$BY'"}' \
  '{"name":"결제하기 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"결제하기","description":"첫 번째 결제하기 버튼 탭"}],"createdBy":"'$BY'"}' \
  '{"name":"다음 페이지 대기","stepType":"action","actions":[{"type":"WAIT","value":"2000","description":"다음 결제 페이지 로딩 대기"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"결제하기","description":"두 번째 결제하기 버튼 표시 확인"}],"createdBy":"'$BY'"}' \
  '{"name":"결제하기 버튼 클릭 (2차)","stepType":"action","actions":[{"type":"TAP","target":"결제하기","description":"두 번째 결제하기 버튼 탭"}],"createdBy":"'$BY'"}' \
  '{"name":"결제 완료 대기","stepType":"action","actions":[{"type":"WAIT","value":"3000","description":"결제 처리 대기"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 이동 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"메인 화면 이동","description":"메인으로 돌아가기"}],"createdBy":"'$BY'"}' \
  '{"name":"확인 버튼 클릭","stepType":"action","actions":[{"type":"TAP","target":"확인","description":"확인 버튼 터치"}],"createdBy":"'$BY'"}' \
  '{"name":"메인 화면 복귀 확인","stepType":"action","actions":[{"type":"WAIT","value":"100"}],"asserts":[{"type":"ELEMENT_EXISTS","target":"number1 off","description":"숫자 키패드 표시 확인"}],"createdBy":"'$BY'"}'
do
  curl -s -X POST "$API/suites/$SUITE_ID/scenarios/$SC4_ID/jobs/$JOB4_3/steps" -H "$CT" -d "$step_data" > /dev/null
done
echo "    Steps 8개 등록 완료"

echo ""
echo "=== 등록 완료 ==="
echo "Suite: $SUITE_ID"
echo "  시나리오 1 (1,000원): $SC1_ID - 3 Jobs, 15 Steps"
echo "  시나리오 2 (54,000원 서명): $SC2_ID - 3 Jobs, 18 Steps"
echo "  시나리오 3 (현금영수증 1,000원): $SC3_ID - 3 Jobs, 15 Steps"
echo "  시나리오 4 (카메라 결제 1,000원): $SC4_ID - 3 Jobs, 17 Steps"
echo ""
echo "웹 UI에서 확인: http://localhost:9109/"
