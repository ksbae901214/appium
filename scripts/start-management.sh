#!/bin/bash
echo "Starting Script Management Server (port 9109)..."
cd "$(dirname "$0")/.."
./gradlew :script-management:bootRun
