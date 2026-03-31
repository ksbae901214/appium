#!/bin/bash
echo "Starting Script Control Server (port 9119)..."
cd "$(dirname "$0")/.."
./gradlew :script-control:bootRun
