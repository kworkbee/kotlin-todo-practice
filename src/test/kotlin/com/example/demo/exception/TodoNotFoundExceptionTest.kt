package com.example.demo.exception

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class TodoNotFoundExceptionTest {

    @Test
    fun `should create TodoNotFoundException with message`() {
        // Given
        val message = "Todo not found"

        // When
        val exception = TodoNotFoundException(message)

        // Then
        assertEquals(message, exception.message)
        assertNull(exception.cause)
    }

    @Test
    fun `should create TodoNotFoundException with empty message`() {
        // Given & When
        val exception = TodoNotFoundException("")

        // Then
        assertEquals("", exception.message)
        assertNull(exception.cause)
    }
}
