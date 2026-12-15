package com.example.calculadora.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.data.DownloadedUpdate
import com.example.calculadora.data.HistoryStore
import com.example.calculadora.data.UpdateInfo
import com.example.calculadora.data.UpdateResult
import com.example.calculadora.data.checkForUpdate
import com.example.calculadora.data.currentVersionName
import com.example.calculadora.data.downloadUpdate
import com.example.calculadora.ui.theme.CalcColors
import kotlinx.coroutines.launch

enum class ToolId(val title: String) {
    AGE("Edad"),
    AREA("Área"),
    BMI("IMC"),
    DATA("Datos"),
    DATE_DIFF("Fecha"),
    DISCOUNT("Descuento"),
    LENGTH("Longitud"),
    MASS("Masa"),
    NUMERAL("Sistema numeral"),
    SPEED("Velocidad"),
    TEMPERATURE("Temperatura"),
    TIME("Tiempo"),
    VOLUME("Volumen"),
    CURRENCY("Divisa"),
    INVESTMENT("Inversión"),
    LOAN("Préstamo")
}

fun toolIcon(id: ToolId): ImageVector = when (id) {
    ToolId.AGE -> Icons.Outlined.Cake
    ToolId.AREA -> Icons.Outlined.SquareFoot
    ToolId.BMI -> Icons.Outlined.MonitorWeight
    ToolId.DATA -> Icons.Outlined.Storage
    ToolId.DATE_DIFF -> Icons.Outlined.CalendarMonth
    ToolId.DISCOUNT -> Icons.Outlined.Percent
    ToolId.LENGTH -> Icons.Outlined.Straighten
    ToolId.MASS -> Icons.Outlined.Scale
    ToolId.NUMERAL -> Icons.Outlined.Numbers
    ToolId.SPEED -> Icons.Outlined.Speed
    ToolId.TEMPERATURE -> Icons.Outlined.Thermostat
    ToolId.TIME -> Icons.Outlined.Schedule
    ToolId.VOLUME -> Icons.Outlined.ViewInAr
    ToolId.CURRENCY -> Icons.Outlined.CurrencyExchange
    ToolId.INVESTMENT -> Icons.Outlined.TrendingUp
    ToolId.LOAN -> Icons.Outlined.Payments
}

private data class ToolCategory(val title: String, val items: List<ToolId>)

private val toolCategories = listOf(
    ToolCategory("Conversores", listOf(ToolId.CURRENCY, ToolId.LENGTH, ToolId.MASS, ToolId.AREA, ToolId.VOLUME, ToolId.TEMPERATURE, ToolId.SPEED, ToolId.TIME, ToolId.DATA, ToolId.NUMERAL)),
    ToolCategory("Fechas", listOf(ToolId.AGE, ToolId.DATE_DIFF)),
    ToolCategory("Finanzas", listOf(ToolId.DISCOUNT, ToolId.INVESTMENT, ToolId.LOAN)),
    ToolCategory("Salud", listOf(ToolId.BMI))
)

