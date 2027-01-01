package com.reminders.app.ui.mylists

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.reminders.app.data.ReminderList
import com.reminders.app.data.moving
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.RowDivider
import com.reminders.app.ui.theme.AppTheme
import kotlin.math.roundToInt

@Composable
internal fun ReorderableLists(
    lists: List<ReminderList>,
    editing: Boolean,
    listState: LazyListState,
    onMove: (Long, Long) -> Unit,
    row: @Composable (ReminderList) -> Unit,
) {
    val colors = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    val height = 58.dp
    val step = with(LocalDensity.current) { height.roundToPx().toFloat() }
    var rows by remember(lists) { mutableStateOf(lists) }
    var source by remember(rows, editing) { mutableIntStateOf(-1) }
    var offset by remember { mutableFloatStateOf(0f) }
    val target by remember(rows, editing, step) {
        derivedStateOf { if (source < 0) -1 else (source + offset / step).roundToInt() }
    }

    fun move(from: Int, to: Int) {
        if (from == to || to !in rows.indices) return
        val id = rows[from].id
        val targetId = rows[to].id
        rows = rows.moving(id, targetId)
        onMove(id, targetId)
    }

    fun dragBy(delta: Float) {
        if (source < 0) return
        val previous = target
        offset = (offset + delta).coerceIn(-source * step, (rows.lastIndex - source) * step)
        if (previous != target) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    LaunchedEffect(source) {
        if (source < 0) return@LaunchedEffect
        while (source >= 0) {
            withFrameNanos { }
            val layout = listState.layoutInfo
            val card = layout.visibleItemsInfo.firstOrNull { it.key == "lists" } ?: break
            val top = layout.viewportStartOffset + (layout.visibleItemsInfo.firstOrNull { it.key == "bar" }?.size ?: 0)
            val center = card.offset + (source + 0.5f) * step + offset
            val scroll = when {
                center < top + step && card.offset < top -> center - top - step
                center > layout.viewportEndOffset - step && card.offset + card.size > layout.viewportEndOffset ->
                    center - layout.viewportEndOffset + step
                else -> continue
            }
            dragBy(listState.scrollBy(scroll.coerceIn(-step / 8, step / 8)))
        }
    }

    rows.forEachIndexed { index, list ->
        key(list.id) {
            val dragging = source == index
            val shift by key(index) {
                animateFloatAsState(
                    when (index) {
                        in source + 1..target -> -step
                        in target until source -> step
                        else -> 0f
                    },
                    label = "listPosition",
                )
            }
            Box(
                Modifier.fillMaxWidth().height(height).zIndex(if (dragging) 1f else 0f)
                    .graphicsLayer {
                        translationY = if (dragging) offset else shift
                        shadowElevation = if (dragging) 10.dp.toPx() else 0f
                        shape = RoundedCornerShape(16.dp)
                        clip = dragging
                    }
                    .background(colors.card),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { row(list) }
                    if (editing && rows.size > 1) {
                        ReorderHandle(
                            name = list.name,
                            dragging = dragging,
                            onUp = if (index > 0) ({ move(index, index - 1) }) else null,
                            onDown = if (index < rows.lastIndex) ({ move(index, index + 1) }) else null,
                            modifier = Modifier.pointerInput(rows, step) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        offset = 0f
                                        source = index
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDragCancel = { source = -1 },
                                    onDragEnd = {
                                        if (source == index) move(index, target)
                                        source = -1
                                    },
                                ) { change, delta ->
                                    change.consume()
                                    dragBy(delta)
                                }
                            },
                        )
                    }
                }
                if (index < rows.lastIndex && !dragging) {
                    RowDivider(Modifier.align(Alignment.BottomCenter), startIndent = if (editing) 96.dp else 62.dp)
                }
            }
        }
    }
}

@Composable
private fun ReorderHandle(
    name: String,
    dragging: Boolean,
    onUp: (() -> Unit)?,
    onDown: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    var menu by remember { mutableStateOf(false) }
    Box {
        Icon(
            AppIcons.Reorder,
            contentDescription = "Reorder $name",
            tint = if (dragging) colors.accent else colors.textSecondary,
            modifier = modifier.size(48.dp).clickable(role = Role.Button) { menu = true }.padding(10.dp),
        )
        ActionMenu(
            visible = menu,
            items = buildList {
                if (onUp != null) add(ActionMenuItem("Move Up", onUp, icon = {
                    ChevronIcon(colors.textPrimary, direction = ChevronDirection.UP, size = 18.dp)
                }))
                if (onDown != null) add(ActionMenuItem("Move Down", onDown, icon = {
                    ChevronIcon(colors.textPrimary, direction = ChevronDirection.DOWN, size = 18.dp)
                }))
            },
            width = 196.dp,
            onDismiss = { menu = false },
        )
    }
}
