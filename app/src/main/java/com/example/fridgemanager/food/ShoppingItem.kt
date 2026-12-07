package com.example.fridgemanager.food

internal data class ShoppingItem(
    val id: String,
    val name: String,
    val quantity: String,
    val category: String = ""
)
