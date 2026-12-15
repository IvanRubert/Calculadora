package com.example.calculadora

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.example.calculadora.data.HistoryStore
import com.example.calculadora.data.SettingsStore
import com.example.calculadora.ui.CalculatorScreen
import com.example.calculadora.ui.CalculatorState
import com.example.calculadora.ui.HistoryScreen
import com.example.calculadora.ui.MenuScreen
import com.example.calculadora.ui.SettingsScreen
import com.example.calculadora.ui.ToolId
import com.example.calculadora.ui.RootTab
import com.example.calculadora.ui.theme.CalculadoraTheme
import com.example.calculadora.ui.theme.CalcColors
import com.example.calculadora.ui.tools.AgeScreen
import com.example.calculadora.ui.tools.BmiScreen
import com.example.calculadora.ui.tools.ConverterScreen
import com.example.calculadora.ui.tools.DateDiffScreen
import com.example.calculadora.ui.tools.DiscountScreen
import com.example.calculadora.ui.tools.InvestmentScreen
import com.example.calculadora.ui.tools.LoanScreen
import com.example.calculadora.ui.tools.NumeralScreen
import com.example.calculadora.ui.tools.areaUnits
import com.example.calculadora.ui.tools.currencyUnits
import com.example.calculadora.ui.tools.dataUnits
import com.example.calculadora.ui.tools.lengthUnits
import com.example.calculadora.ui.tools.massUnits
import com.example.calculadora.ui.tools.speedUnits
import com.example.calculadora.ui.tools.temperatureUnits
import com.example.calculadora.ui.tools.timeUnits
import com.example.calculadora.ui.tools.volumeUnits

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val activity = context as Activity
            val darkTheme = isSystemInDarkTheme()
            val settings = remember { SettingsStore(context) }
            val background = if (darkTheme) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            LaunchedEffect(darkTheme) {
                val window = activity.window
                window.statusBarColor = background
                window.navigationBarColor = background
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
            CalculadoraTheme(accent = Color(settings.accentArgb), darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = CalcColors.Background) {
                    CalculadoraApp(settings)
                }
            }
        }
    }
}

private sealed interface Detail {
    data object History : Detail
    data class Tool(val id: ToolId) : Detail
}

@Composable
private fun CalculadoraApp(settings: SettingsStore) {
    val context = LocalContext.current
    val history = remember { HistoryStore(context) }
    val calculator = remember { CalculatorState(history, settings) }

    var rootName by rememberSaveable { mutableStateOf(RootTab.CALCULATOR.name) }
    var detailType by rememberSaveable { mutableStateOf<String?>(null) }
    var detailToolName by rememberSaveable { mutableStateOf<String?>(null) }

    val root = runCatching { RootTab.valueOf(rootName) }.getOrDefault(RootTab.CALCULATOR)
    val detail: Detail? = when (detailType) {
        "history" -> Detail.History
        "tool" -> detailToolName?.let { name ->
            runCatching { Detail.Tool(ToolId.valueOf(name)) }.getOrNull()
        }
        else -> null
    }

    fun setRoot(tab: RootTab) {
        rootName = tab.name
    }

    fun clearDetail() {
        detailType = null
        detailToolName = null
    }

    fun openTool(tool: ToolId) {
        detailType = "tool"
        detailToolName = tool.name
    }

    BackHandler(enabled = detail != null) { clearDetail() }
    BackHandler(enabled = detail == null && root != RootTab.CALCULATOR) { setRoot(RootTab.CALCULATOR) }

    when (val current = detail) {
        Detail.History -> HistoryScreen(
            history = history,
            onBack = { clearDetail() },
            onOpenEntry = { expression, result ->
                calculator.recall(expression, result)
                clearDetail()
                setRoot(RootTab.CALCULATOR)
            }
        )

        is Detail.Tool -> ToolHost(
            id = current.id,
            onBack = { clearDetail() }
        )

        null -> when (root) {
            RootTab.CALCULATOR -> CalculatorScreen(
                state = calculator,
                onOpenTools = { setRoot(RootTab.TOOLS) },
                onOpenSettings = { setRoot(RootTab.SETTINGS) },
                onOpenHistory = { detailType = "history"; detailToolName = null }
            )

            RootTab.TOOLS -> MenuScreen(
                active = root,
                onCalculator = { setRoot(RootTab.CALCULATOR) },
                onTools = { setRoot(RootTab.TOOLS) },
                onSettings = { setRoot(RootTab.SETTINGS) },
                onTool = { openTool(it) }
            )

            RootTab.SETTINGS -> SettingsScreen(
                settings = settings,
                onCalculator = { setRoot(RootTab.CALCULATOR) },
                onTools = { setRoot(RootTab.TOOLS) },
                onSettings = { setRoot(RootTab.SETTINGS) }
            )
        }
    }
}

@Composable
private fun ToolHost(id: ToolId, onBack: () -> Unit) {
    val modifier = Modifier.fillMaxSize().background(CalcColors.Background)
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        when (id) {
            ToolId.AGE -> AgeScreen(onBack)
            ToolId.AREA -> ConverterScreen(
                title = "Área",
                units = areaUnits,
                initialFrom = 0,
                initialTo = 1,
                initialValue = "1",
                onBack = onBack
            )

            ToolId.BMI -> BmiScreen(onBack)
            ToolId.DATA -> ConverterScreen(
                title = "Datos",
                units = dataUnits,
                initialFrom = 2,
                initialTo = 1,
                initialValue = "1",
                onBack = onBack
            )

            ToolId.DATE_DIFF -> DateDiffScreen(onBack)
            ToolId.DISCOUNT -> DiscountScreen(onBack)
            ToolId.LENGTH -> ConverterScreen(
                title = "Longitud",
                units = lengthUnits,
                initialFrom = 0,
                initialTo = 1,
                initialValue = "1",
                onBack = onBack
            )

            ToolId.MASS -> ConverterScreen(
                title = "Masa",
                units = massUnits,
                initialFrom = 0,
                initialTo = 1,
                initialValue = "1",
                onBack = onBack
            )

            ToolId.NUMERAL -> NumeralScreen(onBack)
            ToolId.SPEED -> ConverterScreen(
                title = "Velocidad",
                units = speedUnits,
                initialFrom = 1,
                initialTo = 0,
                initialValue = "1",
                onBack = onBack
            )

            ToolId.TEMPERATURE -> ConverterScreen(
                title = "Temperatura",
                units = temperatureUnits,
                initialFrom = 0,
                initialTo = 1,
                initialValue = "1",
                allowSign = true,
                onBack = onBack
            )

            ToolId.TIME -> ConverterScreen(
                title = "Tiempo",
                units = timeUnits,
                initialFrom = 2,
                initialTo = 0,
                initialValue = "1",
                onBack = onBack
            )

            ToolId.VOLUME -> ConverterScreen(
                title = "Volumen",
                units = volumeUnits,
                initialFrom = 0,
                initialTo = 1,
                initialValue = "1",
                onBack = onBack
            )

            ToolId.CURRENCY -> ConverterScreen(
                title = "Divisa",
                units = currencyUnits,
                initialFrom = 0,
                initialTo = 1,
                initialValue = "1",
                extraUnit = currencyUnits[0],
                rateNote = true,
                onBack = onBack
            )

            ToolId.INVESTMENT -> InvestmentScreen(onBack)
            ToolId.LOAN -> LoanScreen(onBack)
        }
    }
}
