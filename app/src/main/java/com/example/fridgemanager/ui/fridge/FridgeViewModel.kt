package com.example.fridgemanager.ui.fridge

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.fridgemanager.R
import com.example.fridgemanager.data.FirebaseFoodStore
import com.example.fridgemanager.food.Food
import com.google.android.gms.tasks.Task

internal class FridgeViewModel(
    private val loadFoods: () -> Task<List<Food>> = FirebaseFoodStore::loadFoods,
    private val saveFood: (Food) -> Task<String> = FirebaseFoodStore::saveFood
) : ViewModel() {
    var foods by mutableStateOf(emptyList<Food>())
        private set
    var statusMessage by mutableStateOf<Int?>(R.string.fridge_loading)
        private set
    var formOpen by mutableStateOf(false)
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
        statusMessage = R.string.fridge_loading
        formOpen = false
        isSaving = false
        saveError = false
        isLoading = false
        accountUid = uid
    }

    fun load() {
        if (isLoading || isSaving || formOpen) return
        isLoading = true
        statusMessage = R.string.fridge_loading
        val version = sessionVersion
        loadFoods().addOnCompleteListener { task ->
            if (version != sessionVersion) return@addOnCompleteListener
            isLoading = false
            if (task.isSuccessful) {
                foods = task.result
                statusMessage = null
            } else {
                Log.w("FridgeViewModel", "No se pudo cargar la nevera", task.exception)
                statusMessage = R.string.fridge_load_error
            }
        }
    }

    fun openForm() {
        if (statusMessage != null) return
        saveError = false
        formOpen = true
    }

    fun closeForm() {
        if (!isSaving) formOpen = false
    }

    fun save(food: Food) {
        if (!formOpen || isSaving) return
        isSaving = true
        saveError = false
        val version = sessionVersion
        saveFood(food).addOnCompleteListener { task ->
            if (version != sessionVersion) return@addOnCompleteListener
            isSaving = false
            if (task.isSuccessful) {
                foods = foods + food.copy(id = task.result)
                closeForm()
            } else {
                Log.w("FridgeViewModel", "No se pudo guardar el alimento", task.exception)
                saveError = true
            }
        }
    }
}
