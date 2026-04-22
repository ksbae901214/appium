package com.example.appium.control.config

import com.example.appium.common.dto.ApiResponse
import com.example.appium.common.exception.ApiException
import com.example.appium.common.exception.ErrorCode
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ApiException::class)
    fun handleApi(ex: ApiException): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.ok(ApiResponse.fail(ex.errorCode))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.ok(ApiResponse.fail(ErrorCode.INVALID_TOKEN))

    @ExceptionHandler(Exception::class)
    fun handleGeneral(ex: Exception): ResponseEntity<ApiResponse<Nothing>> {
        log.error("unhandled error", ex)
        return ResponseEntity.ok(ApiResponse.fail(ErrorCode.INTERNAL_ERROR))
    }
}
