#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
cd "$PROJECT_DIR"

echo "=== APP 테스트 자동화 서비스 시작 ==="

# 1. Appium 서버
if curl -s http://localhost:4723/status 2>/dev/null | grep -q "ready"; then
    echo "[OK] Appium 서버 이미 실행 중"
else
    echo "[>>] Appium 서버 시작 중..."
    appium --address 127.0.0.1 --port 4723 --relaxed-security &>/tmp/appium.log &
    sleep 3
    echo "[OK] Appium 서버 시작됨 (http://localhost:4723)"
fi

# 2. 스크립트 관리 서버 (port 9109)
if curl -s http://localhost:9109/api/health 2>/dev/null | grep -q "UP"; then
    echo "[OK] 스크립트 관리 서버 이미 실행 중"
else
    echo "[>>] 스크립트 관리 서버 시작 중..."
    ./gradlew :script-management:bootRun &>/tmp/script-management.log &
    for i in $(seq 1 15); do
        if curl -s http://localhost:9109/api/health 2>/dev/null | grep -q "UP"; then break; fi
        sleep 2
    done
    echo "[OK] 스크립트 관리 서버 시작됨 (http://localhost:9109)"
fi

# 3. 스크립트 제어 서버 (port 9119)
if curl -s http://localhost:9119/api/health 2>/dev/null | grep -q "UP"; then
    echo "[OK] 스크립트 제어 서버 이미 실행 중"
else
    echo "[>>] 스크립트 제어 서버 시작 중..."
    ./gradlew :script-control:bootRun &>/tmp/script-control.log &
    for i in $(seq 1 15); do
        if curl -s http://localhost:9119/api/health 2>/dev/null | grep -q "UP"; then break; fi
        sleep 2
    done
    echo "[OK] 스크립트 제어 서버 시작됨 (http://localhost:9119)"
fi

# 4. iPhone 확인
DEVICE=$(ideviceinfo -k DeviceName 2>/dev/null || echo "")
if [ -n "$DEVICE" ]; then
    echo "[OK] iPhone 연결됨: $DEVICE"
else
    echo "[!!] iPhone이 연결되어 있지 않습니다. USB로 연결해주세요."
fi

echo ""
echo "=== 준비 완료 ==="
echo "스크립트 관리: http://localhost:9109/"
echo "스크립트 제어: http://localhost:9119/"
