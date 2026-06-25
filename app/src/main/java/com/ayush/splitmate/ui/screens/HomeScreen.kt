package com.ayush.splitmate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayush.splitmate.data.DashboardState
import com.ayush.splitmate.ui.components.GroupCard
import com.ayush.splitmate.ui.components.SummaryCard

@Composable
fun HomeScreen(
    state: DashboardState,
    modifier: Modifier = Modifier,
    onOpenGroups: () -> Unit,
    onOpenGroup: (String) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Track trips, dinners, and every last chai split.",
                style = MaterialTheme.typography.headlineMedium
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    label = "You owe",
                    amount = formatMoney(state.youOweCents),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "You are owed",
                    amount = formatMoney(state.youAreOwedCents),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Button(onClick = onOpenGroups) {
                Text("Manage groups and friends")
            }
        }
        item {
            Text("Active groups", style = MaterialTheme.typography.titleLarge)
        }
        items(state.groupSummaries) { group ->
            GroupCard(
                summary = group,
                subtitle = balanceLabel(group.yourBalanceCents),
                onClick = { onOpenGroup(group.id) }
            )
        }
    }
}

internal fun formatMoney(amountCents: Long): String = "Rs ${(amountCents / 100.0).toString().trimEnd('0').trimEnd('.')}"

private fun balanceLabel(balanceCents: Long): String = when {
    balanceCents > 0L -> "You should get ${formatMoney(balanceCents)}"
    balanceCents < 0L -> "You owe ${formatMoney(-balanceCents)}"
    else -> "All settled"
}
