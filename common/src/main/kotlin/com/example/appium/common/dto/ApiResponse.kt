package com.example.appium.common.dto

import com.example.appium.common.exception.ErrorCode

data class ApiResponse<T>(
    val data: T? = null,
    val result: String = "SUCCESS",
    val message: String = "성공",
    val resultCode: String = "0000"
) {
    companion object {
        fun <T> ok(data: T? = null): ApiResponse<T> =
            ApiResponse(data = data)

        fun <T> fail(code: ErrorCode): ApiResponse<T> =
            ApiResponse(
                data = null,
                result = "FAIL",
                message = code.message,
                resultCode = code.code
            )
    }
}
