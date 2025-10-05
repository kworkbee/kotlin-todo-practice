package com.example.demo.domain.todo

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("todos")
data class Todo(
    @Id
    val id: Long? = null,
    
    @Column("title")
    val title: String,
    
    @Column("content")
    val content: String,
    
    @Column("completed")
    val completed: Boolean = false,
    
    @Column("user_id")
    val userId: String,
    
    @CreatedDate
    @Column("created_at")
    val createdAt: LocalDateTime? = null,
    
    @LastModifiedDate
    @Column("updated_at")
    val updatedAt: LocalDateTime? = null,
    
    @CreatedBy
    @Column("created_by")
    val createdBy: String? = null,
    
    @LastModifiedBy
    @Column("last_modified_by")
    val lastModifiedBy: String? = null
)