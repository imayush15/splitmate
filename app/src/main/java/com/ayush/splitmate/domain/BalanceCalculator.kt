package com.ayush.splitmate.domain

import com.ayush.splitmate.data.ExpenseRecord
import com.ayush.splitmate.model.Balance
import com.ayush.splitmate.model.Settlement

object BalanceCalculator {
    fun calculateBalances(
        expenseRecords: List<ExpenseRecord>,
        settlements: List<Settlement>
    ): List<Balance> {
        val running = linkedMapOf<String, Long>()

        expenseRecords.forEach { record ->
            running[record.expense.payerId] = (running[record.expense.payerId] ?: 0L) + record.expense.amountCents
            record.splits.forEach { split ->
                running[split.friendId] = (running[split.friendId] ?: 0L) - split.amountCents
            }
        }

        settlements.forEach { settlement ->
            running[settlement.fromFriendId] =
                (running[settlement.fromFriendId] ?: 0L) + settlement.amountCents
            running[settlement.toFriendId] =
                (running[settlement.toFriendId] ?: 0L) - settlement.amountCents
        }

        return running.map { (friendId, amount) ->
            Balance(friendId = friendId, netAmountCents = amount)
        }.sortedBy { it.friendId }
    }
}
