package com.example.fridgemanager.food

import java.util.Calendar

internal data class CategoryCount(val name: String, val count: Int)

internal data class InventoryStatistics(
    val total: Int,
    val expired: Int,
    val expiringSoon: Int,
    val moreThanTenDays: Int,
    val categories: List<CategoryCount>
)

internal fun inventoryStatistics(foods: List<Food>, today: Calendar): InventoryStatistics {
    val expirationCounts = foods.groupingBy { expirationStatus(it.expirationDate, today) }.eachCount()
    // El formulario recibe categorías de texto libre. Une variantes como «Fruta» y «fruta».
    val categories = foods.groupBy { it.category.trim().lowercase() }
        .map { (_, entries) -> CategoryCount(entries.first().category.trim(), entries.size) }
        .sortedWith(compareByDescending<CategoryCount> { it.count }.thenBy { it.name.lowercase() })

    return InventoryStatistics(
        total = foods.size,
        expired = expirationCounts[ExpirationStatus.EXPIRED] ?: 0,
        expiringSoon = listOf(ExpirationStatus.TODAY, ExpirationStatus.URGENT, ExpirationStatus.SOON)
            .sumOf { expirationCounts[it] ?: 0 },
        moreThanTenDays = expirationCounts[ExpirationStatus.FRESH] ?: 0,
        categories = categories
    )
}
