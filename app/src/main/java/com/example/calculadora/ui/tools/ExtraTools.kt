package com.example.calculadora.ui.tools

import android.app.DatePickerDialog
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.calc.CalcFormat
import com.example.calculadora.ui.AttributionFooter
import com.example.calculadora.ui.DetailTopBar
import com.example.calculadora.ui.PrimaryButton
import com.example.calculadora.ui.theme.CalcColors
import com.example.calculadora.ui.theme.LocalCalcPalette
import java.util.Calendar
import java.util.Locale
import kotlin.math.pow

private val spanish = Locale("es", "ES")
private val shortMonths = listOf(
    "ene", "feb", "mar", "abr", "may", "jun",
    "jul", "ago", "sep", "oct", "nov", "dic"
)
private val longMonths = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
)
private val weekDays = listOf(
    "domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado"
)

private fun Calendar.startOfDay(): Calendar = (clone() as Calendar).apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}

private fun shortDate(calendar: Calendar): String =
    String.format(
        Locale.ROOT,
        "%02d %s %d",
        calendar.get(Calendar.DAY_OF_MONTH),
        shortMonths[calendar.get(Calendar.MONTH)],
        calendar.get(Calendar.YEAR)
    )

private fun longDate(calendar: Calendar): String =
    "${weekDays[calendar.get(Calendar.DAY_OF_WEEK) - 1]}, " +
        "${calendar.get(Calendar.DAY_OF_MONTH)} de ${longMonths[calendar.get(Calendar.MONTH)]} de ${calendar.get(Calendar.YEAR)}"

private fun daysInMonth(year: Int, month: Int): Int {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

private data class DateSpan(val years: Int, val months: Int, val days: Int)

private fun spanBetween(from: Calendar, to: Calendar): DateSpan {
    var years = to.get(Calendar.YEAR) - from.get(Calendar.YEAR)
    var months = to.get(Calendar.MONTH) - from.get(Calendar.MONTH)
    var days = to.get(Calendar.DAY_OF_MONTH) - from.get(Calendar.DAY_OF_MONTH)
    if (days < 0) {
        months--
        val previousMonth = (to.get(Calendar.MONTH) + 11) % 12
        val year = if (to.get(Calendar.MONTH) == 0) to.get(Calendar.YEAR) - 1 else to.get(Calendar.YEAR)
        days += daysInMonth(year, previousMonth)
    }
    if (months < 0) {
        years--
        months += 12
    }
    return DateSpan(years, months, days)
}

private fun epochDay(calendar: Calendar): Long {
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val adjustedYear = if (month <= 2) year - 1 else year
    val era = (if (adjustedYear >= 0) adjustedYear else adjustedYear - 399) / 400
    val yearOfEra = adjustedYear - era * 400
    val dayOfYear = (153 * (if (month > 2) month - 3 else month + 9) + 2) / 5 + day - 1
    val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
    return era * 146097L + dayOfEra - 719468L
}

internal fun totalDaysBetween(from: Calendar, to: Calendar): Long =
    epochDay(to) - epochDay(from)

@Composable
private fun DateField(
    label: String,
    value: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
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
            color = if (highlighted) CalcColors.Accent else CalcColors.TextPrimary,
            fontSize = 15.sp
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            Icons.Outlined.KeyboardArrowDown,
            contentDescription = null,
            tint = CalcColors.TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun CardContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CalcColors.Card)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        content()
    }
}

