package com.example.calculadora.ui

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.ui.theme.CalcColors

enum class RootTab { CALCULATOR, TOOLS, SETTINGS }

@Composable
fun RootTopBar(
    active: RootTab,
    showExtras: Boolean = false,
    leadingIcon: ImageVector = Icons.Outlined.ContentCopy,
    onLeading: () -> Unit = {},
    onCalculator: () -> Unit,
    onTools: () -> Unit,
    onSettings: () -> Unit,
    moreMenu: (@Composable (dismiss: () -> Unit) -> Unit)? = null
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (showExtras) {
            TopBarIcon(leadingIcon, false, onLeading)
        } else {
            Spacer(Modifier.width(46.dp))
        }
        TopBarIcon(Icons.Outlined.Menu, active == RootTab.CALCULATOR, onCalculator)
        TopBarIcon(Icons.Outlined.GridView, active == RootTab.TOOLS, onTools)
        TopBarIcon(Icons.Outlined.Settings, active == RootTab.SETTINGS, onSettings)
        if (moreMenu != null) {
            Box {
                TopBarIcon(Icons.Outlined.MoreVert, false) { menuOpen = true }
                androidx.compose.material3.DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = CalcColors.MenuBackground
                ) {
                    moreMenu { menuOpen = false }
                }
            }
        } else {
            Spacer(Modifier.width(46.dp))
        }
    }
}

@Composable
private fun TopBarIcon(icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(46.dp)
            .fillMaxHeight()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .size(29.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CalcColors.Accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = CalcColors.OnAccent, modifier = Modifier.size(19.dp))
            }
        } else {
            Icon(icon, contentDescription = null, tint = CalcColors.Icon, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun DetailTopBar(
    title: String,
    onBack: () -> Unit,
    actionIcon: ImageVector? = null,
    actionDescription: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = title,
            color = CalcColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 64.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Atrás",
                    tint = CalcColors.TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            if (actionIcon != null && onAction != null) {
                IconButton(onClick = onAction) {
                    Icon(
                        actionIcon,
                        contentDescription = actionDescription,
                        tint = CalcColors.TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }
        }
    }
}

@Composable
fun HistoryPill(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(CalcColors.PillBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Undo,
            contentDescription = null,
            tint = CalcColors.TextPrimary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text("Historial", color = CalcColors.TextPrimary, fontSize = 12.sp)
    }
}

data class PadAction(
    val label: String? = null,
    val icon: ImageVector? = null,
    val tint: Color? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

@Composable
fun ToolKeypad(
    modifier: Modifier = Modifier,
    actions: List<PadAction>,
    allowComma: Boolean = true,
    enabledDigits: (String) -> Boolean = { true },
    plainActions: Boolean = false,
    actionRowSlots: Int = 0,
    onKey: (String) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .height(396.dp)
    ) {
        Column(modifier = Modifier.weight(3f).fillMaxHeight()) {
            val rows = listOf(
                listOf("7", "8", "9"),
                listOf("4", "5", "6"),
                listOf("1", "2", "3"),
                listOf("", "0", ",")
            )
            rows.forEach { row ->
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    row.forEach { key ->
                        if (key.isBlank()) {
                            Spacer(Modifier.weight(1f).fillMaxHeight())
                        } else {
                            KeypadTextKey(
                                text = key,
                                enabled = if (key == ",") allowComma else enabledDigits(key),
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onClick = { onKey(key) }
                            )
                        }
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 6.dp, top = 6.dp, bottom = 6.dp)
        ) {
            if (actionRowSlots > 0) {
                actions.forEach { action ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clickable(enabled = action.enabled, onClick = action.onClick),
                        contentAlignment = Alignment.Center
                    ) {
                        PadActionContent(action)
                    }
                }
                repeat((actionRowSlots - actions.size).coerceAtLeast(0)) {
                    Spacer(Modifier.weight(1f))
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxHeight().padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(42.dp)
                ) {
                    actions.forEach { action ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (plainActions) Color.Transparent else CalcColors.KeyDark)
                                .clickable(enabled = action.enabled, onClick = action.onClick),
                            contentAlignment = Alignment.Center
                        ) {
                            PadActionContent(action)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PadActionContent(action: PadAction) {
    if (action.icon != null) {
        Icon(
            action.icon,
            contentDescription = action.label,
            tint = if (action.enabled) (action.tint ?: CalcColors.Accent) else CalcColors.TextMuted,
            modifier = Modifier.size(26.dp)
        )
    } else {
        Text(
            text = action.label.orEmpty(),
            color = if (action.enabled) (action.tint ?: CalcColors.Accent) else CalcColors.TextMuted,
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun KeypadTextKey(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = CalcColors.TextPrimary,
    fontSize: Int = 24,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) color else CalcColors.TextMuted,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
fun SelectionDialog(
    title: String,
    options: List<String>,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CalcColors.MenuBackground,
        titleContentColor = CalcColors.TextPrimary,
        textContentColor = CalcColors.TextSecondary,
        title = { Text(title, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                options.forEachIndexed { index, option ->
                    TextButton(
                        onClick = { onSelect(index) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            option,
                            color = CalcColors.TextPrimary,
                            fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }
                    if (index != options.lastIndex) {
                        HorizontalDivider(color = CalcColors.Divider)
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CalcColors.Accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = CalcColors.OnAccent, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CalcColors.KeyDark)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = CalcColors.Accent, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AttributionFooter(modifier: Modifier = Modifier) {
    Text(
        text = "Desarrollado por IvanRubert",
        color = CalcColors.TextMuted,
        fontSize = 10.sp,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    )
}

@Composable
fun ToolGridTile(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = CalcColors.TextPrimary,
            modifier = Modifier.size(27.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            color = CalcColors.TextPrimary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 14.sp
        )
    }
}

@Composable
fun KeypadBackspaceAction(onClick: () -> Unit) = PadAction(
    icon = Icons.Outlined.Backspace,
    label = "Borrar",
    onClick = onClick
)
