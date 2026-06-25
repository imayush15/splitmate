package com.ayush.splitmate.model

data class Group(
    val id: String,
    val name: String,
    val memberIds: List<String>,
    val createdAtMillis: Long
)
