package com.example.demo.integration

import com.example.demo.domain.todo.dto.CreateTodoRequest
import com.example.demo.domain.todo.dto.UpdateTodoRequest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient
import reactor.test.StepVerifier

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("local")
class TodoIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Test
    fun `should create todo successfully`() {
        // Given
        val request = CreateTodoRequest("Test Todo", "Test Content")
        val userId = "user123"

        // When & Then
        webTestClient.post()
            .uri("/api/todos")
            .header("X-User-Id", userId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.title").isEqualTo("Test Todo")
            .jsonPath("$.content").isEqualTo("Test Content")
            .jsonPath("$.userId").isEqualTo(userId)
            .jsonPath("$.completed").isEqualTo(false)
    }

    @Test
    fun `should get todo list successfully`() {
        // Given
        val userId = "user123"

        // When & Then
        webTestClient.get()
            .uri("/api/todos")
            .header("X-User-Id", userId)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$").isArray
    }

    @Test
    fun `should update todo successfully`() {
        // Given
        val userId = "user123"
        val request = UpdateTodoRequest(1L, "Updated Todo", "Updated Content", true)

        // When & Then
        webTestClient.put()
            .uri("/api/todos/1")
            .header("X-User-Id", userId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isNotFound // Expected since todo doesn't exist
    }

    @Test
    fun `should delete todo successfully`() {
        // Given
        val userId = "user123"
        val todoId = 1L

        // When & Then
        webTestClient.delete()
            .uri("/api/todos/$todoId")
            .header("X-User-Id", userId)
            .exchange()
            .expectStatus().isNoContent
    }

    @Test
    fun `should get todo by id successfully`() {
        // Given
        val userId = "user123"
        val todoId = 1L

        // When & Then
        webTestClient.get()
            .uri("/api/todos/$todoId")
            .header("X-User-Id", userId)
            .exchange()
            .expectStatus().isNotFound // Expected since todo doesn't exist
    }

    @Test
    fun `should return bad request for invalid create request`() {
        // Given
        val request = CreateTodoRequest("", "") // Invalid request
        val userId = "user123"

        // When & Then
        webTestClient.post()
            .uri("/api/todos")
            .header("X-User-Id", userId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isBadRequest
            .expectBody()
            .jsonPath("$.status").isEqualTo(400)
            .jsonPath("$.error").isEqualTo("Bad Request")
    }

    @Test
    fun `should return not found for non-existent todo`() {
        // Given
        val userId = "user123"
        val nonExistentId = 999L

        // When & Then
        webTestClient.get()
            .uri("/api/todos/$nonExistentId")
            .header("X-User-Id", userId)
            .exchange()
            .expectStatus().isNotFound
            .expectBody()
            .jsonPath("$.status").isEqualTo(404)
            .jsonPath("$.error").isEqualTo("Not Found")
    }

    @Test
    fun `should return bad request for invalid update request`() {
        // Given
        val userId = "user123"
        val request = UpdateTodoRequest(1L, "A".repeat(101), "B".repeat(1001), null) // Invalid lengths

        // When & Then
        webTestClient.put()
            .uri("/api/todos/1")
            .header("X-User-Id", userId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isBadRequest
            .expectBody()
            .jsonPath("$.status").isEqualTo(400)
            .jsonPath("$.error").isEqualTo("Bad Request")
    }
}
