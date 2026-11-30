package com.ia.tawsilfood.auth

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// ============================================================================
// PUBLIC ADAPTER (unchanged contract — used by the Delivery app)
// ============================================================================

/**
 * Brand-agnostic startup screen for the TawsilFood apps.
 *
 * This is a thin adapter over the reusable [StartupExperience] framework: it
 * maps the legacy parameter set onto a [StartupState] and the shared brand, so
 * existing callers keep working while the launch itself is now state-driven.
 */
@Composable
fun TawsilSplashScreen(
    title: String,
    subtitle: String,
    isLoading: Boolean,
    message: String? = null,
    messageTitle: String? = null,
    isError: Boolean = false,
    logoRes: Int = R.drawable.brand_logo,
    actions: (@Composable () -> Unit)? = null,
) {
    val version = rememberVersionName()
    val brush = brandHeroBrush()
    val content = brandHeroContentColor()

    val state = when {
        message != null -> StartupState.Recovery(
            title = messageTitle ?: title,
            message = message,
            severity = if (isError) StartupSeverity.ERROR else StartupSeverity.INFO,
        )
        isLoading -> StartupState.Initializing("Vérification de la session…")
        else -> StartupState.Ready
    }

    StartupExperience(
        brand = StartupBrand(title = title, subtitle = subtitle, logoRes = logoRes),
        state = state,
        brush = brush,
        contentColor = content,
        version = version,
        actions = actions,
    )
}

// ============================================================================
// REUSABLE STARTUP FRAMEWORK (generic, app-agnostic)
// ============================================================================

/** Minimal brand descriptor so the framework is not tied to one app. */
data class StartupBrand(
    val title: String,
    val subtitle: String,
    val logoRes: Int,
)

/** How severe a recovery state is; drives the icon colour and glyph. */
enum class StartupSeverity { INFO, WARNING, ERROR }

/**
 * Generic startup state. Apps map their own view-models onto this instead of
 * re-implementing a splash per screen.
 */
sealed interface StartupState {
    /** Initialization in progress, with one or more rotating stage labels. */
    data class Initializing(val stages: List<String>) : StartupState {
        constructor(stage: String) : this(listOf(stage))
    }

    /** Initialization finished; the host should route away immediately. */
    data object Ready : StartupState

    /** A blocking condition the user must resolve (config, network, access). */
    data class Recovery(
        val title: String,
        val message: String,
        val severity: StartupSeverity,
    ) : StartupState
}

/**
 * Reusable startup orchestrator. Renders the correct experience for [state] over
 * a caller-supplied [brush] and [contentColor], so any module can reuse it with
 * its own branding.
 */
@Composable
fun StartupExperience(
    brand: StartupBrand,
    state: StartupState,
    brush: Brush,
    contentColor: Color,
    version: String = "",
    actions: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush),
    ) {
        when (state) {
            is StartupState.Initializing -> StartupHero(
                brand = brand,
                contentColor = contentColor,
                stages = state.stages,
            )

            StartupState.Ready -> StartupHero(
                brand = brand,
                contentColor = contentColor,
                stages = null,
            )

            is StartupState.Recovery -> StartupRecovery(
                brand = brand,
                state = state,
                contentColor = contentColor,
                actions = actions,
            )
        }

        if (version.isNotBlank()) {
            Text(
                "v$version",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun StartupHero(
    brand: StartupBrand,
    contentColor: Color,
    stages: List<String>?,
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val appear by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "startup-appear",
    )

    val pulse = rememberInfiniteTransition(label = "startup-pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "startup-scale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = appear
                val s = (0.9f + 0.1f * appear) * scale
                scaleX = s
                scaleY = s
            },
        ) {
            Image(
                painter = painterResource(id = brand.logoRes),
                contentDescription = brand.title,
                modifier = Modifier.size(200.dp),
            )
            Spacer(Modifier.height(18.dp))
            Text(
                brand.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        }

        if (stages != null) {
            Spacer(Modifier.height(48.dp))
            StartupProgress(stages = stages, contentColor = contentColor)
        }
    }
}

/** Staged progress: an indeterminate bar, step dots and a rotating label. */
@Composable
private fun StartupProgress(stages: List<String>, contentColor: Color) {
    val labels = remember(stages) { stages.ifEmpty { listOf("Initialisation…") } }
    var index by remember(labels) { mutableIntStateOf(0) }
    LaunchedEffect(labels) {
        if (labels.size > 1) {
            while (true) {
                delay(1_100)
                index = (index + 1) % labels.size
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp),
            color = contentColor,
            trackColor = contentColor.copy(alpha = 0.2f),
        )
        if (labels.size > 1) {
            Spacer(Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(labels.size) { i ->
                    val active = i <= index
                    Box(
                        modifier = Modifier
                            .size(if (active) 8.dp else 6.dp)
                            .background(
                                color = if (active) contentColor else contentColor.copy(alpha = 0.3f),
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            labels[index] + if (labels[index].endsWith("…")) "" else "…",
            style = MaterialTheme.typography.labelLarge,
            color = contentColor.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StartupRecovery(
    brand: StartupBrand,
    state: StartupState.Recovery,
    contentColor: Color,
    actions: (@Composable () -> Unit)?,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = brand.logoRes),
            contentDescription = brand.title,
            modifier = Modifier.size(110.dp),
        )
        Spacer(Modifier.height(22.dp))
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RecoveryBadge(state.severity)
                Spacer(Modifier.height(16.dp))
                Text(
                    state.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    state.message,
                    color = if (state.severity == StartupSeverity.ERROR) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                )
                if (actions != null) {
                    Spacer(Modifier.height(22.dp))
                    actions()
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            brand.title,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun RecoveryBadge(severity: StartupSeverity) {
    val tint = when (severity) {
        StartupSeverity.INFO -> MaterialTheme.colorScheme.primary
        StartupSeverity.WARNING, StartupSeverity.ERROR -> MaterialTheme.colorScheme.error
    }
    val glyph = when (severity) {
        StartupSeverity.INFO -> "i"
        StartupSeverity.WARNING, StartupSeverity.ERROR -> "!"
    }
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.14f),
        modifier = Modifier.size(60.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                glyph,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
        }
    }
}

@Composable
private fun rememberVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            packageInfo.versionName.orEmpty()
        }.getOrDefault("")
    }
}