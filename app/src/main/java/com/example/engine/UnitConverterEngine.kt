package com.example.engine

import kotlin.math.abs

enum class ConversionCategory(val title: String) {
    LENGTH("LENGTH"),
    WEIGHT("WEIGHT"),
    TEMPERATURE("TEMP"),
    AREA("AREA"),
    VOLUME("VOLUME"),
    SPEED("SPEED"),
    TIME("TIME"),
    DATA("DATA"),
    ENERGY("ENERGY"),
    PRESSURE("PRESSURE"),
    CURRENCY("CURRENCY")
}

data class ConversionUnit(
    val id: String,
    val name: String,
    val symbol: String,
    val category: ConversionCategory,
    val toBaseFactor: Double = 1.0
)

object UnitConverterEngine {

    val unitsByCategory: Map<ConversionCategory, List<ConversionUnit>> = mapOf(
        ConversionCategory.LENGTH to listOf(
            ConversionUnit("mm", "Millimeter", "mm", ConversionCategory.LENGTH, 0.001),
            ConversionUnit("cm", "Centimeter", "cm", ConversionCategory.LENGTH, 0.01),
            ConversionUnit("m", "Meter", "m", ConversionCategory.LENGTH, 1.0),
            ConversionUnit("km", "Kilometer", "km", ConversionCategory.LENGTH, 1000.0),
            ConversionUnit("in", "Inch", "in", ConversionCategory.LENGTH, 0.0254),
            ConversionUnit("ft", "Foot", "ft", ConversionCategory.LENGTH, 0.3048),
            ConversionUnit("yd", "Yard", "yd", ConversionCategory.LENGTH, 0.9144),
            ConversionUnit("mi", "Mile", "mi", ConversionCategory.LENGTH, 1609.344)
        ),
        ConversionCategory.WEIGHT to listOf(
            ConversionUnit("mg", "Milligram", "mg", ConversionCategory.WEIGHT, 1e-6),
            ConversionUnit("g", "Gram", "g", ConversionCategory.WEIGHT, 0.001),
            ConversionUnit("kg", "Kilogram", "kg", ConversionCategory.WEIGHT, 1.0),
            ConversionUnit("t", "Tonne", "t", ConversionCategory.WEIGHT, 1000.0),
            ConversionUnit("oz", "Ounce", "oz", ConversionCategory.WEIGHT, 0.028349523125),
            ConversionUnit("lb", "Pound", "lb", ConversionCategory.WEIGHT, 0.45359237)
        ),
        ConversionCategory.TEMPERATURE to listOf(
            ConversionUnit("C", "Celsius", "°C", ConversionCategory.TEMPERATURE),
            ConversionUnit("F", "Fahrenheit", "°F", ConversionCategory.TEMPERATURE),
            ConversionUnit("K", "Kelvin", "K", ConversionCategory.TEMPERATURE)
        ),
        ConversionCategory.AREA to listOf(
            ConversionUnit("mm2", "Square millimeter", "mm²", ConversionCategory.AREA, 1e-6),
            ConversionUnit("cm2", "Square centimeter", "cm²", ConversionCategory.AREA, 1e-4),
            ConversionUnit("m2", "Square meter", "m²", ConversionCategory.AREA, 1.0),
            ConversionUnit("ha", "Hectare", "ha", ConversionCategory.AREA, 10_000.0),
            ConversionUnit("ac", "Acre", "ac", ConversionCategory.AREA, 4046.8564224),
            ConversionUnit("km2", "Square kilometer", "km²", ConversionCategory.AREA, 1_000_000.0)
        ),
        ConversionCategory.VOLUME to listOf(
            ConversionUnit("mL", "Milliliter", "mL", ConversionCategory.VOLUME, 0.001),
            ConversionUnit("L", "Liter", "L", ConversionCategory.VOLUME, 1.0),
            ConversionUnit("m3", "Cubic meter", "m³", ConversionCategory.VOLUME, 1000.0),
            ConversionUnit("tsp", "Teaspoon (US)", "tsp", ConversionCategory.VOLUME, 0.00492892159375),
            ConversionUnit("tbsp", "Tablespoon (US)", "tbsp", ConversionCategory.VOLUME, 0.01478676478125),
            ConversionUnit("cup", "Cup (US)", "cup", ConversionCategory.VOLUME, 0.2365882365),
            ConversionUnit("gal", "Gallon (US)", "gal", ConversionCategory.VOLUME, 3.785411784)
        ),
        ConversionCategory.SPEED to listOf(
            ConversionUnit("m_s", "Meters/second", "m/s", ConversionCategory.SPEED, 1.0),
            ConversionUnit("km_h", "Kilometers/hour", "km/h", ConversionCategory.SPEED, 1.0 / 3.6),
            ConversionUnit("mph", "Miles/hour", "mph", ConversionCategory.SPEED, 0.44704),
            ConversionUnit("kn", "Knots", "kn", ConversionCategory.SPEED, 0.5144444444444445)
        ),
        ConversionCategory.TIME to listOf(
            ConversionUnit("ms", "Milliseconds", "ms", ConversionCategory.TIME, 0.001),
            ConversionUnit("s", "Seconds", "s", ConversionCategory.TIME, 1.0),
            ConversionUnit("min", "Minutes", "min", ConversionCategory.TIME, 60.0),
            ConversionUnit("h", "Hours", "h", ConversionCategory.TIME, 3600.0),
            ConversionUnit("d", "Days", "d", ConversionCategory.TIME, 86400.0),
            ConversionUnit("wk", "Weeks", "wk", ConversionCategory.TIME, 604800.0),
            ConversionUnit("mo", "Months (avg)", "mo", ConversionCategory.TIME, 30.4375 * 86400.0),
            ConversionUnit("yr", "Years (365.25d)", "yr", ConversionCategory.TIME, 365.25 * 86400.0)
        ),
        ConversionCategory.DATA to listOf(
            ConversionUnit("bit", "Bit", "b", ConversionCategory.DATA, 0.125),
            ConversionUnit("byte", "Byte", "B", ConversionCategory.DATA, 1.0),
            ConversionUnit("KB", "Kilobyte (10³)", "KB", ConversionCategory.DATA, 1_000.0),
            ConversionUnit("MB", "Megabyte (10⁶)", "MB", ConversionCategory.DATA, 1_000_000.0),
            ConversionUnit("GB", "Gigabyte (10⁹)", "GB", ConversionCategory.DATA, 1_000_000_000.0),
            ConversionUnit("TB", "Terabyte (10¹²)", "TB", ConversionCategory.DATA, 1_000_000_000_000.0),
            ConversionUnit("KiB", "Kibibyte (2¹⁰)", "KiB", ConversionCategory.DATA, 1024.0),
            ConversionUnit("MiB", "Mebibyte (2²⁰)", "MiB", ConversionCategory.DATA, 1048576.0),
            ConversionUnit("GiB", "Gibibyte (2³⁰)", "GiB", ConversionCategory.DATA, 1073741824.0),
            ConversionUnit("TiB", "Tebibyte (2⁴⁰)", "TiB", ConversionCategory.DATA, 1099511627776.0)
        ),
        ConversionCategory.ENERGY to listOf(
            ConversionUnit("J", "Joule", "J", ConversionCategory.ENERGY, 1.0),
            ConversionUnit("kJ", "Kilojoule", "kJ", ConversionCategory.ENERGY, 1000.0),
            ConversionUnit("cal", "Calorie", "cal", ConversionCategory.ENERGY, 4.184),
            ConversionUnit("kcal", "Kilocalorie", "kcal", ConversionCategory.ENERGY, 4184.0),
            ConversionUnit("kWh", "Kilowatt-hour", "kWh", ConversionCategory.ENERGY, 3_600_000.0)
        ),
        ConversionCategory.PRESSURE to listOf(
            ConversionUnit("Pa", "Pascal", "Pa", ConversionCategory.PRESSURE, 1.0),
            ConversionUnit("kPa", "Kilopascal", "kPa", ConversionCategory.PRESSURE, 1000.0),
            ConversionUnit("bar", "Bar", "bar", ConversionCategory.PRESSURE, 100_000.0),
            ConversionUnit("atm", "Atmosphere", "atm", ConversionCategory.PRESSURE, 101_325.0),
            ConversionUnit("psi", "PSI", "psi", ConversionCategory.PRESSURE, 6894.757293168361)
        ),
        ConversionCategory.CURRENCY to listOf(
            ConversionUnit("INR", "Indian Rupee", "₹ INR", ConversionCategory.CURRENCY),
            ConversionUnit("USD", "US Dollar", "$ USD", ConversionCategory.CURRENCY),
            ConversionUnit("EUR", "Euro", "€ EUR", ConversionCategory.CURRENCY),
            ConversionUnit("GBP", "British Pound", "£ GBP", ConversionCategory.CURRENCY),
            ConversionUnit("JPY", "Japanese Yen", "¥ JPY", ConversionCategory.CURRENCY),
            ConversionUnit("AUD", "Australian Dollar", "A$ AUD", ConversionCategory.CURRENCY),
            ConversionUnit("CAD", "Canadian Dollar", "C$ CAD", ConversionCategory.CURRENCY),
            ConversionUnit("CHF", "Swiss Franc", "Fr CHF", ConversionCategory.CURRENCY),
            ConversionUnit("CNY", "Chinese Yuan", "¥ CNY", ConversionCategory.CURRENCY),
            ConversionUnit("SGD", "Singapore Dollar", "S$ SGD", ConversionCategory.CURRENCY),
            ConversionUnit("AED", "UAE Dirham", "د.إ AED", ConversionCategory.CURRENCY),
            ConversionUnit("KRW", "South Korean Won", "₩ KRW", ConversionCategory.CURRENCY)
        )
    )

