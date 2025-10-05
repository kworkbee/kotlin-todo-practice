package com.example.demo.controller

import com.example.demo.domain.todo.dto.*
import com.example.demo.service.TodoService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.http.HttpStatus
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.test.StepVerifier
import java.time.LocalDateTime

@ExtendWith(MockitoExtension::class)
class TodoControllerTest {

    @Mock
    private lateinit var todoService: TodoService

    private lateinit var todoController: TodoController

    @BeforeEach
    fun setUp() {
        todoController = TodoController(todoService)
    }

    @Test
    fun `getTodoList should return all todos for user`() {
        // Given
        val userId = "user123"
        val todos = listOf(
            createTodoListResponse(1L, "Todo 1", "Content 1", false, userId),
            createTodoListResponse(2L, "Todo 2", "Content 2", true, userId)
        )
        
        `when`(todoService.getTodoList(userId)).thenReturn(Flux.fromIterable(todos))

        // When & Then
        StepVerifier.create(todoController.getTodoList(userId))
            .expectNextCount(2)
            .verifyComplete()
    }

    @Test
    fun `getTodoById should return todo when found`() {
        // Given
        val userId = "user123"
        val id = 1L
        val todo = createTodoListResponse(id, "Todo Title", "Todo Content", false, userId)
        
        `when`(todoService.getTodoById(userId, id)).thenReturn(Mono.just(todo))

        // When & Then
        StepVerifier.create(todoController.getTodoById(userId, id))
            .expectNextMatches { 
                it.id == id && 
                it.title == "Todo Title" && 
                it.userId == userId 
            }
            .verifyComplete()
    }

    @Test
    fun `createTodo should create and return new todo`() {
        // Given
        val userId = "user123"
        val request = CreateTodoRequest("New Todo", "New Content")
        val createdTodo = createCreatedTodoResponse(1L, "New Todo", "New Content", false, userId)
        
        `when`(todoService.createTodo(userId, request)).thenReturn(Mono.just(createdTodo))

        // When & Then
        StepVerifier.create(todoController.createTodo(userId, request))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.CREATED &&
                response.body?.id == 1L &&
                response.body?.title == "New Todo"
            }
            .verifyComplete()
    }

    @Test
    fun `updateTodo should update existing todo`() {
        // Given
        val userId = "user123"
        val id = 1L
        val request = UpdateTodoRequest(id, "Updated Title", "Updated Content", true)
        val updatedTodo = createUpdatedTodoResponse(id, "Updated Title", "Updated Content", true, userId)
        
        `when`(todoService.updateTodo(userId, request)).thenReturn(Mono.just(updatedTodo))

        // When & Then
        StepVerifier.create(todoController.updateTodo(userId, id, request))
            .expectNextMatches { 
                it.id == id && 
                it.title == "Updated Title" && 
                it.completed == true 
            }
            .verifyComplete()
    }

    @Test
    fun `deleteTodo should delete todo and return no content`() {
        // Given
        val userId = "user123"
        val id = 1L
        
        `when`(todoService.deleteTodo(userId, id)).thenReturn(Mono.empty())

        // When & Then
        StepVerifier.create(todoController.deleteTodo(userId, id))
            .expectNextMatches { response ->
                response.statusCode == HttpStatus.NO_CONTENT
            }
            .verifyComplete()
    }

    @Test
    fun `getTodoList should return empty list when no todos`() {
        // Given
        val userId = "user123"
        
        `when`(todoService.getTodoList(userId)).thenReturn(Flux.empty())

        // When & Then
        StepVerifier.create(todoController.getTodoList(userId))
            .verifyComplete()
    }

    @Test
    fun `updateTodo should handle path variable id`() {
        // Given
        val userId = "user123"
        val id = 1L
        val request = UpdateTodoRequest(id, "Updated Title", "Updated Content", true)
        val updatedTodo = createUpdatedTodoResponse(id, "Updated Title", "Updated Content", true, userId)
        
        `when`(todoService.updateTodo(userId, request)).thenReturn(Mono.just(updatedTodo))

        // When & Then
        StepVerifier.create(todoController.updateTodo(userId, id, request))
            .expectNextCount(1)
            .verifyComplete()
    }

    private fun createTodoListResponse(
        id: Long,
        title: String,
        content: String,
        completed: Boolean,
        userId: String
    ): TodoListResponse {
        val now = LocalDateTime.now()
        return TodoListResponse(
            id = id,
            title = title,
            content = content,
            completed = completed,
            userId = userId,
            createdAt = now,
            updatedAt = now
        )
    }

    private fun createCreatedTodoResponse(
        id: Long,
        title: String,
        content: String,
        completed: Boolean,
        userId: String
    ): CreatedTodoResponse {
        val now = LocalDateTime.now()
        return CreatedTodoResponse(
            id = id,
            title = title,
            content = content,
            completed = completed,
            userId = userId,
            createdAt = now,
            updatedAt = now
        )
    }

    private fun createUpdatedTodoResponse(
        id: Long,
        title: String,
        content: String,
        completed: Boolean,
        userId: String
    ): UpdatedTodoResponse {
        val now = LocalDateTime.now()
        return UpdatedTodoResponse(
            id = id,
            title = title,
            content = content,
            completed = completed,
            userId = userId,
            createdAt = now,
            updatedAt = now
        )
    }
}