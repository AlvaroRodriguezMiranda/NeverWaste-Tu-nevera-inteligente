package com.example.fridgemanager.ui.fridge

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.fridgemanager.R
import com.example.fridgemanager.data.FirebaseFoodStore
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.FoodOutcome
import com.example.fridgemanager.food.isZeroQuantity
import com.example.fridgemanager.food.ShoppingItem
import com.google.android.gms.tasks.Task

internal class FridgeViewModel(
    private val loadFoods: () -> Task<List<Food>> = FirebaseFoodStore::loadFoods,
    private val saveFood: (Food) -> Task<String> = FirebaseFoodStore::saveFood,
    private val updateFoodQuantity: (String, String) -> Task<Unit> = FirebaseFoodStore::updateQuantity,
    private val retireFood: (String, FoodOutcome) -> Task<Unit> = FirebaseFoodStore::retireFood,
    private val retireAndRestock: (Food, FoodOutcome) -> Task<Unit> = FirebaseFoodStore::retireAndRestock,
    private val storePurchase: (String, Food) -> Task<String> = FirebaseFoodStore::storePurchase
) : ViewModel() {
    var foods by mutableStateOf(emptyList<Food>())
        private set
    var discardedCount by mutableStateOf(0)
        private set
    var statusMessage by mutableStateOf<Int?>(R.string.fridge_loading)
        private set
    var formOpen by mutableStateOf(false)
        private set
    var purchase by mutableStateOf<ShoppingItem?>(null)
        private set
    var editingFood by mutableStateOf<Food?>(null)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var saveError by mutableStateOf(false)
        private set
    var accountUid by mutableStateOf<String?>(null)
        private set
    private var isLoading = false
    // Las respuestas de una sesión anterior pueden llegar después de cambiar de cuenta.
    private var sessionVersion = 0

    fun selectAccount(uid: String?) {
        if (accountUid == uid) return
        sessionVersion++
        foods = emptyList()
        discardedCount = 0
        statusMessage = R.string.fridge_loading
        formOpen = false
        purchase = null
        editingFood = null
        isSaving = false
        saveError = false
        isLoading = false
        accountUid = uid
    }

    fun load() {
        if (isLoading || isSaving || formOpen || editingFood != null) return
        isLoading = true
        statusMessage = R.string.fridge_loading
        val version = sessionVersion
        loadFoods().addOnCompleteListener { task ->
            if (version != sessionVersion) return@addOnCompleteListener
            isLoading = false
            if (task.isSuccessful) {
                foods = task.result.filter { it.outcome == null }
                discardedCount = task.result.count { it.outcome == FoodOutcome.DISCARDED }
                statusMessage = null
            } else {
                Log.w("FridgeViewModel", "No se pudo cargar la nevera", task.exception)
                statusMessage = R.string.fridge_load_error
            }
        }
    }

    fun openForm() {
        if (statusMessage != null || editingFood != null) return
        saveError = false
        purchase = null
        formOpen = true
    }

    fun openPurchase(item: ShoppingItem) {
        if (formOpen || isSaving || editingFood != null || statusMessage != null) return
        openForm()
        purchase = item
    }

    fun closeForm() {
        if (!isSaving) {
            formOpen = false
            purchase = null
            editingFood = null
        }
    }

    fun openQuantityEditor(food: Food) {
        if (statusMessage != null || formOpen || isSaving || food.id.isBlank()) return
        editingFood = foods.firstOrNull { it.id == food.id }
        saveError = false
    }

    fun changeQuantity(input: String) {
        val food = editingFood ?: return
        val quantity = input.trim()
        if (isSaving || quantity.isEmpty() || quantity == food.quantity || isZeroQuantity(quantity)) return
        submit(start = { updateFoodQuantity(food.id, quantity) }) {
            foods = foods.map { if (it.id == food.id) it.copy(quantity = quantity) else it }
        }
    }

    fun recordOutcome(outcome: FoodOutcome, addToShopping: Boolean = false) {
        val food = editingFood ?: return
        if (isSaving) return
        submit(start = {
            if (addToShopping) retireAndRestock(food, outcome) else retireFood(food.id, outcome)
        }) {
            foods = foods.filterNot { it.id == food.id }
            if (outcome == FoodOutcome.DISCARDED) discardedCount++
        }
    }

    fun save(food: Food) {
        if (!formOpen || isSaving) return
        val item = purchase
        submit(start = { if (item == null) saveFood(food) else storePurchase(item.id, food) }) { id ->
            foods = foods + food.copy(id = id)
        }
    }

    private fun <T> submit(start: () -> Task<T>, onSuccess: (T) -> Unit) {
        isSaving = true
        saveError = false
        val version = sessionVersion
        start().addOnCompleteListener { task ->
            if (version != sessionVersion) return@addOnCompleteListener
            isSaving = false
            if (task.isSuccessful) {
                onSuccess(task.result)
                closeForm()
            } else {
                Log.w("FridgeViewModel", "No se pudo guardar el alimento", task.exception)
                saveError = true
            }
        }
    }
}
