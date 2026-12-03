package com.example.fridgemanager.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.fridgemanager.R
import com.example.fridgemanager.data.AccountError
import com.example.fridgemanager.data.FirebaseAccountStore
import com.example.fridgemanager.data.accountError
import com.google.android.gms.tasks.Task

internal class AuthViewModel : ViewModel() {
    var session by mutableStateOf(FirebaseAccountStore.session)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf(AuthMessage())
        private set

    private val stopObserving = FirebaseAccountStore.observeSession(::updateSession)

    private fun updateSession() {
        session = FirebaseAccountStore.session
    }

    fun submitEmail(mode: AuthMode, email: String, password: String) {
        submit(reset = mode == AuthMode.RESET) {
            when (mode) {
                AuthMode.SIGN_IN -> FirebaseAccountStore.signIn(email, password)
                AuthMode.REGISTER -> FirebaseAccountStore.register(email, password)
                AuthMode.RESET -> FirebaseAccountStore.sendPasswordReset(email)
            }
        }
    }

    fun signInWithGoogle(token: String, preserveGuest: Boolean) {
        submit(google = true) {
            FirebaseAccountStore.signInWithGoogle(token, preserveGuest)
        }
    }

    fun showError(messageId: Int) {
        message = AuthMessage(messageId, isError = true)
    }

    fun clearMessage() {
        message = AuthMessage()
    }

    fun signOut() {
        FirebaseAccountStore.signOut()
        updateSession()
        clearMessage()
    }

    private fun submit(reset: Boolean = false, google: Boolean = false, start: () -> Task<*>) {
        if (busy) return
        busy = true
        clearMessage()
        start().addOnCompleteListener { task ->
            busy = false
            val error = accountError(task.exception)
            when {
                reset && (task.isSuccessful || error == AccountError.INVALID_USER) ->
                    message = AuthMessage(R.string.auth_reset_sent)
                task.isSuccessful -> updateSession()
                error == AccountError.NETWORK -> showError(R.string.auth_network_error)
                error == AccountError.WEAK_PASSWORD -> showError(R.string.auth_weak_password)
                error == AccountError.ACCOUNT_EXISTS -> showError(
                    if (google) R.string.auth_google_collision else R.string.auth_email_collision
                )
                !reset && !google && (error == AccountError.INVALID_CREDENTIALS ||
                    error == AccountError.INVALID_USER) -> showError(R.string.auth_invalid_credentials)
                else -> showError(R.string.auth_request_failed)
            }
        }
    }

    override fun onCleared() {
        stopObserving()
    }
}

internal data class AuthMessage(val id: Int? = null, val isError: Boolean = false)
internal enum class AuthMode { SIGN_IN, REGISTER, RESET }
