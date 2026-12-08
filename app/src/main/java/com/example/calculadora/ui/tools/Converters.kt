package com.example.calculadora.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.calc.CalcFormat
import com.example.calculadora.ui.DetailTopBar
import com.example.calculadora.ui.PadAction
import com.example.calculadora.ui.ToolKeypad
import com.example.calculadora.ui.KeypadTextKey
import com.example.calculadora.ui.SelectionDialog
import com.example.calculadora.ui.theme.CalcColors
import java.math.BigInteger

data class UnitOption(
    val symbol: String,
    val name: String,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double
)

fun linearUnit(symbol: String, name: String, factor: Double): UnitOption = UnitOption(
    symbol = symbol,
    name = name,
    toBase = { it * factor },
    fromBase = { it / factor }
)

val areaUnits = listOf(
    linearUnit("m²", "Metro cuadrado", 1.0),
    linearUnit("cm²", "Centímetro cuadrado", 0.0001),
    linearUnit("mm²", "Milímetro cuadrado", 0.000001),
    linearUnit("km²", "Kilómetro cuadrado", 1_000_000.0),
    linearUnit("ha", "Hectárea", 10_000.0),
    linearUnit("acre", "Acre", 4046.8564224),
    linearUnit("ft²", "Pie cuadrado", 0.09290304),
    linearUnit("in²", "Pulgada cuadrada", 0.00064516),
    linearUnit("yd²", "Yarda cuadrada", 0.83612736),
    linearUnit("mi²", "Milla cuadrada", 2_589_988.110336),
    linearUnit("dm²", "Decímetro cuadrado", 0.01),
    linearUnit("µm²", "Micrómetro cuadrado", 1e-12)
)

val dataUnits = listOf(
    linearUnit("B", "Byte", 1.0),
    linearUnit("KB", "Kilobyte", 1024.0),
    linearUnit("MB", "Megabyte", 1024.0 * 1024.0),
    linearUnit("GB", "Gigabyte", 1024.0 * 1024.0 * 1024.0),
    linearUnit("TB", "Terabyte", 1024.0 * 1024.0 * 1024.0 * 1024.0),
    linearUnit("PB", "Petabyte", 1024.0 * 1024.0 * 1024.0 * 1024.0 * 1024.0)
)

val lengthUnits = listOf(
    linearUnit("m", "Metro", 1.0),
    linearUnit("cm", "Centímetro", 0.01),
    linearUnit("mm", "Milímetro", 0.001),
    linearUnit("km", "Kilómetro", 1000.0),
    linearUnit("in", "Pulgada", 0.0254),
    linearUnit("ft", "Pie", 0.3048),
    linearUnit("yd", "Yarda", 0.9144),
    linearUnit("mi", "Milla", 1609.344),
    linearUnit("dm", "Decímetro", 0.1),
    linearUnit("µm", "Micrómetro", 1e-6),
    linearUnit("nm", "Nanómetro", 1e-9),
    linearUnit("pm", "Picómetro", 1e-12),
    linearUnit("fur", "Furlong", 201.168)
)

val massUnits = listOf(
    linearUnit("kg", "Kilogramo", 1.0),
    linearUnit("g", "Gramo", 0.001),
    linearUnit("mg", "Miligramo", 0.000001),
    linearUnit("t", "Tonelada", 1000.0),
    linearUnit("lb", "Libra", 0.45359237),
    linearUnit("oz", "Onza", 0.028349523125),
    linearUnit("st", "Stone", 6.35029318),
    linearUnit("µg", "Microgramo", 1e-9),
    linearUnit("q", "Quintal", 100.0),
    linearUnit("ct", "Quilate", 0.0002),
    linearUnit("gr", "Grano", 0.00006479891),
    linearUnit("l.t", "Tonelada larga", 1016.0469088)
)

val speedUnits = listOf(
    linearUnit("km/h", "Kilómetro por hora", 1.0),
    linearUnit("mph", "Milla por hora", 1.609344),
    linearUnit("m/s", "Metro por segundo", 3.6),
    linearUnit("ft/s", "Pie por segundo", 1.09728),
    linearUnit("kn", "Nudo", 1.852),
    linearUnit("c", "Velocidad de la luz", 1_079_252_848.8),
    linearUnit("Ma", "Mach", 1234.8),
    linearUnit("km/s", "Kilómetro por segundo", 3600.0),
    linearUnit("ip/s", "Pulgada por segundo", 0.09144)
)

