package com.lechixy.resiscik.ui.resistor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.lechixy.resiscik.resistor.BandColor
import com.lechixy.resiscik.resistor.EncodeResult
import com.lechixy.resiscik.resistor.ResistanceUnit
import com.lechixy.resiscik.resistor.ResistorSpec
import com.lechixy.resiscik.resistor.bandSlots
import com.lechixy.resiscik.resistor.encodeValue
import com.lechixy.resiscik.resistor.slotIndex
import java.math.BigDecimal
import com.lechixy.resiscik.resistor.formatNumber
import com.lechixy.resiscik.resistor.parseResistance

sealed interface InputStatus {
    data object Valid : InputStatus
    data object Rounded : InputStatus
    data object Invalid : InputStatus
    data object TooSmall : InputStatus
    data object TooLarge : InputStatus
}

/** Keeps the bands and the typed value in sync in both directions. */
@Stable
class CalculatorState(initial: ResistorSpec) {
    var spec by mutableStateOf(initial)
        private set
    var text by mutableStateOf("")
        private set
    var unit by mutableStateOf(ResistanceUnit.KILO)
        private set
    var status by mutableStateOf<InputStatus>(InputStatus.Valid)
        private set
    var selectedBand by mutableStateOf<Int?>(null)

    /** Bumped on every change the user makes; history saves after it settles. */
    var editCount by mutableIntStateOf(0)
        private set

    init {
        syncTextFromBands()
    }

    fun onTextChange(newText: String) {
        text = newText
        applyText()
        editCount++
    }

    fun onUnitChange(newUnit: ResistanceUnit) {
        unit = newUnit
        applyText()
        editCount++
    }

    fun onBandColor(index: Int, color: BandColor) {
        spec = spec.withBand(index, color)
        syncTextFromBands()
        editCount++
    }

    /** Open a resistor from the history as it was. */
    fun load(saved: ResistorSpec) {
        spec = saved
        selectedBand = null
        syncTextFromBands()
        editCount++
    }

    /** Show a standard value with the current band count and tolerance. */
    fun loadValue(ohms: BigDecimal) {
        val r = encodeValue(ohms, ResistorSpec.digitCount(spec.bandCount)) as? EncodeResult.Ok ?: return
        spec = spec.copy(digits = r.digits, exponent = r.exponent)
        syncTextFromBands()
        editCount++
    }

    fun onBandCount(count: Int) {
        if (count == spec.bandCount) return
        val (newSpec, exact) = spec.withBandCount(count)
        // Keep the same band selected (e.g. tolerance stays tolerance) when it still exists.
        val selectedSlot = selectedBand?.let { bandSlots(spec.bandCount)[it] }
        spec = newSpec
        selectedBand = selectedSlot?.let { slotIndex(it, count) }
        syncTextFromBands()
        if (!exact) status = InputStatus.Rounded
        editCount++
    }

    fun reset(bandCount: Int) {
        spec = ResistorSpec.default(bandCount)
        selectedBand = null
        syncTextFromBands()
    }

    private fun applyText() {
        if (text.isBlank()) {
            status = InputStatus.Valid
            return
        }
        val parsed = parseResistance(text, unit)
        if (parsed == null) {
            status = InputStatus.Invalid
            return
        }
        when (val r = encodeValue(parsed.ohms, ResistorSpec.digitCount(spec.bandCount))) {
            is EncodeResult.Ok -> {
                spec = spec.copy(digits = r.digits, exponent = r.exponent)
                status = if (r.exact) InputStatus.Valid else InputStatus.Rounded
            }
            EncodeResult.TooSmall -> status = InputStatus.TooSmall
            EncodeResult.TooLarge -> status = InputStatus.TooLarge
        }
    }

    private fun syncTextFromBands() {
        val value = spec.value
        unit = ResistanceUnit.forValue(value)
        text = formatNumber(value, unit)
        status = InputStatus.Valid
    }

    companion object {
        val Saver: Saver<CalculatorState, Any> = Saver(
            save = {
                listOf(
                    it.spec.bandCount, it.spec.digits.joinToString(""), it.spec.exponent,
                    it.spec.tolerance.name, it.spec.tempco.name, it.text, it.unit.name, it.selectedBand ?: -1,
                )
            },
            restore = { raw ->
                val l = raw as List<*>
                val digits = (l[1] as String).map { c -> c - '0' }
                val spec = ResistorSpec(
                    l[0] as Int, digits, l[2] as Int,
                    BandColor.valueOf(l[3] as String), BandColor.valueOf(l[4] as String),
                )
                CalculatorState(spec).apply {
                    unit = ResistanceUnit.valueOf(l[6] as String)
                    text = l[5] as String
                    applyText()
                    selectedBand = (l[7] as Int).takeIf { i -> i >= 0 }
                }
            },
        )
    }
}

@Composable
fun rememberCalculatorState(defaultBandCount: Int): CalculatorState =
    rememberSaveable(saver = CalculatorState.Saver) { CalculatorState(ResistorSpec.default(defaultBandCount)) }
