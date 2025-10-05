package com.example.demo.domain.todo.repository

import com.example.demo.domain.todo.Todo
import org.springframework.data.repository.reactive.ReactiveCrudRepository
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

interface TodoRepository: ReactiveCrudRepository<Todo, Long> {
    fun findByUserId(userId: String): Flux<Todo>
    fun findByIdAndUserId(id: Long, userId: String): Mono<Todo>
    fun deleteByIdAndUserId(id: Long, userId: String): Mono<Void>
}