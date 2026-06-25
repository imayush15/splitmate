package com.ayush.splitmate.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ayush.splitmate.domain.BalanceCalculator
import com.ayush.splitmate.domain.ExpenseValidator
import com.ayush.splitmate.domain.SplitCalculator
import com.ayush.splitmate.model.Balance
import com.ayush.splitmate.model.Expense
import com.ayush.splitmate.model.Friend
import com.ayush.splitmate.model.Group
import com.ayush.splitmate.model.Settlement
import com.ayush.splitmate.model.SplitType
import kotlin.math.abs

class InMemorySplitMateRepository : SplitMateRepository {
    override var snapshot by mutableStateOf(seedSnapshot())
        private set

    override fun createFriend(displayName: String): String {
        val id = nextId("friend")
        snapshot = snapshot.copy(
            friends = snapshot.friends + Friend(id = id, displayName = displayName.trim())
        )
        return id
    }

    override fun createGroup(name: String, memberIds: List<String>): String {
        val normalizedMembers = (memberIds + snapshot.currentUserId).distinct()
        val id = nextId("group")
        snapshot = snapshot.copy(
            groups = snapshot.groups + Group(
                id = id,
                name = name.trim(),
                memberIds = normalizedMembers,
                createdAtMillis = System.currentTimeMillis()
            )
        )
        return id
    }

    override fun addExpense(request: AddExpenseRequest): Result<Unit> {
        val group = snapshot.groups.firstOrNull { it.id == request.groupId }
            ?: return Result.failure(IllegalArgumentException("Group not found."))

        val errors = ExpenseValidator.validate(
            groupMemberIds = group.memberIds,
            title = request.title,
            payerId = request.payerId,
            participantIds = request.participantIds,
            totalAmountCents = request.amountCents,
            splitType = request.splitType,
            customAmountsByFriendId = request.customAmountsByFriendId
        )
        if (errors.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(errors.joinToString("\n")))
        }

        val expenseId = nextId("expense")
        val splits = when (request.splitType) {
            SplitType.EQUAL -> SplitCalculator.equalSplit(
                expenseId = expenseId,
                participantIds = request.participantIds,
                totalAmountCents = request.amountCents
            )

            SplitType.CUSTOM_AMOUNT -> SplitCalculator.customSplit(
                expenseId = expenseId,
                participantIds = request.participantIds,
                customAmountsByFriendId = request.customAmountsByFriendId,
                totalAmountCents = request.amountCents
            ).getOrElse { return Result.failure(it) }
        }

