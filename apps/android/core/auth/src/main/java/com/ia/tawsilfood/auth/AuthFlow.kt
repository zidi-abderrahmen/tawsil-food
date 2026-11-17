package com.ia.tawsilfood.auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.util.Locale

private sealed interface AuthScreenState {
    data object Loading : AuthScreenState
    data object ConfigurationMissing : AuthScreenState
    data class SignedOut(val error: String? = null) : AuthScreenState
    data class Account(
        val profile: UserProfile,
        val decision: AuthAccessDecision,
        val error: String? = null,
    ) : AuthScreenState
}

@Composable
fun AuthFlow(
    appName: String,
    expectedRole: String,
    onBack: (() -> Unit)? = null,
    onAuthenticated: ((UserProfile) -> Unit)? = null,
) {
    val repository = remember { SupabaseAuthRepository() }
    val scope = rememberCoroutineScope()
    var screenState by remember { mutableStateOf<AuthScreenState>(AuthScreenState.Loading) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(repository, expectedRole) {
        screenState = if (!repository.isConfigured) {
            AuthScreenState.ConfigurationMissing
        } else {
            try {
                repository.restoreProfile()?.toAccountState(expectedRole)
                    ?: AuthScreenState.SignedOut()
            } catch (error: Exception) {
                AuthScreenState.SignedOut(
                    authErrorMessage(error, "Impossible de vérifier la session."),
                )
            }
        }
    }

    fun signOut() {
        val previousAccount = screenState as? AuthScreenState.Account
        screenState = AuthScreenState.Loading
        scope.launch {
            screenState = try {
                repository.signOut()
                AuthScreenState.SignedOut()
            } catch (error: Exception) {
                val message = authErrorMessage(error, "La déconnexion a échoué.")
                previousAccount?.copy(error = message)
                    ?: AuthScreenState.SignedOut(message)
            }
        }
    }

    fun submitCredentials() {
        val normalizedEmail = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            screenState = AuthScreenState.SignedOut("Saisissez une adresse e-mail valide.")
            return
        }
        if (password.isBlank()) {
            screenState = AuthScreenState.SignedOut("Saisissez votre mot de passe.")
            return
        }

        screenState = AuthScreenState.Loading
        scope.launch {
            screenState = try {
                val profile = repository.signIn(normalizedEmail, password)
                password = ""
                val accountState = profile.toAccountState(expectedRole)
                if (accountState.decision == AuthAccessDecision.ALLOWED) {
                    onAuthenticated?.invoke(profile)
                }
                accountState
            } catch (error: Exception) {
                AuthScreenState.SignedOut(authErrorMessage(error, "La connexion a échoué."))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AuthHero(
            appName = appName,
            subtitle = if (expectedRole == "CLIENT") "Connexion client" else "Connexion livreur",
            onBack = onBack,
        )

        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (val state = screenState) {
                    AuthScreenState.Loading -> {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Vérification de la session…",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    AuthScreenState.ConfigurationMissing -> {
                        Text(
                            "Configuration Supabase requise",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Ajoutez supabase.url et supabase.anonKey dans " +
                                "apps/android/local.properties, puis reconstruisez " +
                                "l’application. Utilisez uniquement la clé publique anon.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    is AuthScreenState.SignedOut -> {
                        Text(
                            "Bon retour !",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Connectez-vous pour commander.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(24.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Adresse e-mail") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Mot de passe") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                        )
                        state.error?.let {
                            Spacer(Modifier.height(12.dp))
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = ::submitCredentials,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                            enabled = email.isNotBlank() && password.isNotBlank(),
                        ) {
                            Text("Se connecter")
                        }
                    }

                    is AuthScreenState.Account -> {
                        when (state.decision) {
                            AuthAccessDecision.ALLOWED -> {
                                val name = listOf(state.profile.prenom, state.profile.nom)
                                    .filter(String::isNotBlank)
                                    .joinToString(" ")
                                Text(
                                    "Bienvenue${if (name.isBlank()) "" else ", $name"}",
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "$appName : session active.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            AuthAccessDecision.WRONG_ROLE ->
                                Text("Ce compte n’a pas le rôle $expectedRole requis.")

                            AuthAccessDecision.PENDING ->
                                Text("Votre compte est en attente de validation.")

                            AuthAccessDecision.SUSPENDED ->
                                Text("Votre compte est suspendu. Contactez un administrateur.")

                            AuthAccessDecision.UNKNOWN_STATUS ->
                                Text("Le statut de ce compte ne permet pas l’accès.")
                        }
                        state.error?.let {
                            Spacer(Modifier.height(12.dp))
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = ::signOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text("Se déconnecter")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthHero(
    appName: String,
    subtitle: String,
    onBack: (() -> Unit)?,
) {
    val contentColor = brandHeroContentColor()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(brandHeroBrush()),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandMark(
                size = 56.dp,
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary,
                shadowElevation = 10.dp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                appName,
                style = MaterialTheme.typography.titleLarge,
                color = contentColor,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
            )
        }
        if (onBack != null) {
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 8.dp),
            ) {
                Text("← Retour", color = contentColor)
            }
        }
    }
}

private fun UserProfile.toAccountState(expectedRole: String) =
    AuthScreenState.Account(
        profile = this,
        decision = determineAuthAccess(this, expectedRole),
    )

private fun authErrorMessage(error: Throwable, fallback: String): String {
    val detail = generateSequence(error) { it.cause }
        .mapNotNull { it.message }
        .joinToString(" ")
        .lowercase(Locale.ROOT)

    return when {
        "invalid login credentials" in detail ||
            "invalid_credentials" in detail ||
            "invalid email or password" in detail ->
            "Adresse e-mail ou mot de passe incorrect."

        "email not confirmed" in detail ||
            "email_not_confirmed" in detail ->
            "Veuillez confirmer votre adresse e-mail avant de vous connecter."

        "timeout" in detail ||
            "unable to resolve host" in detail ||
            "failed to connect" in detail ||
            "network" in detail ->
            "Connexion au service impossible. Vérifiez votre connexion puis réessayez."

        else -> fallback
    }
}
