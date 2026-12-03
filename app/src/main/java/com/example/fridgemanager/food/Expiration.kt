package com.example.fridgemanager.food

import java.util.Calendar

internal enum class ExpirationStatus { EXPIRED, TODAY, URGENT, SOON, FRESH }

internal fun expirationStatus(expirationDate: Calendar, today: Calendar): ExpirationStatus {
    val expiration = expirationDate.dayKey()
    val currentDay = today.dayKey()

    return when {
        expiration < currentDay -> ExpirationStatus.EXPIRED
        expiration == currentDay -> ExpirationStatus.TODAY
        expiration <= today.dayKeyAfter(3) -> ExpirationStatus.URGENT
        expiration <= today.dayKeyAfter(10) -> ExpirationStatus.SOON
        else -> ExpirationStatus.FRESH
    }
}

internal fun foodsByExpiration(foods: List<Food>, today: Calendar, onlyExpiringSoon: Boolean): List<Food> {
    val visibleFoods = if (onlyExpiringSoon) {
        foods.filter { food ->
            when (expirationStatus(food.expirationDate, today)) {
                ExpirationStatus.TODAY, ExpirationStatus.URGENT, ExpirationStatus.SOON -> true
                ExpirationStatus.EXPIRED, ExpirationStatus.FRESH -> false
            }
        }
    } else {
        foods
    }
    return visibleFoods.sortedBy { it.expirationDate.dayKey() }
}

private fun Calendar.dayKeyAfter(days: Int): Int =
    (clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, days) }.dayKey()

// Ordena fechas de calendario ignorando la hora del día.
private fun Calendar.dayKey(): Int =
    get(Calendar.YEAR) * 10_000 + (get(Calendar.MONTH) + 1) * 100 + get(Calendar.DAY_OF_MONTH)
