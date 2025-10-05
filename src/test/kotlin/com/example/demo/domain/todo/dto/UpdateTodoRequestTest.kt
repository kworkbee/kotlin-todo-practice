package com.example.demo.domain.todo.dto

import jakarta.validation.Validation
import jakarta.validation.Validator
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class UpdateTodoRequestTest {

    private lateinit var validator: Validator

    @BeforeEach
    fun setUp() {
        validator = Validation.buildDefaultValidatorFactory().validator
    }

    @Test
    fun `should create valid UpdateTodoRequest with all fields`() {
        // Given
        val request = UpdateTodoRequest(1L, "Valid Title", "Valid Content", true)

        // When
        val violations = validator.validate(request)

        // Then
        assertTrue(violations.isEmpty())
    }

    @Test
    fun `should create valid UpdateTodoRequest with null fields`() {
        // Given
        val request = UpdateTodoRequest(1L, null, null, null)

        // When
        val violations = validator.validate(request)

        // Then
        assertTrue(violations.isEmpty())
    }

    @Test
    fun `should fail validation when title is too long`() {
        // Given
        val longTitle = "A".repeat(101)
        val request = UpdateTodoRequest(1L, longTitle, "Valid Content", true)

        // When
        val violations = validator.validate(request)

        // Then
        assertFalse(violations.isEmpty())
        assertTrue(violations.any { it.propertyPath.toString() == "title" })
    }

    @Test
    fun `should fail validation when content is too long`() {
        // Given
        val longContent = "A".repeat(1001)
        val request = UpdateTodoRequest(1L, "Valid Title", longContent, true)

        // When
        val violations = validator.validate(request)

        // Then
        assertFalse(violations.isEmpty())
        assertTrue(violations.any { it.propertyPath.toString() == "content" })
    }

    @Test
    fun `should pass validation when title is exactly 100 characters`() {
        // Given
        val title = "A".repeat(100)
        val request = UpdateTodoRequest(1L, title, "Valid Content", true)

        // When
        val violations = validator.validate(request)

        // Then
        assertTrue(violations.isEmpty())
    }

    @Test
    fun `should pass validation when content is exactly 1000 characters`() {
        // Given
        val content = "A".repeat(1000)
        val request = UpdateTodoRequest(1L, "Valid Title", content, true)

        // When
        val violations = validator.validate(request)

        // Then
        assertTrue(violations.isEmpty())
    }
}