val timeUnits = listOf(
    linearUnit("s", "Segundo", 1.0),
    linearUnit("ms", "Milisegundo", 0.001),
    linearUnit("min", "Minuto", 60.0),
    linearUnit("h", "Hora", 3600.0),
    linearUnit("d", "Día", 86400.0),
    linearUnit("sem", "Semana", 604800.0),
    linearUnit("mes", "Mes", 2_629_800.0),
    linearUnit("año", "Año", 31_557_600.0),
    linearUnit("µs", "Microsegundo", 1e-6),
    linearUnit("ps", "Picosegundo", 1e-12)
)

val volumeUnits = listOf(
    linearUnit("m³", "Metro cúbico", 1.0),
    linearUnit("l", "Litro", 0.001),
    linearUnit("ml", "Mililitro", 0.000001),
    linearUnit("cm³", "Centímetro cúbico", 0.000001),
    linearUnit("in³", "Pulgada cúbica", 0.000016387064),
    linearUnit("ft³", "Pie cúbico", 0.028316846592),
    linearUnit("gal", "Galón estadounidense", 0.003785411784),
    linearUnit("qt", "Cuarto de galón", 0.000946352946),
    linearUnit("pt", "Pinta", 0.000473176473),
    linearUnit("fl oz", "Onza líquida", 0.0000295735295625),
    linearUnit("dm³", "Decímetro cúbico", 0.001),
    linearUnit("mm³", "Milímetro cúbico", 1e-9),
    linearUnit("hl", "Hectolitro", 0.1),
    linearUnit("dl", "Decilitro", 0.0001),
    linearUnit("cl", "Centilitro", 0.00001),
    linearUnit("yd³", "Yarda cúbica", 0.764554857984),
    linearUnit("af³", "Acre-pie", 1233.48183754752)
)

val temperatureUnits = listOf(
    UnitOption("°C", "Celsius", { it }, { it }),
    UnitOption("°F", "Fahrenheit", { (it - 32.0) * 5.0 / 9.0 }, { it * 9.0 / 5.0 + 32.0 }),
    UnitOption("K", "Kelvin", { it - 273.15 }, { it + 273.15 }),
    UnitOption("°R", "Rankine", { (it - 491.67) * 5.0 / 9.0 }, { (it + 273.15) * 9.0 / 5.0 }),
    UnitOption("°Re", "Réaumur", { it * 5.0 / 4.0 }, { it * 4.0 / 5.0 })
)

