package com.ayush.splitmate.model

data class Friend(
    val id: String,
    val displayName: String
) {
    val initials: String
        get() = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}
