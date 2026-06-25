package com.ayush.splitmate.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ayush.splitmate.data.InMemorySplitMateRepository
import com.ayush.splitmate.ui.screens.AddExpenseScreen
import com.ayush.splitmate.ui.screens.GroupDetailScreen
import com.ayush.splitmate.ui.screens.GroupsScreen
import com.ayush.splitmate.ui.screens.HomeScreen
import com.ayush.splitmate.ui.screens.SettleUpScreen

private sealed interface SplitMateRoute {
    data object Home : SplitMateRoute
    data object Groups : SplitMateRoute
    data class GroupDetail(val groupId: String) : SplitMateRoute
    data class AddExpense(val groupId: String) : SplitMateRoute
    data class SettleUp(val groupId: String) : SplitMateRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitMateApp(repository: InMemorySplitMateRepository) {
    var route by remember { mutableStateOf<SplitMateRoute>(SplitMateRoute.Home) }
    val title = when (route) {
        SplitMateRoute.Home -> "SplitMate"
        SplitMateRoute.Groups -> "Groups"
        is SplitMateRoute.GroupDetail -> "Group"
        is SplitMateRoute.AddExpense -> "Add expense"
        is SplitMateRoute.SettleUp -> "Settle up"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) }
            )
        }
    ) { innerPadding ->
        when (val current = route) {
            SplitMateRoute.Home -> HomeScreen(
                modifier = Modifier.padding(innerPadding),
                state = repository.dashboardState(),
                onOpenGroups = { route = SplitMateRoute.Groups },
                onOpenGroup = { route = SplitMateRoute.GroupDetail(it) }
            )

            SplitMateRoute.Groups -> GroupsScreen(
                modifier = Modifier.padding(innerPadding),
                snapshot = repository.snapshot,
                onBackHome = { route = SplitMateRoute.Home },
                onAddFriend = { repository.createFriend(it) },
                onCreateGroup = { name, memberIds ->
                    val groupId = repository.createGroup(name, memberIds)
                    route = SplitMateRoute.GroupDetail(groupId)
                },
                onOpenGroup = { route = SplitMateRoute.GroupDetail(it) }
            )

            is SplitMateRoute.GroupDetail -> GroupDetailScreen(
                modifier = Modifier.padding(innerPadding),
                state = repository.groupDetailState(current.groupId),
                currentUserId = repository.snapshot.currentUserId,
                findFriend = { friendId -> repository.snapshot.friends.first { it.id == friendId } },
                onBack = { route = SplitMateRoute.Groups },
                onAddExpense = { route = SplitMateRoute.AddExpense(current.groupId) },
                onSettleUp = { route = SplitMateRoute.SettleUp(current.groupId) }
            )

            is SplitMateRoute.AddExpense -> AddExpenseScreen(
                modifier = Modifier.padding(innerPadding),
                state = repository.groupDetailState(current.groupId),
                onBack = { route = SplitMateRoute.GroupDetail(current.groupId) },
                onSave = { request ->
                    repository.addExpense(request).onSuccess {
                        route = SplitMateRoute.GroupDetail(current.groupId)
                    }
                }
            )

            is SplitMateRoute.SettleUp -> SettleUpScreen(
                modifier = Modifier.padding(innerPadding),
                state = repository.groupDetailState(current.groupId),
                onBack = { route = SplitMateRoute.GroupDetail(current.groupId) },
                onSave = { request ->
                    repository.addSettlement(request).onSuccess {
                        route = SplitMateRoute.GroupDetail(current.groupId)
                    }
                }
            )
        }
    }
}
