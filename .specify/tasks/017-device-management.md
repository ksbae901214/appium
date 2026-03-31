# Task 017: 기기 관리 API (AT_DEVICE_INFO CRUD)

- **Phase**: 6
- **Status**: pending
- **Priority**: high
- **Depends on**: 014
- **Blocks**: -

## 목표

테스트 기기를 DB에 등록/조회/삭제하고, 기기 상태(AVAILABLE/IN_USE/OFFLINE)를 관리한다.

## 작업 내용

### 1. DeviceService 생성

```kotlin
@Service
class DeviceService(
    private val deviceRepository: DeviceRepository,
    private val idGenerator: IdGenerator
) {
    fun findAll(): List<DeviceEntity>
    fun findAvailable(): List<DeviceEntity>
    fun findById(id: String): DeviceEntity?
    fun register(request: RegisterDeviceRequest): DeviceEntity
    fun updateStatus(id: String, status: String): DeviceEntity?
    fun delete(id: String): Boolean
}
```

### 2. DeviceController API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/device/list | 전체 기기 목록 |
| GET | /api/v1/device/available | 사용 가능 기기 목록 |
| POST | /api/v1/device/register | 기기 등록 |
| PUT | /api/v1/device/{id}/status | 상태 변경 |
| DELETE | /api/v1/device/{id} | 기기 삭제 |

### 3. 실행 시 기기 잠금

```kotlin
// ExecutionService에서 실행 시작 시
deviceService.updateStatus(deviceId, "IN_USE")

// 실행 완료/중지 시
deviceService.updateStatus(deviceId, "AVAILABLE")
```

### 4. 기존 시뮬레이터 API 유지

기존 DeviceController의 시뮬레이터 관련 API는 그대로 유지.

## 검증

- 기기 등록 → DV000001 ID 생성
- 사용 가능 기기 조회
- 실행 시 IN_USE → 완료 시 AVAILABLE 전환
