#!/usr/bin/env bash
set -euo pipefail

echo "=== Environment Check ==="

errors=0

# Java
if command -v java &>/dev/null; then
    echo "[OK] Java: $(java --version 2>&1 | head -1)"
else
    echo "[FAIL] Java not found. Install JDK 17+"
    ((errors++))
fi

# Node.js
if command -v node &>/dev/null; then
    echo "[OK] Node.js: $(node --version)"
else
    echo "[FAIL] Node.js not found. Install from https://nodejs.org"
    ((errors++))
fi

# Android SDK
if [ -n "${ANDROID_HOME:-}" ] && [ -d "$ANDROID_HOME" ]; then
    echo "[OK] ANDROID_HOME: $ANDROID_HOME"
else
    echo "[WARN] ANDROID_HOME not set. Required for Appium Android tests."
    echo "       Set it: export ANDROID_HOME=\$HOME/Library/Android/sdk"
fi

# Appium
if command -v appium &>/dev/null; then
    echo "[OK] Appium: $(appium --version 2>/dev/null)"
else
    echo "[INFO] Appium not installed. Run: npm install -g appium"
fi

# ADB
if command -v adb &>/dev/null; then
    echo "[OK] ADB: $(adb version | head -1)"
    echo "     Connected devices:"
    adb devices -l 2>/dev/null | tail -n +2 | head -5
else
    echo "[WARN] ADB not found. Install Android platform-tools."
fi

echo ""
if [ $errors -gt 0 ]; then
    echo "=== $errors critical issue(s) found ==="
    exit 1
else
    echo "=== Environment OK ==="
fi
