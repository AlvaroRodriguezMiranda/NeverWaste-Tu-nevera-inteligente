package com.example.fridgemanager.ui.fridge

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.fridgemanager.R
import com.example.fridgemanager.data.FirebaseFoodStore
import com.example.fridgemanager.food.Food

internal class FridgeViewModel : ViewModel() {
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
    private var isLoading = false

    fun configurationMissing() {
        statusMessage = R.string.fridge_firebase_missing
    }

    fun load() {
        if (isLoading || isSaving || formOpen) return
        isLoading = true
        statusMessage = R.string.fridge_loading
        FirebaseFoodStore.loadFoods().addOnCompleteListener { task ->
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
        FirebaseFoodStore.saveFood(food).addOnCompleteListener { task ->
            isSaving = false
            if (task.isSuccessful) {
                closeForm()
                load()
            } else {
                Log.w("FridgeViewModel", "No se pudo guardar el alimento", task.exception)
                saveError = true
            }
        }
    }
}