    fun unitsFor(category: ConversionCategory): List<ConversionUnit> {
        return unitsByCategory[category].orEmpty()
    }

    fun findUnit(category: ConversionCategory, id: String): ConversionUnit? {
        return unitsFor(category).firstOrNull { it.id == id }
    }

    fun convertOffline(
        value: Double,
        from: ConversionUnit,
        to: ConversionUnit
    ): Double {
        if (from.category != to.category || from.category == ConversionCategory.CURRENCY) {
            return Double.NaN
        }
        if (from.id == to.id) return value

        if (from.category == ConversionCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "C" -> value
                "F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> return Double.NaN
            }
            return when (to.id) {
                "C" -> celsius
                "F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> Double.NaN
            }
        }

        val baseValue = value * from.toBaseFactor
        val result = baseValue / to.toBaseFactor
        return if (abs(result) < 1e-15) 0.0 else result
    }

    fun convertCurrency(
        value: Double,
        fromCode: String,
        toCode: String,
        ratesRelativeToBase: Map<String, Double>
    ): Double? {
        if (fromCode == toCode) return value
        val fromRate = ratesRelativeToBase[fromCode] ?: return null
        val toRate = ratesRelativeToBase[toCode] ?: return null
        if (fromRate <= 0.0 || toRate <= 0.0) return null
        return (value / fromRate) * toRate
    }
}