@Composable
fun AgeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val today = remember { Calendar.getInstance().startOfDay() }
    val birth = remember {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, 2010)
            set(Calendar.MONTH, Calendar.AUGUST)
            set(Calendar.DAY_OF_MONTH, 16)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    var birthDate by remember { mutableStateOf(birth) }
    var todayDate by remember { mutableStateOf(today) }

    fun pickDate(current: Calendar, onPicked: (Calendar) -> Unit) {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                onPicked((current.clone() as Calendar).apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                })
            },
            current.get(Calendar.YEAR),
            current.get(Calendar.MONTH),
            current.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val age = spanBetween(birthDate, todayDate)
    val days = totalDaysBetween(birthDate, todayDate).coerceAtLeast(0)
    val totalMonths = age.years * 12 + age.months
    val weeks = days / 7
    val hours = days * 24
    val minutes = hours * 60

    val nextBirthday = (todayDate.clone() as Calendar).apply {
        set(Calendar.MONTH, birthDate.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, birthDate.get(Calendar.DAY_OF_MONTH))
        if (get(Calendar.MONTH) < todayDate.get(Calendar.MONTH) ||
            (get(Calendar.MONTH) == todayDate.get(Calendar.MONTH) &&
                get(Calendar.DAY_OF_MONTH) < todayDate.get(Calendar.DAY_OF_MONTH))
        ) {
            add(Calendar.YEAR, 1)
        }
    }
    val untilBirthday = spanBetween(todayDate, nextBirthday)
    val birthdayEvent = (nextBirthday.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val palette = LocalCalcPalette.current
    val shareColors = ShareCardColors(
        background = palette.background.toArgb(),
        card = palette.card.toArgb(),
        accent = palette.accent.toArgb(),
        textPrimary = palette.textPrimary.toArgb(),
        textSecondary = palette.textSecondary.toArgb(),
        textMuted = palette.textMuted.toArgb(),
        divider = palette.divider.toArgb(),
        onAccent = palette.onAccent.toArgb()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalcColors.Background)
    ) {
        DetailTopBar(title = "Edad", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
            DateField("Fecha de nacimiento", shortDate(birthDate)) {
                pickDate(birthDate) { birthDate = it }
            }
            HorizontalDivider(color = CalcColors.Divider)
            DateField("Hoy", shortDate(todayDate)) {
                pickDate(todayDate) { todayDate = it }
            }
            Spacer(Modifier.height(14.dp))

            CardContainer(modifier = Modifier.height(172.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Edad",
                            color = CalcColors.TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(20.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "${age.years}",
                                color = CalcColors.Accent,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Light
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "años",
                                color = CalcColors.TextPrimary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "${age.months} meses  |  ${age.days} días",
                            color = CalcColors.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(132.dp)
                            .background(CalcColors.Divider)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text("Próximo cumpleaños", color = CalcColors.Accent, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(CalcColors.Accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Cake,
                                contentDescription = null,
                                tint = CalcColors.Accent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            weekDays[nextBirthday.get(Calendar.DAY_OF_WEEK) - 1],
                            color = CalcColors.TextPrimary,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${untilBirthday.months} meses  |  ${untilBirthday.days} días",
                            color = CalcColors.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = CalcColors.Divider)
            Spacer(Modifier.height(10.dp))
            Text(
                "Resumen",
                color = CalcColors.Accent,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            SummaryRow(
                labels = listOf("Años", "Meses", "Semanas"),
                values = listOf("${age.years}", "$totalMonths", "$weeks")
            )
            Spacer(Modifier.height(12.dp))
            SummaryRow(
                labels = listOf("Días", "Horas", "Minutos"),
                values = listOf("$days", "$hours", "$minutes")
            )
            Spacer(Modifier.height(16.dp))
            AttributionFooter()
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(CalcColors.Accent)
                        .clickable {
                            val intent = Intent(Intent.ACTION_INSERT).apply {
                                type = "vnd.android.cursor.item/event"
                                putExtra("beginTime", birthdayEvent.timeInMillis)
                                putExtra("allDay", true)
                                putExtra("title", "Cumpleaños")
                            }
                            runCatching { context.startActivity(intent) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Añadir a calendario", color = CalcColors.OnAccent, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(CalcColors.Accent)
                        .clickable {
                            shareAgeImage(
                                context = context,
                                colors = shareColors,
                                ageYears = age.years,
                                ageMonths = age.months,
                                ageDays = age.days,
                                nextWeekday = weekDays[nextBirthday.get(Calendar.DAY_OF_WEEK) - 1],
                                untilMonths = untilBirthday.months,
                                untilDays = untilBirthday.days,
                                totalYears = age.years,
                                totalMonths = totalMonths,
                                weeks = weeks,
                                days = days,
                                hours = hours,
                                minutes = minutes
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Compartir", color = CalcColors.OnAccent, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SummaryRow(labels: List<String>, values: List<String>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        labels.forEachIndexed { index, label ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(label, color = CalcColors.TextSecondary, fontSize = 11.sp)
                Spacer(Modifier.height(2.dp))
                Text(values[index], color = CalcColors.TextPrimary, fontSize = 15.sp)
            }
            if (index != labels.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(40.dp)
                        .background(CalcColors.Divider)
                )
            }
        }
    }
}

@Composable
fun DateDiffScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val today = remember { Calendar.getInstance().startOfDay() }
    var fromDate by remember { mutableStateOf(today) }
    var toDate by remember { mutableStateOf(today) }
    val span = spanBetween(fromDate, toDate)

    fun pickDate(current: Calendar, onPicked: (Calendar) -> Unit) {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                onPicked((current.clone() as Calendar).apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                })
            },
            current.get(Calendar.YEAR),
            current.get(Calendar.MONTH),
            current.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val palette = LocalCalcPalette.current
    val shareColors = ShareCardColors(
        background = palette.background.toArgb(),
        card = palette.card.toArgb(),
        accent = palette.accent.toArgb(),
        textPrimary = palette.textPrimary.toArgb(),
        textSecondary = palette.textSecondary.toArgb(),
        textMuted = palette.textMuted.toArgb(),
        divider = palette.divider.toArgb(),
        onAccent = palette.onAccent.toArgb()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalcColors.Background)
    ) {
        DetailTopBar(title = "Fecha", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
            DateField("Desde", shortDate(fromDate), highlighted = true) {
                pickDate(fromDate) { fromDate = it }
            }
            HorizontalDivider(color = CalcColors.Divider)
            DateField("A", shortDate(toDate)) {
                pickDate(toDate) { toDate = it }
            }
            Spacer(Modifier.height(16.dp))
            CardContainer {
                Text(
                    "Diferencia",
                    color = CalcColors.Accent,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = CalcColors.Divider)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        "Años" to span.years,
                        "Meses" to span.months,
                        "Días" to span.days
                    ).forEach { (label, value) ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(label, color = CalcColors.TextSecondary, fontSize = 11.sp)
                            Text("$value", color = CalcColors.TextPrimary, fontSize = 16.sp)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = CalcColors.Divider)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Desde", color = CalcColors.Accent, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(shortDate(fromDate), color = CalcColors.TextPrimary, fontSize = 12.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("A", color = CalcColors.TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(shortDate(toDate), color = CalcColors.TextPrimary, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                longDate(fromDate) + "  →  " + longDate(toDate),
                color = CalcColors.TextMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            AttributionFooter()
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton("Compartir") {
                shareDateImage(
                    context = context,
                    colors = shareColors,
                    years = span.years,
                    months = span.months,
                    days = span.days,
                    fromDate = shortDate(fromDate),
                    toDate = shortDate(toDate),
                    longFrom = longDate(fromDate),
                    longTo = longDate(toDate)
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FormField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, color = CalcColors.TextPrimary, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = { input ->
                val cleaned = input.replace('.', ',')
                val allowed = cleaned.filter { it.isDigit() || it == ',' }
                if (allowed.count { it == ',' } <= 1) onValueChange(allowed)
            },
            singleLine = true,
            textStyle = TextStyle(
                color = CalcColors.Accent,
                fontSize = 16.sp
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            decorationBox = { inner ->
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(placeholder, color = CalcColors.TextMuted, fontSize = 16.sp)
                        }
                        inner()
                    }
                    HorizontalDivider(color = CalcColors.Divider)
                }
            }
        )
    }
}

@Composable
private fun DurationRow(years: Int, months: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Duración", color = CalcColors.TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(
            "$years ${if (years == 1) "año" else "años"} y $months ${if (months > 1) "meses" else "mes"}",
            color = CalcColors.Accent,
            fontSize = 14.sp
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            Icons.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = CalcColors.TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun DurationDialog(
    title: String,
    initialYears: Int,
    initialMonths: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var years by remember { mutableIntStateOf(initialYears) }
    var months by remember { mutableIntStateOf(initialMonths) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CalcColors.MenuBackground,
        title = { Text(title, color = CalcColors.TextPrimary, fontSize = 17.sp) },
        text = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WheelPicker(
                    label = "Años",
                    values = 0..99,
                    selected = years,
                    modifier = Modifier.weight(1f)
                ) { years = it.coerceIn(0, 99) }
                WheelPicker(
                    label = "Meses",
                    values = 0..11,
                    selected = months,
                    modifier = Modifier.weight(1f)
                ) { months = it.coerceIn(0, 11) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(years, months) }) {
                Text("Aceptar", color = CalcColors.Accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = CalcColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun WheelPicker(
    label: String,
    values: IntRange,
    selected: Int,
    modifier: Modifier = Modifier,
    onSelected: (Int) -> Unit
) {
    val count = values.count()
    val loops = 101
    val itemHeight = 44.dp
    val initialIndex = (loops / 2) * count + (selected - values.first)
    val state = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val fling = rememberSnapFlingBehavior(lazyListState = state)

    val centerIndex by remember(state) {
        derivedStateOf {
            val info = state.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2f
            info.visibleItemsInfo
                .minByOrNull { kotlin.math.abs(it.offset + it.size / 2f - center) }
                ?.index ?: state.firstVisibleItemIndex
        }
    }

    LaunchedEffect(Unit) {
        state.scrollToItem(initialIndex)
        val info = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == initialIndex }
        if (info != null) {
            val center = (state.layoutInfo.viewportStartOffset + state.layoutInfo.viewportEndOffset) / 2f
            state.scrollBy(info.offset + info.size / 2f - center)
        }
    }

    LaunchedEffect(state.isScrollInProgress, centerIndex) {
        if (!state.isScrollInProgress) {
            val value = values.first + ((centerIndex % count) + count) % count
            if (value != selected) onSelected(value)
        }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = CalcColors.TextSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * 3),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CalcColors.KeyDark)
            )
            LazyColumn(
                state = state,
                flingBehavior = fling,
                contentPadding = PaddingValues(vertical = itemHeight),
                modifier = Modifier.fillMaxSize()
            ) {
                items(count * loops) { index ->
                    val value = values.first + (index % count)
                    val centered = index == centerIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$value",
                            color = if (centered) CalcColors.Accent else CalcColors.TextPrimary,
                            fontSize = 22.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultCard(rows: List<Pair<String, String>>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CalcColors.Card)
            .padding(16.dp)
    ) {
        rows.forEachIndexed { index, (label, value) ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = CalcColors.TextSecondary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text(value, color = CalcColors.TextPrimary, fontSize = 15.sp)
            }
            if (index != rows.lastIndex) {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun InvestmentScreen(onBack: () -> Unit) {
    var periodic by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var years by remember { mutableIntStateOf(3) }
    var months by remember { mutableIntStateOf(0) }
    var showDuration by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalcColors.Background)
            .imePadding()
    ) {
        DetailTopBar(title = "Inversión", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                ModeOption("Una vez", !periodic) { periodic = false; result = null }
                ModeOption("Periódico", periodic) { periodic = true; result = null }
            }
            Spacer(Modifier.height(20.dp))
            FormField("Inversión total", "Introducir cantidad", amount) {
                amount = it
                result = null
            }
            Spacer(Modifier.height(16.dp))
            FormField("Interés (porcentaje)", "Introducir tasa anual", rate) {
                rate = it
                result = null
            }
            Spacer(Modifier.height(6.dp))
            DurationRow(years, months) { showDuration = true }
            HorizontalDivider(color = CalcColors.Divider)
            result?.let { (total, earned) ->
                Spacer(Modifier.height(16.dp))
                ResultCard(
                    listOf(
                        "Total final" to CalcFormat.number(total),
                        "Interés ganado" to CalcFormat.number(earned)
                    )
                )
            }
            Spacer(Modifier.height(16.dp))
            }
            PrimaryButton("Calcular") {
                val principal = amount.replace(',', '.').toDoubleOrNull() ?: 0.0
                val annual = (rate.replace(',', '.').toDoubleOrNull() ?: 0.0) / 100.0
                val totalMonths = years * 12 + months
                val monthlyRate = annual / 12.0
                val initial = if (periodic) 0.0 else principal
                var value = initial
                for (i in 0 until totalMonths) {
                    value = value * (1.0 + monthlyRate) + if (periodic) principal else 0.0
                }
                if (totalMonths == 0) value = if (periodic) 0.0 else principal
                val invested = if (periodic) principal * totalMonths else principal
                result = value to (value - invested)
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDuration) {
        DurationDialog(
            title = "Duración",
            initialYears = years,
            initialMonths = months,
            onDismiss = { showDuration = false },
            onConfirm = { y, m -> years = y; months = m; showDuration = false; result = null }
        )
    }
}

@Composable
private fun ModeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(CircleShape)
                .background(if (selected) CalcColors.Accent else CalcColors.KeyDark),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(CalcColors.Background)
                )
            }
        }
        Spacer(Modifier.width(7.dp))
        Text(
            label,
            color = if (selected) CalcColors.Accent else CalcColors.TextSecondary,
            fontSize = 14.sp
        )
    }
}

@Composable
fun LoanScreen(onBack: () -> Unit) {
    var capital by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var years by remember { mutableIntStateOf(12) }
    var months by remember { mutableIntStateOf(0) }
    var showDuration by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Triple<Double, Double, Double>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalcColors.Background)
            .imePadding()
    ) {
        DetailTopBar(title = "Préstamo", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
            Spacer(Modifier.height(12.dp))
            FormField("Capital", "Introducir cantidad", capital) {
                capital = it
                result = null
            }
            Spacer(Modifier.height(16.dp))
            FormField("Interés (porcentaje)", "Introducir tasa anual", rate) {
                rate = it
                result = null
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDuration = true }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Duración del préstamo",
                    color = CalcColors.TextPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "$years ${if (years == 1) "año" else "años"} y $months ${if (months > 1) "meses" else "mes"}",
                    color = CalcColors.Accent,
                    fontSize = 14.sp
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = CalcColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            HorizontalDivider(color = CalcColors.Divider)
            result?.let { (payment, total, interest) ->
                Spacer(Modifier.height(16.dp))
                ResultCard(
                    listOf(
                        "Pago mensual" to CalcFormat.number(payment),
                        "Total a pagar" to CalcFormat.number(total),
                        "Interés total" to CalcFormat.number(interest)
                    )
                )
            }
            Spacer(Modifier.height(16.dp))
            }
            PrimaryButton("Calcular") {
                val principal = capital.replace(',', '.').toDoubleOrNull() ?: 0.0
                val annual = (rate.replace(',', '.').toDoubleOrNull() ?: 0.0) / 100.0
                val n = years * 12 + months
                if (n > 0) {
                    val monthlyRate = annual / 12.0
                    val payment = if (monthlyRate == 0.0) {
                        principal / n
                    } else {
                        principal * monthlyRate / (1.0 - (1.0 + monthlyRate).pow(-n))
                    }
                    val total = payment * n
                    result = Triple(payment, total, total - principal)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDuration) {
        DurationDialog(
            title = "Duración del préstamo",
            initialYears = years,
            initialMonths = months,
            onDismiss = { showDuration = false },
            onConfirm = { y, m -> years = y; months = m; showDuration = false; result = null }
        )
    }
}
