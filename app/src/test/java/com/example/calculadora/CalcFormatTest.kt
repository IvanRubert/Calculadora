package com.example.calculadora

import com.example.calculadora.calc.CalcFormat
import com.example.calculadora.ui.tools.areaUnits
import com.example.calculadora.ui.tools.currencyUnits
import com.example.calculadora.ui.tools.UnitOption
import com.example.calculadora.ui.tools.dataUnits
import com.example.calculadora.ui.tools.lengthUnits
import com.example.calculadora.ui.tools.massUnits
import com.example.calculadora.ui.tools.speedUnits
import com.example.calculadora.ui.tools.temperatureUnits
import com.example.calculadora.ui.tools.timeUnits
import com.example.calculadora.ui.tools.totalDaysBetween
import com.example.calculadora.ui.tools.volumeUnits
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcFormatTest {

    @Test
    fun evaluatesBasicOperations() {
        assertEquals(25.0, CalcFormat.evaluate("5×5")!!, 0.0001)
        assertEquals(20.0, CalcFormat.evaluate("25−5")!!, 0.0001)
        assertEquals(0.3, CalcFormat.evaluate("300÷1.000")!!, 0.0001)
        assertEquals(36.0, CalcFormat.evaluate("2^2×9")!!, 0.0001)
    }

    @Test
    fun evaluatesHistoryExpressions() {
        val expression = "0,95+1,89+(0,94×6)+3+9,75+(0,5×8)+4,5"
        assertEquals(29.73, CalcFormat.evaluate(expression)!!, 0.0001)
    }

    @Test
    fun evaluatesScientificFunctions() {
        assertEquals(0.5, CalcFormat.evaluate("sin(30)", degrees = true)!!, 0.0001)
        assertEquals(120.0, CalcFormat.evaluate("5!")!!, 0.0001)
        assertEquals(0.5, CalcFormat.evaluate("50%")!!, 0.0001)
        assertEquals(4.0, CalcFormat.evaluate("√(16)")!!, 0.0001)
        assertEquals(1000.0, CalcFormat.evaluate("10^(3)")!!, 0.0001)
    }

    @Test
    fun formatsSpanishNumbers() {
        assertEquals("1.234,5", CalcFormat.number(1234.5))
        assertEquals("1.083", CalcFormat.formatInput("1083"))
        assertEquals("1,083", CalcFormat.number(1.083, grouping = false))
    }

    @Test
    fun countsCalendarDaysAcrossDaylightSavingTime() {
        val birth = Calendar.getInstance().apply {
            set(2010, Calendar.AUGUST, 16, 0, 0, 0)
        }
        val today = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 7, 0, 0, 0)
        }
        assertEquals(5957L, totalDaysBetween(birth, today))
    }

    @Test
    fun convertsReferenceUnits() {
        val squareCentimetres = areaUnits[1].fromBase(areaUnits[0].toBase(1.0))
        assertEquals(10000.0, squareCentimetres, 0.0001)
        val kilobytes = dataUnits[1].fromBase(dataUnits[2].toBase(1.0))
        assertEquals(1024.0, kilobytes, 0.0001)
        val kmh = speedUnits[0].fromBase(speedUnits[1].toBase(1.0))
        assertEquals(1.609344, kmh, 0.0000001)
        val fahrenheit = temperatureUnits[1].fromBase(temperatureUnits[0].toBase(1.0))
        assertEquals(33.8, fahrenheit, 0.0001)
        val dollars = currencyUnits[1].fromBase(currencyUnits[0].toBase(1.0))
        assertEquals(1.083, dollars, 0.0001)
    }

    private fun unit(units: List<UnitOption>, symbol: String): UnitOption =
        units.first { it.symbol == symbol }

    @Test
    fun convertsNewlyAddedUnits() {
        assertEquals(0.01, unit(areaUnits, "dm²").toBase(1.0), 1e-12)
        assertEquals(1e-12, unit(areaUnits, "µm²").toBase(1.0), 1e-24)

        assertEquals(0.1, unit(lengthUnits, "dm").toBase(1.0), 1e-12)
        assertEquals(1e-6, unit(lengthUnits, "µm").toBase(1.0), 1e-18)
        assertEquals(1e-9, unit(lengthUnits, "nm").toBase(1.0), 1e-21)
        assertEquals(1e-12, unit(lengthUnits, "pm").toBase(1.0), 1e-24)
        assertEquals(201.168, unit(lengthUnits, "fur").toBase(1.0), 1e-12)

        assertEquals(1e-9, unit(massUnits, "µg").toBase(1.0), 1e-21)
        assertEquals(100.0, unit(massUnits, "q").toBase(1.0), 1e-12)
        assertEquals(0.0002, unit(massUnits, "ct").toBase(1.0), 1e-15)
        assertEquals(0.00006479891, unit(massUnits, "gr").toBase(1.0), 1e-15)
        assertEquals(1016.0469088, unit(massUnits, "l.t").toBase(1.0), 1e-9)

        assertEquals(3600.0, unit(speedUnits, "km/s").toBase(1.0), 1e-9)
        assertEquals(0.09144, unit(speedUnits, "ip/s").toBase(1.0), 1e-12)

        assertEquals(491.67, unit(temperatureUnits, "°R").fromBase(0.0), 1e-9)
        assertEquals(0.0, unit(temperatureUnits, "°Re").fromBase(0.0), 1e-9)

        assertEquals(1e-6, unit(timeUnits, "µs").toBase(1.0), 1e-18)
        assertEquals(1e-12, unit(timeUnits, "ps").toBase(1.0), 1e-24)

        assertEquals(0.001, unit(volumeUnits, "dm³").toBase(1.0), 1e-12)
        assertEquals(1e-9, unit(volumeUnits, "mm³").toBase(1.0), 1e-21)
        assertEquals(0.1, unit(volumeUnits, "hl").toBase(1.0), 1e-12)
        assertEquals(0.0001, unit(volumeUnits, "dl").toBase(1.0), 1e-15)
        assertEquals(0.00001, unit(volumeUnits, "cl").toBase(1.0), 1e-15)
        assertEquals(0.764554857984, unit(volumeUnits, "yd³").toBase(1.0), 1e-12)
        assertEquals(1233.48183754752, unit(volumeUnits, "af³").toBase(1.0), 1e-9)
    }

    @Test
    fun containsEveryRequestedCurrency() {
        val requested = (
            "AFN THB ETB BOB GHS KES TZS UGX CRC CZK DKK ISK NOK SEK DZD BHD IQD JOD " +
                "KWD LYD RSD TND VND AED MAD AUD BSD BBD CAD BND BMD SGD FJD HKD JMD LRD " +
                "NAD NZD HUF CDF GNF UAH PYG LAK HRK ZMW MMK GEL RON BGN EGP LBP SYP SDG " +
                "TRY TMT AZN MDL NGN BTN TWD ILS MOP CLP PHP UYU BWP ZAR IRR OMR YER KHR " +
                "MYR QAR SAR CNH BYN RUB MVR SCR LKR INR IDR MUR NPR PKR PEN KGS UZS BDT " +
                "KZT MNT KRW CNY PLN"
            ).split(" ")
        val symbols = currencyUnits.map { it.symbol }.toSet()
        requested.forEach { code ->
            assertTrue("Falta la divisa $code", code in symbols)
        }
    }
}
