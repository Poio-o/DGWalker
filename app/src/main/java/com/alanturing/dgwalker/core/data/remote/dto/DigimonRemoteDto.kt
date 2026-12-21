package com.alanturing.dgwalker.core.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DigimonRemoteDto(
    @SerializedName("id") val id: String,
    @SerializedName("digimonId") val digimonId: String? = null,
    @SerializedName("nickname") val nickname: String,
    @SerializedName("level") val level: Int,
    @SerializedName("currentExp") val currentExp: Int,
    @SerializedName("friendship") val friendship: Int,
    @SerializedName("hunger") val hunger: Int,
    @SerializedName("fatigue") val fatigue: Int,
    @SerializedName("isWalking") val isWalking: Boolean,

    @SerializedName("speciesName") val speciesName: String? = null,
    @SerializedName("generation") val generation: String? = null,
    @SerializedName("attribute") val attribute: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("spriteUrl") val spriteUrl: String? = null,
    @SerializedName("fullImageUrl") val fullImageUrl: String? = null,

    @SerializedName("baseHp") val baseHp: Int,
    @SerializedName("baseSp") val baseSp: Int,
    @SerializedName("baseAtk") val baseAtk: Int,
    @SerializedName("baseDef") val baseDef: Int,
    @SerializedName("baseInt") val baseInt: Int,
    @SerializedName("baseSpi") val baseSpi: Int,
    @SerializedName("baseSpd") val baseSpd: Int,

    @SerializedName("npHp") val npHp: Int,
    @SerializedName("npSp") val npSp: Int,
    @SerializedName("npAtk") val npAtk: Int,
    @SerializedName("npDef") val npDef: Int,
    @SerializedName("npInt") val npInt: Int,
    @SerializedName("npSpi") val npSpi: Int,
    @SerializedName("npSpd") val npSpd: Int,

    @SerializedName("bonusHp") val bonusHp: Int = 0,
    @SerializedName("bonusSp") val bonusSp: Int = 0,
    @SerializedName("bonusAtk") val bonusAtk: Int = 0,
    @SerializedName("bonusDef") val bonusDef: Int = 0,
    @SerializedName("bonusInt") val bonusInt: Int = 0,
    @SerializedName("bonusSpi") val bonusSpi: Int = 0,
    @SerializedName("bonusSpd") val bonusSpd: Int = 0
)

data class UpdateDigimonRequestDto(
    @SerializedName("isWalking") val isWalking: Boolean? = null,
    @SerializedName("isFarmWalking") val isFarmWalking: Boolean? = null,
    @SerializedName("nickname") val nickname: String? = null
)

data class UpdateDigimonResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("nickname") val nickname: String? = null,
    @SerializedName("isWalking") val isWalking: Boolean,
    @SerializedName("isFarmWalking") val isFarmWalking: Boolean,
    @SerializedName("farmMap") val farmMap: String? = null
)

data class FeedRequestDto(
    @SerializedName("itemId") val itemId: String
)

data class FeedResponseDto(
    @SerializedName("digimon") val digimon: FedDigimonDto,
    @SerializedName("consumedItem") val consumedItem: ConsumedItemDto,
    @SerializedName("remainingQuantity") val remainingQuantity: Int
)

data class FedDigimonDto(
    @SerializedName("id") val id: String,
    @SerializedName("hunger") val hunger: Int,
    @SerializedName("fatigue") val fatigue: Int,
    @SerializedName("friendship") val friendship: Int
)

data class ConsumedItemDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("hungerRestore") val hungerRestore: Int,
    @SerializedName("friendshipGain") val friendshipGain: Int
)
