package com.ia.tawsilfood.ui.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ia.tawsilfood.auth.BrandMark
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import kotlinx.coroutines.delay

private val LaunchSteps = listOf(
    "Connexion sécurisée",
    "Restauration de la session",
    "Préparation de votre espace",
)

/**
 * Adaptive app-launch experience.
 *
 * The launch is no longer a static logo + spinner. While verifying, it plays a
 * short, motion-driven startup sequence (pulsing brand mark, staged progress,
 * rotating reassurance labels) that makes the mandatory minimum-duration wait
 * feel intentional and reduces perceived latency. Each non-ready state becomes a
 * focused recovery hub with its own icon, guidance, and clear next actions.
 *
 * The transient [SplashUiState.Ready] renders nothing: ClientApp immediately
 * routes to Home, so there is no flash of an empty screen.
 */
@Composable
fun SplashScreen(
    state: SplashUiState,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val content = brandHeroContentColor()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brandHeroBrush()),
    ) {
        when (state) {
            SplashUiState.Verifying -> LaunchSequence(content = content)

            SplashUiState.ConfigurationMissing -> RecoveryHub(
                kind = RecoveryKind.CONFIG,
                title = "Configuration requise",
                message = "Ajoutez supabase.url et supabase.anonKey dans " +
                    "apps/android/local.properties, puis reconstruisez " +
                    "l’application. Utilisez uniquement la clé publique anon.",
                content = content,
            )

            is SplashUiState.VerificationFailed -> RecoveryHub(
                kind = RecoveryKind.NETWORK,
                title = "Vérification impossible",
                message = state.message,
                content = content,
                actions = {
                    RecoveryButton(primary = true, content = content, onClick = onRetry) {
                        IconRefresh()
                        Spacer(Modifier.width(8.dp))
                        Text("Réessayer")
                    }
                },
            )

            is SplashUiState.Blocked -> RecoveryHub(
                kind = RecoveryKind.BLOCKED,
                title = "Accès non autorisé",
                message = state.message,
                content = content,
                actions = {
                    RecoveryButton(primary = true, content = content, onClick = onContinueAsGuest) {
                        Text("Continuer en tant que visiteur")
                    }
                    Spacer(Modifier.height(10.dp))
                    RecoveryButton(primary = false, content = content, onClick = onSignOut) {
                        Text("Se déconnecter de ce compte")
                    }
                },
            )

            is SplashUiState.Ready -> Unit
        }
    }
}

// ============================================================================
// LAUNCH SEQUENCE (verifying)
// ============================================================================
@Composable
private fun LaunchSequence(content: Color) {
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_100)
            step = (step + 1) % LaunchSteps.size
        }
    }

    val transition = rememberInfiniteTransition(label = "brand")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "brandScale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
            BrandMark(
                size = 84.dp,
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary,
                shadowElevation = 18.dp,
            )
        }

        Spacer(Modifier.height(28.dp))

        Text(
            "TawsilFood",
            style = MaterialTheme.typography.headlineMedium,
            color = content,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "La livraison qui vous régale",
            style = MaterialTheme.typography.bodyMedium,
            color = content.copy(alpha = 0.85f),
        )

        Spacer(Modifier.height(40.dp))

        StartupProgress(content = content)
        Spacer(Modifier.height(16.dp))
        StepDots(current = step, total = LaunchSteps.size, content = content)
        Spacer(Modifier.height(14.dp))
        Text(
            LaunchSteps[step] + "…",
            style = MaterialTheme.typography.labelLarge,
            color = content.copy(alpha = 0.9f),
        )
    }
}

@Composable
private fun StartupProgress(content: Color) {
    LinearProgressIndicator(
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp),
        color = content,
        trackColor = content.copy(alpha = 0.2f),
    )
}

@Composable
private fun StepDots(current: Int, total: Int, content: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { index ->
            val active = index <= current
            Box(
                modifier = Modifier
                    .size(if (active) 8.dp else 6.dp)
                    .background(
                        color = if (active) content else content.copy(alpha = 0.3f),
                        shape = CircleShape,
                    ),
            )
        }
    }
}

// ============================================================================
// RECOVERY HUB (failures / blocked / config)
// ============================================================================
private enum class RecoveryKind { CONFIG, NETWORK, BLOCKED }

@Composable
private fun RecoveryHub(
    kind: RecoveryKind,
    title: String,
    message: String,
    content: Color,
    actions: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RecoveryIcon(kind)
                Spacer(Modifier.height(18.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (actions != null) {
                    Spacer(Modifier.height(22.dp))
                    actions()
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "TawsilFood",
            style = MaterialTheme.typography.labelMedium,
            color = content.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun RecoveryIcon(kind: RecoveryKind) {
    val (icon, tint) = when (kind) {
        RecoveryKind.CONFIG -> Icons.Outlined.ErrorOutline to MaterialTheme.colorScheme.error
        RecoveryKind.NETWORK -> Icons.Outlined.Warning to MaterialTheme.colorScheme.error
        RecoveryKind.BLOCKED -> Icons.Outlined.Lock to MaterialTheme.colorScheme.primary
    }
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.14f),
        modifier = Modifier.size(64.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun RecoveryButton(
    primary: Boolean,
    content: Color,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
) {
    if (primary) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            label()
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            label()
        }
    }
}

@Composable
private fun IconRefresh() {
    androidx.compose.material3.Icon(
        imageVector = Icons.Outlined.Refresh,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
    )
}