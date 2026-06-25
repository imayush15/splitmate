package com.ayush.splitmate.domain

import com.ayush.splitmate.model.Split

object SplitCalculator {
    fun equalSplit(
        expenseId: String,
        participantIds: List<String>,
        totalAmountCents: Long
    ): List<Split> {
        if (participantIds.isEmpty()) return emptyList()
        val baseShare = totalAmountCents / participantIds.size
        val remainder = totalAmountCents % participantIds.size
        return participantIds.mapIndexed { index, friendId ->
            Split(
                expenseId = expenseId,
                friendId = friendId,
                amountCents = baseShare + if (index < remainder) 1 else 0
            )
        }
    }

    fun customSplit(
        expenseId: String,
        participantIds: List<String>,
        customAmountsByFriendId: Map<String, Long>,
        totalAmountCents: Long
    ): Result<List<Split>> {
        val sum = participantIds.sumOf { customAmountsByFriendId[it] ?: 0L }
        if (sum != totalAmountCents) {
            return Result.failure(
                IllegalArgumentException("Custom split must add up to the full amount.")
            )
        }
        return Result.success(
            participantIds.map { friendId ->
                Split(
                    expenseId = expenseId,
                    friendId = friendId,
                    amountCents = customAmountsByFriendId[friendId] ?: 0L
                )
            }
        )
    }
}
