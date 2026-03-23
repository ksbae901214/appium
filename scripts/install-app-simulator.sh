#!/usr/bin/env bash
set -euo pipefail

# 설정
IPA_PATH="${1:-/Users/kyusik/Downloads/20240618/AppPOS.ipa}"
DEVICE_NAME="${2:-iPhone 15 Pro}"
BUNDLE_ID="${3:-kr.co.nicevan.apppos.ent.ios}"

echo "=== APP 테스트 자동화 - 시뮬레이터 앱 설치 ==="
echo "IPA: $IPA_PATH"
echo "Device: $DEVICE_NAME"
echo "Bundle ID: $BUNDLE_ID"
echo ""

# 1. IPA에서 .app 추출
echo "[1/6] IPA에서 .app 추출 중..."
WORK_DIR=$(mktemp -d)
cp "$IPA_PATH" "$WORK_DIR/app.zip"
unzip -q "$WORK_DIR/app.zip" -d "$WORK_DIR"
APP_PATH=$(find "$WORK_DIR/Payload" -name "*.app" -maxdepth 1 | head -1)

if [ -z "$APP_PATH" ]; then
    echo "ERROR: .app bundle not found in IPA"
    rm -rf "$WORK_DIR"
    exit 1
fi
echo "   → $(basename "$APP_PATH")"

# 2. 아키텍처 및 플랫폼 확인
echo "[2/6] 바이너리 확인..."
EXEC_NAME=$(defaults read "$APP_PATH/Info.plist" CFBundleExecutable 2>/dev/null)
PLATFORM=$(defaults read "$APP_PATH/Info.plist" DTPlatformName 2>/dev/null || echo "unknown")
ARCHS=$(lipo -info "$APP_PATH/$EXEC_NAME" 2>/dev/null | awk -F': ' '{print $NF}')
echo "   → Platform: $PLATFORM, Arch: $ARCHS"

if [ "$PLATFORM" = "iphoneos" ]; then
    echo ""
    echo "   ⚠️  이 앱은 실제 디바이스(iphoneos)용 빌드입니다."
    echo "   시뮬레이터에서 실행하려면 'iphonesimulator'용 빌드가 필요합니다."
    echo ""
    echo "   해결 방법:"
    echo "   1. Xcode에서 시뮬레이터 타겟으로 빌드 (권장)"
    echo "      → Product > Destination > iPhone 15 Pro Simulator"
    echo "      → Product > Build"
    echo "      → .app 파일 경로: ~/Library/Developer/Xcode/DerivedData/.../Build/Products/Debug-iphonesimulator/AppPOS.app"
    echo ""
    echo "   2. 실제 디바이스로 테스트"
    echo "      → 실제 iPhone USB 연결 후 아래 명령 실행:"
    echo "      → ideviceinstaller -i '$IPA_PATH'"
    echo ""
    echo "   그래도 시뮬레이터 설치를 시도합니다 (Apple Silicon에서만 가능)..."
    echo ""
fi

# 3. 시뮬레이터 부팅
echo "[3/6] 시뮬레이터 부팅 중... ($DEVICE_NAME)"
DEVICE_UDID=$(xcrun simctl list devices available | grep "$DEVICE_NAME" | head -1 | grep -oE '\(([A-F0-9-]+)\)' | head -1 | tr -d '()')

if [ -z "$DEVICE_UDID" ]; then
    echo "ERROR: Device '$DEVICE_NAME' not found"
    echo "Available devices:"
    xcrun simctl list devices available | grep "iPhone"
    rm -rf "$WORK_DIR"
    exit 1
fi

DEVICE_STATE=$(xcrun simctl list devices | grep "$DEVICE_UDID" | grep -o "(Booted)\|(Shutdown)" | tr -d '()')
if [ "$DEVICE_STATE" != "Booted" ]; then
    xcrun simctl boot "$DEVICE_UDID"
    echo "   → Booted ($DEVICE_UDID)"
else
    echo "   → Already booted ($DEVICE_UDID)"
fi

# 4. Simulator.app 열기
echo "[4/6] Simulator UI 열기..."
open -a Simulator
sleep 3

# 5. 코드사인 제거 + ad-hoc 재서명 + 설치
echo "[5/6] 앱 설치 중..."
xcrun simctl uninstall "$DEVICE_UDID" "$BUNDLE_ID" 2>/dev/null || true

# 코드사인 제거 후 ad-hoc 서명 (시뮬레이터 호환)
codesign --remove-signature "$APP_PATH" 2>/dev/null || true
find "$APP_PATH/Frameworks" -name "*.framework" -exec codesign --remove-signature {} \; 2>/dev/null || true
find "$APP_PATH/Frameworks" -name "*.dylib" -exec codesign --remove-signature {} \; 2>/dev/null || true
codesign --force --sign - --deep "$APP_PATH" 2>/dev/null || true

xcrun simctl install "$DEVICE_UDID" "$APP_PATH"
echo "   → 설치 완료"

# 6. 앱 실행
echo "[6/6] 앱 실행 중..."
if xcrun simctl launch "$DEVICE_UDID" "$BUNDLE_ID" 2>&1; then
    echo "   → $BUNDLE_ID 실행 성공"
else
    echo ""
    echo "   ⚠️  앱 실행 실패 — iphoneos 전용 빌드는 시뮬레이터에서 실행이 제한됩니다."
    echo "   앱은 설치되어 있으므로 시뮬레이터 홈 화면에서 아이콘을 탭하거나,"
    echo "   시뮬레이터용 빌드(.app)를 사용해주세요."
    echo ""
    echo "   앱 설치 여부 확인:"
    echo "   xcrun simctl listapps $DEVICE_UDID | grep $BUNDLE_ID"
fi

# 정리
rm -rf "$WORK_DIR"

echo ""
echo "=== 결과 ==="
echo "Device UDID: $DEVICE_UDID"
echo "Bundle ID: $BUNDLE_ID"
echo ""
echo "Appium 테스트 실행 (시뮬레이터용 빌드 필요):"
echo "  appium --relaxed-security &"
echo "  ./gradlew :appium-tests:test \\"
echo "    -Dplatform.name=iOS \\"
echo "    -Ddevice.name='$DEVICE_NAME' \\"
echo "    -Dbundle.id=$BUNDLE_ID \\"
echo "    -Ddevice.udid=$DEVICE_UDID"
