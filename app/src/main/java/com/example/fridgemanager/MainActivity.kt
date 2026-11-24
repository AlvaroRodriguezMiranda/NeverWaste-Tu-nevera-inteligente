package com.example.fridgemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.fridgemanager.ui.fridge.AddFoodDialog
import com.example.fridgemanager.ui.fridge.FridgeScreen
import com.example.fridgemanager.ui.fridge.FridgeViewModel
import com.example.fridgemanager.ui.theme.FridgeManagerTheme
import com.google.firebase.FirebaseApp
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private val fridge by lazy { ViewModelProvider(this)[FridgeViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val today = Calendar.getInstance()

        setContent {
            FridgeManagerTheme {
                FridgeScreen(
                    fridge.foods,
                    today,
                    statusMessage = fridge.statusMessage,
                    onAdd = fridge::openForm
                )
                if (fridge.formOpen) {
                    AddFoodDialog(fridge.isSaving, fridge.saveError, fridge::closeForm, fridge::save)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (FirebaseApp.initializeApp(applicationContext) == null) {
            fridge.configurationMissing()
        } else {
            fridge.load()
        }
    }
}
