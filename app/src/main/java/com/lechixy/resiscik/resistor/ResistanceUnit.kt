package com.lechixy.resiscik.resistor

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class ResistanceUnit(val exponent: Int, val symbol: String) {
    OHM(0, "Ω"),
    KILO(3, "kΩ"),
    MEGA(6, "MΩ"),
    GIGA(9, "GΩ");

    companion object {
        fun forValue(value: BigDecimal): ResistanceUnit = when {
            value >= BigDecimal.ONE.scaleByPowerOfTen(9) -> GIGA
            value >= BigDecimal.ONE.scaleByPowerOfTen(6) -> MEGA
            value >= BigDecimal.ONE.scaleByPowerOfTen(3) -> KILO
            else -> OHM
        }

        fun fromLetter(c: Char): ResistanceUnit? = when (c) {
            'R', 'r', 'Ω' -> OHM
            'K', 'k' -> KILO
            // Lowercase m is treated as mega too: milliohms are out of the band range anyway.
            'M', 'm' -> MEGA
            'G', 'g' -> GIGA
            else -> null
        }
    }
}

data class ParsedValue(val ohms: BigDecimal, val unit: ResistanceUnit?)

private val plainNumber = Regex("""^(\d+\.?\d*|\.\d+)$""")
private val rkmCode = Regex("""^(\d*)([RrKkMmGgΩ])(\d*)$""")
private val numberWithSuffix = Regex("""^(\d+\.?\d*|\.\d+)([RrKkMmGgΩ])$""")

/**
 * Parses text such as `4.7`, `4,7`, `4k7`, `4R7`, `2.2M`, `470 Ω` or `10kΩ`.
 * A unit letter in the text wins over [defaultUnit]; [ParsedValue.unit] then reports it.
 */
fun parseResistance(text: String, defaultUnit: ResistanceUnit): ParsedValue? {
    var t = text.trim().replace(" ", "").replace(',', '.')
    t = t.removeSuffix("ohm").removeSuffix("Ohm").removeSuffix("OHM")
    if (t.length > 1 && t.endsWith('Ω') && ResistanceUnit.fromLetter(t[t.length - 2]) != null) t = t.dropLast(1)
    if (t.isEmpty()) return null

    plainNumber.matchEntire(t)?.let {
        return ParsedValue(BigDecimal(t).scaleByPowerOfTen(defaultUnit.exponent), null)
    }
    numberWithSuffix.matchEntire(t)?.let { m ->
        val unit = ResistanceUnit.fromLetter(m.groupValues[2].single()) ?: return null
        return ParsedValue(BigDecimal(m.groupValues[1]).scaleByPowerOfTen(unit.exponent), unit)
    }
    rkmCode.matchEntire(t)?.let { m ->
        val (whole, letter, fraction) = m.destructured
        if (whole.isEmpty() && fraction.isEmpty()) return null
        val unit = ResistanceUnit.fromLetter(letter.single()) ?: return null
        val number = BigDecimal("${whole.ifEmpty { "0" }}.${fraction.ifEmpty { "0" }}")
        return ParsedValue(number.scaleByPowerOfTen(unit.exponent), unit)
    }
    return null
}

/** Number part of [value] expressed in [unit], using the locale's decimal separator. */
fun formatNumber(value: BigDecimal, unit: ResistanceUnit, locale: Locale = Locale.getDefault()): String {
    val plain = value.movePointLeft(unit.exponent).stripTrailingZeros().toPlainString()
    val separator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    return if (separator == '.') plain else plain.replace('.', separator)
}

fun formatResistance(value: BigDecimal, locale: Locale = Locale.getDefault()): String {
    val unit = ResistanceUnit.forValue(value)
    return "${formatNumber(value, unit, locale)} ${unit.symbol}"
}

fun formatPercent(percent: Double, locale: Locale = Locale.getDefault()): String =
    formatNumber(BigDecimal.valueOf(percent), ResistanceUnit.OHM, locale)
