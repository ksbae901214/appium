# Task 013: 실행 스크립트 업데이트

- **Phase**: 3-6
- **Status**: pending
- **Priority**: medium
- **Depends on**: 012
- **Blocks**: 014

## 목표

서버 분리에 맞춰 실행 스크립트를 업데이트한다.

## 작업 내용

### 파일: `scripts/start-management.sh`

```bash
#!/bin/bash
echo "Starting Script Management Server (port 9109)..."
cd "$(dirname "$0")/.."
./gradlew :script-management:bootRun
```

### 파일: `scripts/start-control.sh`

```bash
#!/bin/bash
echo "Starting Script Control Server (port 9119)..."
cd "$(dirname "$0")/.."
./gradlew :script-control:bootRun
```

### 파일: `scripts/start-all.sh` (업데이트)

```bash
#!/bin/bash
echo "Starting all servers..."
cd "$(dirname "$0")/.."

./gradlew :script-management:bootRun &
MGMT_PID=$!

./gradlew :script-control:bootRun &
CTRL_PID=$!

echo "Management Server PID: $MGMT_PID (port 9109)"
echo "Control Server PID: $CTRL_PID (port 9119)"

trap "kill $MGMT_PID $CTRL_PID 2>/dev/null" EXIT
wait
```

### 기존 스크립트 정리

- `scripts/start-server.sh` → 삭제 또는 start-management.sh로 대체

## 검증

```bash
chmod +x scripts/start-management.sh scripts/start-control.sh scripts/start-all.sh
./scripts/start-all.sh
# → 두 서버 모두 기동 확인
# → curl http://localhost:9109/api/health
# → curl http://localhost:9119/api/health
```
