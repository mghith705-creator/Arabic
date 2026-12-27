package com.arabicvideostudio.app

import androidx.compose.foundation.border
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------
// 6.3 display-surface depth + prominent actions. Shared so every preview
// surface gets the same raised, 3D-looking treatment and the same primary
// button style.
// ---------------------------------------------------------------------------

/** Raised 3D surface: deep shadow plus a light-to-dark gold rim that
 *  reads as a lit edge. Apply BEFORE clip(), since shadow needs the shape. */
fun Modifier.display3D(shape: Shape, depth: Dp = 18.dp): Modifier {
    val rim = Brush.linearGradient(listOf(
        Color.White.copy(alpha = 0.45f),
        StudioGold.copy(alpha = 0.70f),
        Color.Black.copy(alpha = 0.35f)))
    return this.shadow(depth, shape, clip = false)
        .border(1.dp, rim, shape)
}

/** Filled gold primary action, charcoal text: the prominent button style. */
@Composable
fun prominentButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = StudioGoldBright,
    contentColor = StudioCharcoal,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant)

/** Raised press feedback that pairs with prominentButtonColors(). */
@Composable
fun prominentButtonElevation(): ButtonElevation =
    ButtonDefaults.buttonElevation(defaultElevation = 8.dp,
        pressedElevation = 2.dp)
