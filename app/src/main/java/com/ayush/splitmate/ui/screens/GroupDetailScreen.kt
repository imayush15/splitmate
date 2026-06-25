package com.ayush.splitmate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayush.splitmate.data.GroupDetailState
import com.ayush.splitmate.model.Friend

@Composable
fun GroupDetailScreen(
    state: GroupDetailState?,
    currentUserId: String,
    findFriend: (String) -> Friend,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onAddExpense: () -> Unit,
    onSettleUp: () -> Unit
) {
    if (state == null) {
        Column(modifier = modifier.padding(20.dp)) {
            Text("Group not found.")
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(state.group.name, style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Button(onClick = onAddExpense) { Text("Add expense") }
        }
        item {
            Button(onClick = onSettleUp) { Text("Settle up") }
        }
        item {
            Text("Balances", style = MaterialTheme.typography.titleLarge)
        }
        items(state.balances) { balance ->
            val friend = findFriend(balance.friendId)
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = when {
                        balance.netAmountCents > 0L -> "${friend.displayName} should receive ${formatMoney(balance.netAmountCents)}"
                        balance.netAmountCents < 0L -> "${friend.displayName} owes ${formatMoney(-balance.netAmountCents)}"
                        else -> "${friend.displayName} is settled"
                    },
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        item {
            Text("Who owes whom", style = MaterialTheme.typography.titleLarge)
        }
        items(state.debtSummaries) { debt ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${debt.fromFriend.displayName} pays ${debt.toFriend.displayName} ${formatMoney(debt.amountCents)}",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        item {
            Text("Expenses", style = MaterialTheme.typography.titleLarge)
        }
        items(state.expenseRecords) { record ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(record.expense.title, style = MaterialTheme.typography.titleMedium)
                    Text("Paid by ${findFriend(record.expense.payerId).displayName}")
                    Text("Amount ${formatMoney(record.expense.amountCents)}")
                }
            }
        }
        item {
            Button(onClick = onBack) { Text("Back to groups") }
        }
    }
}