val currencyUnits: List<UnitOption> = run {
    val rates = linkedMapOf(
        "EUR" to Pair("Euro", 1.0),
        "USD" to Pair("Dólar estadounidense", 1.083),
        "GBP" to Pair("Libra esterlina", 0.842),
        "JPY" to Pair("Yen japonés", 163.5),
        "CHF" to Pair("Franco suizo", 0.935),
        "CNY" to Pair("Yuan chino", 7.75),
        "MXN" to Pair("Peso mexicano", 19.64),
        "ARS" to Pair("Peso argentino", 1098.0),
        "COP" to Pair("Peso colombiano", 4312.0),
        "BRL" to Pair("Real brasileño", 5.92),
        "AFN" to Pair("Afgani afgano", 83.0),
        "THB" to Pair("Baht tailandés", 39.5),
        "ETB" to Pair("Birr etíope", 62.0),
        "BOB" to Pair("Boliviano", 7.47),
        "GHS" to Pair("Cedi ghanés", 12.5),
        "KES" to Pair("Chelín keniano", 140.0),
        "TZS" to Pair("Chelín tanzano", 2750.0),
        "UGX" to Pair("Chelín ugandés", 4000.0),
        "CRC" to Pair("Colón costarricense", 550.0),
        "CZK" to Pair("Corona checa", 25.2),
        "DKK" to Pair("Corona danesa", 7.46),
        "ISK" to Pair("Corona islandesa", 150.0),
        "NOK" to Pair("Corona noruega", 11.6),
        "SEK" to Pair("Corona sueca", 11.4),
        "DZD" to Pair("Dinar argelino", 145.0),
        "BHD" to Pair("Dinar bahreiní", 0.408),
        "IQD" to Pair("Dinar iraquí", 1420.0),
        "JOD" to Pair("Dinar jordano", 0.768),
        "KWD" to Pair("Dinar kuwaití", 0.333),
        "LYD" to Pair("Dinar libio", 5.25),
        "RSD" to Pair("Dinar serbio", 117.0),
        "TND" to Pair("Dinar tunecino", 3.38),
        "VND" to Pair("Dong vietnamita", 27000.0),
        "AED" to Pair("Dírham emiratí", 3.98),
        "MAD" to Pair("Dírham marroquí", 10.8),
        "AUD" to Pair("Dólar australiano", 1.66),
        "BSD" to Pair("Dólar bahameño", 1.08),
        "BBD" to Pair("Dólar barbadense", 2.17),
        "CAD" to Pair("Dólar canadiense", 1.47),
        "BND" to Pair("Dólar de Brunéi", 1.45),
        "BMD" to Pair("Dólar de las Bahamas", 1.08),
        "SGD" to Pair("Dólar de Singapur", 1.45),
        "FJD" to Pair("Dólar fiyiano", 2.44),
        "HKD" to Pair("Dólar hongkonés", 8.45),
        "JMD" to Pair("Dólar jamaicano", 168.0),
        "LRD" to Pair("Dólar liberiano", 210.0),
        "NAD" to Pair("Dólar namibio", 19.8),
        "NZD" to Pair("Dólar neozelandés", 1.79),
        "HUF" to Pair("Florín húngaro", 395.0),
        "CDF" to Pair("Franco congoleño", 3000.0),
        "GNF" to Pair("Franco guineano", 9300.0),
        "UAH" to Pair("Grivna ucraniana", 44.0),
        "PYG" to Pair("Guaraní paraguayo", 8500.0),
        "LAK" to Pair("Kip laosiano", 23500.0),
        "HRK" to Pair("Kuna croata", 7.53),
        "ZMW" to Pair("Kwacha zambiano", 28.0),
        "MMK" to Pair("Kyat birmano", 2270.0),
        "GEL" to Pair("Lari georgiano", 2.95),
        "RON" to Pair("Leu rumano", 4.97),
        "BGN" to Pair("Lev búlgaro", 1.955),
        "EGP" to Pair("Libra egipcia", 52.0),
        "LBP" to Pair("Libra libanesa", 97000.0),
        "SYP" to Pair("Libra siria", 14000.0),
        "SDG" to Pair("Libra sudanesa", 650.0),
        "TRY" to Pair("Lira turca", 37.0),
        "TMT" to Pair("Manat turcomano", 3.79),
        "AZN" to Pair("Manat azerbaiyano", 1.84),
        "MDL" to Pair("Leu moldavo", 19.3),
        "NGN" to Pair("Naira nigeriano", 1700.0),
        "BTN" to Pair("Ngultrum butanés", 90.0),
        "TWD" to Pair("Nuevo dólar taiwanés", 35.0),
        "ILS" to Pair("Nuevo shéquel israelí", 4.0),
        "MOP" to Pair("Pataca macaense", 8.7),
        "CLP" to Pair("Peso chileno", 1030.0),
        "PHP" to Pair("Peso filipino", 62.0),
        "UYU" to Pair("Peso uruguayo", 44.0),
        "BWP" to Pair("Pula de Botsuana", 14.8),
        "ZAR" to Pair("Rand sudafricano", 19.8),
        "IRR" to Pair("Rial iraní", 45500.0),
        "OMR" to Pair("Rial omaní", 0.416),
        "YER" to Pair("Rial yemení", 270.0),
        "KHR" to Pair("Riel camboyano", 4400.0),
        "MYR" to Pair("Ringgit malayo", 4.85),
        "QAR" to Pair("Riyal catarí", 3.94),
        "SAR" to Pair("Riyal saudí", 4.06),
        "CNH" to Pair("RMB offshore", 7.85),
        "BYN" to Pair("Rublo bielorruso", 3.55),
        "RUB" to Pair("Rublo ruso", 105.0),
        "MVR" to Pair("Rupia de Maldivas", 16.7),
        "SCR" to Pair("Rupia de Seychelles", 15.0),
        "LKR" to Pair("Rupia de Sri Lanka", 320.0),
        "INR" to Pair("Rupia india", 90.5),
        "IDR" to Pair("Rupia indonesia", 17300.0),
        "MUR" to Pair("Rupia mauriciana", 50.0),
        "NPR" to Pair("Rupia nepalí", 145.0),
        "PKR" to Pair("Rupia paquistaní", 302.0),
        "PEN" to Pair("Sol peruano", 4.05),
        "KGS" to Pair("Som kirguís", 94.0),
        "UZS" to Pair("Som uzbeko", 13800.0),
        "BDT" to Pair("Taka bangladesí", 130.0),
        "KZT" to Pair("Tenge kazajo", 540.0),
        "MNT" to Pair("Tögrög mongol", 3700.0),
        "KRW" to Pair("Won coreano", 1480.0),
        "PLN" to Pair("Zloty polaco", 4.3),
    )
    rates.map { (code, info) ->
        UnitOption(code, info.first, { it / info.second }, { it * info.second })
    }
}

