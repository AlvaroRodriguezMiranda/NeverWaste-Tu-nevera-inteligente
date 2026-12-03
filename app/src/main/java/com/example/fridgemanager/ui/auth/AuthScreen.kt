package com.example.fridgemanager.ui.auth

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.fridgemanager.R
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.launch

@Composable
internal fun AuthScreen(auth: AuthViewModel, hasGuest: Boolean) {
    var mode by rememberSaveable { mutableStateOf(if (hasGuest) AuthMode.REGISTER else AuthMode.SIGN_IN) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var pickingGoogle by remember { mutableStateOf(false) }
    val enabled = !auth.busy && !pickingGoogle
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val action = when (mode) {
        AuthMode.SIGN_IN -> R.string.auth_sign_in
        AuthMode.REGISTER -> R.string.auth_register
        AuthMode.RESET -> R.string.auth_send_reset
    }

    fun changeMode(next: AuthMode) {
        mode = next
        password = ""
        auth.clearMessage()
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Text(
                    stringResource(R.string.fridge_brand),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Text(
                stringResource(action),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
            if (hasGuest && mode != AuthMode.RESET) {
                Text(
                    stringResource(if (mode == AuthMode.REGISTER) R.string.auth_keep_guest else R.string.auth_switch_guest),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                label = { Text(stringResource(R.string.auth_email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true
            )
            if (mode != AuthMode.RESET) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = enabled,
                    label = { Text(stringResource(R.string.auth_password)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            }
            auth.message.id?.let { id ->
                Text(
                    stringResource(id),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = if (auth.message.isError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = {
                    val address = email.trim()
                    when {
                        !Patterns.EMAIL_ADDRESS.matcher(address).matches() -> auth.showError(R.string.auth_invalid_email)
                        mode == AuthMode.REGISTER && password.length < 6 -> auth.showError(R.string.auth_weak_password)
                        else -> auth.submitEmail(mode, address, password)
                    }
                },
                enabled = enabled && email.isNotBlank() && (mode == AuthMode.RESET || password.isNotEmpty()),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Text(stringResource(if (enabled) action else R.string.auth_wait))
            }
            if (mode == AuthMode.RESET) {
                TextButton(onClick = { changeMode(AuthMode.SIGN_IN) }, enabled = enabled) {
                    Text(stringResource(R.string.auth_back_to_sign_in))
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text(
                        stringResource(R.string.auth_or),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                    HorizontalDivider(Modifier.weight(1f))
                }
                GoogleSignInButton(
                    onClick = {
                        val clientId = googleWebClientId(context)
                        if (clientId == null) {
                            auth.showError(R.string.auth_google_missing)
                        } else {
                            pickingGoogle = true
                            auth.clearMessage()
                            scope.launch {
                                try {
                                    val token = requestGoogleToken(context, clientId)
                                    auth.signInWithGoogle(token, preserveGuest = mode == AuthMode.REGISTER)
                                } catch (_: GetCredentialCancellationException) {
                                    // Cerrar el selector deja el formulario como estaba.
                                } catch (_: GetCredentialException) {
                                    auth.showError(R.string.auth_google_failed)
                                } catch (_: GoogleIdTokenParsingException) {
                                    auth.showError(R.string.auth_google_failed)
                                } catch (_: IllegalStateException) {
                                    auth.showError(R.string.auth_google_failed)
                                } finally {
                                    pickingGoogle = false
                                }
                            }
                        }
                    },
                    enabled = enabled
                )
                val nextMode = if (mode == AuthMode.REGISTER) AuthMode.SIGN_IN else AuthMode.REGISTER
                TextButton(onClick = { changeMode(nextMode) }, enabled = enabled) {
                    Text(stringResource(if (nextMode == AuthMode.REGISTER) R.string.auth_register else R.string.auth_back_to_sign_in))
                }
                if (mode == AuthMode.SIGN_IN) {
                    TextButton(onClick = { changeMode(AuthMode.RESET) }, enabled = enabled) {
                        Text(stringResource(R.string.auth_forgot_password))
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleSignInButton(onClick: () -> Unit, enabled: Boolean) {
    val googleInk = Color(0xFF1F1F1F)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = googleInk,
            disabledContainerColor = Color.White,
            disabledContentColor = googleInk.copy(alpha = 0.62f)
        ),
        border = BorderStroke(1.dp, Color(0xFF747775)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.google_g),
                contentDescription = null,
                modifier = Modifier.size(20.dp).alpha(if (enabled) 1f else 0.55f)
            )
            Text(
                stringResource(R.string.auth_google),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}
