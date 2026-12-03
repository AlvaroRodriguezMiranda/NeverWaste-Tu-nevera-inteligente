package com.example.fridgemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.fridgemanager.ui.InventoryNavigation
import com.example.fridgemanager.ui.auth.AuthScreen
import com.example.fridgemanager.ui.auth.AuthViewModel
import com.example.fridgemanager.ui.fridge.AddFoodDialog
import com.example.fridgemanager.ui.fridge.FridgeScreen
import com.example.fridgemanager.ui.fridge.FridgeViewModel
import com.example.fridgemanager.ui.theme.FridgeManagerTheme
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private val fridge by lazy { ViewModelProvider(this)[FridgeViewModel::class.java] }
    private var auth: AuthViewModel? = null
    private var today by mutableStateOf(Calendar.getInstance())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val account = FirebaseApp.initializeApp(applicationContext)?.let {
            ViewModelProvider(this)[AuthViewModel::class.java]
        }
        auth = account

        setContent {
            FridgeManagerTheme {
                if (account == null) {
                    FridgeScreen(emptyList(), today, statusMessage = R.string.fridge_firebase_missing)
                } else {
                    val session = account.session
                    val uid = session?.takeUnless { it.isAnonymous }?.uid
                    LaunchedEffect(uid) {
                        fridge.selectAccount(uid)
                        if (uid != null) fridge.load()
                    }

                    when {
                        uid == null -> AuthScreen(account, hasGuest = session?.isAnonymous == true)
                        fridge.accountUid != uid ->
                            FridgeScreen(emptyList(), today, statusMessage = R.string.fridge_loading)
                        else -> key(uid) {
                            InventoryNavigation(
                                fridge.foods,
                                today,
                                statusMessage = fridge.statusMessage,
                                onAdd = fridge::openForm,
                                onSignOut = {
                                    fridge.selectAccount(null)
                                    account.signOut()
                                    clearGoogleSelection()
                                }
                            )
                            if (fridge.formOpen) {
                                AddFoodDialog(fridge.isSaving, fridge.saveError, fridge::closeForm, fridge::save)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        today = Calendar.getInstance()
        val uid = auth?.session?.takeUnless { it.isAnonymous }?.uid
        if (uid != null && fridge.accountUid == uid) fridge.load()
    }

    private fun clearGoogleSelection() {
        lifecycleScope.launch {
            try {
                CredentialManager.create(this@MainActivity)
                    .clearCredentialState(ClearCredentialStateRequest())
            } catch (_: ClearCredentialException) {
                // La sesión de Firebase ya está cerrada.
            }
        }
    }
}
