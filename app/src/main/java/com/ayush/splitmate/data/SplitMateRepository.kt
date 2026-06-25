package com.ayush.splitmate.data

interface SplitMateRepository {
    val snapshot: SplitMateSnapshot

    fun createFriend(displayName: String): String

    fun createGroup(name: String, memberIds: List<String>): String

    fun addExpense(request: AddExpenseRequest): Result<Unit>

    fun addSettlement(request: AddSettlementRequest): Result<Unit>
}
