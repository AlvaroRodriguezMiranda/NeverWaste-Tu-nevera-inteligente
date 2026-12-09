package com.example.fridgemanager.food

private val openFoodFactsImage = Regex(
    """https://(images|static)\.openfoodfacts\.org/images/products/[0-9/]+/[A-Za-z0-9_.-]+\.(jpg|jpeg|png|webp)"""
)

internal fun productImageUrl(value: String?): String? =
    value?.takeIf { it.length <= 2048 && openFoodFactsImage.matches(it) }
