package com.ia.tawsilfood.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ia.tawsilfood.auth.BrandMark
import com.ia.tawsilfood.auth.brandHeroBrush

/**
 * E-mail verification — a guided "verification journey".
 *
 * Instead of a static icon + card + message, the screen is a state-driven
 * journey: a progress header (Lien reçu → Vérification → Confirmé), a status
 * panel that transforms per state, contextual recovery guidance that appears
 * only on failure, and a persistent trust footer. Each state has a clear,
 * intentional next action:
 *
 *  - Verifying : indeterminate progress, "validation en cours", no action.
 *  - Success   : completed progress, celebratory confirmation (auto-continues).
 *  - Failure (network)   : retry is the primary action.
 *  - Failure (expired / blocked) : retrying is futile, so recovery is "Retour".
 *
 * Only real behaviour is surfaced; there is no OTP, resend, or e-mail editor
 * because the deep-link flow does not model them.
 */
@Composable
fun EmailVerificationScreen(
    state: EmailVerificationUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    val activeStep = when (state) {
        EmailVerificationUiState.Verifying -> 1
        is EmailVerificationUiState.Success -> 2
        is EmailVerificationUiState.Failure -> 1
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brandHeroBrush()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandMark(
                size = 64.dp,
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary,
                shadowElevation = 14.dp,
            )

            Spacer(Modifier.height(20.dp))

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Vérification de l’adresse e-mail",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(18.dp))

                    JourneyProgress(state = state, activeStep = activeStep)

                    Spacer(Modifier.height(22.dp))

                    StatusPanel(state = state)

                    if (state is EmailVerificationUiState.Failure) {
                        Spacer(Modifier.height(18.dp))
                        RecoveryGuidance(kind = state.kind)
                    }

                    Spacer(Modifier.height(22.dp))

                    StateActions(state = state, onRetry = onRetry, onBack = onBack)
                }
            }

            Spacer(Modifier.height(20.dp))

            TrustFooter()
        }
    }
}

