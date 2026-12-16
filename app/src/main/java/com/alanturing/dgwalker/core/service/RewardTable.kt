package com.alanturing.dgwalker.core.service

import com.alanturing.dgwalker.features.domain.model.DropItemTemplate
import com.alanturing.dgwalker.features.domain.model.DropRarity

const val EGG_CLOUDINARY_BASE = "https://res.cloudinary.com/mjznyz3n/image/upload/DGImages/Eggs"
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
            category = "FOOD",
            rarity = DropRarity.COMMON_FOOD,
            description = "Alimento básico encontrado durante el paseo.",
            hungerRestore = 20,
            friendshipGain = 3
        ),
        DropItemTemplate(
            itemId = "drop_digi_apple",
            name = "Manzana Digimon",
            category = "FOOD",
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
            itemId = "egg_yellow_polkadot",
            name = "Digihuevo Lunares Amarillos",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/yellow_polkadot.png",
            description = "Digihuevo equilibrado hallado caminando. ¡Incúbalo en la pestaña Huevos!",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "egg_cyan_striped",
            name = "Digihuevo Rayas Cian",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/cyan_striped.png",
            description = "Digihuevo de línea Bestia equilibrada hallado caminando.",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "egg_white_sploch",
            name = "Digihuevo Manchas Púrpura",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/white_sploch.png",
            description = "Digihuevo veloz y sabio hallado caminando.",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "egg_yellow_triangle",
            name = "Digihuevo Triángulo Amarillo",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/yellow_triangle.png",
            description = "Digihuevo de gran vitalidad hallado caminando.",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "egg_half_half",
            name = "Digihuevo Bicolor",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/half_half.png",
            description = "Digihuevo dual mixto/oscuro hallado caminando.",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "egg_magenta",
            name = "Digihuevo Magenta",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/magenta.png",
            description = "Digihuevo blindado hallado caminando.",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "egg_purple_swirled",
            name = "Digihuevo Espiral Púrpura",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/purple_swirled.png",
            description = "Digihuevo místico hallado caminando.",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "egg_black_diamond",
            name = "Digihuevo Diamante Negro",
            category = "HUEVO",
            rarity = DropRarity.DIGIMON_EGG,
            iconUrl = "$EGG_CLOUDINARY_BASE/black_diamond.png",
            description = "Digihuevo oscuro Virus poco común hallado caminando.",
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