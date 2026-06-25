package com.ayush.splitmate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayush.splitmate.data.AddSettlementRequest
import com.ayush.splitmate.data.GroupDetailState

@Composable
fun SettleUpScreen(
    state: GroupDetailState?,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSave: (AddSettlementRequest) -> Unit
) {
    if (state == null) {
        Column(modifier = modifier.padding(20.dp)) {
            Text("Group not found.")
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    var fromFriendId by rememberSaveable { mutableStateOf(state.members.first().id) }
    var toFriendId by rememberSaveable { mutableStateOf(state.members.last().id) }
    var amountText by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Record a settlement", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Text("Who paid?")
            state.members.forEach { friend ->
                Button(onClick = { fromFriendId = friend.id }) {
                    Text(if (fromFriendId == friend.id) "Selected: ${friend.displayName}" else friend.displayName)
                }
            }
        }
        item {
            Text("Who received it?")
            state.members.forEach { friend ->
                Button(onClick = { toFriendId = friend.id }) {
                    Text(if (toFriendId == friend.id) "Selected: ${friend.displayName}" else friend.displayName)
                }
            }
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
            Button(
                onClick = {
                    onSave(
                        AddSettlementRequest(
                            groupId = state.group.id,
                            fromFriendId = fromFriendId,
                            toFriendId = toFriendId,
                            amountCents = ((amountText.toDoubleOrNull() ?: 0.0) * 100).toLong()
                        )
                    )
                }
            ) {
                Text("Save settlement")
            }
        }
        item {
            Button(onClick = onBack) { Text("Cancel") }
        }
    }
}
