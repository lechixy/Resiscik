package com.lechixy.resiscik.ui.resistor

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lechixy.resiscik.R
import com.lechixy.resiscik.resistor.BandColor
import com.lechixy.resiscik.resistor.BandRole
import com.lechixy.resiscik.resistor.ResistorSpec
import com.lechixy.resiscik.resistor.SLOT_COUNT
import com.lechixy.resiscik.resistor.bandSlots
import com.lechixy.resiscik.resistor.slotIndex
import com.lechixy.resiscik.resistor.formatPercent
import com.lechixy.resiscik.resistor.formatResistance
import com.lechixy.resiscik.resistor.options
import java.math.BigDecimal

@Composable
private fun roleShortLabel(role: BandRole, index: Int): String = when (role) {
    BandRole.DIGIT -> (index + 1).toString()
    BandRole.MULTIPLIER -> "×"
    BandRole.TOLERANCE -> "±"
    BandRole.TEMPCO -> "ppm"
}

@Composable
fun roleTitle(role: BandRole, index: Int): String = when (role) {
    BandRole.DIGIT -> stringResource(R.string.band_digit, index + 1)
    BandRole.MULTIPLIER -> stringResource(R.string.band_multiplier)
    BandRole.TOLERANCE -> stringResource(R.string.band_tolerance)
    BandRole.TEMPCO -> stringResource(R.string.band_tempco)
}

/** What a color means in a given band position, e.g. "7", "×100", "±1 %", "50 ppm/K". */
@Composable
fun colorMeaning(role: BandRole, color: BandColor): String = when (role) {
    BandRole.DIGIT -> color.digit.toString()
    BandRole.MULTIPLIER -> "×" + formatResistance(BigDecimal.ONE.scaleByPowerOfTen(color.multiplierExponent!!))
        .removeSuffix(" Ω").removeSuffix("Ω")
    BandRole.TOLERANCE -> "±${formatPercent(color.tolerance!!)} %"
    BandRole.TEMPCO -> "${color.tempco} ppm/K"
}

@Composable
private fun Swatch(color: BandColor, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    val border = MaterialTheme.colorScheme.outline
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color.color)
            .border(1.dp, if (color == BandColor.NONE) border else Color.Black.copy(alpha = 0.15f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (color == BandColor.NONE) Text("∅", color = border, style = MaterialTheme.typography.labelLarge)
    }
}

/** One selectable chip per band, in the same order as on the resistor. Chips slide and grow when the band count changes. */
@Composable
fun BandChips(
    spec: ResistorSpec,
    selected: Int?,
    showNames: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bands = spec.bands
    val slots = bandSlots(spec.bandCount)
    val roles = spec.roles
    // Last known chip content per slot, so a leaving chip keeps its look while it shrinks.
    val lastBands = remember { arrayOfNulls<BandColor>(SLOT_COUNT) }
    val lastRoles = remember { arrayOfNulls<BandRole>(SLOT_COUNT) }
    val lastIndex = remember { IntArray(SLOT_COUNT) }
    slots.forEachIndexed { i, slot ->
        lastBands[slot] = bands[i]; lastRoles[slot] = roles[i]; lastIndex[slot] = i
    }

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val spacing = 4.dp
        val target = (maxWidth - spacing * (slots.size - 1)) / slots.size
        val chipWidth by animateDpAsState(target, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow), label = "chipWidth")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            for (slot in 0 until SLOT_COUNT) {
                val visibleIndex = slotIndex(slot, spec.bandCount)
                AnimatedVisibility(
                    visible = visibleIndex != null,
                    enter = expandHorizontally(spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow), Alignment.CenterHorizontally) +
                        fadeIn() + scaleIn(initialScale = 0.6f),
                    exit = shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow), Alignment.CenterHorizontally) +
                        fadeOut() + scaleOut(targetScale = 0.6f),
                ) {
                    val band = lastBands[slot] ?: return@AnimatedVisibility
                    val role = lastRoles[slot] ?: return@AnimatedVisibility
                    val index = visibleIndex ?: lastIndex[slot]
                    Row {
                        if (slot != slots.first()) Spacer(Modifier.width(spacing))
                        BandChip(
                            band = band,
                            label = roleShortLabel(role, index),
                            isSelected = selected == visibleIndex && visibleIndex != null,
                            showNames = showNames,
                            onClick = { visibleIndex?.let(onSelect) },
                            modifier = Modifier.width(chipWidth),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BandChip(
    band: BandColor,
    label: String,
    isSelected: Boolean,
    showNames: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent, label = "chip",
    )
    val ring by animateDpAsState(if (isSelected) 3.dp else 0.dp, label = "ring")
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .selectable(isSelected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            Modifier
                .padding(vertical = 4.dp)
                .border(ring, MaterialTheme.colorScheme.primary, CircleShape)
                .padding(4.dp),
        ) { Swatch(band, 30.dp) }
        if (showNames) {
            Text(
                stringResource(band.nameRes),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private data class PaletteTarget(val spec: ResistorSpec, val index: Int)

/** Color choices for the selected band. Hidden when nothing is selected. */
@Composable
fun BandPalette(
    spec: ResistorSpec,
    selected: Int?,
    showNames: Boolean,
    onPick: (Int, BandColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        // Each state keeps its own spec: while a band count change animates, the outgoing
        // palette still points at an index of the old band list.
        targetState = selected?.takeIf { it < spec.roles.size }?.let { PaletteTarget(spec, it) },
        // Keyed by slot, so switching 4 -> 5 bands with tolerance open doesn't replay the animation.
        contentKey = { target -> target?.let { bandSlots(it.spec.bandCount)[it.index] } },
        transitionSpec = {
            (fadeIn(tween(220, delayMillis = 60)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow), Alignment.Top)) togetherWith
                (fadeOut(tween(120)) + shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow), Alignment.Top)) using
                SizeTransform(clip = true) { _, _ -> spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow) }
        },
        modifier = modifier,
        label = "palette",
    ) { target ->
        if (target == null) {
            Text(
                stringResource(R.string.tap_band_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            )
            return@AnimatedContent
        }
        // Same slot keeps the same content, so this is the newest spec unless the palette is leaving.
        val spec = target.spec
        val index = target.index
        val role = spec.roles[index]
        val current = spec.bands[index]
        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text(
                roleTitle(role, index),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                role.options(spec.bandCount).forEach { color ->
                    PaletteItem(
                        color = color,
                        label = colorMeaning(role, color),
                        name = if (showNames) stringResource(color.nameRes) else null,
                        selected = color == current,
                        onClick = { onPick(index, color) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PaletteItem(color: BandColor, label: String, name: String?, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
        contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
        border = if (selected) BorderStroke(2.dp, scheme.primary) else null,
        modifier = Modifier.width(76.dp),
    ) {
        Column(Modifier.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Swatch(color, 32.dp)
                if (selected && color != BandColor.NONE) {
                    Text(
                        "✓",
                        color = if (color.color.luminance() > 0.5f) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
            if (name != null) {
                Text(
                    name,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
