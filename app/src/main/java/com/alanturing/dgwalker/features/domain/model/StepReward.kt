package com.alanturing.dgwalker.features.domain.model

enum class DropRarity {
    COMMON_FOOD,     // 60%
    TRAINING_CHIP,   // 25%
    RARE_ITEM,       // 10%
    DIGIMON_EGG      // 5%
}

data class DropItemTemplate(
    val itemId: String,
    val name: String,
    val category: String,
    val rarity: DropRarity,
    val iconUrl: String = "",
    val description: String,
    val hungerRestore: Int = 0,
    val friendshipGain: Int = 0
)

data class DroppedReward(
    val item: DropItemTemplate,
    val quantity: Int = 1
)

data class LevelUpInfo(
    val digimonId: String,
    val nickname: String,
    val oldLevel: Int,
    val newLevel: Int
)

data class DigimonRewardResult(
    val digimonId: String,
    val nickname: String,
    val isMainWalker: Boolean,
    val expGained: Int,
    val friendshipGained: Int,
    val oldLevel: Int,
    val newLevel: Int,
    val newCurrentExp: Int,
    val newFriendship: Int,
    val stepsAdded: Int
)

data class WalkRewardResult(
    val processedSteps: Int,
    val digimonResults: List<DigimonRewardResult>,
    val drops: List<DroppedReward>,
    val levelUps: List<LevelUpInfo>
) {
    val hasRewards: Boolean
        get() = digimonResults.isNotEmpty() || drops.isNotEmpty()

    val rareDrops: List<DroppedReward>
        get() = drops.filter {
            it.item.rarity == DropRarity.RARE_ITEM || it.item.rarity == DropRarity.DIGIMON_EGG
        }

    val hasRareDrop: Boolean
        get() = rareDrops.isNotEmpty()
}