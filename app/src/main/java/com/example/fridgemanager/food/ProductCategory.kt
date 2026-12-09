package com.example.fridgemanager.food

import androidx.annotation.StringRes
import com.example.fridgemanager.R

private val categoryByTag = mapOf(
    "en:fruits" to R.string.category_fruit,
    "en:vegetables" to R.string.category_vegetables,
    "en:legumes" to R.string.category_legumes,
    "en:pulses" to R.string.category_legumes,
    "en:meats" to R.string.category_meat,
    "en:charcuteries" to R.string.category_meat,
    "en:fishes" to R.string.category_fish,
    "en:seafood" to R.string.category_fish,
    "en:eggs" to R.string.category_eggs,
    "en:dairies" to R.string.category_dairy,
    "en:milks" to R.string.category_dairy,
    "en:plant-based-milks" to R.string.category_plant_alternatives,
    "en:breads" to R.string.category_grains,
    "en:pastas" to R.string.category_grains,
    "en:breakfast-cereals" to R.string.category_grains,
    "en:nuts" to R.string.category_nuts,
    "en:seeds" to R.string.category_nuts,
    "en:vegetable-oils" to R.string.category_oils,
    "en:sauces" to R.string.category_sauces,
    "en:condiments" to R.string.category_sauces,
    "en:meals" to R.string.category_meals,
    "en:sweet-snacks" to R.string.category_snacks,
    "en:salty-snacks" to R.string.category_snacks,
    "en:waters" to R.string.category_drinks,
    "en:fruit-juices" to R.string.category_drinks,
    "en:soft-drinks" to R.string.category_drinks
)

@StringRes
internal fun matchProductCategory(tags: List<String>): Int? =
    tags.mapNotNull { categoryByTag[it.trim().lowercase()] }.distinct().singleOrNull()
