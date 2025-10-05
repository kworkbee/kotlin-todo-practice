package com.example.demo.service

import com.example.demo.cache.ReactorCacheEvict
import com.example.demo.cache.ReactorCacheable
import com.example.demo.domain.todo.Todo
import com.example.demo.domain.todo.dto.*
import com.example.demo.domain.todo.repository.TodoRepository
import com.example.demo.exception.TodoNotFoundException
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.LocalDateTime

@Service
class TodoServiceImpl(
    private val todoRepository: TodoRepository
) : TodoService {

    override fun getTodoList(userId: String): Flux<TodoListResponse> {
        return todoRepository.findByUserId(userId)
            .map { todo ->
                TodoListResponse(
                    id = todo.id!!,
                    title = todo.title,
                    content = todo.content,
                    completed = todo.completed,
                    userId = todo.userId,
                    createdAt = todo.createdAt!!,
                    updatedAt = todo.updatedAt!!
                )
            }
    }

    override fun createTodo(userId: String, request: CreateTodoRequest): Mono<CreatedTodoResponse> {
        val todo = Todo(
            title = request.title,
            content = request.content,
            userId = userId,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
            createdBy = userId,
            lastModifiedBy = userId
        )
        
        return todoRepository.save(todo)
            .map { savedTodo ->
                CreatedTodoResponse(
                    id = savedTodo.id!!,
                    title = savedTodo.title,
                    content = savedTodo.content,
                    completed = savedTodo.completed,
                    userId = savedTodo.userId,
                    createdAt = savedTodo.createdAt!!,
                    updatedAt = savedTodo.updatedAt!!
                )
            }
    }

    @ReactorCacheEvict(
        cacheName = "todo",
        keyExpression = "#userId + '_' + #request.id"
    )
    override fun updateTodo(userId: String, request: UpdateTodoRequest): Mono<UpdatedTodoResponse> {
        return todoRepository.findByIdAndUserId(request.id, userId)
            .switchIfEmpty(Mono.error(TodoNotFoundException("Todo not found or access denied")))
            .flatMap { existingTodo ->
                val updatedTodo = existingTodo.copy(
                    title = request.title ?: existingTodo.title,
                    content = request.content ?: existingTodo.content,
                    completed = request.completed ?: existingTodo.completed,
                    updatedAt = LocalDateTime.now(),
                    lastModifiedBy = userId
                )
                todoRepository.save(updatedTodo)
            }
            .map { savedTodo ->
                UpdatedTodoResponse(
                    id = savedTodo.id!!,
                    title = savedTodo.title,
                    content = savedTodo.content,
                    completed = savedTodo.completed,
                    userId = savedTodo.userId,
                    createdAt = savedTodo.createdAt!!,
                    updatedAt = savedTodo.updatedAt!!
                )
            }
    }

    @ReactorCacheEvict(
        cacheName = "todo",
        keyExpression = "#userId + '_' + #id"
    )
    override fun deleteTodo(userId: String, id: Long): Mono<Void> {
        return todoRepository.deleteByIdAndUserId(id, userId)
    }

    @ReactorCacheable(
        cacheName = "todo",
        keyExpression = "#userId + '_' + #id",
        ttlMinutes = 10
    )
    override fun getTodoById(userId: String, id: Long): Mono<TodoListResponse> {
        return todoRepository.findByIdAndUserId(id, userId)
            .switchIfEmpty(Mono.error(TodoNotFoundException("Todo not found or access denied")))
            .map { todo ->
                TodoListResponse(
                    id = todo.id!!,
                    title = todo.title,
                    content = todo.content,
                    completed = todo.completed,
                    userId = todo.userId,
                    createdAt = todo.createdAt!!,
                    updatedAt = todo.updatedAt!!
                )
            }
    }
}

interface TodoService {
    fun getTodoList(userId: String): Flux<TodoListResponse>
    fun createTodo(userId: String, request: CreateTodoRequest): Mono<CreatedTodoResponse>
    fun updateTodo(userId: String, request: UpdateTodoRequest): Mono<UpdatedTodoResponse>
    fun deleteTodo(userId: String, id: Long): Mono<Void>
    fun getTodoById(userId: String, id: Long): Mono<TodoListResponse>
}