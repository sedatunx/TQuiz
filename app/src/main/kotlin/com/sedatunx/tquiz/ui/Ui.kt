package com.sedatunx.tquiz.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

val CardShape = RoundedCornerShape(20.dp)
val ButtonShape = RoundedCornerShape(50)
val PanelShape = RoundedCornerShape(28.dp)
val BarShape = RoundedCornerShape(32.dp)
val PanelMaxWidth = 368.dp

/** Düz kart yüzeyi: hafif renkli dolgu + ince net kenarlık (gölge/bulanıklık yok). */
fun Modifier.flat(
    shape: Shape = CardShape,
    color: Color = Palette.Card,
    borderColor: Color? = Palette.CardBorder
): Modifier {
    val m = this.background(color, shape)
    return if (borderColor != null) m.border(1.dp, borderColor, shape) else m
}

/** Dokununca hafifçe küçülen tıklama efekti. */
fun Modifier.pressable(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "press"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
}

/** Efektsiz sade tıklama. */
fun Modifier.tap(onClick: () -> Unit): Modifier = composed {
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
}
