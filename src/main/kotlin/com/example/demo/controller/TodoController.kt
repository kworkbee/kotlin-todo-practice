package com.example.demo.controller

import com.example.demo.domain.todo.dto.*
import com.example.demo.service.TodoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

@RestController
@RequestMapping("/api/todos")
class TodoController(
    private val todoService: TodoService
) {

    @GetMapping
    fun getTodoList(@RequestHeader("X-User-Id") userId: String): Flux<TodoListResponse> {
        return todoService.getTodoList(userId)
    }

    @GetMapping("/{id}")
    fun getTodoById(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: Long
    ): Mono<TodoListResponse> {
        return todoService.getTodoById(userId, id)
    }

    @PostMapping
    fun createTodo(
        @RequestHeader("X-User-Id") userId: String,
        @Valid @RequestBody request: CreateTodoRequest
    ): Mono<ResponseEntity<CreatedTodoResponse>> {
        return todoService.createTodo(userId, request)
            .map { ResponseEntity.status(HttpStatus.CREATED).body(it) }
    }

    @PutMapping("/{id}")
    fun updateTodo(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateTodoRequest
    ): Mono<UpdatedTodoResponse> {
        val updateRequest = request.copy(id = id)
        return todoService.updateTodo(userId, updateRequest)
    }

    @DeleteMapping("/{id}")
    fun deleteTodo(
        @RequestHeader("X-User-Id") userId: String,
        @PathVariable id: Long
    ): Mono<ResponseEntity<Void>> {
        return todoService.deleteTodo(userId, id)
            .then(Mono.just(ResponseEntity.noContent().build()))
    }
}