// ============================================================================
// PROGRESS HEADER
// ============================================================================
@Composable
private fun JourneyProgress(state: EmailVerificationUiState, activeStep: Int) {
    val progressColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)

    Column(modifier = Modifier.fillMaxWidth()) {
        when (state) {
            EmailVerificationUiState.Verifying ->
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(MaterialTheme.shapes.small),
                    color = progressColor,
                    trackColor = trackColor,
                )
            is EmailVerificationUiState.Success ->
                LinearProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(MaterialTheme.shapes.small),
                    color = progressColor,
                    trackColor = trackColor,
                )
            is EmailVerificationUiState.Failure ->
                LinearProgressIndicator(
                    progress = { 0.5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(MaterialTheme.shapes.small),
                    color = MaterialTheme.colorScheme.error,
                    trackColor = trackColor,
                )
        }

        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            JourneyStep(
                label = "Lien reçu",
                index = 0,
                activeStep = activeStep,
                modifier = Modifier.weight(1f),
            )
            JourneyStep(
                label = "Vérification",
                index = 1,
                activeStep = activeStep,
                modifier = Modifier.weight(1f),
            )
            JourneyStep(
                label = "Confirmé",
                index = 2,
                activeStep = activeStep,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun JourneyStep(
    label: String,
    index: Int,
    activeStep: Int,
    modifier: Modifier = Modifier,
) {
    val completed = index < activeStep
    val active = index == activeStep
    val dotColor = when {
        completed -> MaterialTheme.colorScheme.primary
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val contentColor = when {
        completed -> MaterialTheme.colorScheme.onPrimary
        active -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val labelColor = if (index <= activeStep) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = dotColor,
            contentColor = contentColor,
            modifier = Modifier.size(28.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (completed) {
                    IconCheck()
                } else {
                    Text(
                        (index + 1).toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun IconCheck() {
    androidx.compose.material3.Icon(
        imageVector = Icons.Filled.Check,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
    )
}

// ============================================================================
// STATUS PANEL
// ============================================================================
@Composable
private fun StatusPanel(state: EmailVerificationUiState) {
    when (state) {
        EmailVerificationUiState.Verifying -> {
            CircularProgressIndicator(
                modifier = Modifier.size(34.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(14.dp))
            StatusTitle("Validation du lien…")
            StatusSubtitle("Cela ne prend que quelques instants.")
        }

        is EmailVerificationUiState.Success -> {
            StatusIcon(
                icon = Icons.Filled.Check,
                container = MaterialTheme.colorScheme.primary,
                content = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.height(14.dp))
            StatusTitle("Adresse e-mail confirmée")
            StatusSubtitle("Ouverture de l’application…")
        }

        is EmailVerificationUiState.Failure -> {
            val (icon, container, content) = failureVisual(state.kind)
            StatusIcon(icon = icon, container = container, content = content)
            Spacer(Modifier.height(14.dp))
            StatusTitle(state.message)
        }
    }
}

@Composable
private fun StatusIcon(icon: ImageVector, container: Color, content: Color) {
    Surface(
        shape = CircleShape,
        color = container,
        contentColor = content,
        modifier = Modifier.size(56.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun StatusTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun StatusSubtitle(text: String) {
    Spacer(Modifier.height(4.dp))
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun failureVisual(kind: EmailVerificationFailureKind): Triple<ImageVector, Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (kind) {
        EmailVerificationFailureKind.NETWORK ->
            Triple(Icons.Outlined.Warning, scheme.errorContainer, scheme.onErrorContainer)
        EmailVerificationFailureKind.EXPIRED ->
            Triple(Icons.Outlined.ErrorOutline, scheme.errorContainer, scheme.onErrorContainer)
        EmailVerificationFailureKind.ACCESS ->
            Triple(Icons.Outlined.Lock, scheme.errorContainer, scheme.onErrorContainer)
        EmailVerificationFailureKind.UNKNOWN ->
            Triple(Icons.Outlined.ErrorOutline, scheme.errorContainer, scheme.onErrorContainer)
    }
}

// ============================================================================
// RECOVERY GUIDANCE (failure only)
// ============================================================================
@Composable
private fun RecoveryGuidance(kind: EmailVerificationFailureKind) {
    val tips = when (kind) {
        EmailVerificationFailureKind.NETWORK -> listOf(
            "Vérifiez votre connexion Wi-Fi ou mobile.",
            "Relancez la vérification dans un instant.",
        )
        EmailVerificationFailureKind.EXPIRED -> listOf(
            "Le lien de confirmation a expiré ou est invalide.",
            "Revenez à l’écran de connexion pour en demander un nouveau.",
        )
        EmailVerificationFailureKind.ACCESS -> listOf(
            "Votre compte n’est pas encore autorisé.",
            "Un compte suspendu ou en attente doit être validé avant l’accès.",
        )
        EmailVerificationFailureKind.UNKNOWN -> listOf(
            "La vérification n’a pas abouti.",
            "Revenez en arrière puis relancez depuis l’application.",
        )
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "Que faire ?",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            tips.forEach { tip ->
                Row(verticalAlignment = Alignment.Top) {
                    Text("•", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// ============================================================================
// ACTIONS
// ============================================================================
@Composable
private fun StateActions(
    state: EmailVerificationUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    when (state) {
        EmailVerificationUiState.Verifying,
        is EmailVerificationUiState.Success -> Unit

        is EmailVerificationUiState.Failure -> {
            if (state.canRetry) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Réessayer")
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Retour")
                }
            } else {
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Retour à l’application")
                }
            }
        }
    }
}

// ============================================================================
// TRUST FOOTER
// ============================================================================
@Composable
private fun TrustFooter() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        androidx.compose.material3.Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(16.dp),
        )
        Text(
            "Vérification sécurisée de votre adresse e-mail",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
        )
    }
}