package com.ayush.splitmate.domain

import com.ayush.splitmate.model.SplitType

object ExpenseValidator {
    fun validate(
        groupMemberIds: List<String>,
        title: String,
        payerId: String,
        participantIds: List<String>,
        totalAmountCents: Long,
        splitType: SplitType,
        customAmountsByFriendId: Map<String, Long>
    ): List<String> {
        val errors = mutableListOf<String>()
        if (title.isBlank()) errors += "Add an expense title."
        if (totalAmountCents <= 0L) errors += "Enter an amount greater than zero."
        if (participantIds.isEmpty()) errors += "Select at least one participant."
        if (payerId !in groupMemberIds) errors += "Payer must be part of the group."
        if (participantIds.any { it !in groupMemberIds }) {
            errors += "All participants must belong to the group."
        }
        if (splitType == SplitType.CUSTOM_AMOUNT) {
            val totalCustom = participantIds.sumOf { customAmountsByFriendId[it] ?: 0L }
            if (totalCustom != totalAmountCents) {
                errors += "Custom split must add up to the full amount."
            }
        }
        return errors
    }
}
