package com.example.fridgemanager.food

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class InventoryStatisticsTest {
    private val today = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 28)
    }

    @Test
    fun countsExpirationGroupsAndIncludesTheTenthDay() {
        val foods = listOf(food(-1), food(0), food(3), food(10), food(11))
        val statistics = inventoryStatistics(foods, today)

        assertEquals(5, statistics.total)
        assertEquals(1, statistics.expired)
        assertEquals(3, statistics.expiringSoon)
        assertEquals(1, statistics.moreThanTenDays)
    }

    @Test
    fun groupsCategoryVariantsAndSortsByCountThenName() {
        val foods = listOf(food(0, "Verduras"), food(0, " Fruta "), food(0, "fruta"), food(0, "Despensa"))

        assertEquals(
            listOf(CategoryCount("Fruta", 2), CategoryCount("Despensa", 1), CategoryCount("Verduras", 1)),
            inventoryStatistics(foods, today).categories
        )
    }

    @Test
    fun emptyInventoryHasZeroCounts() {
        assertEquals(InventoryStatistics(0, 0, 0, 0, emptyList()), inventoryStatistics(emptyList(), today))
    }

    private fun food(daysFromToday: Int, category: String = "Verduras"): Food {
        val expiration = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, daysFromToday) }
        return Food("Alimento", category, "1 unidad", expiration)
    }
}
