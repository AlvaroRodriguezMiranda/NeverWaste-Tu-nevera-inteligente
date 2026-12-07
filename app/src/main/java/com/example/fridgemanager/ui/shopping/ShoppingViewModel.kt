package com.example.fridgemanager.ui.shopping

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.fridgemanager.R
import com.example.fridgemanager.data.FirebaseShoppingStore
import com.example.fridgemanager.food.ShoppingItem
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.ListenerRegistration

internal class ShoppingViewModel : ViewModel() {
    var items by mutableStateOf(emptyList<ShoppingItem>())
        private set
    var statusMessage by mutableStateOf<Int?>(R.string.shopping_loading)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var saveError by mutableStateOf(false)
        private set
    var formOpen by mutableStateOf(false)
        private set
    private var accountUid: String? = null
    private var listener: ListenerRegistration? = null
    private var sessionVersion = 0

    fun selectAccount(uid: String?) {
        if (accountUid == uid) return
        accountUid = uid
        sessionVersion++
        items = emptyList()
        formOpen = false
        isSaving = false
        saveError = false
        reload()
    }

    fun reload() {
        listener?.remove()
        listener = null
        statusMessage = R.string.shopping_loading
        val uid = accountUid ?: return
        val version = sessionVersion
        listener = FirebaseShoppingStore.observe(uid) { loaded ->
            if (version != sessionVersion) return@observe
            statusMessage = if (loaded == null) R.string.shopping_load_error else null
            if (loaded != null) items = loaded
        }
    }

    fun openForm() {
        if (isSaving || statusMessage != null) return
        saveError = false
        formOpen = true
    }

    fun closeForm() {
        if (!isSaving) formOpen = false
    }

    fun add(name: String, quantity: String) {
        if (!formOpen || name.isBlank()) return
        write { uid -> FirebaseShoppingStore.add(uid, name, quantity) }
    }

    fun remove(item: ShoppingItem) {
        if (items.none { it.id == item.id }) return
        write { uid -> FirebaseShoppingStore.remove(uid, item.id) }
    }

    private fun write(start: (String) -> Task<*>) {
        val uid = accountUid ?: return
        if (isSaving || statusMessage != null) return
        isSaving = true
        saveError = false
        val version = sessionVersion
        start(uid).addOnCompleteListener { result ->
            if (version != sessionVersion) return@addOnCompleteListener
            isSaving = false
            saveError = !result.isSuccessful
            if (result.isSuccessful) closeForm()
        }
    }

    override fun onCleared() {
        listener?.remove()
    }
}
