package com.reminders.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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

@Composable
fun <T> SheetHost(
    sheet: T?,
    onClose: () -> Unit,
    content: @Composable (T) -> Unit,
) {
    var retained by remember { mutableStateOf(sheet) }
    var wasOpen by remember { mutableStateOf(false) }
    var opening by remember { mutableIntStateOf(0) }
    SideEffect {
        val open = sheet != null
        if (open) {
            if (!wasOpen) opening++
            retained = sheet
        }
        wasOpen = open
    }
    BackHandler(enabled = sheet != null, onBack = onClose)
    AnimatedVisibility(
        visible = sheet != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().background(AppTheme.colors.scrim).clickable(onClick = onClose))
            retained?.let { key(opening) { content(it) } }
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
    actions: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Column(
        Modifier
            .fillMaxSize()
            .padding(top = statusBarTop)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(colors.sheetBackground)
            .windowInsetsPadding(WindowInsets.ime)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp).height(44.dp)) {
            CircleButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart), outline = true) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
            }
            Text(
                title,
                style = AppType.headline,
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Center),
            )
            if (showConfirm) {
                val confirmBackground by animateColorAsState(if (confirmEnabled) colors.accent else colors.button, label = "confirmBg")
                CircleButton(
                    onClick = onConfirm,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    background = confirmBackground,
                    enabled = confirmEnabled,
                    outline = true,
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Done",
                        tint = if (confirmEnabled) Color.White else colors.textTertiary,
                        modifier = Modifier.size(24.dp),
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
        Icon(Icons.Default.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Field(value, onValueChange, "Search", Modifier.weight(1f).focusRequester(focusRequester), imeAction = ImeAction.Search)
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(4.dp))
            CircleButton(onClick = onClear, size = 28.dp, background = colors.textSecondary.copy(alpha = 0.3f)) {
                Icon(Icons.Default.Close, contentDescription = "Clear", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}
