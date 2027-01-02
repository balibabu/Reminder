package com.reminders.app.ui.reminder

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.reminders.app.data.Repeat
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.NumberStepper
import com.reminders.app.ui.components.PillButton
import com.reminders.app.ui.components.SelectorIcon
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

@Composable
fun RepeatCustomDialog(
    initial: Pair<String, Int>?,
    onDismiss: () -> Unit,
    onConfirm: (unit: String, interval: Int) -> Unit,
) {
    val colors = AppTheme.colors
    var unit by rememberSaveable { mutableStateOf(initial?.first ?: Repeat.WEEKLY) }
    var interval by rememberSaveable { mutableStateOf(initial?.second ?: 1) }
    var unitMenu by remember { mutableStateOf(false) }
    val unitLabel = Repeat.units.firstOrNull { it.first == unit }?.second ?: "Week"
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val appear = remember { Animatable(0f) }
        LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = 500f)) }
        Column(
            Modifier
                .padding(24.dp)
                .graphicsLayer {
                    val scale = 0.9f + 0.1f * appear.value
                    scaleX = scale
                    scaleY = scale
                    alpha = appear.value.coerceIn(0f, 1f)
                }
                .clip(RoundedCornerShape(24.dp))
                .background(colors.sheetCard)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Custom Repeat", style = AppType.title3, color = colors.textPrimary)
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                NumberStepper(interval, onChange = { interval = it })
                Spacer(Modifier.width(12.dp))
                Box {
                    Row(
                        Modifier
                            .height(48.dp)
                            .width(148.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.field)
                            .clickable { unitMenu = true }
                            .padding(start = 14.dp, end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            unitLabel,
                            style = AppType.body,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        SelectorIcon(colors.textSecondary)
                    }
                    ActionMenu(
                        visible = unitMenu,
                        items = Repeat.units.map { (value, name) ->
                            ActionMenuItem(
                                label = name,
                                onClick = { unit = value },
                                trailing = if (unit == value) check(colors.accent) else null,
                            )
                        },
                        onDismiss = { unitMenu = false },
                        offset = DpOffset(0.dp, 54.dp),
                        width = 200.dp,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth()) {
                PillButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                PillButton("OK", onClick = { onConfirm(unit, interval) }, modifier = Modifier.weight(1f), background = colors.accent, contentColor = Color.White)
            }
        }
    }
}

private fun check(tint: Color): @Composable () -> Unit = {
    Icon(AppIcons.Check, contentDescription = "Selected", tint = tint, modifier = Modifier.size(20.dp))
}
