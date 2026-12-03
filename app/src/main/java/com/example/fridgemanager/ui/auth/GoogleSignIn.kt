package com.example.fridgemanager.ui.auth

import android.annotation.SuppressLint
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

// Google Services solo genera este recurso si el JSON contiene el cliente OAuth web.
@SuppressLint("DiscouragedApi")
internal fun googleWebClientId(context: Context): String? {
    val resource = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    return if (resource == 0) null else context.getString(resource).takeIf { it.isNotBlank() }
}

internal suspend fun requestGoogleToken(context: Context, clientId: String): String {
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
        .build()
    val credential = CredentialManager.create(context).getCredential(context, request).credential
    check(credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
    return GoogleIdTokenCredential.createFrom(credential.data).idToken
}
