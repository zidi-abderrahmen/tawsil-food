package com.ia.tawsilfood.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Transcribes the Web .brand-mark: an orange rounded square with a bold white
// letter. Sized variants keep the Web proportions (36px mark / 11px radius).
@Composable
fun BrandMark(
    size: Dp = 56.dp,
    letter: String = "T",
) {
    val radius = size * (11f / 36f)
    Box(
        modifier = Modifier
            .size(size)
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(radius),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter,
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight(800),
        )
    }
}

// Transcribes the Web .eyebrow: small uppercase tracked orange label.
@Composable
fun EyebrowLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        // Web light mode uses the deeper #c85425 for readable small orange text.
        color = if (MaterialTheme.colorScheme.background.luminance() > 0.5f) {
            Color(0xFFC85425)
        } else {
            MaterialTheme.colorScheme.primary
        },
        style = MaterialTheme.typography.labelSmall,
    )
}
