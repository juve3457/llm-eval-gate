package com.portfolio.llmeval.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(DatasetNotFoundException::class)
    fun handleDatasetNotFound(exception: DatasetNotFoundException): ResponseEntity<Map<String, Any>> =
        errorResponse(HttpStatus.NOT_FOUND, exception.message ?: "Dataset not found")

    @ExceptionHandler(DuplicateDatasetNameException::class)
    fun handleDuplicateDatasetName(exception: DuplicateDatasetNameException): ResponseEntity<Map<String, Any>> =
        errorResponse(HttpStatus.CONFLICT, exception.message ?: "Dataset name already exists")

    @ExceptionHandler(RunNotFoundException::class)
    fun handleRunNotFound(exception: RunNotFoundException): ResponseEntity<Map<String, Any>> =
        errorResponse(HttpStatus.NOT_FOUND, exception.message ?: "Eval run not found")

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(exception: IllegalArgumentException): ResponseEntity<Map<String, Any>> =
        errorResponse(HttpStatus.BAD_REQUEST, exception.message ?: "Invalid argument")

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(exception: MethodArgumentNotValidException): ResponseEntity<Map<String, Any>> {
        val fieldErrors = exception.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }
        val body = linkedMapOf<String, Any>(
            "status" to HttpStatus.BAD_REQUEST.value(),
            "message" to "Validation failed",
            "timestamp" to Instant.now(),
            "errors" to fieldErrors
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body)
    }

    private fun errorResponse(status: HttpStatus, message: String): ResponseEntity<Map<String, Any>> {
        val body = linkedMapOf<String, Any>(
            "status" to status.value(),
            "message" to message,
            "timestamp" to Instant.now()
        )
        return ResponseEntity.status(status).body(body)
    }
}
