package com.example.demo.domain.todo.dto

import jakarta.validation.constraints.Size

data class UpdateTodoRequest(
    val id: Long,
    
    @field:Size(max = 100, message = "제목은 100자를 초과할 수 없습니다")
    val title: String? = null,
    
    @field:Size(max = 1000, message = "내용은 1000자를 초과할 수 없습니다")
    val content: String? = null,
    
    val completed: Boolean? = null
)