@Composable
fun ConverterScreen(
    title: String,
    units: List<UnitOption>,
    initialFrom: Int,
    initialTo: Int,
    initialValue: String,
    note: String? = null,
    allowSign: Boolean = false,
    extraUnit: UnitOption? = null,
    rateNote: Boolean = false,
    onBack: () -> Unit
) {
    var fromIndex by remember { mutableIntStateOf(initialFrom) }
    var toIndex by remember { mutableIntStateOf(initialTo) }
    var source by remember { mutableIntStateOf(0) }
    var fromRaw by remember { mutableStateOf(initialValue) }
    var toRaw by remember {
        mutableStateOf(
            CalcFormat.number(
                units[initialTo].fromBase(
                    units[initialFrom].toBase(CalcFormat.parseInput(initialValue) ?: 0.0)
                ),
                grouping = false
            )
        )
    }
    var dialog by remember { mutableStateOf<Int?>(null) }
    var extraIndex by remember {
        mutableIntStateOf(extraUnit?.let { candidate -> units.indexOf(candidate) } ?: 0)
    }

    fun convertFrom() {
        val value = CalcFormat.parseInput(fromRaw) ?: 0.0
        val result = units[toIndex].fromBase(units[fromIndex].toBase(value))
        toRaw = CalcFormat.number(result, grouping = false)
    }

    fun convertTo() {
        val value = CalcFormat.parseInput(toRaw) ?: 0.0
        val result = units[fromIndex].fromBase(units[toIndex].toBase(value))
        fromRaw = CalcFormat.number(result, grouping = false)
    }

    fun applyKey(key: String) {
        if (source == 0) {
            when (key) {
                "AC" -> fromRaw = "0"
                "⌫" -> fromRaw = if (fromRaw.length <= 1) "0" else fromRaw.dropLast(1)
                "±" -> fromRaw = if (fromRaw.startsWith("-")) fromRaw.drop(1) else "-$fromRaw"
                "," -> if (!fromRaw.contains(",")) fromRaw += ","
                else -> fromRaw = if (fromRaw == "0") key else fromRaw + key
            }
            convertFrom()
        } else {
            when (key) {
                "AC" -> toRaw = "0"
                "⌫" -> toRaw = if (toRaw.length <= 1) "0" else toRaw.dropLast(1)
                "±" -> toRaw = if (toRaw.startsWith("-")) toRaw.drop(1) else "-$toRaw"
                "," -> if (!toRaw.contains(",")) toRaw += ","
                else -> toRaw = if (toRaw == "0") key else toRaw + key
            }
            convertTo()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        DetailTopBar(title = title, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(34.dp))
            UnitField(
                symbol = units[fromIndex].symbol,
                unitName = units[fromIndex].name,
                value = CalcFormat.formatInput(fromRaw).ifEmpty { "0" },
                active = source == 0,
                onUnitClick = { dialog = 0 },
                onValueClick = { source = 0 }
            )
            Spacer(Modifier.height(52.dp))
            UnitField(
                symbol = units[toIndex].symbol,
                unitName = units[toIndex].name,
                value = CalcFormat.formatInput(toRaw).ifEmpty { "0" },
                active = source == 1,
                onUnitClick = { dialog = 1 },
                onValueClick = { source = 1 }
            )
            if (extraUnit != null) {
                val baseValue = if (source == 0) {
                    units[fromIndex].toBase(CalcFormat.parseInput(fromRaw) ?: 0.0)
                } else {
                    units[toIndex].toBase(CalcFormat.parseInput(toRaw) ?: 0.0)
                }
                Spacer(Modifier.height(52.dp))
                UnitField(
                    symbol = units[extraIndex].symbol,
                    unitName = units[extraIndex].name,
                    value = CalcFormat.formatInput(
                        CalcFormat.number(units[extraIndex].fromBase(baseValue), grouping = false)
                    ).ifEmpty { "0" },
                    active = false,
                    onUnitClick = { dialog = 2 },
                    onValueClick = {}
                )
            }
            if (rateNote) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Tipos de cambio proporcionados por Webull (${
                        java.text.SimpleDateFormat("d 'de' MMMM 'de' yyyy", java.util.Locale("es", "ES"))
                            .format(java.util.Date())
                    })",
                    color = CalcColors.TextMuted,
                    fontSize = 9.sp,
                    lineHeight = 12.sp
                )
            }
            note?.let {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = it,
                    color = CalcColors.TextMuted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                )
            }
            Spacer(Modifier.weight(1f))
            HorizontalDivider(color = CalcColors.Divider)
        }
        val actions = buildList {
            add(PadAction(label = "AC") { applyKey("AC") })
            add(PadAction(icon = Icons.Outlined.Backspace, label = "Borrar") { applyKey("⌫") })
            if (allowSign) {
                add(PadAction(label = "±") { applyKey("±") })
            }
        }
        ToolKeypad(
            actions = actions,
            allowComma = true,
            plainActions = allowSign,
            actionRowSlots = if (allowSign) 4 else 0,
            onKey = { applyKey(it) }
        )
    }

    dialog?.let { which ->
        SelectionDialog(
            title = "Seleccionar unidad",
            options = units.map { "${it.symbol} · ${it.name}" },
            onDismiss = { dialog = null },
            onSelect = { index ->
                if (which == 0) {
                    val value = CalcFormat.parseInput(fromRaw) ?: 0.0
                    val base = units[fromIndex].toBase(value)
                    fromIndex = index
                    fromRaw = CalcFormat.number(units[index].fromBase(base), grouping = false)
                    if (fromIndex == toIndex) {
                        toIndex = (0 until units.size).firstOrNull { it != fromIndex } ?: toIndex
                    }
                    convertFrom()
                } else if (which == 1) {
                    val value = CalcFormat.parseInput(toRaw) ?: 0.0
                    val base = units[toIndex].toBase(value)
                    toIndex = index
                    toRaw = CalcFormat.number(units[index].fromBase(base), grouping = false)
                    if (toIndex == fromIndex) {
                        fromIndex = (0 until units.size).firstOrNull { it != toIndex } ?: fromIndex
                    }
                    convertFrom()
                } else {
                    extraIndex = index
                }
                dialog = null
            }
        )
    }
}

