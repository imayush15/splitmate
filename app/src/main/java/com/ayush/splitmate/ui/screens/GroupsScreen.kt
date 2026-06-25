package com.ayush.splitmate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayush.splitmate.data.GroupSummary
import com.ayush.splitmate.data.SplitMateSnapshot
import com.ayush.splitmate.model.Friend
import com.ayush.splitmate.ui.components.FriendBadge
import com.ayush.splitmate.ui.components.GroupCard
import com.ayush.splitmate.ui.components.SectionChip

@Composable
fun GroupsScreen(
    snapshot: SplitMateSnapshot,
    modifier: Modifier = Modifier,
    onBackHome: () -> Unit,
    onAddFriend: (String) -> Unit,
    onCreateGroup: (String, List<String>) -> Unit,
    onOpenGroup: (String) -> Unit
) {
    var friendName by rememberSaveable { mutableStateOf("") }
    var groupName by rememberSaveable { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<String>() }
    val groups = snapshot.groups.map { group ->
        GroupSummary(
            id = group.id,
            name = group.name,
            memberCount = group.memberIds.size,
            yourBalanceCents = 0L
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Friends", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    snapshot.friends.forEach { friend ->
                        FriendBadge(friend)
                    }
                    OutlinedTextField(
                        value = friendName,
                        onValueChange = { friendName = it },
                        label = { Text("Add a friend") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (friendName.isNotBlank()) {
                                onAddFriend(friendName)
                                friendName = ""
                            }
                        }
                    ) {
                        Text("Save friend")
                    }
                }
            }
        }
        item {
            Text("Create group", style = MaterialTheme.typography.titleLarge)
        }
        item {
            CreateGroupCard(
                name = groupName,
                friends = snapshot.friends,
                selectedIds = selectedIds,
                onNameChange = { groupName = it },
                onToggleFriend = { friendId ->
                    if (friendId in selectedIds) selectedIds.remove(friendId) else selectedIds.add(friendId)
                },
                onCreate = {
                    if (groupName.isNotBlank() && selectedIds.isNotEmpty()) {
                        onCreateGroup(groupName, selectedIds.toList())
                        groupName = ""
                        selectedIds.clear()
                    }
                }
            )
        }
        item {
            Text("Groups", style = MaterialTheme.typography.titleLarge)
        }
        items(groups) { group ->
            GroupCard(
                summary = group,
                subtitle = "Open group details",
                onClick = { onOpenGroup(group.id) }
            )
        }
        item {
            Button(onClick = onBackHome) {
                Text("Back to dashboard")
            }
        }
    }
}

@Composable
private fun CreateGroupCard(
    name: String,
    friends: List<Friend>,
    selectedIds: List<String>,
    onNameChange: (String) -> Unit,
    onToggleFriend: (String) -> Unit,
    onCreate: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Group name") },
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                friends.forEach { friend ->
                    val suffix = if (friend.id in selectedIds) " selected" else ""
                    SectionChip(text = friend.displayName + suffix)
                }
            }
            friends.forEach { friend ->
                Button(onClick = { onToggleFriend(friend.id) }) {
                    Text(
                        if (friend.id in selectedIds) "Remove ${friend.displayName}"
                        else "Add ${friend.displayName}"
                    )
                }
            }
            Button(onClick = onCreate) {
                Text("Create group")
            }
        }
    }
}
