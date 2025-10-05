package com.example.demo.domain.todo.dto

import java.time.LocalDateTime

data class CreatedTodoResponse(
    val id: Long,
    val title: String,
    val content: String,
    val completed: Boolean,
    val userId: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)