@Composable
fun UnitField(
    symbol: String,
    unitName: String,
    value: String,
    active: Boolean,
    onUnitClick: () -> Unit,
    onValueClick: () -> Unit,
    showArrow: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onUnitClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = symbol,
                color = CalcColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )
            if (showArrow) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = CalcColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Column(
            modifier = Modifier.clickable(onClick = onValueClick),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = value,
                color = if (active) CalcColors.Accent else CalcColors.TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1
            )
            Text(
                text = unitName,
                color = CalcColors.TextMuted,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

private val numeralUnits = listOf("DEC" to 10, "BIN" to 2, "OCT" to 8, "HEX" to 16)

@Composable
fun NumeralScreen(onBack: () -> Unit) {
    var fromIndex by remember { mutableIntStateOf(0) }
    var toIndex by remember { mutableIntStateOf(1) }
    var source by remember { mutableIntStateOf(0) }
    var fromRaw by remember { mutableStateOf("1") }
    var toRaw by remember { mutableStateOf("1") }
    var dialog by remember { mutableStateOf<Int?>(null) }

    fun convert(): String {
        val raw = if (source == 0) fromRaw else toRaw
        val fromRadix = if (source == 0) numeralUnits[fromIndex].second else numeralUnits[toIndex].second
        val toRadix = if (source == 0) numeralUnits[toIndex].second else numeralUnits[fromIndex].second
        if (raw.isBlank()) return "0"
        return try {
            BigInteger(raw, fromRadix).toString(toRadix).uppercase()
        } catch (_: Exception) {
            "0"
        }
    }

    fun refresh() {
        if (source == 0) toRaw = convert() else fromRaw = convert()
    }

    val activeRadix = numeralUnits[if (source == 0) fromIndex else toIndex].second

    fun key(key: String) {
        when (key) {
            "AC" -> {
                if (source == 0) fromRaw = "0" else toRaw = "0"
            }
            "⌫" -> {
                if (source == 0) {
                    fromRaw = if (fromRaw.length <= 1) "0" else fromRaw.dropLast(1)
                } else {
                    toRaw = if (toRaw.length <= 1) "0" else toRaw.dropLast(1)
                }
            }
            else -> {
                if (key == ",") return
                val digit = Character.digit(key[0], activeRadix)
                if (digit < 0 || digit >= activeRadix) return
                if (source == 0) {
                    fromRaw = if (fromRaw == "0") key else fromRaw + key
                } else {
                    toRaw = if (toRaw == "0") key else toRaw + key
                }
            }
        }
        refresh()
    }

    Column(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        DetailTopBar(title = "Sistema numeral", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(34.dp))
            UnitField(
                symbol = numeralUnits[fromIndex].first,
                unitName = "Base ${numeralUnits[fromIndex].second}",
                value = fromRaw.ifEmpty { "0" },
                active = source == 0,
                onUnitClick = { dialog = 0 },
                onValueClick = { source = 0 }
            )
            Spacer(Modifier.height(52.dp))
            UnitField(
                symbol = numeralUnits[toIndex].first,
                unitName = "Base ${numeralUnits[toIndex].second}",
                value = toRaw.ifEmpty { "0" },
                active = source == 1,
                onUnitClick = { dialog = 1 },
                onValueClick = { source = 1 }
            )
            Spacer(Modifier.weight(1f))
            HorizontalDivider(color = CalcColors.Divider)
        }
        NumeralKeypad(
            hexEnabled = activeRadix == 16,
            onKey = ::key
        )
    }

    dialog?.let { which ->
        SelectionDialog(
            title = "Sistema numeral",
            options = numeralUnits.map { "${it.first} · Base ${it.second}" },
            onDismiss = { dialog = null },
            onSelect = { index ->
                if (which == 0) {
                    val value = try {
                        BigInteger(fromRaw, numeralUnits[fromIndex].second)
                    } catch (_: Exception) { BigInteger.ZERO }
                    fromIndex = index
                    fromRaw = value.toString(numeralUnits[index].second).uppercase()
                    if (fromIndex == toIndex) {
                        toIndex = (0 until numeralUnits.size).firstOrNull { it != fromIndex } ?: toIndex
                    }
                    source = 0
                } else {
                    val value = try {
                        BigInteger(toRaw, numeralUnits[toIndex].second)
                    } catch (_: Exception) { BigInteger.ZERO }
                    toIndex = index
                    toRaw = value.toString(numeralUnits[index].second).uppercase()
                    if (toIndex == fromIndex) {
                        fromIndex = (0 until numeralUnits.size).firstOrNull { it != toIndex } ?: fromIndex
                    }
                    source = 1
                }
                refresh()
                dialog = null
            }
        )
    }
}

