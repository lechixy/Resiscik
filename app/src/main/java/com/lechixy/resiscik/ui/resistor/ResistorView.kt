package com.lechixy.resiscik.ui.resistor

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lechixy.resiscik.R
import com.lechixy.resiscik.data.BodyStyle
import com.lechixy.resiscik.resistor.BandColor
import com.lechixy.resiscik.resistor.SLOT_COUNT
import com.lechixy.resiscik.resistor.bandSlots
import kotlin.math.abs

private const val ASPECT = 3.4f
private const val BODY_START = 0.15f
private const val BODY_END = 0.85f
private const val CAP_FRACTION = 0.2f

/** Band centers per slot, as a fraction of the body width. The last band(s) sit apart like on real parts. */
private fun slotCenters(count: Int): FloatArray = when (count) {
    // Hidden slots get the spot they grow out of: digit 3 from the multiplier, ppm from tolerance.
    4 -> floatArrayOf(0.25f, 0.37f, 0.43f, 0.49f, 0.77f, 0.83f)
    5 -> floatArrayOf(0.23f, 0.33f, 0.43f, 0.53f, 0.78f, 0.86f)
    else -> floatArrayOf(0.22f, 0.31f, 0.40f, 0.49f, 0.70f, 0.80f)
}

private fun bandWidthFraction(count: Int) = if (count == 6) 0.055f else 0.065f

private fun bodyColors(style: BodyStyle) = when (style) {
    BodyStyle.BEIGE -> Color(0xFFE3C79A) to Color(0xFFC9A673)
    BodyStyle.BLUE -> Color(0xFF7FB2D9) to Color(0xFF4F86B5)
}

/** Slightly bouncy, like the band is sliding along the body. */
private fun <T> fluid() = spring<T>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)

@Composable
fun ResistorView(
    bands: List<BandColor>,
    selectedIndex: Int?,
    bodyStyle: BodyStyle,
    onBandClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val count = bands.size
    val slots = bandSlots(count)
    val centers = slotCenters(count)

    // Last color each slot had, so a band that is leaving keeps its color while it shrinks away.
    val lastColors = remember { arrayOfNulls<BandColor>(SLOT_COUNT) }
    slots.forEachIndexed { i, slot -> lastColors[slot] = bands[i] }

    val slotCenter = FloatArray(SLOT_COUNT)
    val slotPresence = FloatArray(SLOT_COUNT)
    val slotColor = arrayOfNulls<Color>(SLOT_COUNT)
    for (slot in 0 until SLOT_COUNT) {
        val visible = slot in slots
        val center by animateFloatAsState(centers[slot], fluid(), label = "center$slot")
        val presence by animateFloatAsState(if (visible) 1f else 0f, fluid(), label = "presence$slot")
        val target = lastColors[slot]?.color ?: Color.Transparent
        val color by animateColorAsState(target, spring(stiffness = Spring.StiffnessMediumLow), label = "color$slot")
        slotCenter[slot] = center
        slotPresence[slot] = presence
        slotColor[slot] = color
    }
    val bandWidth by animateFloatAsState(bandWidthFraction(count), fluid(), label = "bandWidth")

    val (bodyLight, bodyDark) = bodyColors(bodyStyle)
    val body by animateColorAsState(bodyLight, label = "body")
    val bodyShade by animateColorAsState(bodyDark, label = "bodyShade")
    val highlight = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline

    val selectedSlot = selectedIndex?.let { slots.getOrNull(it) }
    val selection by animateFloatAsState(if (selectedSlot != null) 1f else 0f, label = "selection")
    // The highlight glides from band to band instead of jumping.
    val selectionCenter by animateFloatAsState(
        selectedSlot?.let { centers[it] } ?: 0.5f, fluid(), label = "selectionCenter",
    )

    val currentClick by rememberUpdatedState(onBandClick)
    val names = bands.map { stringResource(it.nameRes) }
    val description = stringResource(R.string.resistor_description, names.joinToString(", "))

    Canvas(
        modifier
            .aspectRatio(ASPECT)
            .semantics { contentDescription = description }
            .then(
                if (!interactive) Modifier else Modifier.pointerInput(count) {
                    detectTapGestures { tap ->
                        val geo = Geometry(Size(size.width.toFloat(), size.height.toFloat()))
                        val bw = geo.bodyWidth * bandWidthFraction(count)
                        val targets = slotCenters(count)
                        val hit = slots.indices.minByOrNull { i -> abs(geo.x(targets[slots[i]]) - tap.x) }
                        if (hit != null && abs(geo.x(targets[slots[hit]]) - tap.x) < bw * 1.6f &&
                            tap.y in geo.body.top - 24f..geo.body.bottom + 24f
                        ) currentClick(hit)
                    }
                },
            ),
    ) {
        val geo = Geometry(size)
        drawLeads(geo)
        val bodyPath = geo.bodyPath()
        val bw = geo.bodyWidth * bandWidth

        clipPath(bodyPath) {
            drawRect(Brush.verticalGradient(listOf(body, body, bodyShade), geo.body.top, geo.body.bottom))
            for (slot in 0 until SLOT_COUNT) {
                val presence = slotPresence[slot].coerceIn(0f, 1.2f)
                if (presence <= 0.01f || lastColors[slot] == BandColor.NONE) continue
                val w = bw * presence.coerceAtMost(1f)
                val cx = geo.x(slotCenter[slot])
                drawRect(
                    slotColor[slot]!!.copy(alpha = presence.coerceAtMost(1f)),
                    Offset(cx - w / 2, geo.body.top),
                    Size(w, geo.body.height),
                )
            }
            // Cylindrical shading on top of everything.
            drawRect(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.45f),
                    0.3f to Color.White.copy(alpha = 0.05f),
                    0.65f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.32f),
                    startY = geo.body.top, endY = geo.body.bottom,
                ),
                geo.body.topLeft, geo.body.size,
            )
        }
        drawPath(bodyPath, Color.Black.copy(alpha = 0.18f), style = Stroke(1.dp.toPx()))

        // Empty (no-color) band hint so it stays tappable and visible.
        val tol = bandSlots(5)[4]
        if (lastColors[tol] == BandColor.NONE && slotPresence[tol] > 0.01f) {
            val cx = geo.x(slotCenter[tol])
            drawRoundRect(
                outline.copy(alpha = slotPresence[tol].coerceIn(0f, 1f)),
                Offset(cx - bw / 2, geo.body.top), Size(bw, geo.body.height),
                style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
            )
        }

        if (selection > 0.01f) {
            val pad = 6.dp.toPx()
            val cx = geo.x(selectionCenter)
            drawRoundRect(
                highlight.copy(alpha = selection),
                Offset(cx - bw / 2 - pad, geo.body.top - pad),
                Size(bw + pad * 2, geo.body.height + pad * 2),
                CornerRadius(pad * 1.5f),
                style = Stroke(3.dp.toPx()),
            )
        }
    }
}

