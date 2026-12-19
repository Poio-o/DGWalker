package com.alanturing.dgwalker.core.data.local.db.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "pending_walk_sync")
data class PendingWalkSyncEntity(
    @PrimaryKey
    val sessionId: String,
    val stepsCount: Int,
    val startTime: Long,
    val endTime: Long,
    val expGained: Int,
    val friendshipGained: Int,
    val digimonRewardsJson: String,
    val dropsJson: String
)