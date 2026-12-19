package com.alanturing.dgwalker.core.data.mapper

import com.alanturing.dgwalker.core.data.local.db.entities.LocalDigimonEntity
import com.alanturing.dgwalker.core.data.local.db.entities.LocalItemEntity
import com.alanturing.dgwalker.core.domain.model.Digimon
import com.alanturing.dgwalker.core.domain.model.InventoryItem
import com.alanturing.dgwalker.core.data.remote.dto.DigimonRemoteDto
import com.alanturing.dgwalker.core.data.remote.dto.InventoryRemoteDto
import com.alanturing.dgwalker.core.domain.model.categorizeCategory

fun LocalDigimonEntity.toDomain(): Digimon = Digimon(
    id = digimonId,
    slotNumber = slotNumber,
    nickname = nickname,
    speciesName = speciesName,
    generation = generation,
    attribute = attribute,
    type = type,
    spriteUrl = spriteUrl,
    level = level,
    currentExp = currentExp,
    friendship = friendship,
    hunger = hunger,
    fatigue = fatigue,
    baseHp = baseHp,
    baseSp = baseSp,
    baseAtk = baseAtk,
    baseDef = baseDef,
    baseInt = baseInt,
    baseSpi = baseSpi,
    baseSpd = baseSpd,
    npHp = npHp,
    npSp = npSp,
    npAtk = npAtk,
    npDef = npDef,
    npInt = npInt,
    npSpi = npSpi,
    npSpd = npSpd,
    bonusHp = bonusHp,
    bonusSp = bonusSp,
    bonusAtk = bonusAtk,
    bonusDef = bonusDef,
    bonusInt = bonusInt,
    bonusSpi = bonusSpi,
    bonusSpd = bonusSpd,
    stepsWalked = stepsWalked,
    expGained = expGained,
    friendshipGained = friendshipGained,
    isWalking = isWalking
)

fun Digimon.toEntity(): LocalDigimonEntity = LocalDigimonEntity(
    digimonId = id,
    slotNumber = slotNumber,
    nickname = nickname,
    speciesName = speciesName,
    generation = generation,
    attribute = attribute,
    type = type,
    spriteUrl = spriteUrl,
    level = level,
    currentExp = currentExp,
    friendship = friendship,
    hunger = hunger,
    fatigue = fatigue,
    baseHp = baseHp,
    baseSp = baseSp,
    baseAtk = baseAtk,
    baseDef = baseDef,
    baseInt = baseInt,
    baseSpi = baseSpi,
    baseSpd = baseSpd,
    npHp = npHp,
    npSp = npSp,
    npAtk = npAtk,
    npDef = npDef,
    npInt = npInt,
    npSpi = npSpi,
    npSpd = npSpd,
    bonusHp = bonusHp,
    bonusSp = bonusSp,
    bonusAtk = bonusAtk,
    bonusDef = bonusDef,
    bonusInt = bonusInt,
    bonusSpi = bonusSpi,
    bonusSpd = bonusSpd,
    stepsWalked = stepsWalked,
    expGained = expGained,
    friendshipGained = friendshipGained,
    isWalking = isWalking
)

fun LocalItemEntity.toDomain(): InventoryItem = InventoryItem(
    id = itemId,
    name = name,
    category = category,
    quantity = quantity,
    iconUrl = iconUrl,
    description = description,
    hungerRestore = hungerRestore,
    friendshipGain = friendshipGain,
    assignedDigimonId = assignedDigimonId
)

fun InventoryItem.toEntity(): LocalItemEntity = LocalItemEntity(
    itemId = id,
    name = name,
    category = category,
    quantity = quantity,
    iconUrl = iconUrl,
    description = description,
    hungerRestore = hungerRestore,
    friendshipGain = friendshipGain,
    assignedDigimonId = assignedDigimonId
)
const val CLOUDINARY_BASEURL = "https://res.cloudinary.com/mjznyz3n/image/upload/"
fun DigimonRemoteDto.toEntity(slot: Int): LocalDigimonEntity {
    val resolvedId = id.ifBlank { digimonId ?: java.util.UUID.randomUUID().toString() }
    val rawSpriteUrl = spriteUrl ?: fullImageUrl ?: ""
    val resolvedSpriteUrl = when {
        rawSpriteUrl.startsWith("http://") || rawSpriteUrl.startsWith("https://") -> rawSpriteUrl
        rawSpriteUrl.isNotBlank() -> "${CLOUDINARY_BASEURL}${rawSpriteUrl.trimStart('/')}"
        else -> ""
    }

    return LocalDigimonEntity(
        digimonId = resolvedId,
        slotNumber = slot,
        nickname = nickname.ifBlank { speciesName ?: "Digimon" },
        speciesName = speciesName ?: "Unknown Digimon",
        generation = generation ?: "Rookie",
        attribute = attribute ?: "Free",
        type = type ?: "Unknown",
        spriteUrl = resolvedSpriteUrl,
        level = level,
        currentExp = currentExp,
        friendship = friendship,
        hunger = hunger,
        fatigue = fatigue,
        baseHp = baseHp,
        baseSp = baseSp,
        baseAtk = baseAtk,
        baseDef = baseDef,
        baseInt = baseInt,
        baseSpi = baseSpi,
        baseSpd = baseSpd,
        npHp = npHp,
        npSp = npSp,
        npAtk = npAtk,
        npDef = npDef,
        npInt = npInt,
        npSpi = npSpi,
        npSpd = npSpd,
        bonusHp = bonusHp,
        bonusSp = bonusSp,
        bonusAtk = bonusAtk,
        bonusDef = bonusDef,
        bonusInt = bonusInt,
        bonusSpi = bonusSpi,
        bonusSpd = bonusSpd,
        stepsWalked = 0,
        expGained = 0,
        friendshipGained = 0,
        isWalking = isWalking
    )
}

fun InventoryRemoteDto.toEntity(): LocalItemEntity {
    val rawIconUrl = iconUrl ?: itemDetail?.iconUrl ?: ""
    val resolvedIconUrl = when {
        rawIconUrl.startsWith("http://") || rawIconUrl.startsWith("https://") || rawIconUrl.startsWith("data:") -> rawIconUrl
        rawIconUrl.isNotBlank() -> "${CLOUDINARY_BASEURL}${rawIconUrl.trimStart('/')}"
        else -> ""
    }

    val rawName = name ?: itemDetail?.name ?: itemId
    val rawCategory = category ?: itemDetail?.category ?: ""
    val resolvedCategory = categorizeCategory(rawCategory, itemId, rawName)

    return LocalItemEntity(
        itemId = itemId,
        name = rawName,
        category = resolvedCategory,
        quantity = quantity,
        iconUrl = resolvedIconUrl,
        description = description ?: itemDetail?.description ?: "",
        hungerRestore = hungerRestore ?: itemDetail?.hungerRestored ?: 0,
        friendshipGain = friendshipGain ?: itemDetail?.friendshipGain ?: 0,
        assignedDigimonId = assignedDigimonId
    )
}