@Composable
private fun NumeralKeypad(hexEnabled: Boolean, onKey: (String) -> Unit) {
    val rows = listOf(
        listOf("AC", "⌫", ""),
        listOf("7", "8", "9"),
        listOf("4", "5", "6"),
        listOf("1", "2", "3"),
        listOf("", "0", ",")
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .padding(horizontal = 8.dp)
    ) {
        if (hexEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("A", "B", "C", "D", "E", "F").forEach { letter ->
                    KeypadTextKey(
                        text = letter,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        fontSize = 18,
                        onClick = { onKey(letter) }
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            rows.forEach { row ->
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    row.forEach { key ->
                        if (key.isBlank()) {
                            Spacer(Modifier.weight(1f).fillMaxHeight())
                        } else {
                            when (key) {
                                "⌫" -> Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable { onKey("⌫") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.Backspace,
                                        contentDescription = "Borrar",
                                        tint = CalcColors.Accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                else -> KeypadTextKey(
                                    text = key,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    color = if (key == "AC") CalcColors.Accent else CalcColors.TextPrimary,
                                    fontSize = if (key == "AC") 19 else 24,
                                    onClick = { onKey(key) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscountScreen(onBack: () -> Unit) {
    var priceRaw by remember { mutableStateOf("100") }
    var discountRaw by remember { mutableStateOf("10") }
    var source by remember { mutableIntStateOf(0) }

    val price = CalcFormat.parseInput(priceRaw) ?: 0.0
    val discount = CalcFormat.parseInput(discountRaw) ?: 0.0
    val finalPrice = price * (1.0 - discount / 100.0)

    fun key(key: String) {
        val raw = if (source == 0) priceRaw else discountRaw
        val updated = when (key) {
            "AC" -> "0"
            "⌫" -> if (raw.length <= 1) "0" else raw.dropLast(1)
            "," -> if (raw.contains(",")) raw else raw + ","
            else -> if (raw == "0") key else raw + key
        }
        if (source == 0) priceRaw = updated else discountRaw = updated
    }

    Column(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        DetailTopBar(title = "Descuento", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(34.dp))
            LabelValueRow(
                label = "Precio original",
                value = CalcFormat.formatInput(priceRaw).ifEmpty { "0" },
                active = source == 0,
                onClick = { source = 0 }
            )
            Spacer(Modifier.height(52.dp))
            LabelValueRow(
                label = "Descuento (% de descuento)",
                value = CalcFormat.formatInput(discountRaw).ifEmpty { "0" },
                active = source == 1,
                onClick = { source = 1 }
            )
            Spacer(Modifier.height(52.dp))
            LabelValueRow(
                label = "Precio final",
                value = CalcFormat.number(finalPrice),
                active = false,
                onClick = {}
            )
            Spacer(Modifier.weight(1f))
            HorizontalDivider(color = CalcColors.Divider)
        }
        ToolKeypad(
            actions = listOf(
                PadAction(label = "AC") { key("AC") },
                PadAction(icon = Icons.Outlined.Backspace, label = "Borrar") { key("⌫") }
            ),
            onKey = ::key
        )
    }
}

@Composable
fun LabelValueRow(
    label: String,
    value: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = CalcColors.TextPrimary,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = if (active) CalcColors.Accent else CalcColors.TextPrimary,
            fontSize = 22.sp,
            maxLines = 1
        )
    }
}

@Composable
fun BmiScreen(onBack: () -> Unit) {
    var weightRaw by remember { mutableStateOf("60") }
    var heightRaw by remember { mutableStateOf("170") }
    var source by remember { mutableIntStateOf(0) }
    var bmi by remember { mutableStateOf<Double?>(null) }

    fun key(key: String) {
        val raw = if (source == 0) weightRaw else heightRaw
        val updated = when (key) {
            "AC" -> "0"
            "⌫" -> if (raw.length <= 1) "0" else raw.dropLast(1)
            "," -> if (raw.contains(",")) raw else raw + ","
            else -> if (raw == "0") key else raw + key
        }
        if (source == 0) weightRaw = updated else heightRaw = updated
        bmi = null
    }

    Column(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        DetailTopBar(title = "IMC", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(34.dp))
            UnitField(
                symbol = "Peso",
                unitName = "Kilogramos",
                value = CalcFormat.formatInput(weightRaw).ifEmpty { "0" },
                active = source == 0,
                onUnitClick = { source = 0 },
                onValueClick = { source = 0 },
                showArrow = false
            )
            Spacer(Modifier.height(52.dp))
            UnitField(
                symbol = "Altura",
                unitName = "Centímetros",
                value = CalcFormat.formatInput(heightRaw).ifEmpty { "0" },
                active = source == 1,
                onUnitClick = { source = 1 },
                onValueClick = { source = 1 },
                showArrow = false
            )
            Spacer(Modifier.height(18.dp))
            bmi?.let { value ->
                val category = when {
                    value < 18.5 -> "Bajo peso"
                    value < 25.0 -> "Peso normal"
                    value < 30.0 -> "Sobrepeso"
                    else -> "Obesidad"
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CalcColors.Card)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Tu IMC", color = CalcColors.TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        CalcFormat.number(value),
                        color = CalcColors.Accent,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Light
                    )
                    Text(category, color = CalcColors.TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Rango saludable: 18,5 – 24,9",
                        color = CalcColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            HorizontalDivider(color = CalcColors.Divider)
        }
        ToolKeypad(
            actions = listOf(
                PadAction(label = "AC") { key("AC") },
                PadAction(icon = Icons.Outlined.Backspace, label = "Borrar") { key("⌫") },
                PadAction(label = "GO") {
                    val weight = CalcFormat.parseInput(weightRaw) ?: 0.0
                    val height = (CalcFormat.parseInput(heightRaw) ?: 0.0) / 100.0
                    if (height > 0) bmi = weight / (height * height)
                }
            ),
            onKey = ::key
        )
    }
}
