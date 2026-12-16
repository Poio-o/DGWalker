package com.alanturing.dgwalker.core.service

import com.alanturing.dgwalker.features.domain.model.DropItemTemplate
import com.alanturing.dgwalker.features.domain.model.DropRarity

object RewardTable {
    const val STEPS_PER_EXP_BLOCK = 500
    const val STEPS_PER_DROP_BLOCK = 1000
    const val BASE_EXP_PER_BLOCK = 10
    const val BASE_FRIENDSHIP_PER_BLOCK = 2

    fun expRequiredForLevel(level: Int): Int = level.coerceAtLeast(1) * 100

    val rarityWeights = mapOf(
        DropRarity.COMMON_FOOD to 60,
        DropRarity.TRAINING_CHIP to 25,
        DropRarity.RARE_ITEM to 10,
        DropRarity.DIGIMON_EGG to 5
    )

    val totalWeight: Int get() = rarityWeights.values.sum()

    fun rarityForRoll(roll: Int): DropRarity {
        var accumulated = 0
        for ((rarity, weight) in rarityWeights) {
            accumulated += weight
            if (roll < accumulated) return rarity
        }
        return DropRarity.COMMON_FOOD
    }

    val commonFoodPool = listOf(
        DropItemTemplate(
            itemId = "drop_meat_basic",
            name = "Carne Digital",
            category = "COMIDA",
            rarity = DropRarity.COMMON_FOOD,
            description = "Alimento básico encontrado durante el paseo.",
            hungerRestore = 20,
            friendshipGain = 3
        ),
        DropItemTemplate(
            itemId = "drop_digi_apple",
            name = "Manzana Digimon",
            category = "COMIDA",
            rarity = DropRarity.COMMON_FOOD,
            description = "Fruta fresca que recupera hambre y sube la amistad.",
            hungerRestore = 30,
            friendshipGain = 5
        )
    )

    val trainingChipPool = listOf(
        DropItemTemplate(
            itemId = "drop_chip_atk",
            name = "Chip de Ataque",
            category = "TRAINING",
            rarity = DropRarity.TRAINING_CHIP,
            description = "Potenciador de entrenamiento para mejorar estadísticas.",
            hungerRestore = 0,
            friendshipGain = 2
        ),
        DropItemTemplate(
            itemId = "drop_chip_spd",
            name = "Chip de Velocidad",
            category = "TRAINING",
            rarity = DropRarity.TRAINING_CHIP,
            description = "Aumenta la agilidad en sesiones de entrenamiento.",
            hungerRestore = 0,
            friendshipGain = 2
        )
    )

    val rareItemPool = listOf(
        DropItemTemplate(
            itemId = "drop_rare_sirloin",
            name = "Solomillo Supremo",
            category = "RARE",
            rarity = DropRarity.RARE_ITEM,
            description = "Manjar raro que sacia por completo y dispara la amistad.",
            hungerRestore = 70,
            friendshipGain = 15
        ),
        DropItemTemplate(
            itemId = "drop_rare_core",
            name = "Núcleo Evolutivo",
            category = "RARE",
            rarity = DropRarity.RARE_ITEM,
            description = "Fragmento energético muy valioso para digievoluciones.",
            hungerRestore = 0,
            friendshipGain = 10
        )
    )

    val eggPool = listOf(
        DropItemTemplate(
            itemId = "drop_digi_egg",
            name = "DigiHuevo Misterioso",
            category = "EGG",
            rarity = DropRarity.DIGIMON_EGG,
            description = "Un huevo hallado caminando. ¡Puedes eclosionarlo en DGHome!",
            hungerRestore = 0,
            friendshipGain = 0
        )
    )

    fun poolForRarity(rarity: DropRarity): List<DropItemTemplate> = when (rarity) {
        DropRarity.COMMON_FOOD -> commonFoodPool
        DropRarity.TRAINING_CHIP -> trainingChipPool
        DropRarity.RARE_ITEM -> rareItemPool
        DropRarity.DIGIMON_EGG -> eggPool
    }
}