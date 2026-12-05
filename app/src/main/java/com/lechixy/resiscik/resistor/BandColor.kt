package com.lechixy.resiscik.resistor

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.lechixy.resiscik.R

/**
 * Standard IEC 60062 resistor band colors.
 *
 * @param digit significant-figure value, or null when the color can't be a digit.
 * @param multiplierExponent power of ten used when the color is the multiplier band.
 * @param tolerance tolerance in percent when used as the tolerance band.
 * @param tempco temperature coefficient in ppm/K when used as the sixth band.
 */
enum class BandColor(
    val color: Color,
    @param:StringRes val nameRes: Int,
    val digit: Int? = null,
    val multiplierExponent: Int? = null,
    val tolerance: Double? = null,
    val tempco: Int? = null,
) {
    BLACK(Color(0xFF1B1B1B), R.string.color_black, digit = 0, multiplierExponent = 0, tempco = 250),
    BROWN(Color(0xFF7A4528), R.string.color_brown, digit = 1, multiplierExponent = 1, tolerance = 1.0, tempco = 100),
    RED(Color(0xFFD52B2B), R.string.color_red, digit = 2, multiplierExponent = 2, tolerance = 2.0, tempco = 50),
    ORANGE(Color(0xFFF2781D), R.string.color_orange, digit = 3, multiplierExponent = 3, tempco = 15),
    YELLOW(Color(0xFFF7D02C), R.string.color_yellow, digit = 4, multiplierExponent = 4, tempco = 25),
    GREEN(Color(0xFF2E9A47), R.string.color_green, digit = 5, multiplierExponent = 5, tolerance = 0.5, tempco = 20),
    BLUE(Color(0xFF2367D1), R.string.color_blue, digit = 6, multiplierExponent = 6, tolerance = 0.25, tempco = 10),
    VIOLET(Color(0xFF8A3FC6), R.string.color_violet, digit = 7, multiplierExponent = 7, tolerance = 0.1, tempco = 5),
    GREY(Color(0xFF8C8C8C), R.string.color_grey, digit = 8, multiplierExponent = 8, tolerance = 0.05, tempco = 1),
    WHITE(Color(0xFFF4F4F1), R.string.color_white, digit = 9, multiplierExponent = 9),
    GOLD(Color(0xFFCFA63A), R.string.color_gold, multiplierExponent = -1, tolerance = 5.0),
    SILVER(Color(0xFFBFC3C7), R.string.color_silver, multiplierExponent = -2, tolerance = 10.0),

    /** No fourth band: ±20 %. Only valid for 4-band resistors. */
    NONE(Color.Transparent, R.string.color_none, tolerance = 20.0);

    companion object {
        val digits: List<BandColor> = entries.filter { it.digit != null }
        val multipliers: List<BandColor> = entries.filter { it.multiplierExponent != null }
        val tempcos: List<BandColor> = entries.filter { it.tempco != null }

        fun tolerances(bandCount: Int): List<BandColor> = entries.filter {
            it.tolerance != null && (it != NONE || bandCount == 4)
        }

        fun forDigit(d: Int): BandColor = digits.first { it.digit == d }
        fun forExponent(e: Int): BandColor = multipliers.first { it.multiplierExponent == e }
    }
}

enum class BandRole { DIGIT, MULTIPLIER, TOLERANCE, TEMPCO }

fun bandRoles(bandCount: Int): List<BandRole> {
    val digits = if (bandCount == 4) 2 else 3
    return List(digits) { BandRole.DIGIT } + BandRole.MULTIPLIER + BandRole.TOLERANCE +
        if (bandCount == 6) listOf(BandRole.TEMPCO) else emptyList()
}

/**
 * Every band has a fixed slot so the same band can be followed across band counts:
 * 0-2 digits, 3 multiplier, 4 tolerance, 5 temperature coefficient.
 */
const val SLOT_COUNT = 6
const val SLOT_DIGIT_3 = 2
const val SLOT_TEMPCO = 5

fun bandSlots(bandCount: Int): List<Int> = when (bandCount) {
    4 -> listOf(0, 1, 3, 4)
    5 -> listOf(0, 1, 2, 3, 4)
    else -> listOf(0, 1, 2, 3, 4, 5)
}

/** Index of [slot] in a [bandCount]-band resistor, or null when that band doesn't exist there. */
fun slotIndex(slot: Int, bandCount: Int): Int? = bandSlots(bandCount).indexOf(slot).takeIf { it >= 0 }

fun BandRole.options(bandCount: Int): List<BandColor> = when (this) {
    BandRole.DIGIT -> BandColor.digits
    BandRole.MULTIPLIER -> BandColor.multipliers
    BandRole.TOLERANCE -> BandColor.tolerances(bandCount)
    BandRole.TEMPCO -> BandColor.tempcos
}