private class Geometry(val size: Size) {
    val bodyLeft = size.width * BODY_START
    val bodyRight = size.width * BODY_END
    val bodyWidth = bodyRight - bodyLeft
    val capHeight = size.height * 0.78f
    val waistHeight = size.height * 0.62f
    val centerY = size.height / 2
    val body = Rect(bodyLeft, centerY - capHeight / 2, bodyRight, centerY + capHeight / 2)

    fun x(fraction: Float) = bodyLeft + bodyWidth * fraction

    fun capRect(left: Boolean): Rect {
        val w = bodyWidth * CAP_FRACTION
        val l = if (left) bodyLeft else bodyRight - w
        return Rect(l, body.top, l + w, body.bottom)
    }

    fun bodyPath(): Path {
        val r = CornerRadius(capHeight * 0.42f, capHeight * 0.5f)
        val w = bodyWidth * CAP_FRACTION
        val caps = Path().apply {
            addRoundRect(RoundRect(capRect(true), r))
            addRoundRect(RoundRect(capRect(false), r))
        }
        val waist = Path().apply {
            addRect(Rect(bodyLeft + w * 0.6f, centerY - waistHeight / 2, bodyRight - w * 0.6f, centerY + waistHeight / 2))
        }
        return Path.combine(PathOperation.Union, caps, waist)
    }
}

private fun DrawScope.drawLeads(geo: Geometry) {
    val h = size.height * 0.07f
    val brush = Brush.verticalGradient(
        listOf(Color(0xFFE6E6E6), Color(0xFFA9A9A9), Color(0xFF7A7A7A)),
        geo.centerY - h / 2, geo.centerY + h / 2,
    )
    val radius = CornerRadius(h / 2)
    drawRoundRect(brush, Offset(0f, geo.centerY - h / 2), Size(geo.bodyLeft + 8f, h), radius)
    drawRoundRect(brush, Offset(geo.bodyRight - 8f, geo.centerY - h / 2), Size(size.width - geo.bodyRight + 8f, h), radius)
}
