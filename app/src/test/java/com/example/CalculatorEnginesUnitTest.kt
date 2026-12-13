package com.example

import com.example.engine.AngleUnit
import com.example.engine.BitWidth
import com.example.engine.BitwiseOp
import com.example.engine.ConversionCategory
import com.example.engine.MathExpressionEngine
import com.example.engine.MathResult
import com.example.engine.NumberBase
import com.example.engine.ProgrammerEngine
import com.example.engine.SimpleDate
import com.example.engine.UnitConverterEngine
import com.example.engine.UtilityCalculatorsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class CalculatorEnginesUnitTest {

    private fun evalOk(expr: String, angle: AngleUnit = AngleUnit.DEG, precision: Int = 10): Double {
        val res = MathExpressionEngine.evaluate(expr, angle, precision)
        assertTrue("Expected success for '$expr', got $res", res is MathResult.Success)
        return (res as MathResult.Success).value
    }

    private fun evalFormatted(expr: String, angle: AngleUnit = AngleUnit.DEG, precision: Int = 10): String {
        val res = MathExpressionEngine.evaluate(expr, angle, precision)
        assertTrue("Expected success for '$expr', got $res", res is MathResult.Success)
        return (res as MathResult.Success).formatted
    }

    @Test
    fun `simple arithmetic parentheses percentage and decimals`() {
        assertEquals("0.3", evalFormatted("0.1+0.2"))
        assertEquals("21", evalFormatted("(2+5)×3"))
        assertEquals("10", evalFormatted("200×5%"))
        assertEquals("2.5", evalFormatted("10÷4"))
        assertEquals("-15", evalFormatted("−5×3"))
        assertTrue(MathExpressionEngine.evaluate("5÷0") is MathResult.Error)
    }

    @Test
    fun `scientific trig inverse trig logs roots powers factorial and constants`() {
        assertEquals(0.5, evalOk("sin(30)", AngleUnit.DEG), 1e-9)
        assertEquals(0.0, evalOk("cos(90)", AngleUnit.DEG), 1e-9)
        assertEquals(1.0, evalOk("tan(45)", AngleUnit.DEG), 1e-9)
        assertEquals(30.0, evalOk("sin⁻¹(0.5)", AngleUnit.DEG), 1e-9)
        assertEquals(60.0, evalOk("cos⁻¹(0.5)", AngleUnit.DEG), 1e-9)
        assertEquals(45.0, evalOk("tan⁻¹(1)", AngleUnit.DEG), 1e-9)

        assertEquals(1.0, evalOk("sin(π÷2)", AngleUnit.RAD), 1e-9)
        assertEquals(3.0, evalOk("sqrt(9)", AngleUnit.RAD), 1e-9)
        assertEquals(3.0, evalOk("cbrt(27)", AngleUnit.RAD), 1e-9)
        assertEquals(1024.0, evalOk("2^10"), 1e-9)
        assertEquals(1000.0, evalOk("10^3"), 1e-9)
        assertEquals(Math.E, evalOk("e^1"), 1e-9)
        assertEquals(1.0, evalOk("ln(e)"), 1e-9)
        assertEquals(2.0, evalOk("log(100)"), 1e-9)
        assertEquals(120.0, evalOk("5!"), 1e-9)
        assertEquals(1.0, evalOk("0!"), 1e-9)
        assertEquals(0.25, evalOk("1÷(4)"), 1e-9)
        assertEquals(42.0, evalOk("abs(-42)"), 1e-9)
        assertEquals(2 * PI, evalOk("2π"), 1e-9)
        assertEquals(1500000.0, evalOk("1.5E6"), 1e-6)
        assertTrue(MathExpressionEngine.evaluate("log(-1)") is MathResult.Error)
        assertTrue(MathExpressionEngine.evaluate("(-3)!") is MathResult.Error)
    }

    @Test
    fun `easter egg trigger matches strictly 01092009`() {
        assertTrue(MathExpressionEngine.isEasterEggTrigger("01092009"))
        assertFalse(MathExpressionEngine.isEasterEggTrigger("1092009"))
        assertFalse(MathExpressionEngine.isEasterEggTrigger("01092009+1"))
    }

    @Test
    fun `unit converter handles all categories accurately`() {
        fun convert(cat: ConversionCategory, fromId: String, toId: String, v: Double): Double {
            val from = UnitConverterEngine.findUnit(cat, fromId)!!
            val to = UnitConverterEngine.findUnit(cat, toId)!!
            return UnitConverterEngine.convertOffline(v, from, to)
        }

        assertEquals(1000.0, convert(ConversionCategory.LENGTH, "km", "m", 1.0), 1e-9)
        assertEquals(2.54, convert(ConversionCategory.LENGTH, "in", "cm", 1.0), 1e-9)
        assertEquals(1000.0, convert(ConversionCategory.WEIGHT, "kg", "g", 1.0), 1e-9)
        assertEquals(212.0, convert(ConversionCategory.TEMPERATURE, "C", "F", 100.0), 1e-9)
        assertEquals(273.15, convert(ConversionCategory.TEMPERATURE, "C", "K", 0.0), 1e-9)
        assertEquals(10_000.0, convert(ConversionCategory.AREA, "ha", "m2", 1.0), 1e-9)
        assertEquals(1000.0, convert(ConversionCategory.VOLUME, "L", "mL", 1.0), 1e-9)
        assertEquals(36.0, convert(ConversionCategory.SPEED, "m_s", "km_h", 10.0), 1e-9)
        assertEquals(12.0, convert(ConversionCategory.TIME, "yr", "mo", 1.0), 1e-9)
        assertEquals(1024.0, convert(ConversionCategory.DATA, "KiB", "byte", 1.0), 1e-9)
        assertEquals(1000.0, convert(ConversionCategory.DATA, "KB", "byte", 1.0), 1e-9)
        assertEquals(1000.0, convert(ConversionCategory.ENERGY, "kJ", "J", 1.0), 1e-9)
        assertEquals(100.0, convert(ConversionCategory.PRESSURE, "bar", "kPa", 1.0), 1e-9)

        val rates = mapOf("USD" to 1.0, "INR" to 85.0, "EUR" to 0.9)
        val inr = UnitConverterEngine.convertCurrency(10.0, "USD", "INR", rates)
        assertNotNull(inr)
        assertEquals(850.0, inr!!, 1e-9)
    }

    @Test
    fun `programmer engine bitwise shifts and bases`() {
        assertEquals("FF", ProgrammerEngine.formatInBase(255L, NumberBase.HEX, BitWidth.BYTE))
        assertEquals("1111 1111", ProgrammerEngine.formatInBase(255L, NumberBase.BIN, BitWidth.BYTE))
        assertEquals("377", ProgrammerEngine.formatInBase(255L, NumberBase.OCT, BitWidth.BYTE))
        assertEquals("-1", ProgrammerEngine.formatInBase(255L, NumberBase.DEC, BitWidth.BYTE))

        val andRes = ProgrammerEngine.applyBinaryOp(0b1100L, 0b1010L, BitwiseOp.AND, BitWidth.BYTE).getOrThrow()
        assertEquals(0b1000L, andRes)

        val orRes = ProgrammerEngine.applyBinaryOp(0b1100L, 0b1010L, BitwiseOp.OR, BitWidth.BYTE).getOrThrow()
        assertEquals(0b1110L, orRes)

        val xorRes = ProgrammerEngine.applyBinaryOp(0b1100L, 0b1010L, BitwiseOp.XOR, BitWidth.BYTE).getOrThrow()
        assertEquals(0b0110L, xorRes)

        val lshRes = ProgrammerEngine.applyBinaryOp(1L, 4L, BitwiseOp.LSH, BitWidth.BYTE).getOrThrow()
        assertEquals(16L, lshRes)

        val rshRes = ProgrammerEngine.applyBinaryOp(16L, 2L, BitwiseOp.RSH, BitWidth.BYTE).getOrThrow()
        assertEquals(4L, rshRes)

        assertEquals(0b11110000L, ProgrammerEngine.bitwiseNot(0b00001111L, BitWidth.BYTE))
    }

    @Test
    fun `percentage gst and date calculators`() {
        assertEquals(30.0, UtilityCalculatorsEngine.percentOf(15.0, 200.0), 1e-9)
        assertEquals(25.0, UtilityCalculatorsEngine.percentChangeBetween(80.0, 100.0)!!, 1e-9)
        assertEquals(25.0, UtilityCalculatorsEngine.whatPercentOf(50.0, 200.0)!!, 1e-9)

        val gstAdd = UtilityCalculatorsEngine.calculateGst(1000.0, 18.0, isInclusive = false)
        assertEquals(1000.0, gstAdd.netAmount, 1e-9)
        assertEquals(180.0, gstAdd.gstAmount, 1e-9)
        assertEquals(90.0, gstAdd.cgstAmount, 1e-9)
        assertEquals(1180.0, gstAdd.totalAmount, 1e-9)

        val gstRemove = UtilityCalculatorsEngine.calculateGst(1180.0, 18.0, isInclusive = true)
        assertEquals(1000.0, gstRemove.netAmount, 1e-6)
        assertEquals(180.0, gstRemove.gstAmount, 1e-6)

        val diff = UtilityCalculatorsEngine.dateDifference(
            SimpleDate(2024, 2, 28),
            SimpleDate(2024, 3, 1)
        )
        assertEquals(2L, diff.totalDays) // 2024 is leap year

        val added = UtilityCalculatorsEngine.addDays(SimpleDate(2026, 1, 30), 5)
        assertEquals(SimpleDate(2026, 2, 4), added)
    }
}
