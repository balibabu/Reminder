package com.reminders.app.ui.components

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlin.math.abs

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
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex.coerceIn(0, items.lastIndex.coerceAtLeast(0)))
    val itemHeightPx = with(LocalDensity.current) { itemHeight.toPx() }
    val centerIndex by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex + if (listState.firstVisibleItemScrollOffset > itemHeightPx / 2f) 1 else 0)
                .coerceIn(0, items.lastIndex.coerceAtLeast(0))
        }
    }
    LaunchedEffect(items, listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect { onSelected(centerIndex) }
    }
    LazyColumn(
        state = listState,
        modifier = modifier.height(itemHeight * visibleCount),
        flingBehavior = rememberSnapFlingBehavior(listState),
        contentPadding = PaddingValues(vertical = itemHeight * (visibleCount / 2)),
    ) {
        items(items.size) { index ->
            val distance by remember {
                derivedStateOf {
                    abs(index - (listState.firstVisibleItemIndex + listState.firstVisibleItemScrollOffset / itemHeightPx))
                }
            }
            val alpha = (1f - distance * 0.35f).coerceIn(0.25f, 1f)
            Box(Modifier.fillMaxWidth().height(itemHeight), contentAlignment = Alignment.Center) {
                Text(items[index], style = textStyle, color = colors.textPrimary.copy(alpha = alpha))
            }
        }
    }
}
