#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "=== Running Tests ==="

echo ""
echo "[1/2] Server unit tests..."
cd "$PROJECT_DIR"
./gradlew :server:test

echo ""
echo "[2/2] Appium E2E tests (requires running server + Appium + emulator)..."
./gradlew :appium-tests:test \
    -Dserver.url="${SERVER_URL:-http://localhost:9090}" \
    -Dappium.url="${APPIUM_URL:-http://localhost:4723}"

echo ""
echo "=== All tests completed ==="
