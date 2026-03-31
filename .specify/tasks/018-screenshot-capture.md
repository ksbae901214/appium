# Task 018: Step 실행 시 스크린샷 자동 캡처

- **Phase**: 6
- **Status**: pending
- **Priority**: high
- **Depends on**: 014
- **Blocks**: -

## 목표

각 Step 실행 시(특히 실패 시) Appium 스크린샷을 자동 캡처하여 저장한다.

## 작업 내용

### 1. ScreenshotService 생성

```kotlin
@Service
class ScreenshotService(private val appiumService: AppiumService) {

    private val screenshotDir = "screenshots"

    fun capture(sessionId: String, resultId: String, stepId: String): String? {
        // Appium screenshot API 호출
        // Base64 이미지 → 파일 저장
        // 경로 반환: "screenshots/RS000001/ST000003.png"
    }
}
```

### 2. Appium Screenshot API

```kotlin
// AppiumService에 추가
fun takeScreenshot(sessionId: String): String? {
    val response = httpGet("$appiumUrl/session/$sessionId/screenshot")
    return extractJsonValue(response, "value")  // Base64 encoded
}
```

### 3. ExecutionService 연동

Step 실행 후 (특히 실패 시) 스크린샷 캡처:
```kotlin
val screenshotPath = if (stepStatus != "S") {
    screenshotService.capture(sessionId, resultId, stepId) ?: ""
} else ""

// AT_STEP_RESULT.SCREENSHOT_PATH에 저장
```

### 4. 정적 파일 서빙

스크린샷 파일을 웹에서 조회할 수 있도록 정적 리소스 매핑.

## 검증

- Step 실패 시 스크린샷 파일 생성 확인
- AT_STEP_RESULT.SCREENSHOT_PATH에 경로 저장 확인
- 웹 UI에서 스크린샷 이미지 표시 확인
