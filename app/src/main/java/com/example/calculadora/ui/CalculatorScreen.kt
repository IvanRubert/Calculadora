package com.example.calculadora.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.calc.CalcFormat
import com.example.calculadora.data.HistoryStore
import com.example.calculadora.data.SettingsStore
import com.example.calculadora.ui.theme.CalcColors

class CalculatorState(
    private val history: HistoryStore,
    private val settings: SettingsStore
) {

    var scientific by mutableStateOf(settings.scientific)
        private set
    var degrees by mutableStateOf(true)
    var second by mutableStateOf(false)

    var expression by mutableStateOf("")
    var liveResult by mutableStateOf<String?>(null)
    var evaluatedResult by mutableStateOf<String?>(null)
    var tape by mutableStateOf<List<String>>(emptyList())
    var error by mutableStateOf<String?>(null)

    private var lastExpression = ""
    private var lastResult = ""

    val hasHistory: Boolean get() = history.entries.isNotEmpty()

    private val binaryOperators = setOf('+', '−', '×', '÷', '^')

    private fun refreshPreview() {
        error = null
        liveResult = if (expression.isBlank() || evaluatedResult != null) {
            null
        } else {
            CalcFormat.evaluate(expression, degrees)?.let { CalcFormat.number(it) }
        }
    }

    private fun endsWithOperator(): Boolean =
        expression.isNotEmpty() && expression.last() in binaryOperators

    private fun currentNumberHasComma(): Boolean {
        val tail = expression.takeLastWhile { it.isDigit() || it == ',' }
        return tail.contains(',')
    }

    private fun appendRaw(token: String) {
        expression += token
        refreshPreview()
    }

    fun input(token: String) {
        error = null
        if (token == "AC" || token == "C") {
            clear()
            return
        }
        if (token == "⌫") {
            backspace()
            return
        }
        if (token == "=") {
            equals()
            return
        }
        if (token == "±") {
            toggleSign()
            return
        }

        val operator = token.length == 1 && token[0] in binaryOperators
        if (evaluatedResult != null) {
            if (operator) {
                tape = tape + "= ${evaluatedResult!!}"
                expression = lastResult + token
                evaluatedResult = null
                liveResult = null
                refreshPreview()
            } else if (token == "1/x") {
                tape = emptyList()
                expression = "1/($lastResult)"
                evaluatedResult = null
                refreshPreview()
            } else if (token == "x²") {
                tape = emptyList()
                expression = "$lastResult²"
                evaluatedResult = null
                refreshPreview()
            } else if (token == "%" || token == "!") {
                tape = emptyList()
                expression = "$lastResult$token"
                evaluatedResult = null
                refreshPreview()
            } else {
                tape = emptyList()
                expression = token
                evaluatedResult = null
                refreshPreview()
            }
            return
        }

        when (token) {
            "," -> {
                if (!currentNumberHasComma()) {
                    if (expression.isEmpty() || expression.last() in "+−×÷^(") appendRaw("0,")
                    else appendRaw(",")
                }
            }
            "%", "!", "²" -> {
                if (expression.isNotEmpty() && expression.last().let { it.isDigit() || it == ')' || it == 'π' || it == 'e' || it == '%' || it == '!' || it == '²' }) {
                    appendRaw(token)
                }
            }
            ")" -> {
                val open = expression.count { it == '(' }
                val close = expression.count { it == ')' }
                if (open > close) appendRaw(")")
            }
            "1/x" -> {
                if (expression.isBlank()) expression = "1/(0)"
                else expression = "1/($expression)"
                evaluatedResult = null
                refreshPreview()
            }
            "sin(", "cos(", "tan(", "asin(", "acos(", "atan(", "lg(", "ln(", "√(", "exp(" -> {
                val function = when (token) {
                    "lg(" -> "log("
                    else -> token
                }
                if (expression.isNotEmpty() && shouldMultiplyBeforeFunction()) expression += "×"
                appendRaw(function)
            }
            "10^(" -> {
                if (expression.isNotEmpty() && shouldMultiplyBeforeFunction()) expression += "×"
                appendRaw("10^(")
            }
            "x²" -> {
                if (expression.isNotEmpty()) appendRaw("²")
            }
            else -> {
                if (token.length == 1 && token[0] in binaryOperators) {
                    if (expression.isBlank()) {
                        if (token == "−") appendRaw("−")
                    } else if (endsWithOperator()) {
                        expression = expression.dropLast(1) + token
                        refreshPreview()
                    } else {
                        appendRaw(token)
                    }
                } else if (token.length == 1 && token[0].isLetter() && token != "e" && token != "π") {
                    appendRaw(token)
                } else {
                    if (expression == "0") expression = ""
                    if (token == "π" || token == "e") {
                        if (expression.isNotEmpty() && shouldMultiplyBeforeFunction()) expression += "×"
                    }
                    appendRaw(token)
                }
            }
        }
    }

    private fun shouldMultiplyBeforeFunction(): Boolean {
        val last = expression.lastOrNull() ?: return false
        return last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '²' || last == '%'
    }

    private fun toggleSign() {
        if (evaluatedResult != null) {
            val raw = evaluatedResult!!.replace(".", "")
            expression = if (raw.startsWith("-")) raw.drop(1) else "−$raw"
            evaluatedResult = null
            tape = emptyList()
            refreshPreview()
            return
        }
        if (expression.isBlank()) {
            expression = "−"
            return
        }
        expression = if (expression.startsWith("−")) expression.drop(1) else "−$expression"
        refreshPreview()
    }

    fun backspace() {
        error = null
        if (evaluatedResult != null) {
            expression = evaluatedResult!!.replace(".", "").dropLast(1)
            evaluatedResult = null
            tape = emptyList()
            refreshPreview()
            return
        }
        if (expression.isNotEmpty()) {
            expression = expression.dropLast(1)
            refreshPreview()
        }
    }

    fun clearCurrent() {
        expression = ""
        liveResult = null
        evaluatedResult = null
        error = null
    }

    fun clearAll() {
        clearCurrent()
        tape = emptyList()
        lastExpression = ""
        lastResult = ""
    }

    fun clearLabel(): String =
        if (expression.isNotBlank() || evaluatedResult != null || error != null) "C" else "AC"

    fun clear() {
        if (clearLabel() == "C") clearCurrent() else clearAll()
    }

    fun equals() {
        if (expression.isBlank()) return
        val value = CalcFormat.evaluate(expression, degrees)
        if (value == null) {
            error = "Expresión no válida"
            liveResult = null
            return
        }
        val result = CalcFormat.number(value)
        lastExpression = expression
        lastResult = result
        history.add(expression, result)
        tape = tape + expression
        evaluatedResult = result
        expression = ""
        liveResult = null
        error = null
    }

    fun updateScientific(value: Boolean) {
        scientific = value
        settings.persistScientific(value)
    }

    fun toggleScientific() {
        updateScientific(!scientific)
    }

    fun toggleDegrees() {
        degrees = !degrees
        refreshPreview()
    }

    fun toggleSecond() {
        second = !second
    }

    fun currentResultForCopy(): String =
        evaluatedResult ?: liveResult ?: expression.ifBlank { "0" }

    fun recall(entryExpression: String, entryResult: String) {
        lastExpression = entryExpression
        lastResult = entryResult
        tape = emptyList()
        expression = entryExpression
        evaluatedResult = null
        liveResult = null
        error = null
        refreshPreview()
    }
}

