package com.example.demo.exception

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class ValidationExceptionTest {

    @Test
    fun `should create ValidationException with message`() {
        // Given
        val message = "Validation failed"

        // When
        val exception = ValidationException(message)

        // Then
        assertEquals(message, exception.message)
        assertNull(exception.cause)
    }

    @Test
    fun `should create ValidationException with empty message`() {
        // Given & When
        val exception = ValidationException("")

        // Then
        assertEquals("", exception.message)
        assertNull(exception.cause)
    }
}
