#!/usr/bin/env bash
set -euo pipefail

echo "=== Appium Server Startup ==="

# Check Node.js
if ! command -v node &>/dev/null; then
    echo "ERROR: Node.js is not installed. Install it first: https://nodejs.org"
    exit 1
fi

# Check Appium
if ! command -v appium &>/dev/null; then
    echo "Appium not found. Installing..."
    npm install -g appium
fi

# Check UiAutomator2 driver
if ! appium driver list --installed 2>/dev/null | grep -q "uiautomator2"; then
    echo "Installing UiAutomator2 driver..."
    appium driver install uiautomator2
fi

echo "Starting Appium server on port 4723..."
appium --address 127.0.0.1 --port 4723 --relaxed-security
