package com.example.fridgemanager

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.fridgemanager.reminders.ExpirationNotifications
import com.example.fridgemanager.ui.InventoryNavigation
import com.example.fridgemanager.ui.auth.AuthScreen
import com.example.fridgemanager.ui.auth.AuthViewModel
import com.example.fridgemanager.ui.fridge.AddFoodDialog
import com.example.fridgemanager.ui.fridge.ChangeQuantityDialog
import com.example.fridgemanager.ui.fridge.FridgeScreen
import com.example.fridgemanager.ui.fridge.FridgeViewModel
import com.example.fridgemanager.ui.fridge.scanProductBarcode
import com.example.fridgemanager.ui.shopping.ShoppingScreen
import com.example.fridgemanager.ui.shopping.ShoppingViewModel
import com.example.fridgemanager.ui.theme.FridgeManagerTheme
import com.example.fridgemanager.ui.theme.ThemeMode
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private companion object {
        const val APPEARANCE_PREFERENCES = "appearance"
        const val THEME_MODE_KEY = "theme_mode"
    }

    private val fridge by lazy { ViewModelProvider(this)[FridgeViewModel::class.java] }
    private val shopping by lazy { ViewModelProvider(this)[ShoppingViewModel::class.java] }
    private var auth: AuthViewModel? = null
    private var today by mutableStateOf(Calendar.getInstance())
    private var notificationsEnabled by mutableStateOf(false)
    private val requestNotifications = activityResultRegistry.register(
        "expiration_notifications", this, ActivityResultContracts.RequestPermission()
    ) {
        notificationsEnabled = ExpirationNotifications.isEnabled(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = getSharedPreferences(APPEARANCE_PREFERENCES, MODE_PRIVATE)
        val savedMode = preferences.getString(THEME_MODE_KEY, null)
        var themeMode by mutableStateOf(ThemeMode.entries.firstOrNull { it.name == savedMode } ?: ThemeMode.SYSTEM)
        val account = FirebaseApp.initializeApp(applicationContext)?.let {
            ViewModelProvider(this)[AuthViewModel::class.java]
        }
        auth = account

        setContent {
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            LaunchedEffect(darkTheme) { updateSystemBars(darkTheme) }

            FridgeManagerTheme(darkTheme = darkTheme) {
                if (account == null) {
                    FridgeScreen(emptyList(), today, statusMessage = R.string.fridge_firebase_missing)
                } else {
                    val session = account.session
                    val uid = session?.takeUnless { it.isAnonymous }?.uid
                    LaunchedEffect(uid) {
                        fridge.selectAccount(uid)
                        shopping.selectAccount(uid)
                        if (uid != null) fridge.load()
                    }
                    LaunchedEffect(uid, notificationsEnabled) {
                        if (uid != null && notificationsEnabled) ExpirationNotifications.start(this@MainActivity)
                        else ExpirationNotifications.stop(this@MainActivity)
                    }
                    LaunchedEffect(uid, notificationsEnabled, today, fridge.foods, fridge.statusMessage) {
                        if (uid != null && notificationsEnabled && fridge.accountUid == uid && fridge.statusMessage == null) {
                            ExpirationNotifications.show(this@MainActivity, uid, fridge.foods, Calendar.getInstance())
                        }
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
                                onScan = ::openBarcodeScanner,
                                barcodeScan = fridge.barcodeScan,
                                onChangeQuantity = fridge::openQuantityEditor,
                                discardedCount = fridge.discardedCount,
                                onEnableReminders = { openNotificationPermission() }.takeUnless { notificationsEnabled },
                                themeMode = themeMode,
                                onThemeModeChange = { mode ->
                                    themeMode = mode
                                    preferences.edit().putString(THEME_MODE_KEY, mode.name).apply()
                                },
                                shoppingContent = {
                                    ShoppingScreen(shopping, canMove = fridge.statusMessage == null, onMove = fridge::openPurchase)
                                },
                                onSignOut = {
                                    fridge.selectAccount(null)
                                    shopping.selectAccount(null)
                                    account.signOut()
                                    ExpirationNotifications.stop(this@MainActivity)
                                    clearGoogleSelection()
                                }
                            )
                            if (fridge.formOpen) {
                                AddFoodDialog(
                                    fridge.isSaving, fridge.saveError, fridge::closeForm, fridge::save, fridge.purchase,
                                    onScan = ::openBarcodeScanner,
                                    barcodeScan = fridge.barcodeScan
                                )
                            }
                            fridge.editingFood?.let { food ->
                                ChangeQuantityDialog(
                                    food, fridge.isSaving, fridge.saveError,
                                    onDismiss = fridge::closeForm,
                                    onSave = fridge::changeQuantity,
                                    onRecordOutcome = { fridge.recordOutcome(it) },
                                    onRestock = { fridge.recordOutcome(it, addToShopping = true) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun openBarcodeScanner() {
        fridge.scanBarcode { onResult -> scanProductBarcode(this, onResult) }
    }

    private fun updateSystemBars(darkTheme: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.BLACK) { darkTheme }
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    override fun onStart() {
        super.onStart()
        today = Calendar.getInstance()
        notificationsEnabled = ExpirationNotifications.isEnabled(this)
        val uid = auth?.session?.takeUnless { it.isAnonymous }?.uid
        if (uid != null && fridge.accountUid == uid) fridge.load()
    }

    private fun openNotificationPermission() {
        val settings = getSharedPreferences("expiration_reminders", MODE_PRIVATE)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            (!settings.getBoolean("permission_requested", false) ||
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))
        ) {
            settings.edit().putBoolean("permission_requested", true).apply()
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val intent = if (Build.VERSION.SDK_INT >= 26) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            }
            startActivity(intent)
        }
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
