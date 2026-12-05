package com.lechixy.resiscik.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.lechixy.resiscik.R
import com.lechixy.resiscik.data.LocalAppSettings

/** The app name with Kick's flowing gradient and soft glow. Plain primary color when the animation is off. */
@Composable
fun ColoredAppText(modifier: Modifier = Modifier, fontSize: TextUnit = 22.sp) {
    val animate = LocalAppSettings.current.animatedAppName
    Text(
        text = stringResource(R.string.app_name),
        modifier = modifier,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        style = if (animate) animatedAppTextStyle() else TextStyle.Default,
        fontSize = fontSize,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun animatedAppTextStyle(): TextStyle {
    val fontSizePx = with(LocalDensity.current) { 40.sp.toPx() }
    val transition = rememberInfiniteTransition(label = "colored_app_text_transition")

    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = fontSizePx * 2,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "gradient_offset",
    )
    val glowBlur by transition.animateFloat(
        initialValue = 18f,
        targetValue = 42f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_blur",
    )

    val scheme = MaterialTheme.colorScheme
    return TextStyle(
        brush = Brush.linearGradient(
            colors = listOf(scheme.primary, scheme.secondary, scheme.tertiary),
            start = Offset(offset, offset),
            end = Offset(offset + fontSizePx, offset + fontSizePx),
            tileMode = TileMode.Mirror,
        ),
        shadow = Shadow(scheme.primary.copy(alpha = 0.75f), blurRadius = glowBlur),
    )
}
