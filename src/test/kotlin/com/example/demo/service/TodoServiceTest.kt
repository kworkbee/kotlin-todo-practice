package com.example.demo.service

import com.example.demo.domain.todo.Todo
import com.example.demo.domain.todo.dto.*
import com.example.demo.domain.todo.repository.TodoRepository
import com.example.demo.exception.TodoNotFoundException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.test.StepVerifier
import java.time.LocalDateTime

@ExtendWith(MockitoExtension::class)
class TodoServiceTest {

    @Mock
    private lateinit var todoRepository: TodoRepository

    private lateinit var todoService: TodoServiceImpl

    @BeforeEach
    fun setUp() {
        todoService = TodoServiceImpl(todoRepository)
    }

    @Test
    fun `getTodoList should return all todos for user`() {
        // Given
        val userId = "user123"
        val todos = listOf(
            createTodo(1L, "Todo 1", "Content 1", false, userId),
            createTodo(2L, "Todo 2", "Content 2", true, userId)
        )
        
        `when`(todoRepository.findByUserId(userId)).thenReturn(Flux.fromIterable(todos))

        // When & Then
        StepVerifier.create(todoService.getTodoList(userId))
            .expectNextMatches { it.id == 1L && it.title == "Todo 1" && it.userId == userId }
            .expectNextMatches { it.id == 2L && it.title == "Todo 2" && it.userId == userId }
            .verifyComplete()
    }

    @Test
    fun `createTodo should create and return new todo`() {
        // Given
        val userId = "user123"
        val request = CreateTodoRequest("New Todo", "New Content")
        val savedTodo = createTodo(1L, "New Todo", "New Content", false, userId)
        
        `when`(todoRepository.save(any())).thenReturn(Mono.just(savedTodo))

        // When & Then
        StepVerifier.create(todoService.createTodo(userId, request))
            .expectNextMatches { 
                it.id == 1L && 
                it.title == "New Todo" && 
                it.content == "New Content" && 
                it.userId == userId 
            }
            .verifyComplete()

        verify(todoRepository).save(any())
    }

    @Test
    fun `updateTodo should update existing todo`() {
        // Given
        val userId = "user123"
        val request = UpdateTodoRequest(1L, "Updated Title", "Updated Content", true)
        val existingTodo = createTodo(1L, "Original Title", "Original Content", false, userId)
        val updatedTodo = createTodo(1L, "Updated Title", "Updated Content", true, userId)
        
        `when`(todoRepository.findByIdAndUserId(1L, userId)).thenReturn(Mono.just(existingTodo))
        `when`(todoRepository.save(any())).thenReturn(Mono.just(updatedTodo))

        // When & Then
        StepVerifier.create(todoService.updateTodo(userId, request))
            .expectNextMatches { 
                it.id == 1L && 
                it.title == "Updated Title" && 
                it.content == "Updated Content" && 
                it.completed == true 
            }
            .verifyComplete()

        verify(todoRepository).findByIdAndUserId(1L, userId)
        verify(todoRepository).save(any())
    }

    @Test
    fun `updateTodo should throw exception when todo not found`() {
        // Given
        val userId = "user123"
        val request = UpdateTodoRequest(1L, "Updated Title", "Updated Content", true)
        
        `when`(todoRepository.findByIdAndUserId(1L, userId)).thenReturn(Mono.empty())

        // When & Then
        StepVerifier.create(todoService.updateTodo(userId, request))
            .expectError(TodoNotFoundException::class.java)
            .verify()

        verify(todoRepository).findByIdAndUserId(1L, userId)
        verify(todoRepository, never()).save(any())
    }

    @Test
    fun `deleteTodo should delete todo for user`() {
        // Given
        val userId = "user123"
        val id = 1L
        
        `when`(todoRepository.deleteByIdAndUserId(id, userId)).thenReturn(Mono.empty())

        // When & Then
        StepVerifier.create(todoService.deleteTodo(userId, id))
            .verifyComplete()

        verify(todoRepository).deleteByIdAndUserId(id, userId)
    }

