package com.lechixy.resiscik.resistor

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

const val MIN_EXPONENT = -2
const val MAX_EXPONENT = 9

/** A resistor described by its bands. */
data class ResistorSpec(
    val bandCount: Int,
    val digits: List<Int>,
    val exponent: Int,
    val tolerance: BandColor,
    val tempco: BandColor = BandColor.BROWN,
) {
    init {
        require(bandCount in 4..6)
        require(digits.size == digitCount(bandCount))
        require(exponent in MIN_EXPONENT..MAX_EXPONENT)
    }

    val roles: List<BandRole> get() = bandRoles(bandCount)

    val value: BigDecimal
        get() = BigDecimal(digits.joinToString("").toLong()).scaleByPowerOfTen(exponent)

    val tolerancePercent: Double get() = tolerance.tolerance ?: 0.0

    val minValue: BigDecimal
        get() = value.multiply(BigDecimal.ONE - BigDecimal.valueOf(tolerancePercent).movePointLeft(2))

    val maxValue: BigDecimal
        get() = value.multiply(BigDecimal.ONE + BigDecimal.valueOf(tolerancePercent).movePointLeft(2))

    val bands: List<BandColor>
        get() = digits.map(BandColor::forDigit) + BandColor.forExponent(exponent) + tolerance +
            if (bandCount == 6) listOf(tempco) else emptyList()

    /** Replace one band, keeping everything else. */
    fun withBand(index: Int, color: BandColor): ResistorSpec = when (roles[index]) {
        BandRole.DIGIT -> copy(digits = digits.toMutableList().also { it[index] = color.digit!! })
        BandRole.MULTIPLIER -> copy(exponent = color.multiplierExponent!!)
        BandRole.TOLERANCE -> copy(tolerance = color)
        BandRole.TEMPCO -> copy(tempco = color)
    }

    /** Switch band count, keeping the value (rounded if the new count has fewer digits). */
    fun withBandCount(count: Int): Pair<ResistorSpec, Boolean> {
        if (count == bandCount) return this to true
        val encoded = encodeValue(value, digitCount(count)) as? EncodeResult.Ok
            ?: return default(count) to false
        val tol = if (tolerance == BandColor.NONE && count != 4) BandColor.BROWN else tolerance
        return ResistorSpec(count, encoded.digits, encoded.exponent, tol, tempco) to encoded.exact
    }

    companion object {
        fun digitCount(bandCount: Int) = if (bandCount == 4) 2 else 3

        /** 4.7 kΩ default. */
        fun default(bandCount: Int): ResistorSpec = when (bandCount) {
            4 -> ResistorSpec(4, listOf(4, 7), 2, BandColor.GOLD)
            else -> ResistorSpec(bandCount, listOf(4, 7, 0), 1, BandColor.BROWN)
        }
    }
}

sealed interface EncodeResult {
    data class Ok(val digits: List<Int>, val exponent: Int, val exact: Boolean) : EncodeResult
    data object TooSmall : EncodeResult
    data object TooLarge : EncodeResult
}

/** Turn an ohm value into significant digits and a multiplier exponent. */
fun encodeValue(value: BigDecimal, digitCount: Int): EncodeResult {
    require(value.signum() >= 0)
    if (value.signum() == 0) return EncodeResult.Ok(List(digitCount) { 0 }, 0, exact = true)

    val rounded = value.round(MathContext(digitCount, RoundingMode.HALF_UP))
    // floor(log10(x)) = precision - scale - 1; lowest digit position = that - (digitCount - 1)
    var exponent = rounded.precision() - rounded.scale() - digitCount
    if (exponent > MAX_EXPONENT) return EncodeResult.TooLarge

    val mantissa: Long
    if (exponent < MIN_EXPONENT) {
        exponent = MIN_EXPONENT
        mantissa = value.movePointRight(-MIN_EXPONENT).setScale(0, RoundingMode.HALF_UP).toLong()
        if (mantissa == 0L) return EncodeResult.TooSmall
    } else {
        mantissa = rounded.movePointLeft(exponent).setScale(0, RoundingMode.HALF_UP).toLong()
    }

    val digits = mantissa.toString().padStart(digitCount, '0').map { it - '0' }
    val exact = BigDecimal(mantissa).scaleByPowerOfTen(exponent).compareTo(value) == 0
    return EncodeResult.Ok(digits, exponent, exact)
}
