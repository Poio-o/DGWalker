package com.alanturing.dgwalker.core.service

import com.alanturing.dgwalker.features.domain.model.Digimon
import com.alanturing.dgwalker.features.domain.model.DigimonRewardResult
import com.alanturing.dgwalker.features.domain.model.DroppedReward
import com.alanturing.dgwalker.features.domain.model.LevelUpInfo
import com.alanturing.dgwalker.features.domain.model.WalkRewardResult
import javax.inject.Inject
import kotlin.random.Random

class RewardEngine @Inject constructor() {

    fun calculateRewards(
        expSteps: Int,
        dropSteps: Int,
        activeTeam: List<Digimon>,
        rollPercent: (Int) -> Int = { bound -> Random.Default.nextInt(bound) }
    ): WalkRewardResult {
        val expBlocks = expSteps / RewardTable.STEPS_PER_EXP_BLOCK
        val dropBlocks = dropSteps / RewardTable.STEPS_PER_DROP_BLOCK

        if ((expBlocks <= 0 && dropBlocks <= 0) || activeTeam.isEmpty()) {
            return WalkRewardResult(
                processedSteps = 0,
                digimonResults = emptyList(),
                drops = emptyList(),
                levelUps = emptyList()
            )
        }

        val consumedSteps = expBlocks * RewardTable.STEPS_PER_EXP_BLOCK

        val orderedTeam = activeTeam.sortedBy { it.slotNumber }
        val mainDigimonId = (orderedTeam.find { it.isWalking } ?: orderedTeam.first()).id

        val fullExpGain = expBlocks * RewardTable.BASE_EXP_PER_BLOCK
        val fullFriendshipGain = expBlocks * RewardTable.BASE_FRIENDSHIP_PER_BLOCK

        val digimonResults = mutableListOf<DigimonRewardResult>()
        val levelUps = mutableListOf<LevelUpInfo>()

        if (expBlocks > 0) {
            for (digimon in orderedTeam) {
                val isMain = digimon.id == mainDigimonId
                val expGain = if (isMain) fullExpGain else fullExpGain / 2
                val friendshipGain = if (isMain) fullFriendshipGain else fullFriendshipGain / 2

                var level = digimon.level
                var currentExp = digimon.currentExp + expGain

                while (currentExp >= RewardTable.expRequiredForLevel(level)) {
                    currentExp -= RewardTable.expRequiredForLevel(level)
                    level++
                }

                val newFriendship = (digimon.friendship + friendshipGain).coerceIn(0, 100)

                digimonResults += DigimonRewardResult(
                    digimonId = digimon.id,
                    nickname = digimon.nickname,
                    isMainWalker = isMain,
                    expGained = expGain,
                    friendshipGained = friendshipGain,
                    oldLevel = digimon.level,
                    newLevel = level,
                    newCurrentExp = currentExp,
                    newFriendship = newFriendship,
                    stepsAdded = consumedSteps
                )

                if (level > digimon.level) {
                    levelUps += LevelUpInfo(
                        digimonId = digimon.id,
                        nickname = digimon.nickname,
                        oldLevel = digimon.level,
                        newLevel = level
                    )
                }
            }
        }

        val dropCounts = mutableMapOf<String, DroppedReward>()
        if (dropBlocks > 0) {
            repeat(dropBlocks) {
                val rarityRoll = rollPercent(RewardTable.totalWeight)
                val rarity = RewardTable.rarityForRoll(rarityRoll)
                val pool = RewardTable.poolForRarity(rarity)
                val chosen = pool[rollPercent(pool.size)]

                val existing = dropCounts[chosen.itemId]
                dropCounts[chosen.itemId] = if (existing == null) {
                    DroppedReward(item = chosen, quantity = 1)
                } else {
                    existing.copy(quantity = existing.quantity + 1)
                }
            }
        }

        return WalkRewardResult(
            processedSteps = if (expBlocks > 0) consumedSteps else dropBlocks * RewardTable.STEPS_PER_DROP_BLOCK,
            digimonResults = digimonResults,
            drops = dropCounts.values.toList(),
            levelUps = levelUps
        )
    }
}