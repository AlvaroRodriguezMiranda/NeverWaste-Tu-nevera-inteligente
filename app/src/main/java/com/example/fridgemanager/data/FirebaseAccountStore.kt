package com.example.fridgemanager.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider

internal data class AccountSession(val uid: String, val isAnonymous: Boolean)

internal object FirebaseAccountStore {
    private val auth by lazy { FirebaseAuth.getInstance() }

    val session: AccountSession?
        get() = auth.currentUser?.let { AccountSession(it.uid, it.isAnonymous) }

    fun observeSession(onChange: () -> Unit): () -> Unit {
        val listener = FirebaseAuth.AuthStateListener { onChange() }
        auth.addAuthStateListener(listener)
        return { auth.removeAuthStateListener(listener) }
    }

    fun signIn(email: String, password: String) = auth.signInWithEmailAndPassword(email, password)

    fun register(email: String, password: String) =
        // Vincular la sesión anónima conserva el UID y la ruta de sus alimentos.
        auth.currentUser?.takeIf { it.isAnonymous }
            ?.linkWithCredential(EmailAuthProvider.getCredential(email, password))
            ?: auth.createUserWithEmailAndPassword(email, password)

    fun signInWithGoogle(token: String, preserveGuest: Boolean) =
        GoogleAuthProvider.getCredential(token, null).let { credential ->
            auth.currentUser?.takeIf { it.isAnonymous && preserveGuest }
                ?.linkWithCredential(credential) ?: auth.signInWithCredential(credential)
        }

    fun sendPasswordReset(email: String) = auth.run {
        setLanguageCode("es")
        sendPasswordResetEmail(email)
    }

    fun signOut() = auth.signOut()
}

internal enum class AccountError { NETWORK, WEAK_PASSWORD, ACCOUNT_EXISTS, INVALID_CREDENTIALS, INVALID_USER, UNKNOWN }

internal fun accountError(error: Exception?): AccountError = when (error) {
    is FirebaseNetworkException -> AccountError.NETWORK
    is FirebaseAuthWeakPasswordException -> AccountError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AccountError.ACCOUNT_EXISTS
    is FirebaseAuthInvalidCredentialsException -> AccountError.INVALID_CREDENTIALS
    is FirebaseAuthInvalidUserException -> AccountError.INVALID_USER
    else -> AccountError.UNKNOWN
}
