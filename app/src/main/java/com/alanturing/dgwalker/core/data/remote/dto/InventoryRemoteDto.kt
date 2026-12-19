package com.alanturing.dgwalker.core.data.remote.dto

import com.google.gson.annotations.SerializedName

data class InventoryRemoteDto(
    @SerializedName("itemId") val itemId: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("name") val name: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("iconUrl") val iconUrl: String? = null,
    @SerializedName("hungerRestore") val hungerRestore: Int? = null,
    @SerializedName("friendshipGain") val friendshipGain: Int? = null,
    @SerializedName("assignedDigimonId") val assignedDigimonId: String? = null,
    @SerializedName("item") val itemDetail: ItemDetailRemoteDto? = null
)

data class ItemDetailRemoteDto(
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String,
    @SerializedName("description") val description: String,
    @SerializedName("iconUrl") val iconUrl: String,
    @SerializedName("hungerRestored") val hungerRestored: Int = 0,
    @SerializedName("friendshipGain") val friendshipGain: Int = 0
)