package com.example.demo.domain.todo.dto

import jakarta.validation.ConstraintViolation
import jakarta.validation.Validation
import jakarta.validation.Validator
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class CreateTodoRequestTest {

    private lateinit var validator: Validator

    @BeforeEach
    fun setUp() {
        validator = Validation.buildDefaultValidatorFactory().validator
    }

    @Test
    fun `should create valid CreateTodoRequest`() {
        // Given
        val request = CreateTodoRequest("Valid Title", "Valid Content")

        // When
        val violations = validator.validate(request)

        // Then
        assertTrue(violations.isEmpty())
    }

    @Test
    fun `should fail validation when title is blank`() {
        // Given
        val request = CreateTodoRequest("", "Valid Content")

        // When
        val violations = validator.validate(request)

        // Then
        assertFalse(violations.isEmpty())
        assertTrue(violations.any { it.propertyPath.toString() == "title" })
    }

    @Test
    fun `should fail validation when content is blank`() {
        // Given
        val request = CreateTodoRequest("Valid Title", "")

        // When
        val violations = validator.validate(request)

        // Then
        assertFalse(violations.isEmpty())
        assertTrue(violations.any { it.propertyPath.toString() == "content" })
    }

    @Test
    fun `should fail validation when title is too long`() {
        // Given
        val longTitle = "A".repeat(101)
        val request = CreateTodoRequest(longTitle, "Valid Content")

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
        val request = CreateTodoRequest("Valid Title", longContent)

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
        val request = CreateTodoRequest(title, "Valid Content")

        // When
        val violations = validator.validate(request)

        // Then
        assertTrue(violations.isEmpty())
    }

    @Test
    fun `should pass validation when content is exactly 1000 characters`() {
        // Given
        val content = "A".repeat(1000)
        val request = CreateTodoRequest("Valid Title", content)

        // When
        val violations = validator.validate(request)

        // Then
        assertTrue(violations.isEmpty())
    }
}
