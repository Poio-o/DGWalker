package com.alanturing.dgwalker.core.service

import android.content.Context
import com.alanturing.dgwalker.R
import com.alanturing.dgwalker.features.data.local.TokenManager
import com.alanturing.dgwalker.features.domain.model.InventoryItem
import com.alanturing.dgwalker.features.domain.model.WalkRewardResult
import com.alanturing.dgwalker.features.domain.repository.DigimonRepository
import com.alanturing.dgwalker.features.domain.repository.IncubatorRepository
import com.alanturing.dgwalker.features.domain.repository.InventoryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StepRewardProcessor @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val digimonRepository: DigimonRepository,
    private val inventoryRepository: InventoryRepository,
    private val tokenManager: TokenManager,
    private val rewardEngine: RewardEngine,
    private val incubatorRepository: IncubatorRepository
) {
    private val mutex = Mutex()

    suspend operator fun invoke(): WalkRewardResult? = mutex.withLock {
        val currentSteps = tokenManager.getUserStepsSync()
        val lastProcessed = tokenManager.getLastProcessedStepsSync()

        val safeLastProcessed = if (currentSteps < lastProcessed) 0 else lastProcessed
        val pendingSteps = currentSteps - safeLastProcessed

        if (pendingSteps < RewardTable.STEPS_PER_EXP_BLOCK) {
            return null
        }

        val team = digimonRepository.getWalkingTeam().first()
        val result = rewardEngine.calculateRewards(pendingSteps, team)
        if (!result.hasRewards) return null

        for (reward in result.digimonResults) {
            val original = team.find { it.id == reward.digimonId } ?: continue
            val updated = original.copy(
                level = reward.newLevel,
                currentExp = reward.newCurrentExp,
                friendship = reward.newFriendship,
                stepsWalked = original.stepsWalked + reward.stepsAdded,
                expGained = original.expGained + reward.expGained,
                friendshipGained = original.friendshipGained + reward.friendshipGained
            )
            digimonRepository.saveDigimon(updated)
        }

        for (drop in result.drops) {
            inventoryRepository.addOrIncrementItem(
                InventoryItem(
                    id = drop.item.itemId,
                    name = drop.item.name,
                    category = drop.item.category,
                    quantity = drop.quantity,
                    iconUrl = drop.item.iconUrl,
                    description = drop.item.description,
                    hungerRestore = drop.item.hungerRestore,
                    friendshipGain = drop.item.friendshipGain
                )
            )
        }

        val lastIncubatorSteps = tokenManager.getLastIncubatorStepsSync()
        val safeLastIncubator = if (currentSteps < lastIncubatorSteps) 0 else lastIncubatorSteps
        val pendingEggSteps = currentSteps - safeLastIncubator
        if (pendingEggSteps >= 100) {
            val usableEggSteps = (pendingEggSteps / 100) * 100
            val nearOrReady = incubatorRepository.applyWalkSteps(usableEggSteps)
            tokenManager.saveLastIncubatorSteps(safeLastIncubator + usableEggSteps)
            if (nearOrReady) {
                StepNotificationHelper.notifyRewardEvent(
                    context = context,
                    notificationId = StepNotificationHelper.EGG_READY_NOTIFICATION_ID,
                    title = "¡Digihuevo a punto de eclosionar!",
                    message = "Revisa la pestaña Huevos en Digimon para abrir tu huevo."
                )
            }
        }

        tokenManager.saveLastProcessedSteps(safeLastProcessed + result.processedSteps)
        tokenManager.savePendingRewardSummary(formatSummary(result))

        return result
    }

    private fun formatSummary(result: WalkRewardResult): String {
        val lines = mutableListOf<String>()
        lines += context.getString(R.string.reward_summary_steps, result.processedSteps)
        result.digimonResults.forEach { d ->
            val role = if (d.isMainWalker) "100%" else "50%"
            val lvlText = if (d.newLevel > d.oldLevel) {
                context.getString(R.string.reward_summary_level_up, d.newLevel)
            } else {
                ""
            }
            lines += context.getString(
                R.string.reward_summary_digimon,
                d.nickname,
                role,
                d.expGained,
                d.friendshipGained,
                lvlText
            )
        }
        if (result.drops.isNotEmpty()) {
            lines += ""
            lines += context.getString(R.string.reward_summary_drops_header)
            result.drops.forEach { drop ->
                lines += "• ${drop.item.name} x${drop.quantity}"
            }
        }
        return lines.joinToString("\n")
    }
}