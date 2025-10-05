package com.example.demo.domain.error

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.time.LocalDateTime

class ErrorResponseTest {

    @Test
    fun `should create ErrorResponse with all fields`() {
        // Given
        val timestamp = LocalDateTime.now()
        val fieldErrors = listOf(
            FieldError("field1", "message1", "value1"),
            FieldError("field2", "message2", "value2")
        )

        // When
        val errorResponse = ErrorResponse(
            timestamp = timestamp,
            status = 400,
            error = "Bad Request",
            message = "Validation failed",
            details = fieldErrors
        )

        // Then
        assertEquals(timestamp, errorResponse.timestamp)
        assertEquals(400, errorResponse.status)
        assertEquals("Bad Request", errorResponse.error)
        assertEquals("Validation failed", errorResponse.message)
        assertEquals(2, errorResponse.details?.size)
        assertEquals("field1", errorResponse.details?.get(0)?.field)
        assertEquals("message1", errorResponse.details?.get(0)?.message)
        assertEquals("value1", errorResponse.details?.get(0)?.rejectedValue)
    }

    @Test
    fun `should create ErrorResponse with default timestamp`() {
        // Given & When
        val errorResponse = ErrorResponse(
            status = 500,
            error = "Internal Server Error",
            message = "Something went wrong"
        )

        // Then
        assertNotNull(errorResponse.timestamp)
        assertEquals(500, errorResponse.status)
        assertEquals("Internal Server Error", errorResponse.error)
        assertEquals("Something went wrong", errorResponse.message)
        assertNull(errorResponse.details)
    }

    @Test
    fun `should create FieldError with all fields`() {
        // Given & When
        val fieldError = FieldError("testField", "testMessage", "testValue")

        // Then
        assertEquals("testField", fieldError.field)
        assertEquals("testMessage", fieldError.message)
        assertEquals("testValue", fieldError.rejectedValue)
    }
}
