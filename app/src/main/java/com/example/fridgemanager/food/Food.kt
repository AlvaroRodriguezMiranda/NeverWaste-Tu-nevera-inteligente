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
    val createdAt: Date? = null,
    val outcome: FoodOutcome? = null,
    val barcode: String? = null,
    val imageUrl: String? = null
)

internal enum class FoodOutcome { CONSUMED, DISCARDED }

private val zeroQuantity = Regex("""0+(?:[.,]0+)?(?:\s*\p{L}[\p{L}\s]*)?""")

internal fun isZeroQuantity(quantity: String): Boolean = zeroQuantity.matches(quantity.trim())

internal fun foodFromForm(
    name: String,
    category: String,
    quantity: String,
    expiration: Calendar?,
    barcode: String? = null,
    imageUrl: String? = null
): Food? {
    if (name.isBlank() || category.isBlank() || quantity.isBlank() || expiration == null) return null
    return Food(
        name.trim(), category.trim(), quantity.trim(), expiration,
        barcode = barcode?.takeIf(::isValidProductBarcode),
        imageUrl = productImageUrl(imageUrl)
    )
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
