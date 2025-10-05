package com.example.demo.exception

import com.example.demo.domain.error.ErrorResponse
import com.example.demo.domain.error.FieldError
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.support.WebExchangeBindException
import reactor.core.publisher.Mono

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(WebExchangeBindException::class)
    fun handleValidationException(ex: WebExchangeBindException): Mono<ResponseEntity<ErrorResponse>> {
        logger.warn("Validation error occurred: {}", ex.message, ex)
        
        val fieldErrors = ex.bindingResult.fieldErrors.map { fieldError ->
            FieldError(
                field = fieldError.field,
                message = fieldError.defaultMessage ?: "Invalid value",
                rejectedValue = fieldError.rejectedValue
            )
        }
        
        val errorResponse = ErrorResponse(
            status = 400,
            error = "Bad Request",
            message = "입력 데이터가 유효하지 않습니다",
            details = fieldErrors
        )
        
        return Mono.just(ResponseEntity.badRequest().body(errorResponse))
    }

    @ExceptionHandler(TodoNotFoundException::class)
    fun handleTodoNotFoundException(ex: TodoNotFoundException): Mono<ResponseEntity<ErrorResponse>> {
        logger.info("Todo not found: {}", ex.message)
        
        val errorResponse = ErrorResponse(
            status = 404,
            error = "Not Found",
            message = ex.message ?: "Todo not found or access denied"
        )
        
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse))
    }

    @ExceptionHandler(ValidationException::class)
    fun handleValidationException(ex: ValidationException): Mono<ResponseEntity<ErrorResponse>> {
        logger.warn("Validation error: {}", ex.message, ex)
        
        val errorResponse = ErrorResponse(
            status = 400,
            error = "Bad Request",
            message = ex.message ?: "Validation failed"
        )
        
        return Mono.just(ResponseEntity.badRequest().body(errorResponse))
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): Mono<ResponseEntity<ErrorResponse>> {
        logger.info("Illegal argument: {}", ex.message)
        
        val errorResponse = ErrorResponse(
            status = 404,
            error = "Not Found",
            message = ex.message ?: "Resource not found or access denied"
        )
        
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse))
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): Mono<ResponseEntity<ErrorResponse>> {
        logger.error("Unexpected error occurred", ex)
        
        val errorResponse = ErrorResponse(
            status = 500,
            error = "Internal Server Error",
            message = "An unexpected error occurred"
        )
        
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse))
    }
}
