package com.ayush.splitmate.data

import com.ayush.splitmate.model.Balance
import com.ayush.splitmate.model.Expense
import com.ayush.splitmate.model.Friend
import com.ayush.splitmate.model.Group
import com.ayush.splitmate.model.Settlement
import com.ayush.splitmate.model.Split
import com.ayush.splitmate.model.SplitType

data class ExpenseRecord(
    val expense: Expense,
    val splits: List<Split>
)

data class DashboardState(
    val youOweCents: Long,
    val youAreOwedCents: Long,
    val groupSummaries: List<GroupSummary>
)

data class GroupSummary(
    val id: String,
    val name: String,
    val memberCount: Int,
    val yourBalanceCents: Long
)

data class DebtSummary(
    val fromFriend: Friend,
    val toFriend: Friend,
    val amountCents: Long
)

data class GroupDetailState(
    val group: Group,
    val members: List<Friend>,
    val expenseRecords: List<ExpenseRecord>,
    val balances: List<Balance>,
    val settlements: List<Settlement>,
    val debtSummaries: List<DebtSummary>
)

data class AddExpenseRequest(
    val groupId: String,
    val title: String,
    val amountCents: Long,
    val payerId: String,
    val participantIds: List<String>,
    val splitType: SplitType,
    val customAmountsByFriendId: Map<String, Long>
)

data class AddSettlementRequest(
    val groupId: String,
    val fromFriendId: String,
    val toFriendId: String,
    val amountCents: Long
)

data class SplitMateSnapshot(
    val currentUserId: String,
    val friends: List<Friend>,
    val groups: List<Group>,
    val expenseRecords: List<ExpenseRecord>,
    val settlements: List<Settlement>
)
