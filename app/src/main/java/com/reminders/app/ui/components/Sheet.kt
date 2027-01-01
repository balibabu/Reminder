package com.reminders.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

private val SheetSlide = spring(dampingRatio = 0.92f, stiffness = 380f, visibilityThreshold = IntOffset.VisibilityThreshold)

@Composable
fun <T> SheetHost(
    sheet: T?,
    onClose: () -> Unit,
    content: @Composable (T) -> Unit,
) {
    val open = sheet != null
    var retained by remember { mutableStateOf(sheet) }
    var wasOpen by rememberSaveable { mutableStateOf(false) }
    var opening by rememberSaveable { mutableIntStateOf(0) }
    // Each opening gets a new key, so a fresh editor. It is saved so rotation keeps what was typed.
    val generation = if (open && !wasOpen) opening + 1 else opening
    val focus = LocalFocusManager.current
    SideEffect {
        if (open) retained = sheet
        // Drop the keyboard as the sheet starts to leave, not after.
        if (wasOpen && !open) focus.clearFocus()
        opening = generation
        wasOpen = open
    }
    BackHandler(enabled = open, onBack = onClose)
    // The dimming fades in place while only the sheet itself slides.
    AnimatedVisibility(visible = open, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } },
        )
    }
    AnimatedVisibility(
        visible = open,
        enter = slideInVertically(SheetSlide) { it },
        exit = slideOutVertically(SheetSlide) { it },
    ) {
        Box(Modifier.fillMaxSize()) {
            (sheet ?: retained)?.let { key(generation) { content(it) } }
        }
    }
}

@Composable
fun SheetScaffold(
    title: String,
    onClose: () -> Unit,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean = true,
    showConfirm: Boolean = true,
    /** There are unsaved edits, so [onClose] will ask first and the sheet should stay up. */
    dirty: Boolean = false,
    actions: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val dragY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val dismissAfter = with(LocalDensity.current) { 120.dp.toPx() }
    val close by rememberUpdatedState(onClose)
    val unsaved by rememberUpdatedState(dirty)
    // A second tap while the sheet slides away must not save twice.
    var confirmed by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .padding(top = statusBarTop)
            .offset { IntOffset(0, dragY.value.roundToInt()) }
            .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))
            .background(colors.sheetBackground)
            .windowInsetsPadding(WindowInsets.ime)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                // Pull the header down to dismiss.
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta ->
                        scope.launch { dragY.snapTo((dragY.value + delta).coerceAtLeast(0f)) }
                    },
                    onDragStarted = { focus.clearFocus() },
                    onDragStopped = { velocity ->
                        if (dragY.value > dismissAfter || velocity > 1500f) {
                            val staysUp = unsaved
                            close()
                            if (staysUp) dragY.animateTo(0f)
                        } else {
                            dragY.animateTo(0f)
                        }
                    },
                )
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 2.dp)
                .height(44.dp),
        ) {
            CircleButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart), outline = true) {
                Icon(AppIcons.SheetClose, contentDescription = "Close", tint = colors.textPrimary, modifier = Modifier.size(26.dp))
            }
            Text(
                title,
                style = AppType.headline,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp),
            )
            if (showConfirm) {
                val confirmBackground by animateColorAsState(if (confirmEnabled) colors.accent else colors.button, label = "confirmBg")
                CircleButton(
                    onClick = {
                        if (!confirmed) {
                            confirmed = true
                            onConfirm()
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterEnd),
                    background = confirmBackground,
                    enabled = confirmEnabled,
                    outline = true,
                ) {
                    Icon(
                        AppIcons.SheetCheck,
                        contentDescription = "Done",
                        tint = if (confirmEnabled) Color.White else colors.textTertiary,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            if (actions != null) {
                Box(Modifier.align(Alignment.CenterEnd)) { actions() }
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            content = content,
        )
    }
}

@Composable
fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = AppType.body,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    background: Color = Color.Transparent,
    cornerRadius: Dp = 0.dp,
    contentPadding: Dp = 0.dp,
    imeAction: ImeAction = ImeAction.Default,
) {
    val colors = AppTheme.colors
    val shape = if (cornerRadius > 0.dp) RoundedCornerShape(cornerRadius) else RoundedCornerShape(0.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .clip(shape)
            .background(background)
            .padding(contentPadding),
        textStyle = textStyle.copy(color = colors.textPrimary),
        singleLine = singleLine,
        maxLines = maxLines,
        cursorBrush = SolidColor(colors.accent),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = imeAction,
        ),
        decorationBox = { innerTextField ->
            Box(contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart) {
                if (value.isEmpty()) {
                    Text(placeholder, style = textStyle, color = colors.textTertiary)
                }
                innerTextField()
            }
        },
    )
}

@Composable
fun SearchPill(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false,
) {
    val colors = AppTheme.colors
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (autoFocus) focusRequester.requestFocus()
    }
    Row(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.button)
            .padding(start = 12.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(AppIcons.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Field(value, onValueChange, "Search", Modifier.weight(1f).focusRequester(focusRequester), imeAction = ImeAction.Search)
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(4.dp))
            CircleButton(onClick = onClear, size = 28.dp, background = colors.textSecondary.copy(alpha = 0.3f)) {
                Icon(AppIcons.Close, contentDescription = "Clear", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}
