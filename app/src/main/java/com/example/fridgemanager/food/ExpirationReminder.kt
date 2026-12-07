package com.example.fridgemanager.food

import java.util.Calendar

internal enum class ExpirationReminder(val days: Int) {
    TODAY(0), TOMORROW(1), IN_THREE_DAYS(3)
}

internal fun expirationReminder(food: Food, today: Calendar): ExpirationReminder? {
    if (food.outcome != null) return null
    return ExpirationReminder.entries.firstOrNull { reminder ->
        val target = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, reminder.days)
        }
        expirationStatus(food.expirationDate, target) == ExpirationStatus.TODAY
    }
}
