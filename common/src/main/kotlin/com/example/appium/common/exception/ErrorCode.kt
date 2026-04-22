package com.example.appium.common.exception

enum class ErrorCode(val code: String, val message: String) {
    SUCCESS("0000", "성공"),

    // 1xxx 인증
    INVALID_TOKEN("1001", "유효하지 않은 인증 토큰입니다."),
    INVALID_API_TOKEN("1003", "유효하지 않은 API 토큰입니다."),
    NO_DEVICE_PERMISSION("1004", "테스트 단말기에 대한 접근 권한이 없습니다."),
    NO_APP_PERMISSION("1005", "해당 앱에 대한 접근 권한이 없습니다."),

    // 2xxx 로케이터
    APP_NOT_FOUND("2001", "앱 정보를 찾을 수 없습니다."),
    LOCATOR_EMPTY("2002", "등록된 로케이터가 없습니다."),

    // 3xxx 테스트 잡
    NO_JOB_EXECUTABLE("3001", "현재 실행 가능한 테스트 시나리오가 없습니다."),
    NO_IDLE_DEVICE("3002", "현재 유휴 테스트 기기가 없습니다."),

    // 4xxx 테스트 제어
    TEST_ALREADY_RUNNING("4001", "테스트가 이미 실행 중입니다."),
    TEST_NOT_FOUND("4002", "테스트를 찾을 수 없습니다."),
    TEST_ALREADY_COMPLETED("4003", "테스트가 이미 완료되었습니다."),

    // 9xxx 서버
    INTERNAL_ERROR("9999", "내부 서버 오류가 발생했습니다.")
}
