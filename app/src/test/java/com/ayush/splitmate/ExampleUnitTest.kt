package com.ayush.splitmate

import com.ayush.splitmate.data.ExpenseRecord
import com.ayush.splitmate.domain.BalanceCalculator
import com.ayush.splitmate.domain.ExpenseValidator
import com.ayush.splitmate.domain.SplitCalculator
import com.ayush.splitmate.model.Expense
import com.ayush.splitmate.model.Settlement
import com.ayush.splitmate.model.Split
import com.ayush.splitmate.model.SplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun equal_split_divides_evenly() {
        val result = SplitCalculator.equalSplit(
            expenseId = "exp-1",
            participantIds = listOf("a", "b", "c"),
            totalAmountCents = 900L
        )

        assertEquals(
            listOf(
                Split("exp-1", "a", 300L),
                Split("exp-1", "b", 300L),
                Split("exp-1", "c", 300L)
            ),
            result
        )
    }

    @Test
    fun balance_calculator_accounts_for_settlement() {
        val expense = Expense(
            id = "exp-1",
            groupId = "group-1",
            title = "Dinner",
            amountCents = 900L,
            payerId = "a",
            participantIds = listOf("a", "b", "c"),
            splitType = SplitType.EQUAL,
            createdAtMillis = 0L
        )
        val balances = BalanceCalculator.calculateBalances(
            expenseRecords = listOf(
                ExpenseRecord(
                    expense = expense,
                    splits = SplitCalculator.equalSplit(expense.id, expense.participantIds, expense.amountCents)
                )
            ),
            settlements = listOf(
                Settlement(
                    id = "set-1",
                    groupId = "group-1",
                    fromFriendId = "b",
                    toFriendId = "a",
                    amountCents = 300L,
                    createdAtMillis = 0L
                )
            )
        )

        assertEquals(300L, balances.first { it.friendId == "a" }.netAmountCents)
        assertEquals(0L, balances.first { it.friendId == "b" }.netAmountCents)
        assertEquals(-300L, balances.first { it.friendId == "c" }.netAmountCents)
    }

    @Test
    fun validator_rejects_custom_split_mismatch() {
        val errors = ExpenseValidator.validate(
            groupMemberIds = listOf("a", "b"),
            title = "Cab",
            payerId = "a",
            participantIds = listOf("a", "b"),
            totalAmountCents = 1000L,
            splitType = SplitType.CUSTOM_AMOUNT,
            customAmountsByFriendId = mapOf("a" to 500L, "b" to 300L)
        )

        assertTrue(errors.isNotEmpty())
    }
}
