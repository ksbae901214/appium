# Task 016: Android 플랫폼 지원

- **Phase**: 5
- **Status**: pending
- **Priority**: medium
- **Depends on**: 014
- **Blocks**: -

## 목표

AppiumService에 Android(UiAutomator2) 세션 생성과 요소 탐색을 추가한다.

## 작업 내용

### 1. Appium 세션 생성 분기

```kotlin
fun createSession(suite: TestSuite, device: DeviceEntity): String? {
    return when (suite.platform) {
        Platform.IOS -> createIosSession(suite, device)
        Platform.ANDROID -> createAndroidSession(suite, device)
    }
}
```

### 2. Android 세션 생성

```kotlin
private fun createAndroidSession(suite: TestSuite, device: DeviceEntity): String? {
    val capsJson = """
    {
        "capabilities": {
            "firstMatch": [{
                "platformName": "Android",
                "appium:automationName": "UiAutomator2",
                "appium:appPackage": "${suite.appPackage}",
                "appium:appActivity": "${suite.appActivity}",
                "appium:udid": "${device.udid}",
                "appium:deviceName": "${device.deviceName}",
                "appium:noReset": true,
                "appium:autoGrantPermissions": true
            }]
        }
    }
    """
    val response = httpPost("$appiumUrl/session", capsJson)
    sessionId = extractJsonValue(response, "sessionId")
    return sessionId
}
```

### 3. 요소 탐색 전략 분리

```kotlin
private fun findElement(sessionId: String, target: String, platform: Platform): String? {
    val strategies = when (platform) {
        Platform.IOS -> listOf(
            "accessibility id" to target,
            "-ios class chain" to "**/XCUIElementTypeButton[`@name == '$target'`]",
            "-ios class chain" to "**/XCUIElementTypeStaticText[`@name == '$target'`]",
            "-ios class chain" to "**/XCUIElementTypeTextField[`@name == '$target'`]"
        )
        Platform.ANDROID -> listOf(
            "accessibility id" to target,
            "-android uiautomator" to "new UiSelector().description(\"$target\")",
            "-android uiautomator" to "new UiSelector().text(\"$target\")",
            "-android uiautomator" to "new UiSelector().resourceId(\"$target\")"
        )
    }
    // ... 기존 탐색 로직
}
```

### 4. iOS 하드코딩 제거

기존 AppiumService.createSession()에서 하드코딩된 값 제거:
- `udid: "00008130-..."` → DeviceEntity.udid에서 조회
- `updatedWDABundleId` → iOS 전용 설정으로 분리

## 검증

- Android 에뮬레이터 연결 후 세션 생성 성공
- Android 앱 요소 탐색 성공
- iOS와 Android 동일 시나리오 실행 가능
