package com.example.fridgemanager.food

import java.util.Calendar
import java.util.Date
import java.util.TimeZone

internal data class Food(
    val name: String,
    val category: String,
    val quantity: String,
    val expirationDate: Calendar,
    val id: String = "",
    val createdAt: Date? = null
)

internal fun foodFromForm(
    name: String,
    category: String,
    quantity: String,
    expiration: Calendar?
): Food? {
    if (name.isBlank() || category.isBlank() || quantity.isBlank() || expiration == null) return null
    return Food(name.trim(), category.trim(), quantity.trim(), expiration)
}

internal fun Calendar.toUtcDate(): Date {
    val year = get(Calendar.YEAR)
    val month = get(Calendar.MONTH)
    val day = get(Calendar.DAY_OF_MONTH)
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, month, day)
    }.time
}

internal enum class ExpirationStatus { EXPIRED, TODAY, SOON, FRESH }

internal fun expirationStatus(expirationDate: Calendar, today: Calendar): ExpirationStatus {
    val expiration = expirationDate.dayKey()
    val currentDay = today.dayKey()
    val limit = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 3) }

    return when {
        expiration < currentDay -> ExpirationStatus.EXPIRED
        expiration == currentDay -> ExpirationStatus.TODAY
        expiration <= limit.dayKey() -> ExpirationStatus.SOON
        else -> ExpirationStatus.FRESH
    }
}

// Ordena fechas de calendario ignorando la hora del día.
private fun Calendar.dayKey(): Int =
    get(Calendar.YEAR) * 10_000 + (get(Calendar.MONTH) + 1) * 100 + get(Calendar.DAY_OF_MONTH)
