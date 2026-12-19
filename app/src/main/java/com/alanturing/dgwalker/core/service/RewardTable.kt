package com.alanturing.dgwalker.core.service

import com.alanturing.dgwalker.core.domain.model.DropItemTemplate
import com.alanturing.dgwalker.core.domain.model.DropRarity

const val EGG_CLOUDINARY_BASE = "https://res.cloudinary.com/mjznyz3n/image/upload/DGImages/Eggs"
object RewardTable {
    const val STEPS_PER_EXP_BLOCK = 500
    const val STEPS_PER_DROP_BLOCK = 1000
    const val BASE_EXP_PER_BLOCK = 50
        const val BASE_FRIENDSHIP_PER_BLOCK = 5

    fun expRequiredForLevel(level: Int): Int = level.coerceAtLeast(1) * 100

    val rarityWeights = mapOf(
        DropRarity.COMMON_FOOD to 50,
        DropRarity.TRAINING_CHIP to 20,
        DropRarity.RARE_ITEM to 15,
        DropRarity.DIGIMON_EGG to 15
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
            itemId = "meat_giant",
            name = "Carne Gigante",
            category = "COMIDA",
            rarity = DropRarity.COMMON_FOOD,
            description = "Una pieza de carne asada jugosa y nutritiva.",
            hungerRestore = 40,
            friendshipGain = 15
        ),
        DropItemTemplate(
            itemId = "apple_digital",
            name = "Manzana Digi",
            category = "COMIDA",
            rarity = DropRarity.COMMON_FOOD,
            description = "Fruta dulce cosechada en los bosques del DigiMundo.",
            hungerRestore = 25,
            friendshipGain = 20
        )
    )

    val trainingChipPool = listOf(
        DropItemTemplate(
            itemId = "chip_atk",
            name = "Chip de Ataque V1",
            category = "CHIP_STATS",
            rarity = DropRarity.TRAINING_CHIP,
            description = "Circuito de sobrecarga que aumenta permanentemente +5 de Ataque (ATK).",
            hungerRestore = 0,
            friendshipGain = 0
        ),
        DropItemTemplate(
            itemId = "chip_spd_10",
            name = "Chip de Velocidad +10",
            category = "CHIP_STATS",
            rarity = DropRarity.TRAINING_CHIP,
            description = "Aumenta permanentemente +10 de Velocidad (SPD).",
            hungerRestore = 0,
            friendshipGain = 0
        )
    )

    val rareItemPool = listOf(
        DropItemTemplate(
            itemId = "potion_hp",
            name = "Poción de Salud",
            category = "CURACION",
            rarity = DropRarity.RARE_ITEM,
            description = "Frasco medicinal revitalizante. Restaura puntos de vida y calma la fatiga.",
            hungerRestore = 10,
            friendshipGain = 15
        ),
        DropItemTemplate(
            itemId = "potion_sp",
            name = "Poción de Energía SP",
            category = "CURACION",
            rarity = DropRarity.RARE_ITEM,
            description = "Concentrado de datos azules para recuperar energía.",
            hungerRestore = 5,
            friendshipGain = 15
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