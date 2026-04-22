#!/bin/bash
# v0.5 모델 기반 현금영수증 1,004원 시나리오 등록
# 사용법: bash scripts/register-cash-receipt.sh
# 전제: 관리서버 9109 기동 중

set -e

MGMT="http://localhost:9109/api/v1"
CT="Content-Type: application/json"

# python3로 JSON payload를 안전하게 빌드한다 (공백 들어간 값 word-split 방지)
json() { python3 -c 'import json,sys; print(json.dumps(dict(x.split("=",1) for x in sys.argv[1:])))' "$@"; }
# 숫자 필드를 위한 변형 (KEY:INT=VAL)
json_typed() {
python3 - <<'EOF' "$@"
import json, sys
d = {}
for a in sys.argv[1:]:
    k, v = a.split("=", 1)
    if k.endswith(":INT"):
        d[k[:-4]] = int(v) if v else None
    elif v == "":
        d[k] = None
    else:
        d[k] = v
print(json.dumps(d))
EOF
}
extract() { python3 -c "import sys,json; print(json.load(sys.stdin).get('$1',''))"; }
post() { curl -s -X POST "$MGMT/$1" -H "$CT" -d "$2"; }

echo "=== v0.5 현금영수증 시나리오 등록 ==="

USER_ID=$(post users "$(json userName=에이전트 userKey=KEY00001 createdBy=system)" | extract userId)
echo "[1/7] User   → $USER_ID"

APP_ID=$(post apps "$(json appName=AppPOS aosPackageName=kr.co.nicevan.apppos.ent iosPackageName=kr.co.nicevan.apppos.ios createdBy=system)" | extract appId)
echo "[2/7] App    → $APP_ID"

DEVICE_ID=$(post devices "$(json_typed deviceName=iPhone-15 udid=00008110-000000000000000E osType:INT=1 deviceType:INT=0 osVersion=17.4 createdBy=system)" | extract deviceId)
echo "[3/7] Device → $DEVICE_ID"

# ---- 4. 로케이터 9개 ----
echo "[4/7] Locator 9개..."
create_locator() {
  local NAME=$1 IOS=$2 AOS=$3 DESC=$4
  post locators "$(json locatorName="$NAME" appId="$APP_ID" locatorType=0 aosValue="$AOS" iosValue="$IOS" locatorDesc="$DESC" createdBy=system)" | extract locatorId
}
LOC_NUM_0=$(create_locator  "KEYPAD_NUM_0"             "number0 off"     "btn_num_0"          "숫자 0")
LOC_NUM_1=$(create_locator  "KEYPAD_NUM_1"             "number1 off"     "btn_num_1"          "숫자 1")
LOC_NUM_4=$(create_locator  "KEYPAD_NUM_4"             "number4 off"     "btn_num_4"          "숫자 4")
LOC_NEXT=$(create_locator   "KEYPAD_NEXT"              "btn next"        "btn_next"           "다음")
LOC_TITLE=$(create_locator  "PAY_METHOD_TITLE"         "결제수단 선택"   "결제수단 선택"      "결제수단 화면 제목")
LOC_CASH=$(create_locator   "PAY_METHOD_CASH_RECEIPT"  "현금영수증"      "cash_receipt"       "현금영수증 선택")
LOC_ISSUE=$(create_locator  "CASH_RECEIPT_ISSUE_BTN"   "현금영수증 발급" "btn_issue"          "발급 버튼")
LOC_HOME=$(create_locator   "RESULT_HOME_BTN"          "메인 화면 이동"  "btn_home"           "메인 복귀")
LOC_OK=$(create_locator     "DIALOG_CONFIRM_BTN"       "확인"            "android:button1"    "확인 다이얼로그")
echo "        $LOC_NUM_0 $LOC_NUM_1 $LOC_NUM_4 $LOC_NEXT $LOC_TITLE $LOC_CASH $LOC_ISSUE $LOC_HOME $LOC_OK"

# ---- 5. 시나리오 ----
SC_ID=$(post scenarios "$(json_typed scName=현금영수증-1004원 appId="$APP_ID" deviceId="$DEVICE_ID" osType:INT=1 createdBy=system)" | extract scId)
echo "[5/7] Scen   → $SC_ID"

create_job() {
  post scenarios/jobs "$(json jobName="$1" scId="$SC_ID" createdBy=system)" | extract jobId
}
create_step() {
  local JOB=$1 SEQ=$2 TYPE=$3 LOCATOR=$4 VALUE=$5 NAME=$6
  local args=(stepName="$NAME" jobId="$JOB" stepType="$TYPE" "stepSeq:INT=$SEQ" createdBy=system)
  [ -n "$LOCATOR" ] && args+=(locatorId="$LOCATOR")
  [ -n "$VALUE" ]   && args+=(inputValue="$VALUE")
  post scenarios/steps "$(json_typed "${args[@]}")" > /dev/null
}

echo "[6/7] Jobs + Steps..."
JOB1=$(create_job "금액 입력")
create_step "$JOB1" 1 "CHECK"  "$LOC_NUM_1" ""     "키패드 표시 확인"
create_step "$JOB1" 2 "TAP"    "$LOC_NUM_1" ""     "1 입력"
create_step "$JOB1" 3 "TAP"    "$LOC_NUM_0" ""     "0 입력"
create_step "$JOB1" 4 "TAP"    "$LOC_NUM_0" ""     "0 입력 (2)"
create_step "$JOB1" 5 "TAP"    "$LOC_NUM_4" ""     "4 입력 (1004)"
create_step "$JOB1" 6 "CHECK"  "$LOC_NEXT"  ""     "다음 버튼 확인"

JOB2=$(create_job "결제수단 선택")
create_step "$JOB2" 1 "TAP"    "$LOC_NEXT"  ""     "다음 탭"
create_step "$JOB2" 2 "CHECK"  "$LOC_TITLE" ""     "결제수단 화면 확인"
create_step "$JOB2" 3 "TAP"    "$LOC_CASH"  ""     "현금영수증 선택"

JOB3=$(create_job "발급 및 메인 복귀")
create_step "$JOB3" 1 "MANUAL" ""           "8000" "고객구분번호 수동 입력 (8초)"
create_step "$JOB3" 2 "TAP"    "$LOC_ISSUE" ""     "발급 버튼 탭"
create_step "$JOB3" 3 "MANUAL" ""           "3000" "결제 처리 (3초)"
create_step "$JOB3" 4 "TAP"    "$LOC_HOME"  ""     "메인 이동"
create_step "$JOB3" 5 "TAP"    "$LOC_OK"    ""     "확인"
create_step "$JOB3" 6 "CHECK"  "$LOC_NUM_1" ""     "메인 복귀 확인"

# ---- 7. 플랜 그룹 ----
PG_RESP=$(curl -s -X POST "$MGMT/plan-groups" -H "$CT" -d @- <<EOF
{
  "planGroupName": "현금영수증 테스트",
  "planGroupDesc": "1004원 현금영수증 1회 실행",
  "scenarioIds": ["$SC_ID"],
  "deviceIds": ["$DEVICE_ID"],
  "createdBy": "system"
}
EOF
)
PG_ID=$(echo "$PG_RESP" | extract planGroupId)
echo "[7/7] Plan   → $PG_ID"

echo ""
echo "=== 등록 완료 ==="
echo "  User:     $USER_ID  (USER_KEY=KEY00001)"
echo "  App:      $APP_ID"
echo "  Device:   $DEVICE_ID"
echo "  Scenario: $SC_ID"
echo "  PlanGrp:  $PG_ID"
echo ""
echo "웹 UI: http://localhost:9109/"
