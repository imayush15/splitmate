package com.ayush.splitmate.model

data class Settlement(
    val id: String,
    val groupId: String,
    val fromFriendId: String,
    val toFriendId: String,
    val amountCents: Long,
    val createdAtMillis: Long
)