    @Test
    fun `getTodoById should return todo when found`() {
        // Given
        val userId = "user123"
        val id = 1L
        val todo = createTodo(id, "Todo Title", "Todo Content", false, userId)
        
        `when`(todoRepository.findByIdAndUserId(id, userId)).thenReturn(Mono.just(todo))

        // When & Then
        StepVerifier.create(todoService.getTodoById(userId, id))
            .expectNextMatches { 
                it.id == id && 
                it.title == "Todo Title" && 
                it.content == "Todo Content" && 
                it.userId == userId 
            }
            .verifyComplete()
    }

    @Test
    fun `getTodoById should throw exception when todo not found`() {
        // Given
        val userId = "user123"
        val id = 1L
        
        `when`(todoRepository.findByIdAndUserId(id, userId)).thenReturn(Mono.empty())

        // When & Then
        StepVerifier.create(todoService.getTodoById(userId, id))
            .expectError(TodoNotFoundException::class.java)
            .verify()
    }

    @Test
    fun `updateTodo should update only title when other fields are null`() {
        // Given
        val userId = "user123"
        val request = UpdateTodoRequest(1L, "Updated Title", null, null)
        val existingTodo = createTodo(1L, "Original Title", "Original Content", false, userId)
        val updatedTodo = createTodo(1L, "Updated Title", "Original Content", false, userId)
        
        `when`(todoRepository.findByIdAndUserId(1L, userId)).thenReturn(Mono.just(existingTodo))
        `when`(todoRepository.save(any())).thenReturn(Mono.just(updatedTodo))

        // When & Then
        StepVerifier.create(todoService.updateTodo(userId, request))
            .expectNextMatches { 
                it.id == 1L && 
                it.title == "Updated Title" && 
                it.content == "Original Content" && 
                it.completed == false 
            }
            .verifyComplete()
    }

    @Test
    fun `updateTodo should update only content when other fields are null`() {
        // Given
        val userId = "user123"
        val request = UpdateTodoRequest(1L, null, "Updated Content", null)
        val existingTodo = createTodo(1L, "Original Title", "Original Content", false, userId)
        val updatedTodo = createTodo(1L, "Original Title", "Updated Content", false, userId)
        
        `when`(todoRepository.findByIdAndUserId(1L, userId)).thenReturn(Mono.just(existingTodo))
        `when`(todoRepository.save(any())).thenReturn(Mono.just(updatedTodo))

        // When & Then
        StepVerifier.create(todoService.updateTodo(userId, request))
            .expectNextMatches { 
                it.id == 1L && 
                it.title == "Original Title" && 
                it.content == "Updated Content" && 
                it.completed == false 
            }
            .verifyComplete()
    }

    @Test
    fun `updateTodo should update only completed when other fields are null`() {
        // Given
        val userId = "user123"
        val request = UpdateTodoRequest(1L, null, null, true)
        val existingTodo = createTodo(1L, "Original Title", "Original Content", false, userId)
        val updatedTodo = createTodo(1L, "Original Title", "Original Content", true, userId)
        
        `when`(todoRepository.findByIdAndUserId(1L, userId)).thenReturn(Mono.just(existingTodo))
        `when`(todoRepository.save(any())).thenReturn(Mono.just(updatedTodo))

        // When & Then
        StepVerifier.create(todoService.updateTodo(userId, request))
            .expectNextMatches { 
                it.id == 1L && 
                it.title == "Original Title" && 
                it.content == "Original Content" && 
                it.completed == true 
            }
            .verifyComplete()
    }

    private fun createTodo(
        id: Long,
        title: String,
        content: String,
        completed: Boolean,
        userId: String
    ): Todo {
        val now = LocalDateTime.now()
        return Todo(
            id = id,
            title = title,
            content = content,
            completed = completed,
            userId = userId,
            createdAt = now,
            updatedAt = now,
            createdBy = userId,
            lastModifiedBy = userId
        )
    }
}