package com.reminders.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val CYCLES = 40
private const val LEAD = 2

@Composable
fun WheelPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    itemHeight: Dp = 36.dp,
    visibleCount: Int = 5,
    textStyle: TextStyle = AppType.wheel,
) {
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val count = items.size * CYCLES
    val middle = items.size * (CYCLES / 2)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = middle + selectedIndex.coerceIn(0, items.lastIndex))
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect { centeredIndex(listState)?.let { onSelected((it - LEAD).mod(items.size)) } }
    }
    LazyColumn(
        state = listState,
        modifier = modifier.height(itemHeight * visibleCount),
        flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Center),
    ) {
        items(count + LEAD * 2) { index ->
            if (index < LEAD || index >= count + LEAD) {
                Spacer(Modifier.height(itemHeight))
                return@items
            }
            val distance by remember(index) { derivedStateOf { distanceToCenter(listState, index) } }
            val alpha = (1f - distance * 0.3f).coerceIn(0.3f, 1f)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clickable(indication = null, interactionSource = null) {
                        scope.launch { listState.animateScrollToItem(index - LEAD) }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    items[(index - LEAD).mod(items.size)],
                    style = textStyle,
                    color = colors.textPrimary.copy(alpha = alpha),
                    maxLines = 1,
                )
            }
        }
    }
}

private fun distanceToCenter(state: LazyListState, index: Int): Float {
    val info = state.layoutInfo
    val center = info.viewportSize.height / 2f
    val item = info.visibleItemsInfo.find { it.index == index } ?: return 3f
    return abs((item.offset + item.size / 2f - center) / item.size)
}

private fun centeredIndex(state: LazyListState): Int? {
    val info = state.layoutInfo
    val center = info.viewportSize.height / 2f
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - center) }?.index
}
