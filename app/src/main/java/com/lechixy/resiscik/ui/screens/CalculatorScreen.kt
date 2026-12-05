package com.lechixy.resiscik.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import com.lechixy.resiscik.resistor.commonResistorValues
import com.lechixy.resiscik.ui.components.ColoredAppText
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lechixy.resiscik.R
import com.lechixy.resiscik.data.AppSettings
import com.lechixy.resiscik.resistor.ResistanceUnit
import com.lechixy.resiscik.resistor.formatPercent
import com.lechixy.resiscik.resistor.formatResistance
import com.lechixy.resiscik.ui.resistor.BandChips
import com.lechixy.resiscik.ui.resistor.BandPalette
import com.lechixy.resiscik.ui.resistor.CalculatorState
import com.lechixy.resiscik.ui.resistor.InputStatus
import com.lechixy.resiscik.ui.resistor.ResistorView

/** Two panes from the medium/expanded breakpoint on, or on short landscape phones. */
private fun useTwoPanes(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp) =
    width >= 840.dp || (width >= 600.dp && height < 480.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorState,
    settings: AppSettings,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val tick: () -> Unit = { if (settings.haptics) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick) }
    val selectBand: (Int) -> Unit = { i ->
        tick()
        state.selectedBand = if (state.selectedBand == i) null else i
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { ColoredAppText() },
                actions = {
                    IconButton(onClick = onOpenHistory) {
                        Icon(painterResource(R.drawable.ic_history), stringResource(R.string.history))
                    }
                    IconButton(onClick = { tick(); state.reset(settings.defaultBandCount) }) {
                        Icon(painterResource(R.drawable.ic_restart), stringResource(R.string.reset))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
                    }
                },
            )
        },
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            if (useTwoPanes(maxWidth, maxHeight)) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        ResistorCard(state, settings, selectBand, Modifier.fillMaxWidth())
                    }
                    Column(
                        Modifier
                            .widthIn(max = 480.dp)
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Controls(state, settings, selectBand, tick)
                    }
                }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        Modifier.widthIn(max = 640.dp).padding(PaddingValues(16.dp, 8.dp, 16.dp, 24.dp)),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        ResistorCard(state, settings, selectBand, Modifier.fillMaxWidth())
                        Controls(state, settings, selectBand, tick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResistorCard(
    state: CalculatorState,
    settings: AppSettings,
    onBandClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = state.spec
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ResistorView(
                bands = spec.bands,
                selectedIndex = state.selectedBand,
                bodyStyle = settings.bodyStyle,
                onBandClick = onBandClick,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
            AnimatedContent(
                targetState = spec.value,
                transitionSpec = {
                    // Bigger values come in from below, smaller ones from above.
                    val up = targetState > initialState
                    val enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) { h -> if (up) h / 2 else -h / 2 } +
                        fadeIn(tween(220))
                    val exit = slideOutVertically(spring(stiffness = Spring.StiffnessMediumLow)) { h -> if (up) -h / 2 else h / 2 } +
                        fadeOut(tween(150))
                    enter togetherWith exit using SizeTransform(clip = false)
                },
                contentKey = { it.stripTrailingZeros() },
                label = "value",
            ) { value ->
                Text(
                    formatResistance(value),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            val tolerance = "±${formatPercent(spec.tolerancePercent)} %"
            val extra = if (spec.bandCount == 6) " · ${spec.tempco.tempco} ppm/K" else ""
            Text(
                tolerance + extra,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.range, formatResistance(spec.minValue), formatResistance(spec.maxValue)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Controls(
    state: CalculatorState,
    settings: AppSettings,
    onBandClick: (Int) -> Unit,
    tick: () -> Unit,
) {
    val focus = LocalFocusManager.current

    SectionLabel(R.drawable.ic_linear_scale, stringResource(R.string.band_count))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        listOf(4, 5, 6).forEachIndexed { i, count ->
            SegmentedButton(
                selected = state.spec.bandCount == count,
                onClick = { tick(); state.onBandCount(count) },
                shape = SegmentedButtonDefaults.itemShape(i, 3),
            ) { Text(stringResource(R.string.bands_n, count)) }
        }
    }

    SectionLabel(R.drawable.ic_bolt, stringResource(R.string.value))
    OutlinedTextField(
        value = state.text,
        onValueChange = state::onTextChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(stringResource(R.string.resistance)) },
        suffix = { Text(state.unit.symbol) },
        isError = state.status !in listOf(InputStatus.Valid, InputStatus.Rounded),
        supportingText = {
            val msg = when (state.status) {
                InputStatus.Valid -> stringResource(R.string.input_hint)
                InputStatus.Rounded -> stringResource(R.string.input_rounded, formatResistance(state.spec.value))
                InputStatus.Invalid -> stringResource(R.string.input_invalid)
                InputStatus.TooSmall -> stringResource(R.string.input_too_small)
                InputStatus.TooLarge -> stringResource(R.string.input_too_large)
            }
            Text(msg)
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
        shape = RoundedCornerShape(16.dp),
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        ResistanceUnit.entries.forEachIndexed { i, unit ->
            SegmentedButton(
                selected = state.unit == unit,
                onClick = { tick(); state.onUnitChange(unit) },
                shape = SegmentedButtonDefaults.itemShape(i, ResistanceUnit.entries.size),
                icon = {},
            ) { Text(unit.symbol) }
        }
    }

    SectionLabel(R.drawable.ic_star, stringResource(R.string.common_values))
    CommonValues(state, tick)

    SectionLabel(R.drawable.ic_format_color_fill, stringResource(R.string.colors))
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(12.dp)) {
            BandChips(state.spec, state.selectedBand, settings.showColorNames, onBandClick)
            BandPalette(
                spec = state.spec,
                selected = state.selectedBand,
                showNames = settings.showColorNames,
                onPick = { i, c -> tick(); state.onBandColor(i, c) },
            )
        }
    }
}

@Composable
private fun SectionLabel(icon: Int, text: String) {
    Row(Modifier.padding(start = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** One-tap standard values; keeps the current band count and tolerance. */
@Composable
private fun CommonValues(state: CalculatorState, tick: () -> Unit) {
    val current = state.spec.value
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        items(commonResistorValues, key = { it.toPlainString() }) { value ->
            val selected = value.compareTo(current) == 0
            FilterChip(
                selected = selected,
                onClick = { tick(); state.loadValue(value) },
                label = { Text(formatResistance(value)) },
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}