        val expense = Expense(
            id = expenseId,
            groupId = request.groupId,
            title = request.title.trim(),
            amountCents = request.amountCents,
            payerId = request.payerId,
            participantIds = request.participantIds,
            splitType = request.splitType,
            createdAtMillis = System.currentTimeMillis()
        )
        snapshot = snapshot.copy(
            expenseRecords = snapshot.expenseRecords + ExpenseRecord(expense = expense, splits = splits)
        )
        return Result.success(Unit)
    }

    override fun addSettlement(request: AddSettlementRequest): Result<Unit> {
        if (request.amountCents <= 0L) {
            return Result.failure(IllegalArgumentException("Settlement amount must be greater than zero."))
        }
        if (request.fromFriendId == request.toFriendId) {
            return Result.failure(IllegalArgumentException("Choose two different people."))
        }
        val group = snapshot.groups.firstOrNull { it.id == request.groupId }
            ?: return Result.failure(IllegalArgumentException("Group not found."))
        if (request.fromFriendId !in group.memberIds || request.toFriendId !in group.memberIds) {
            return Result.failure(IllegalArgumentException("Both people must belong to the group."))
        }

        snapshot = snapshot.copy(
            settlements = snapshot.settlements + Settlement(
                id = nextId("settlement"),
                groupId = request.groupId,
                fromFriendId = request.fromFriendId,
                toFriendId = request.toFriendId,
                amountCents = request.amountCents,
                createdAtMillis = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    fun dashboardState(): DashboardState {
        val summaries = snapshot.groups.map { group ->
            val balances = groupBalances(group.id)
            val yourBalance = balances.firstOrNull { it.friendId == snapshot.currentUserId }?.netAmountCents ?: 0L
            GroupSummary(
                id = group.id,
                name = group.name,
                memberCount = group.memberIds.size,
                yourBalanceCents = yourBalance
            )
        }
        val youOwe = summaries.filter { it.yourBalanceCents < 0L }.sumOf { abs(it.yourBalanceCents) }
        val youAreOwed = summaries.filter { it.yourBalanceCents > 0L }.sumOf { it.yourBalanceCents }
        return DashboardState(
            youOweCents = youOwe,
            youAreOwedCents = youAreOwed,
            groupSummaries = summaries.sortedBy { it.name }
        )
    }

    fun groupDetailState(groupId: String): GroupDetailState? {
        val group = snapshot.groups.firstOrNull { it.id == groupId } ?: return null
        val members = snapshot.friends.filter { it.id in group.memberIds }
        val expenseRecords = snapshot.expenseRecords.filter { it.expense.groupId == groupId }.sortedByDescending { it.expense.createdAtMillis }
        val settlements = snapshot.settlements.filter { it.groupId == groupId }.sortedByDescending { it.createdAtMillis }
        val balances = groupBalances(groupId)
        return GroupDetailState(
            group = group,
            members = members,
            expenseRecords = expenseRecords,
            balances = balances,
            settlements = settlements,
            debtSummaries = debtSummariesFor(groupId, members, balances)
        )
    }

    private fun groupBalances(groupId: String): List<Balance> =
        BalanceCalculator.calculateBalances(
            expenseRecords = snapshot.expenseRecords.filter { it.expense.groupId == groupId },
            settlements = snapshot.settlements.filter { it.groupId == groupId }
        )

    private fun debtSummariesFor(
        groupId: String,
        members: List<Friend>,
        balances: List<Balance>
    ): List<DebtSummary> {
        val lookup = members.associateBy { it.id }
        val creditors = balances.filter { it.netAmountCents > 0L }.toMutableList()
        val debtors = balances.filter { it.netAmountCents < 0L }
            .map { it.copy(netAmountCents = abs(it.netAmountCents)) }
            .toMutableList()
        val debts = mutableListOf<DebtSummary>()

        var creditorIndex = 0
        var debtorIndex = 0
        while (creditorIndex < creditors.size && debtorIndex < debtors.size) {
            val creditor = creditors[creditorIndex]
            val debtor = debtors[debtorIndex]
            val amount = minOf(creditor.netAmountCents, debtor.netAmountCents)
            if (amount > 0L) {
                debts += DebtSummary(
                    fromFriend = lookup.getValue(debtor.friendId),
                    toFriend = lookup.getValue(creditor.friendId),
                    amountCents = amount
                )
            }
            creditors[creditorIndex] = creditor.copy(netAmountCents = creditor.netAmountCents - amount)
            debtors[debtorIndex] = debtor.copy(netAmountCents = debtor.netAmountCents - amount)
            if (creditors[creditorIndex].netAmountCents == 0L) creditorIndex++
            if (debtors[debtorIndex].netAmountCents == 0L) debtorIndex++
        }

        return debts
    }

    private fun nextId(prefix: String): String = "$prefix-${System.nanoTime()}"

    private fun seedSnapshot(): SplitMateSnapshot {
        val ayush = Friend("friend-ayush", "Ayush")
        val neha = Friend("friend-neha", "Neha")
        val rohan = Friend("friend-rohan", "Rohan")
        val weekendTrip = Group(
            id = "group-weekend",
            name = "Goa Weekend",
            memberIds = listOf(ayush.id, neha.id, rohan.id),
            createdAtMillis = System.currentTimeMillis()
        )
        val dinnerExpense = Expense(
            id = "expense-dinner",
            groupId = weekendTrip.id,
            title = "Beach dinner",
            amountCents = 3600L,
            payerId = ayush.id,
            participantIds = listOf(ayush.id, neha.id, rohan.id),
            splitType = SplitType.EQUAL,
            createdAtMillis = System.currentTimeMillis()
        )
        return SplitMateSnapshot(
            currentUserId = ayush.id,
            friends = listOf(ayush, neha, rohan),
            groups = listOf(weekendTrip),
            expenseRecords = listOf(
                ExpenseRecord(
                    expense = dinnerExpense,
                    splits = SplitCalculator.equalSplit(
                        expenseId = dinnerExpense.id,
                        participantIds = dinnerExpense.participantIds,
                        totalAmountCents = dinnerExpense.amountCents
                    )
                )
            ),
            settlements = emptyList()
        )
    }
}
