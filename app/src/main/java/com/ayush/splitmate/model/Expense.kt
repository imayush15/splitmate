package com.ayush.splitmate.model

data class Expense(
    val id: String,
    val groupId: String,
    val title: String,
    val amountCents: Long,
    val payerId: String,
    val participantIds: List<String>,
    val splitType: SplitType,
    val createdAtMillis: Long
)
