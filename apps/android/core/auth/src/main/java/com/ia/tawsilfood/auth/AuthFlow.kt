package com.ia.tawsilfood.auth

import android.annotation.SuppressLint
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.util.Locale

private sealed interface AuthScreenState {
    data object Loading : AuthScreenState
    data object ConfigurationMissing : AuthScreenState
    data class SignedOut(val email: String = "", val error: String? = null) : AuthScreenState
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
    onPending: ((UserProfile) -> Unit)? = null,
    onSuspended: ((UserProfile) -> Unit)? = null,
    onBanned: (() -> Unit)? = null,
    onRegister: (() -> Unit)? = null,
) {
    val repository = remember { SupabaseAuthRepository() }
    val scope = rememberCoroutineScope()
    var screenState by remember { mutableStateOf<AuthScreenState>(AuthScreenState.Loading) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var resending by remember { mutableStateOf(false) }

    LaunchedEffect(repository, expectedRole) {
        screenState = if (!repository.isConfigured) {
            AuthScreenState.ConfigurationMissing
        } else {
            try {
                val accountState = repository.restoreProfile()?.toAccountState(expectedRole)
                if (accountState != null) {
                    when (accountState.decision) {
                        AuthAccessDecision.ALLOWED -> onAuthenticated?.invoke(accountState.profile)
                        AuthAccessDecision.PENDING -> onPending?.invoke(accountState.profile)
                        AuthAccessDecision.SUSPENDED -> onSuspended?.invoke(accountState.profile)
                        else -> Unit
                    }
                }
                accountState ?: AuthScreenState.SignedOut()
            } catch (error: Exception) {
                if (isAuthBanned(error)) {
                    onBanned?.invoke()
                    AuthScreenState.SignedOut(
                        email,
                        "Votre compte est suspendu. Contactez un administrateur.",
                    )
                } else {
                    AuthScreenState.SignedOut(
                        email,
                        authErrorMessage(error, "Impossible de vérifier la session."),
                    )
                }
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
            screenState = AuthScreenState.SignedOut(email, "Saisissez une adresse e-mail valide.")
            return
        }
        if (password.isBlank()) {
            screenState = AuthScreenState.SignedOut(email, "Saisissez votre mot de passe.")
            return
        }

        screenState = AuthScreenState.Loading
        scope.launch {
            screenState = try {
                val profile = repository.signIn(normalizedEmail, password)
                password = ""
                val accountState = profile.toAccountState(expectedRole)
                when (accountState.decision) {
                    AuthAccessDecision.ALLOWED -> onAuthenticated?.invoke(profile)
                    AuthAccessDecision.PENDING -> onPending?.invoke(profile)
                    AuthAccessDecision.SUSPENDED -> onSuspended?.invoke(profile)
                    else -> Unit
                }
                accountState
            } catch (error: Exception) {
                android.util.Log.e("AuthFlow", "Sign-in failed", error)
                if (isAuthBanned(error)) {
                    password = ""
                    onBanned?.invoke()
                    AuthScreenState.SignedOut(
                        email,
                        "Votre compte est suspendu. Contactez un administrateur.",
                    )
                } else {
                    AuthScreenState.SignedOut(
                        email,
                        authErrorMessage(error, "La connexion a échoué."),
                    )
                }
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
            tonalElevation = 8.dp,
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
                        PasswordTextField(
                            label = "Mot de passe",
                            value = password,
                            onValueChange = { password = it },
                        )
                        state.error?.let {
                            Spacer(Modifier.height(12.dp))
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                        val emailNotConfirmed = expectedRole == "CLIENT" &&
                            state.error?.contains("confirmer", ignoreCase = true) == true
                        if (emailNotConfirmed) {
                            Spacer(Modifier.height(12.dp))
                            if (resending) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            } else {
                                TextButton(
                                    onClick = {
                                        resending = true
                                        scope.launch {
                                            try {
                                                repository.resendConfirmation(email)
                                                screenState = (screenState as AuthScreenState.SignedOut).copy(
                                                    error =
                                                        "Un nouvel e-mail de confirmation vous a été envoyé.",
                                                )
                                            } catch (_: Exception) {
                                                screenState = (screenState as AuthScreenState.SignedOut).copy(
                                                    error =
                                                        "Impossible de renvoyer l'e-mail de confirmation. Réessayez.",
                                                )
                                            }
                                            resending = false
                                        }
                                    },
                                ) {
                                    Text("Renvoyer l'e-mail de confirmation")
                                }
                            }
                            Spacer(Modifier.height(12.dp))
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
                        if (onRegister != null) {
                            TextButton(onClick = onRegister) {
                                Text("Créer un compte")
                            }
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

                            else -> Text(authAccessMessage(state.decision, expectedRole))
                        }
                        state.error?.let {
                            Spacer(Modifier.height(12.dp))
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { showSignOutDialog = true },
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

    if (showSignOutDialog) {
        SignOutConfirmationDialog(
            onConfirm = {
                showSignOutDialog = false
                signOut()
            },
            onDismiss = { showSignOutDialog = false },
        )
    }
}

@SuppressLint("AutoboxingStateCreation")
@Composable
fun RegistrationFlow(
    appName: String,
    expectedRole: String,
    onBack: () -> Unit,
    onRegistered: (UserProfile) -> Unit,
) {
    val repository = remember { SupabaseAuthRepository() }
    val scope = rememberCoroutineScope()
    var step by remember { mutableIntStateOf(1) }
    var lastName by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var awaitingEmailConfirmation by remember { mutableStateOf(false) }
    var resendingRegistration by remember { mutableStateOf(false) }

    fun validateStepOne(): String? = when {
        lastName.isBlank() -> "Saisissez votre nom."
        firstName.isBlank() -> "Saisissez votre prénom."
        normalizePhone(phone).length !in 8..15 ->
            "Saisissez un numéro de téléphone valide."
        else -> null
    }

    fun validateStepTwo(): String? {
        val normalizedEmail = email.trim()
        return when {
            !Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches() ->
                "Saisissez une adresse e-mail valide."
            !isStrongPassword(password) ->
                "Choisissez un mot de passe fort (8 caractères, majuscule, minuscule, chiffre et symbole)."
            password != confirmation -> "Les mots de passe ne correspondent pas."
            else -> null
        }
    }

    fun submit() {
        val validationError = validateStepOne() ?: validateStepTwo()
        if (validationError != null) {
            message = validationError
            return
        }
        loading = true
        message = null
        awaitingEmailConfirmation = false
        val normalizedEmail = email.trim()
        val normalizedPhone = normalizePhone(phone)
        scope.launch {
            val phoneAlreadyRegistered = try {
                repository.isPhoneRegistered(normalizedPhone)
            } catch (error: Exception) {
                message = registrationErrorMessage(error)
                loading = false
                return@launch
            }
            if (phoneAlreadyRegistered) {
                message = "Ce numéro de téléphone est déjà utilisé. " +
                    "Connectez-vous ou utilisez un autre numéro."
                loading = false
                return@launch
            }
            try {
                val profile = repository.signUp(
                    email = normalizedEmail,
                    password = password,
                    lastName = lastName,
                    firstName = firstName,
                    phone = normalizedPhone,
                    signupRole = expectedRole,
                )
                if (profile == null) {
                    awaitingEmailConfirmation = true
                    message = "Vérifiez votre boîte e-mail : un lien de confirmation " +
                        "y a été envoyé. Ouvrez-le sur ce téléphone pour activer votre compte."
                    loading = false
                } else {
                    val decision = determineAuthAccess(profile, expectedRole)
                    if (decision == AuthAccessDecision.ALLOWED) {
                        onRegistered(profile)
                    } else {
                        // Never keep an app session that failed the shared access check.
                        runCatching { repository.signOut() }
                        message = authAccessMessage(decision, expectedRole)
                        loading = false
                    }
                }
            } catch (error: Exception) {
                message = registrationErrorMessage(error)
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AuthHero(appName, "Inscription client", onBack)
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Créer votre compte",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { step / 2f },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Étape $step sur 2",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))
                if (step == 1) {
                    RegistrationField("Nom", lastName, onValueChange = { lastName = it })
                    Spacer(Modifier.height(12.dp))
                    RegistrationField("Prénom", firstName, onValueChange = { firstName = it })
                    Spacer(Modifier.height(12.dp))
                    RegistrationField("Téléphone", phone, { phone = it }, KeyboardType.Phone)
                } else {
                    RegistrationField(
                        "Adresse e-mail",
                        email,
                        { email = it },
                        KeyboardType.Email,
                    )
                    Spacer(Modifier.height(12.dp))
                    RegistrationField(
                        "Mot de passe",
                        password,
                        { password = it },
                        KeyboardType.Password,
                        password = true,
                    )
                    PasswordRequirements(password)
                    Spacer(Modifier.height(12.dp))
                    RegistrationField(
                        "Confirmer le mot de passe",
                        confirmation,
                        { confirmation = it },
                        KeyboardType.Password,
                        password = true,
                    )
                }
                message?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        it,
                        color = if (awaitingEmailConfirmation) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                }
                Spacer(Modifier.height(24.dp))
                if (awaitingEmailConfirmation && expectedRole == "CLIENT") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (resendingRegistration) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Button(
                                onClick = {
                                    resendingRegistration = true
                                    scope.launch {
                                        try {
                                            repository.resendConfirmation(email)
                                            message = "Un nouvel e-mail de confirmation vous a été envoyé."
                                        } catch (_: Exception) {
                                            message = "Impossible de renvoyer l'e-mail de confirmation. Réessayez."
                                        }
                                        resendingRegistration = false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Text("Renvoyer l'e-mail de confirmation")
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text("Retour à la connexion")
                    }
                } else {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (step == 2) {
                            TextButton(
                                onClick = {
                                    step = 1
                                    message = null
                                },
                                enabled = !loading,
                            ) {
                                Text("Précédent")
                            }
                        }
                        Button(
                            onClick = {
                                if (step == 1) {
                                    message = validateStepOne()
                                    if (message == null) step = 2
                                } else {
                                    submit()
                                }
                            },
                            enabled = !loading,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            if (loading) {
                                CircularProgressIndicator()
                            } else {
                                Text(if (step == 1) "Suivant" else "S'inscrire")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordRequirements(password: String) {
    val requirements = listOf(
        "8 caractères minimum" to (password.length >= 8),
        "Une majuscule" to password.any(Char::isUpperCase),
        "Une minuscule" to password.any(Char::isLowerCase),
        "Un chiffre" to password.any(Char::isDigit),
        "Un symbole" to password.any { !it.isLetterOrDigit() },
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        requirements.forEach { (label, valid) ->
            Text(
                text = "${if (valid) "✓" else "○"} $label",
                color = if (valid) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun RegistrationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
) {
    if (password) {
        PasswordTextField(
            label = label,
            value = value,
            onValueChange = onValueChange,
        )
        return
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = MaterialTheme.shapes.medium,
        singleLine = true,
    )
}

/** Password field with a show/hide visibility toggle. */
@Composable
private fun PasswordTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    painter = painterResource(
                        if (visible) {
                            R.drawable.ic_visibility_off
                        } else {
                            R.drawable.ic_visibility
                        },
                    ),
                    contentDescription = if (visible) {
                        "Masquer le mot de passe"
                    } else {
                        "Afficher le mot de passe"
                    },
                )
            }
        },
        shape = MaterialTheme.shapes.medium,
        singleLine = true,
    )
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

private fun registrationErrorMessage(error: Throwable): String {
    val detail = generateSequence(error) { it.cause }
        .mapNotNull { it.message }
        .joinToString(" ")
        .lowercase(Locale.ROOT)

    return when {
        // Respect Supabase's e-mail enumeration protection: never confirm whether
        // an address already has an account.
        "already registered" in detail ||
            "user already registered" in detail ||
            "email_exists" in detail ->
            "Si cette adresse e-mail n’est pas déjà utilisée, un lien de vérification " +
                "vient d’être envoyé. Si vous avez déjà un compte, connectez-vous."
        // The unique phone index rejects the profile insert inside the signup trigger.
        "database error saving new user" in detail ||
            "duplicate key value" in detail ||
            "users_telephone_unique" in detail ->
            "Ce numéro de téléphone est peut-être déjà utilisé. " +
                "Vérifiez vos informations ou utilisez un autre numéro."
        "could not find the function" in detail ||
            "pgrst202" in detail ->
            "Le service d’inscription n’est pas configuré. Contactez l’administrateur."
        "password" in detail ->
            "Le mot de passe ne respecte pas les règles de sécurité."
        "network" in detail ||
            "timeout" in detail ||
            "unable to resolve host" in detail ||
            "failed to connect" in detail ->
            "Connexion au service impossible. Vérifiez votre connexion puis réessayez."
        else -> "La création du compte a échoué. Vérifiez vos informations puis réessayez."
    }
}

private fun isStrongPassword(password: String): Boolean =
    password.length >= 8 &&
        password.any(Char::isUpperCase) &&
        password.any(Char::isLowerCase) &&
        password.any(Char::isDigit) &&
        password.any { !it.isLetterOrDigit() }
