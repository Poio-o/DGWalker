package com.alanturing.dgwalker.features.data.local.db.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "local_incubator_slots")
data class LocalIncubatorSlotEntity(
    @PrimaryKey val slotNumber: Int,
    val eggItemId: String? = null,
    val eggName: String? = null,
    val eggDescription: String? = null,
    val eggIconUrl: String? = null,
    val placedAtMillis: Long? = null,
    val hatchReadyAtMillis: Long? = null,
    val stepsContributed: Int = 0,
    val totalDurationSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val pendingStepsToSync: Int = 0
)
