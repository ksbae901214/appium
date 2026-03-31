# Task 012: 기존 코드 모듈 이관

- **Phase**: 3-4 ~ 3-5
- **Status**: pending
- **Priority**: high
- **Depends on**: 011
- **Blocks**: 013

## 목표

`server/` 모듈의 코드를 common, script-management, script-control로 이관한다.

## 이관 매핑

### → common 모듈

| 기존 (server/src/main/kotlin/.../appium/) | 이관 (common/src/main/kotlin/.../common/) |
|-------------------------------------------|-------------------------------------------|
| entity/*.kt (8개) | entity/*.kt |
| repository/*.kt (8개) | repository/*.kt |
| model/TestModels.kt | model/Enums.kt + model/TestModels.kt |
| dto/ScriptRequest.kt | dto/ScriptRequest.kt |
| dto/ScriptResponse.kt | dto/ScriptResponse.kt |
| dto/ErrorResponse.kt | dto/ErrorResponse.kt |
| util/IdGenerator.kt | util/IdGenerator.kt |

패키지 변경: `com.example.appium` → `com.example.appium.common`

### → script-management 모듈

| 기존 | 이관 (management/src/main/kotlin/.../management/) |
|------|---------------------------------------------------|
| config/CorsConfig.kt | config/CorsConfig.kt |
| config/GlobalExceptionHandler.kt | config/GlobalExceptionHandler.kt |
| controller/HealthController.kt | controller/HealthController.kt |
| controller/ScriptController.kt | controller/ScriptController.kt |
| service/ScriptService.kt | service/ScriptService.kt |
| resources/static/index.html | resources/static/index.html |
| resources/db/migration/*.sql | resources/db/migration/*.sql |

신규 파일:
- `ManagementApplication.kt` — Spring Boot main class
- `controller/ResultController.kt` — 결과 조회 (관리 화면용)
- `resources/application.yml` — port: 9109

패키지: `com.example.appium.management`
`@ComponentScan(basePackages = ["com.example.appium"])` — common 패키지도 스캔

### → script-control 모듈

| 기존 | 이관 (control/src/main/kotlin/.../control/) |
|------|---------------------------------------------|
| config/CorsConfig.kt | config/CorsConfig.kt (복사) |
| config/GlobalExceptionHandler.kt | config/GlobalExceptionHandler.kt (복사) |
| controller/HealthController.kt | controller/HealthController.kt (복사) |
| controller/ExecutionController.kt | controller/ExecutionController.kt |
| controller/DeviceController.kt | controller/DeviceController.kt |
| service/ExecutionService.kt | service/ExecutionService.kt |
| service/AppiumService.kt | service/AppiumService.kt |

신규 파일:
- `ControlApplication.kt` — Spring Boot main class
- `service/DeviceService.kt` — 기기 DB 관리
- `resources/application.yml` — port: 9119

패키지: `com.example.appium.control`

### → 삭제

| 파일/디렉토리 | 비고 |
|---------------|------|
| `server/` 디렉토리 전체 | 모든 코드가 3개 모듈로 이관된 후 삭제 |

## import 수정

이관 후 모든 파일에서 import 경로 수정:
```kotlin
// 기존
import com.example.appium.model.*
import com.example.appium.dto.*

// 변경
import com.example.appium.common.model.*
import com.example.appium.common.dto.*
```

## 검증

```bash
# 1. 전체 컴파일
./gradlew compileKotlin

# 2. 관리서버 기동
./gradlew :script-management:bootRun
# → http://localhost:9109 접속 확인
# → http://localhost:9109/api/v1/scripts/suites 응답 확인

# 3. 제어서버 기동
./gradlew :script-control:bootRun
# → http://localhost:9119/api/health 응답 확인

# 4. server/ 디렉토리가 더 이상 빌드에 포함되지 않는지 확인
```
