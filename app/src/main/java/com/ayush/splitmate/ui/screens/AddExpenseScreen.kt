package com.ayush.splitmate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayush.splitmate.data.AddExpenseRequest
import com.ayush.splitmate.data.GroupDetailState
import com.ayush.splitmate.model.Friend
import com.ayush.splitmate.model.SplitType

@Composable
fun AddExpenseScreen(
    state: GroupDetailState?,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSave: (AddExpenseRequest) -> Unit
) {
    if (state == null) {
        Column(modifier = modifier.padding(20.dp)) {
            Text("Group not found.")
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    var title by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }
    var selectedPayerId by rememberSaveable { mutableStateOf(state.members.first().id) }
    var splitType by rememberSaveable { mutableStateOf(SplitType.EQUAL) }
    val selectedParticipantIds = remember(state.group.id) {
        mutableStateListOf<String>().apply {
            addAll(state.members.map { it.id })
        }
    }
    val customAmounts = remember { mutableStateMapOf<String, String>() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Add expense to ${state.group.name}", style = MaterialTheme.typography.titleLarge)
        }
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Expense title") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount in rupees") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Text("Payer", style = MaterialTheme.typography.titleMedium)
        }
        item {
            state.members.forEach { friend ->
                Button(onClick = { selectedPayerId = friend.id }) {
                    Text(if (selectedPayerId == friend.id) "Selected: ${friend.displayName}" else friend.displayName)
                }
            }
        }
        item {
            Text("Participants", style = MaterialTheme.typography.titleMedium)
        }
        item {
            state.members.forEach { friend ->
                Button(onClick = {
                    if (friend.id in selectedParticipantIds) selectedParticipantIds.remove(friend.id)
                    else selectedParticipantIds.add(friend.id)
                }) {
                    Text(
                        if (friend.id in selectedParticipantIds) "Included: ${friend.displayName}"
                        else "Include ${friend.displayName}"
                    )
                }
            }
        }
        item {
            Text("Split mode", style = MaterialTheme.typography.titleMedium)
        }
        item {
            Button(onClick = { splitType = SplitType.EQUAL }) { Text("Equal split") }
            Button(onClick = { splitType = SplitType.CUSTOM_AMOUNT }) { Text("Custom amount split") }
        }
        if (splitType == SplitType.CUSTOM_AMOUNT) {
            item {
                Text("Custom amounts", style = MaterialTheme.typography.titleMedium)
            }
            state.members.filter { it.id in selectedParticipantIds }.forEach { friend ->
                item {
                    OutlinedTextField(
                        value = customAmounts[friend.id].orEmpty(),
                        onValueChange = { customAmounts[friend.id] = it },
                        label = { Text("${friend.displayName} amount") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            Button(
                onClick = {
                    val amountCents = ((amountText.toDoubleOrNull() ?: 0.0) * 100).toLong()
                    val customMap = customAmounts.mapValues { ((it.value.toDoubleOrNull() ?: 0.0) * 100).toLong() }
                    onSave(
                        AddExpenseRequest(
                            groupId = state.group.id,
                            title = title,
                            amountCents = amountCents,
                            payerId = selectedPayerId,
                            participantIds = selectedParticipantIds.toList(),
                            splitType = splitType,
                            customAmountsByFriendId = customMap
                        )
                    )
                }
            ) {
                Text("Save expense")
            }
        }
        item {
            Button(onClick = onBack) { Text("Cancel") }
        }
    }
}