@Composable
fun CalculatorScreen(
    state: CalculatorState,
    onOpenTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        val landscape = maxWidth > maxHeight
        Column(modifier = Modifier.fillMaxSize()) {
            RootTopBar(
                active = RootTab.CALCULATOR,
                showExtras = false,
                onCalculator = {},
                onTools = onOpenTools,
                onSettings = onOpenSettings,
                moreMenu = { dismiss ->
                    DropdownMenuItem(
                        text = { Text("Historial", color = CalcColors.TextPrimary) },
                        onClick = { dismiss(); onOpenHistory() }
                    )
                }
            )
            if (landscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    DisplayArea(
                        state = state,
                        onOpenHistory = onOpenHistory,
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                    ) {
                        CalculatorKeypad(
                            state = state,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                DisplayArea(
                    state = state,
                    onOpenHistory = onOpenHistory,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                CalculatorKeypad(
                    state = state,
                    modifier = if (state.scientific) {
                        Modifier.fillMaxWidth().height(423.dp)
                    } else {
                        Modifier.fillMaxWidth().height(372.dp)
                    }
                )
            }
        }
    }
}

@Composable
private fun CalculatorKeypad(state: CalculatorState, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = state.scientific,
        transitionSpec = {
            if (targetState) {
                (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith
                    (fadeOut() + scaleOut(targetScale = 1.04f))
            } else {
                (fadeIn() + scaleIn(initialScale = 1.04f)) togetherWith
                    (fadeOut() + scaleOut(targetScale = 0.96f))
            }
        },
        label = "calculator-mode",
        modifier = modifier
    ) { scientific ->
        if (scientific) {
            ScientificKeypad(state = state, modifier = Modifier.fillMaxSize())
        } else {
            BasicKeypad(state = state, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun DisplayArea(
    state: CalculatorState,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.End
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (state.hasHistory && state.expression.isBlank() &&
                state.evaluatedResult == null && state.tape.isEmpty()
            ) {
                HistoryPill(onClick = onOpenHistory)
            }
        }
        Spacer(Modifier.weight(1f))
        state.tape.forEach { line ->
            Text(
                text = line,
                color = CalcColors.TextSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
        }
        if (state.tape.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
        }
        if (state.evaluatedResult != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "=",
                    color = CalcColors.TextSecondary,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(bottom = 6.dp, end = 8.dp)
                )
                Text(
                    text = state.evaluatedResult!!,
                    color = CalcColors.TextPrimary,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else if (state.expression.isNotEmpty()) {
            Text(
                text = state.expression,
                color = CalcColors.TextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            state.liveResult?.let { result ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "= $result",
                    color = CalcColors.TextSecondary,
                    fontSize = 21.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Text(
                text = "0",
                color = CalcColors.TextPrimary,
                fontSize = 44.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
        state.error?.let { message ->
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                color = CalcColors.Error,
                fontSize = 13.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = CalcColors.Divider, thickness = 1.dp)
    }
}

@Composable
private fun BasicKeypad(state: CalculatorState, modifier: Modifier = Modifier) {
    val clear = state.clearLabel()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        BasicRow(
            keys = listOf(clear, "⌫", "%", "÷"),
            state = state
        )
        BasicRow(keys = listOf("7", "8", "9", "×"), state = state)
        BasicRow(keys = listOf("4", "5", "6", "−"), state = state)
        BasicRow(keys = listOf("1", "2", "3", "+"), state = state)
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { state.updateScientific(true) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.CompareArrows,
                    contentDescription = "Calculadora científica",
                    tint = CalcColors.Accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            BasicKey("0", state, Modifier.weight(1f).fillMaxHeight())
            BasicKey(",", state, Modifier.weight(1f).fillMaxHeight())
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(CalcColors.Accent)
                        .clickable { state.input("=") },
                    contentAlignment = Alignment.Center
                ) {
                    Text("=", color = CalcColors.OnAccent, fontSize = 30.sp, fontWeight = FontWeight.Light)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.BasicRow(keys: List<String>, state: CalculatorState) {
    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
        keys.forEach { key ->
            when (key) {
                "⌫" -> Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { state.input("⌫") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Backspace,
                        contentDescription = "Borrar",
                        tint = CalcColors.Accent,
                        modifier = Modifier.size(25.dp)
                    )
                }
                else -> BasicKey(key, state, Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun BasicKey(key: String, state: CalculatorState, modifier: Modifier = Modifier) {
    val accent = key in listOf("AC", "C", "%", "÷", "×", "−", "+")
    KeypadTextKey(
        text = key,
        color = if (accent) CalcColors.Accent else CalcColors.TextPrimary,
        fontSize = if (accent) 26 else 25,
        modifier = modifier,
        onClick = { state.input(key) }
    )
}

@Composable
private fun ScientificKeypad(state: CalculatorState, modifier: Modifier = Modifier) {
    val secondary = state.second
    val clear = state.clearLabel()
    val sinLabel = if (secondary) "sin⁻¹" else "sin"
    val cosLabel = if (secondary) "cos⁻¹" else "cos"
    val tanLabel = if (secondary) "tan⁻¹" else "tan"
    val logLabel = if (secondary) "10ˣ" else "lg"
    val lnLabel = if (secondary) "eˣ" else "ln"
    val sqrtLabel = if (secondary) "x²" else "√x"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        SciRow(
            state,
            listOf(
                SciKey("2nd", accent = secondary) { state.toggleSecond() },
                SciKey(if (state.degrees) "deg" else "rad", accent = !state.degrees) { state.toggleDegrees() },
                SciKey(sinLabel) { state.input(if (secondary) "asin(" else "sin(") },
                SciKey(cosLabel) { state.input(if (secondary) "acos(" else "cos(") },
                SciKey(tanLabel) { state.input(if (secondary) "atan(" else "tan(") }
            )
        )
        SciRow(
            state,
            listOf(
                SciKey("xʸ") { state.input("^") },
                SciKey(logLabel) { state.input(if (secondary) "10^(" else "lg(") },
                SciKey(lnLabel) { state.input(if (secondary) "exp(" else "ln(") },
                SciKey("(") { state.input("(") },
                SciKey(")") { state.input(")") }
            )
        )
        SciRow(
            state,
            listOf(
                SciKey(sqrtLabel) { state.input(if (secondary) "x²" else "√(") },
                SciKey(clear, accent = true) { state.input(clear) },
                SciKey("\u232B", icon = Icons.Outlined.Backspace, accent = true) { state.input("⌫") },
                SciKey("%", accent = true) { state.input("%") },
                SciKey("÷", accent = true) { state.input("÷") }
            )
        )
        SciRow(
            state,
            listOf(
                SciKey("x!") { state.input("!") },
                SciKey("7") { state.input("7") },
                SciKey("8") { state.input("8") },
                SciKey("9") { state.input("9") },
                SciKey("×", accent = true) { state.input("×") }
            )
        )
        SciRow(
            state,
            listOf(
                SciKey("¹∕ₓ") { state.input("1/x") },
                SciKey("4") { state.input("4") },
                SciKey("5") { state.input("5") },
                SciKey("6") { state.input("6") },
                SciKey("−", accent = true) { state.input("−") }
            )
        )
        SciRow(
            state,
            listOf(
                SciKey("π") { state.input("π") },
                SciKey("1") { state.input("1") },
                SciKey("2") { state.input("2") },
                SciKey("3") { state.input("3") },
                SciKey("+", accent = true) { state.input("+") }
            )
        )
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { state.updateScientific(false) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.CompareArrows,
                    contentDescription = "Modo básico",
                    tint = CalcColors.Accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            SciKeyView(SciKey("e") { state.input("e") }, state, Modifier.weight(1f).fillMaxHeight())
            SciKeyView(SciKey("0") { state.input("0") }, state, Modifier.weight(1f).fillMaxHeight())
            SciKeyView(SciKey(",") { state.input(",") }, state, Modifier.weight(1f).fillMaxHeight())
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CalcColors.Accent)
                        .clickable { state.input("=") },
                    contentAlignment = Alignment.Center
                ) {
                    Text("=", color = CalcColors.OnAccent, fontSize = 26.sp, fontWeight = FontWeight.Light)
                }
            }
        }
    }
}

private class SciKey(
    val label: String,
    val accent: Boolean = false,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val onClick: () -> Unit
)

@Composable
private fun ColumnScope.SciRow(state: CalculatorState, keys: List<SciKey>) {
    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
        keys.forEach { key ->
            SciKeyView(key, state, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun SciKeyView(key: SciKey, state: CalculatorState, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clickable(onClick = key.onClick),
        contentAlignment = Alignment.Center
    ) {
        if (key.icon != null) {
            Icon(
                key.icon,
                contentDescription = key.label,
                tint = if (key.accent) CalcColors.Accent else CalcColors.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(
                text = key.label,
                color = if (key.accent) CalcColors.Accent else CalcColors.TextPrimary,
                fontSize = if (key.label.length <= 2) 19.sp else 15.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}
