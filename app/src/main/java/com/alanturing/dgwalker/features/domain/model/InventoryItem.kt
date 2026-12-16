package com.alanturing.dgwalker.features.domain.model

data class InventoryItem(
    val id: String,
    val name: String,
    val category: String,
    val quantity: Int,
    val iconUrl: String,
    val description: String,
    val hungerRestore: Int,
    val friendshipGain: Int,
    val assignedDigimonId: String? = null
)

fun categorizeCategory(category: String, itemId: String = "", name: String = ""): String {
    val cat = category.lowercase().trim()
    val id = itemId.lowercase().trim()
    val itemName = name.lowercase().trim()

    return when {
        cat.contains("cosmetic") || cat.contains("accessory") || cat.contains("cape") || cat.contains("glasses") ||
        id.contains("accessory") || id.contains("cape") || id.contains("cosmetic") || id.contains("glasses") || id.contains("hat") ||
        itemName.contains("accesorio") || itemName.contains("capa") || itemName.contains("cosmético") || itemName.contains("gafas") -> "COSMETIC"

        cat.contains("consumable") || id.contains("consumable") || id.contains("potion") -> "CONSUMABLE"
        cat.contains("food") || cat.contains("comida") || id.contains("meat") || id.contains("apple") || id.contains("sirloin") -> "FOOD"
        cat.contains("huevo") || cat.contains("egg") || id.contains("egg") -> "HUEVO"

        cat.isNotBlank() && cat != "food" -> cat.uppercase()
        else -> "MISC"
    }
}

val InventoryItem.resolvedCategory: String
    get() = categorizeCategory(category, id, name)