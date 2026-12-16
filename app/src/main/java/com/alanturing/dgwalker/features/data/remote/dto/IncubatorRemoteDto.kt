package com.alanturing.dgwalker.features.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EggPoolPreviewRemoteDto(
    @SerializedName("speciesId") val speciesId: String,
    @SerializedName("speciesName") val speciesName: String,
    @SerializedName("generation") val generation: String,
    @SerializedName("spriteUrl") val spriteUrl: String,
    @SerializedName("weight") val weight: Int
)

data class IncubatorSlotRemoteDto(
    @SerializedName("slotNumber") val slotNumber: Int,
    @SerializedName("status") val status: String,
    @SerializedName("eggItemId") val eggItemId: String?,
    @SerializedName("eggName") val eggName: String?,
    @SerializedName("eggDescription") val eggDescription: String?,
    @SerializedName("eggIconUrl") val eggIconUrl: String?,
    @SerializedName("placedAt") val placedAt: String?,
    @SerializedName("hatchReadyAt") val hatchReadyAt: String?,
    @SerializedName("stepsContributed") val stepsContributed: Int,
    @SerializedName("remainingSeconds") val remainingSeconds: Int,
    @SerializedName("totalDurationSeconds") val totalDurationSeconds: Int,
    @SerializedName("progressPercent") val progressPercent: Int,
    @SerializedName("possibleSpecies") val possibleSpecies: List<   EggPoolPreviewRemoteDto> = emptyList()
)

data class IncubatorStateRemoteDto(
    @SerializedName("maxSlots") val maxSlots: Int,
    @SerializedName("needsStarter") val needsStarter: Boolean,
    @SerializedName("slots") val slots: List<IncubatorSlotRemoteDto>
)

data class PlaceEggRequestDto(
    @SerializedName("eggItemId") val eggItemId: String,
    @SerializedName("slotNumber") val slotNumber: Int? = null
)

data class ContributeStepsRequestDto(
    @SerializedName("steps") val steps: Int
)

data class HatchEggRequestDto(
    @SerializedName("slotNumber") val slotNumber: Int
)

data class HatchResultRemoteDto(
    @SerializedName("slotNumber") val slotNumber: Int,
    @SerializedName("eggItemId") val eggItemId: String,
    @SerializedName("digimon") val digimon: DigimonRemoteDto
)
