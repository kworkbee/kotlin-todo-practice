package com.example.demo.exception

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.http.HttpStatus
import org.springframework.validation.BindingResult
import org.springframework.validation.FieldError
import org.springframework.web.bind.support.WebExchangeBindException
import reactor.core.publisher.Mono
import reactor.test.StepVerifier

@ExtendWith(MockitoExtension::class)
class GlobalExceptionHandlerTest {

    private lateinit var globalExceptionHandler: GlobalExceptionHandler

    @BeforeEach
    fun setUp() {
        globalExceptionHandler = GlobalExceptionHandler()
    }

    @Test
    fun `handleTodoNotFoundException should return not found`() {
        // Given
        val exception = TodoNotFoundException("Todo not found")

        // When & Then
        StepVerifier.create(globalExceptionHandler.handleTodoNotFoundException(exception))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.NOT_FOUND &&
                response.body?.status == 404 &&
                response.body?.error == "Not Found" &&
                response.body?.message == "Todo not found"
            }
            .verifyComplete()
    }

    @Test
    fun `handleValidationException with custom exception should return bad request`() {
        // Given
        val exception = ValidationException("Custom validation error")

        // When & Then
        StepVerifier.create(globalExceptionHandler.handleValidationException(exception))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.BAD_REQUEST &&
                response.body?.status == 400 &&
                response.body?.error == "Bad Request" &&
                response.body?.message == "Custom validation error"
            }
            .verifyComplete()
    }

    @Test
    fun `handleIllegalArgumentException should return not found`() {
        // Given
        val exception = IllegalArgumentException("Invalid argument")

        // When & Then
        StepVerifier.create(globalExceptionHandler.handleIllegalArgumentException(exception))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.NOT_FOUND &&
                response.body?.status == 404 &&
                response.body?.error == "Not Found" &&
                response.body?.message == "Invalid argument"
            }
            .verifyComplete()
    }

    @Test
    fun `handleGenericException should return internal server error`() {
        // Given
        val exception = RuntimeException("Unexpected error")

        // When & Then
        StepVerifier.create(globalExceptionHandler.handleGenericException(exception))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.INTERNAL_SERVER_ERROR &&
                response.body?.status == 500 &&
                response.body?.error == "Internal Server Error" &&
                response.body?.message == "An unexpected error occurred"
            }
            .verifyComplete()
    }

    @Test
    fun `handleTodoNotFoundException should handle empty message`() {
        // Given
        val exception = TodoNotFoundException("")

        // When & Then
        StepVerifier.create(globalExceptionHandler.handleTodoNotFoundException(exception))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.NOT_FOUND
            }
            .verifyComplete()
    }

    @Test
    fun `handleIllegalArgumentException should handle empty message`() {
        // Given
        val exception = IllegalArgumentException("")

        // When & Then
        StepVerifier.create(globalExceptionHandler.handleIllegalArgumentException(exception))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.NOT_FOUND
            }
            .verifyComplete()
    }

    @Test
    fun `handleValidationException with custom should handle empty message`() {
        // Given
        val exception = ValidationException("")

        // When & Then
        StepVerifier.create(globalExceptionHandler.handleValidationException(exception))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.BAD_REQUEST
            }
            .verifyComplete()
    }
}