@Composable
fun MenuScreen(
    active: RootTab,
    onCalculator: () -> Unit,
    onTools: () -> Unit,
    onSettings: () -> Unit,
    onTool: (ToolId) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        RootTopBar(
            active = active,
            showExtras = false,
            onCalculator = onCalculator,
            onTools = onTools,
            onSettings = onSettings
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val columns = if (maxWidth >= 340.dp) 3 else 2
            Column(modifier = Modifier.fillMaxWidth()) {
                toolCategories.forEach { category ->
                    Text(
                        text = category.title,
                        color = CalcColors.Accent,
                        fontSize = 13.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                    )
                    category.items.chunked(columns).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            rowItems.forEach { tool ->
                                Box(modifier = Modifier.weight(1f)) {
                                    ToolGridTile(
                                        icon = toolIcon(tool),
                                        label = tool.title,
                                        onClick = { onTool(tool) }
                                    )
                                }
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

private val accentOptions = listOf(
    "Azul" to 0xFF4C8DFFL,
    "Naranja" to 0xFFF26735L,
    "Verde" to 0xFF39B56AL,
    "Turquesa" to 0xFF22B8B8L,
    "Violeta" to 0xFF9B6BFFL,
    "Rosa" to 0xFFF25C9AL,
    "Amarillo" to 0xFFE0A52BL,
    "Rojo" to 0xFFE05252L
)

private enum class ChangeKind(val label: String, val color: Long) {
    FIX("Correcciones", 0xFFE0A52BL),
    NEW("Novedades", 0xFF39B56AL)
}

private data class ChangeEntry(val kind: ChangeKind, val text: String)
private data class VersionChangelog(val version: String, val entries: List<ChangeEntry>)

private val changelog = listOf(
    VersionChangelog(
        version = "1.1",
        entries = listOf(
            ChangeEntry(
                ChangeKind.FIX,
                "En TOOLS, la cuadrícula pasa a 2 columnas cuando no caben 3 y se ajusta al ancho de la pantalla."
            ),
            ChangeEntry(
                ChangeKind.FIX,
                "La calculadora se adapta al modo horizontal para verse completa."
            ),
            ChangeEntry(
                ChangeKind.FIX,
                "Al girar la pantalla se mantiene la sección actual."
            ),
            ChangeEntry(
                ChangeKind.NEW,
                "Registro de cambios en la pantalla de Ajustes."
            )
        )
    ),
    VersionChangelog(
        version = "1.0",
        entries = listOf(
            ChangeEntry(
                ChangeKind.NEW,
                "Versión inicial de la calculadora."
            )
        )
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: com.example.calculadora.data.SettingsStore,
    onCalculator: () -> Unit,
    onTools: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentVersion = remember(context) { currentVersionName(context) }
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var showChangelog by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateResult?>(null) }
    var downloadedUpdate by remember { mutableStateOf<DownloadedUpdate?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun startDownload(info: UpdateInfo) {
        updateResult = null
        if (info.apkUrl == null) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.releaseUrl)))
            }.onFailure {
                errorMessage = "No se pudo abrir la página de la release."
            }
            return
        }
        downloading = true
        scope.launch {
            val result = runCatching { downloadUpdate(context, info) }
            downloading = false
            result.onSuccess { downloadedUpdate = it }
                .onFailure {
                    errorMessage = "No se pudo descargar la actualización: ${it.message.orEmpty()}"
                }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        RootTopBar(
            active = RootTab.SETTINGS,
            showExtras = false,
            onCalculator = onCalculator,
            onTools = onTools,
            onSettings = onSettings
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(18.dp))
            Text(
                "Ajustes",
                color = CalcColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
            )
            Spacer(Modifier.height(26.dp))
            Text("Color de la aplicación", color = CalcColors.TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                accentOptions.forEach { (name, argb) ->
                    val isSelected = settings.accentArgb == argb
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(argb))
                            .clickable { settings.setAccent(argb) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Outlined.Check,
                                contentDescription = name,
                                tint = if (Color(argb).luminance() > 0.55f) Color(0xFF1A1A1A) else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            HorizontalDivider(color = CalcColors.Divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showChangelog = true }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Registro de cambios",
                        color = CalcColors.TextPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "Novedades y correcciones por versión",
                        color = CalcColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
                Text(
                    "v$currentVersion",
                    color = CalcColors.Accent,
                    fontSize = 12.sp
                )
            }
            HorizontalDivider(color = CalcColors.Divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !checking && !downloading) {
                        checking = true
                        scope.launch {
                            updateResult = checkForUpdate(context)
                            checking = false
                        }
                    }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Buscar actualizaciones",
                        color = CalcColors.TextPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        when {
                            downloading -> "Descargando actualización…"
                            checking -> "Comprobando…"
                            else -> "Versión $currentVersion · GitHub IvanRubert"
                        },
                        color = CalcColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
                Icon(
                    Icons.Outlined.SystemUpdateAlt,
                    contentDescription = "Buscar actualizaciones",
                    tint = if (checking || downloading) CalcColors.TextMuted else CalcColors.Accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            HorizontalDivider(color = CalcColors.Divider)
            Spacer(Modifier.height(32.dp))
            AttributionFooter()
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showChangelog) {
        AlertDialog(
            onDismissRequest = { showChangelog = false },
            containerColor = CalcColors.MenuBackground,
            title = {
                Text("Registro de cambios", color = CalcColors.TextPrimary, fontSize = 17.sp)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    changelog.forEachIndexed { index, release ->
                        Text(
                            text = "Versión ${release.version}",
                            color = CalcColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        release.entries.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    color = Color(entry.kind.color).copy(alpha = 0.18f),
                                    contentColor = Color(entry.kind.color),
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = entry.kind.label,
                                        fontSize = 10.sp,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = entry.text,
                                    color = CalcColors.TextSecondary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (index != changelog.lastIndex) {
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = CalcColors.Divider)
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangelog = false }) {
                    Text("Cerrar", color = CalcColors.Accent)
                }
            }
        )
    }

    when (val result = updateResult) {
        is UpdateResult.Available -> AlertDialog(
            onDismissRequest = { updateResult = null },
            containerColor = CalcColors.MenuBackground,
            title = {
                Text(
                    "Actualización disponible",
                    color = CalcColors.TextPrimary,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    "Hay una versión ${result.info.version} disponible y tienes la $currentVersion. ¿Quieres descargarla? Después tendrás que instalarla manualmente.",
                    color = CalcColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { startDownload(result.info) }) {
                    Text("Descargar", color = CalcColors.Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { updateResult = null }) {
                    Text("Ahora no", color = CalcColors.TextSecondary)
                }
            }
        )

        is UpdateResult.UpToDate -> AlertDialog(
            onDismissRequest = { updateResult = null },
            containerColor = CalcColors.MenuBackground,
            title = {
                Text("Sin actualizaciones", color = CalcColors.TextPrimary, fontSize = 17.sp)
            },
            text = {
                Text(
                    "Ya tienes la última versión disponible ($currentVersion).",
                    color = CalcColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { updateResult = null }) {
                    Text("Vale", color = CalcColors.Accent)
                }
            }
        )

        is UpdateResult.Failed -> AlertDialog(
            onDismissRequest = { updateResult = null },
            containerColor = CalcColors.MenuBackground,
            title = {
                Text("No se pudo comprobar", color = CalcColors.TextPrimary, fontSize = 17.sp)
            },
            text = {
                Text(
                    result.message,
                    color = CalcColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { updateResult = null }) {
                    Text("Vale", color = CalcColors.Accent)
                }
            }
        )

        null -> Unit
    }

    downloadedUpdate?.let { downloaded ->
        AlertDialog(
            onDismissRequest = { downloadedUpdate = null },
            containerColor = CalcColors.MenuBackground,
            title = {
                Text("APK descargado", color = CalcColors.TextPrimary, fontSize = 17.sp)
            },
            text = {
                Text(
                    "Se ha descargado ${downloaded.fileName} en:\n\n${downloaded.location}\n\n" +
                        "La instalación es manual: abre la app Archivos o Descargas, " +
                        "entra en esa carpeta y toca el APK. Si Android lo pide, permite " +
                        "instalar apps desconocidas para la app Archivos.",
                    color = CalcColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { downloadedUpdate = null }) {
                    Text("Entendido", color = CalcColors.Accent)
                }
            }
        )
    }

    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            containerColor = CalcColors.MenuBackground,
            title = {
                Text("Error de actualización", color = CalcColors.TextPrimary, fontSize = 17.sp)
            },
            text = {
                Text(message, color = CalcColors.TextSecondary, fontSize = 13.sp)
            },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) {
                    Text("Vale", color = CalcColors.Accent)
                }
            }
        )
    }
}

@Composable
fun HistoryScreen(
    history: HistoryStore,
    onBack: () -> Unit,
    onOpenEntry: (String, String) -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(CalcColors.Background)) {
        DetailTopBar(
            title = "Historial",
            onBack = onBack,
            actionIcon = Icons.Outlined.Delete,
            actionDescription = "Borrar historial",
            onAction = { if (history.entries.isNotEmpty()) confirmClear = true }
        )
        if (history.entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.History,
                        contentDescription = null,
                        tint = CalcColors.TextMuted,
                        modifier = Modifier.height(34.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("No hay cálculos todavía", color = CalcColors.TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(history.entries) { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenEntry(entry.expression, entry.result) }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = entry.expression,
                            color = CalcColors.TextPrimary,
                            fontSize = 13.sp,
                            maxLines = 2,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "=${entry.result}",
                            color = CalcColors.TextPrimary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = CalcColors.MenuBackground,
            title = { Text("Borrar historial", color = CalcColors.TextPrimary) },
            text = { Text("¿Quieres eliminar todos los cálculos?", color = CalcColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = { history.clear(); confirmClear = false }) {
                    Text("Borrar", color = CalcColors.Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Cancelar", color = CalcColors.TextSecondary)
                }
            }
        )
    }
}
