package com.lechixy.resiscik

import com.lechixy.resiscik.resistor.BandColor
import com.lechixy.resiscik.resistor.EncodeResult
import com.lechixy.resiscik.resistor.ResistanceUnit
import com.lechixy.resiscik.resistor.ResistorSpec
import com.lechixy.resiscik.resistor.encodeValue
import com.lechixy.resiscik.resistor.formatResistance
import com.lechixy.resiscik.resistor.parseResistance
import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResistorCodeTest {

    private fun bands(value: String, bandCount: Int): List<BandColor> {
        val ok = encodeValue(BigDecimal(value), ResistorSpec.digitCount(bandCount)) as EncodeResult.Ok
        return ResistorSpec(bandCount, ok.digits, ok.exponent, BandColor.GOLD).bands
    }

    @Test
    fun fourBandValues() {
        assertEquals(listOf(BandColor.YELLOW, BandColor.VIOLET, BandColor.RED, BandColor.GOLD), bands("4700", 4))
        assertEquals(listOf(BandColor.BROWN, BandColor.BLACK, BandColor.BLACK, BandColor.GOLD), bands("10", 4))
        assertEquals(listOf(BandColor.YELLOW, BandColor.VIOLET, BandColor.GOLD, BandColor.GOLD), bands("4.7", 4))
        assertEquals(listOf(BandColor.BROWN, BandColor.BLACK, BandColor.SILVER, BandColor.GOLD), bands("0.1", 4))
        assertEquals(listOf(BandColor.BROWN, BandColor.BLACK, BandColor.GREEN, BandColor.GOLD), bands("1000000", 4))
    }

    @Test
    fun fiveBandValues() {
        assertEquals(
            listOf(BandColor.YELLOW, BandColor.VIOLET, BandColor.BLACK, BandColor.BROWN, BandColor.GOLD),
            bands("4700", 5),
        )
        assertEquals(
            listOf(BandColor.BROWN, BandColor.BLACK, BandColor.BLACK, BandColor.GOLD, BandColor.GOLD),
            bands("10", 5),
        )
    }

    @Test
    fun roundingAndRange() {
        val r = encodeValue(BigDecimal("4750"), 2) as EncodeResult.Ok
        assertEquals(listOf(4, 8), r.digits)
        assertFalse(r.exact)
        assertTrue((encodeValue(BigDecimal("4750"), 3) as EncodeResult.Ok).exact)
        assertEquals(EncodeResult.TooLarge, encodeValue(BigDecimal("1E12"), 2))
        assertEquals(EncodeResult.TooSmall, encodeValue(BigDecimal("0.001"), 2))
        assertEquals(listOf(0, 5), (encodeValue(BigDecimal("0.05"), 2) as EncodeResult.Ok).digits)
    }

    @Test
    fun parsing() {
        assertEquals(0, BigDecimal("4700").compareTo(parseResistance("4k7", ResistanceUnit.OHM)!!.ohms))
        assertEquals(0, BigDecimal("4.7").compareTo(parseResistance("4R7", ResistanceUnit.KILO)!!.ohms))
        assertEquals(0, BigDecimal("4700").compareTo(parseResistance("4,7", ResistanceUnit.KILO)!!.ohms))
        assertEquals(0, BigDecimal("2200000").compareTo(parseResistance("2.2M", ResistanceUnit.OHM)!!.ohms))
        assertEquals(0, BigDecimal("10000").compareTo(parseResistance("10kΩ", ResistanceUnit.OHM)!!.ohms))
        assertEquals(ResistanceUnit.KILO, parseResistance("10k", ResistanceUnit.OHM)!!.unit)
        assertNull(parseResistance("abc", ResistanceUnit.OHM))
        assertNull(parseResistance("", ResistanceUnit.OHM))
    }

    @Test
    fun formatting() {
        assertEquals("4.7 kΩ", formatResistance(BigDecimal("4700"), Locale.US))
        assertEquals("4,7 kΩ", formatResistance(BigDecimal("4700"), Locale.forLanguageTag("tr")))
        assertEquals("100 Ω", formatResistance(BigDecimal("100"), Locale.US))
    }

    @Test
    fun bandCountSwitchKeepsValue() {
        val (five, exact) = ResistorSpec.default(4).withBandCount(5)
        assertTrue(exact)
        assertEquals(0, BigDecimal("4700").compareTo(five.value))
    }
}
