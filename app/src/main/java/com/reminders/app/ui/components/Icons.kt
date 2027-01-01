package com.reminders.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private class Glyph(private val builder: ImageVector.Builder) {
    fun line(d: String, width: Float = 1.8f) {
        builder.addPath(
            pathData = addPathNodes(d),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }

    fun solid(d: String) {
        builder.addPath(pathData = addPathNodes(d), fill = SolidColor(Color.Black))
    }
}

/** A 24x24 icon. Colours here are placeholders: Icon() tints the whole shape. */
private fun glyph(name: String, draw: Glyph.() -> Unit): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    Glyph(builder).draw()
    return builder.build()
}

/** One thin, rounded icon family for the whole app. */
object AppIcons {
    val Search by lazy {
        glyph("search") {
            line("M4.5 10.5a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z", 1.9f)
            line("M15 15l4.6 4.6", 1.9f)
        }
    }
    val Close by lazy { glyph("close") { line("M7 7l10 10M17 7L7 17", 2f) } }
    val Check by lazy { glyph("check") { line("M5 12.8l4.4 4.4L19 7.2", 2.3f) } }
    val Plus by lazy { glyph("plus") { line("M12 5v14M5 12h14", 2f) } }
    val Minus by lazy { glyph("minus") { line("M6 12h12", 2.4f) } }
    val Reorder by lazy { glyph("reorder") { line("M3 7h18M3 12h18M3 17h18", 2.1f) } }
    val More by lazy {
        glyph("more") {
            solid("M3.4 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0 -3.6 0z")
            solid("M10.2 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0 -3.6 0z")
            solid("M17 12a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0 -3.6 0z")
        }
    }
    val Trash by lazy {
        glyph("trash") {
            line("M4.5 6.8h15")
            line("M9.2 6.6V5.6a1.6 1.6 0 0 1 1.6 -1.6h2.4a1.6 1.6 0 0 1 1.6 1.6v1")
            line("M6.6 7l0.8 11.2a1.9 1.9 0 0 0 1.9 1.8h5.4a1.9 1.9 0 0 0 1.9 -1.8L17.4 7")
            line("M10 10.6l0.25 5.8M14 10.6l-0.25 5.8", 1.5f)
        }
    }
    val Info by lazy {
        glyph("info") {
            line("M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0 -17 0z")
            line("M12 11.4v5", 2f)
            solid("M10.7 8a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0z")
        }
    }
    val Calendar by lazy {
        glyph("calendar") {
            line("M6.5 5h11a2.5 2.5 0 0 1 2.5 2.5v9a2.5 2.5 0 0 1 -2.5 2.5h-11A2.5 2.5 0 0 1 4 16.5v-9A2.5 2.5 0 0 1 6.5 5z", 1.6f)
            solid("M4 8.4V7.5A2.5 2.5 0 0 1 6.5 5h11A2.5 2.5 0 0 1 20 7.5v0.9z")
            line("M10.7 11.6h0.01M13.3 11.6h0.01M15.9 11.6h0.01M8.1 14h0.01M10.7 14h0.01M13.3 14h0.01M15.9 14h0.01M8.1 16.4h0.01M10.7 16.4h0.01M13.3 16.4h0.01", 1.5f)
        }
    }
    /** Calendar with a solid header; the Today tile writes the date inside it. */
    val CalendarBlank by lazy {
        glyph("calendarBlank") {
            line("M6.5 4h11a3 3 0 0 1 3 3v10.5a3 3 0 0 1 -3 3h-11a3 3 0 0 1 -3 -3V7a3 3 0 0 1 3 -3z")
            solid("M3.5 8.6V7a3 3 0 0 1 3 -3h11a3 3 0 0 1 3 3v1.6z")
        }
    }
    val CalendarDots by lazy {
        glyph("calendarDots") {
            line("M6.5 4.5h11a3 3 0 0 1 3 3v10a3 3 0 0 1 -3 3h-11a3 3 0 0 1 -3 -3v-10a3 3 0 0 1 3 -3z")
            solid("M3.5 9V7.5a3 3 0 0 1 3 -3h11a3 3 0 0 1 3 3V9z")
            solid("M6.6 12.7a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
            solid("M10.8 12.7a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
            solid("M15 12.7a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
            solid("M6.6 16.7a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
            solid("M10.8 16.7a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
        }
    }
    val Tray by lazy {
        glyph("tray") {
            line("M3.8 13.5l2.7 -7.2a2 2 0 0 1 1.9 -1.3h7.2a2 2 0 0 1 1.9 1.3l2.7 7.2V17a2 2 0 0 1 -2 2H5.8a2 2 0 0 1 -2 -2z", 2f)
            line("M3.8 13.5h4.5l1.2 2.2h5l1.2 -2.2h4.5", 2f)
        }
    }
    val Clock by lazy {
        glyph("clock") {
            line("M4.3 12a7.7 7.7 0 1 0 15.4 0a7.7 7.7 0 1 0 -15.4 0z", 1.6f)
            line("M12 7.2V12H7.8", 1.6f)
        }
    }
    val Globe by lazy {
        glyph("globe") {
            line("M4.3 12a7.7 7.7 0 1 0 15.4 0a7.7 7.7 0 1 0 -15.4 0z", 1.3f)
            line("M8.6 12a3.4 7.7 0 1 0 6.8 0a3.4 7.7 0 1 0 -6.8 0z", 1.3f)
            line("M12 4.3v15.4M4.3 12h15.4M5.6 7.9h12.8M5.6 16.1h12.8", 1.3f)
        }
    }
    /** The two round buttons at the top of a sheet. */
    val SheetClose by lazy { glyph("sheetClose") { line("M5 5l14 14M19 5L5 19", 1.9f) } }
    val SheetCheck by lazy { glyph("sheetCheck") { line("M4.5 13l5 6L19.5 5", 1.9f) } }
    val Repeat by lazy {
        glyph("repeat") {
            line("M4 11.5v-1A3.5 3.5 0 0 1 7.5 7H19")
            line("M16.3 4.3L19 7l-2.7 2.7")
            line("M20 12.5v1a3.5 3.5 0 0 1 -3.5 3.5H5")
            line("M7.7 14.3L5 17l2.7 2.7")
        }
    }
    val Flag by lazy {
        glyph("flag") {
            line("M6 21V4.5")
            line("M6 5c4 -2.2 6.5 2.2 12 0v8.6c-5.5 2.2 -8 -2.2 -12 0")
        }
    }
    val Eye by lazy {
        glyph("eye") {
            line("M2.8 12c2.2 -3.9 5.3 -5.9 9.2 -5.9s7 2 9.2 5.9c-2.2 3.9 -5.3 5.9 -9.2 5.9S5 15.9 2.8 12z")
            line("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")
        }
    }
    val Sort by lazy {
        glyph("sort") {
            line("M8 19V5M4.8 8.2L8 5l3.2 3.2")
            line("M16 5v14M12.8 15.8L16 19l3.2 -3.2")
        }
    }
    val SelectCircle by lazy {
        glyph("select") {
            line("M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0 -17 0z")
            line("M8.2 12.3l2.6 2.6L16 9.6")
        }
    }
    val AddList by lazy {
        glyph("addList") {
            line("M4 6.5h13M4 11.5h8M4 16.5h6", 2f)
            line("M17 11.8v7.4M13.3 15.5h7.4", 2f)
        }
    }

    // Choices for a list's own icon.
    val Bullets by lazy {
        glyph("list") {
            solid("M4.3 7a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z")
            solid("M4.3 12a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z")
            solid("M4.3 17a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z")
            line("M10.8 7h8.4M10.8 12h8.4M10.8 17h8.4", 2.2f)
        }
    }
    val Bookmark by lazy {
        glyph("bookmark") { solid("M8 4h8a1.5 1.5 0 0 1 1.5 1.5v15L12 16.5l-5.5 4v-15A1.5 1.5 0 0 1 8 4z") }
    }
    val Star by lazy {
        glyph("star") { solid("M12 3.4l2.4 5.8l6.2 0.5l-4.7 4.1l1.4 6.1L12 16.6l-5.3 3.3l1.4 -6.1l-4.7 -4.1l6.2 -0.5z") }
    }
    val Heart by lazy {
        glyph("heart") {
            solid("M12 20C6 16.2 3.6 12.9 3.6 9.5C3.6 6.8 5.6 4.8 8.1 4.8c1.7 0 3.1 0.9 3.9 2.3c0.8 -1.4 2.2 -2.3 3.9 -2.3c2.5 0 4.5 2 4.5 4.7c0 3.4 -2.4 6.7 -8.4 10.5z")
        }
    }
    val Home by lazy {
        glyph("home") { solid("M12 3.6L3 11.4h2.6V19a1 1 0 0 0 1 1h3.6v-5.4h3.6V20h3.6a1 1 0 0 0 1 -1v-7.6H21z") }
    }
    val Briefcase by lazy {
        glyph("work") {
            solid("M5 8.5h14a2 2 0 0 1 2 2v7a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2v-7a2 2 0 0 1 2 -2z")
            line("M8.8 8.5V6.4A1.4 1.4 0 0 1 10.2 5h3.6a1.4 1.4 0 0 1 1.4 1.4v2.1", 2f)
        }
    }
    val Cart by lazy {
        glyph("cart") {
            line("M3 5h2.6l2.3 10h9.5l2.2 -7.2H6.5", 2f)
            solid("M7.6 19a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
            solid("M14.6 19a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
        }
    }
    val Gift by lazy {
        glyph("gift") {
            line("M5.3 11h13.4v8.5H5.3z")
            line("M4 7.6h16V11H4z")
            line("M12 7.6v11.9")
            line("M12 7.3C9.8 2.8 6.2 4.8 8.3 7.3M12 7.3c2.2 -4.5 5.8 -2.5 3.7 0")
        }
    }
    val Book by lazy {
        glyph("book") {
            line("M12 6.6C10 5 7.2 4.7 3.8 5v13.2c3.4 -0.3 6.2 0 8.2 1.6c2 -1.6 4.8 -1.9 8.2 -1.6V5c-3.4 -0.3 -6.2 0 -8.2 1.6z", 1.9f)
            line("M12 6.6v13", 1.9f)
        }
    }
    val Cap by lazy {
        glyph("study") {
            solid("M12 4.6L2.2 9.2L12 13.8l9.8 -4.6z")
            line("M6.4 12.6v3.9c1.5 1.4 3.4 2.1 5.6 2.1s4.1 -0.7 5.6 -2.1v-3.9", 2f)
            line("M21.3 9.6v5.2", 1.8f)
        }
    }
    val Bell by lazy {
        glyph("bell") {
            solid("M12 3.5a6 6 0 0 1 6 6v4.2l1.8 2.6a0.8 0.8 0 0 1 -0.7 1.2H4.9a0.8 0.8 0 0 1 -0.7 -1.2L6 13.7V9.5a6 6 0 0 1 6 -6z")
            line("M10.2 20.4c1 0.8 2.6 0.8 3.6 0", 1.9f)
        }
    }
    val Banner by lazy {
        glyph("flagList") {
            solid("M6.5 4.6c4 -2 6.5 2.2 11.8 0v8.8c-5.3 2.2 -7.8 -2 -11.8 0z")
            line("M6.2 4.2v16.6", 2.2f)
        }
    }
    val Cutlery by lazy {
        glyph("food") {
            line("M6.5 3.8v4.7a2.5 2.5 0 0 0 5 0V3.8M9 3.8v16.4", 1.9f)
            line("M17.3 3.8c-1.9 1.6 -2.8 4.3 -2.8 7.9h2.8v8.5", 1.9f)
        }
    }
    val Dumbbell by lazy {
        glyph("fitness") {
            line("M7 7v10M17 7v10", 2.6f)
            line("M3.6 9.6v4.8M20.4 9.6v4.8M7 12h10", 2.2f)
        }
    }
    val Leaf by lazy {
        glyph("leaf") {
            line("M6 18.2C4.2 10.2 9.8 4.6 19.5 4.5c0.4 9.6 -5.4 15.4 -13.5 13.7z", 2f)
            line("M4.3 20.2C6.5 15.5 9.800 12.6 13.8 10.4", 1.8f)
        }
    }
    val Note by lazy {
        glyph("music") {
            line("M9.2 17.3V6.4l9.6 -2.2v11.1", 2f)
            solid("M4.2 17.3a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z")
            solid("M13.8 15.3a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z")
        }
    }
    val Car by lazy {
        glyph("car") {
            line("M4 16.5v-4l2 -5.2A2 2 0 0 1 7.9 6h8.2a2 2 0 0 1 1.9 1.3l2 5.2v4z", 1.9f)
            line("M4 12.5h16M6.5 16.8v2.2M17.5 16.8v2.2", 1.9f)
            solid("M6.6 14.5a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
            solid("M15 14.5a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z")
        }
    }
    val Pill by lazy {
        glyph("health") {
            line("M10.4 19.9a4.45 4.45 0 0 1 -6.3 -6.3l9.5 -9.5a4.45 4.45 0 0 1 6.3 6.3z", 2f)
            line("M8.9 8.9l6.2 6.2", 2f)
        }
    }
}

/** List icons by the key stored in the database. The first is the default. */
object ListIcons {
    val all: List<Pair<String, ImageVector>> by lazy {
        with(AppIcons) {
            listOf(
                "list" to Bullets, "bookmark" to Bookmark, "star" to Star, "heart" to Heart, "home" to Home, "work" to Briefcase,
                "cart" to Cart, "gift" to Gift, "book" to Book, "study" to Cap, "bell" to Bell, "flag" to Banner,
                "food" to Cutlery, "fitness" to Dumbbell, "leaf" to Leaf, "music" to Note, "car" to Car, "health" to Pill,
            )
        }
    }

    fun of(key: String?): ImageVector = all.firstOrNull { it.first == key }?.second ?: all.first().second
}

@Composable
private fun SizedIcon(icon: ImageVector, tint: Color, size: Dp, modifier: Modifier) {
    Icon(icon, contentDescription = null, tint = tint, modifier = modifier.size(size))
}

@Composable
fun ListGlyph(color: Color, size: Dp, modifier: Modifier = Modifier, icon: String? = null) {
    Box(modifier.size(size).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        SizedIcon(ListIcons.of(icon), Color.White, size * 0.66f, Modifier)
    }
}

enum class ChevronDirection { LEFT, RIGHT, UP, DOWN }

@Composable
fun ChevronIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    direction: ChevronDirection = ChevronDirection.RIGHT,
    size: Dp = 24.dp,
    strokeWidth: Dp = 2.dp,
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path()
        when (direction) {
            ChevronDirection.RIGHT -> {
                path.moveTo(w * 0.38f, h * 0.2f)
                path.lineTo(w * 0.68f, h * 0.5f)
                path.lineTo(w * 0.38f, h * 0.8f)
            }
            ChevronDirection.LEFT -> {
                path.moveTo(w * 0.62f, h * 0.2f)
                path.lineTo(w * 0.32f, h * 0.5f)
                path.lineTo(w * 0.62f, h * 0.8f)
            }
            ChevronDirection.UP -> {
                path.moveTo(w * 0.2f, h * 0.62f)
                path.lineTo(w * 0.5f, h * 0.32f)
                path.lineTo(w * 0.8f, h * 0.62f)
            }
            ChevronDirection.DOWN -> {
                path.moveTo(w * 0.2f, h * 0.38f)
                path.lineTo(w * 0.5f, h * 0.68f)
                path.lineTo(w * 0.8f, h * 0.38f)
            }
        }
        drawPath(path, tint, style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun SelectorIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 14.dp, strokeWidth: Dp = 1.8.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeWidth.toPx()
        val up = Path().apply {
            moveTo(w * 0.25f, h * 0.42f)
            lineTo(w * 0.5f, h * 0.17f)
            lineTo(w * 0.75f, h * 0.42f)
        }
        val down = Path().apply {
            moveTo(w * 0.25f, h * 0.58f)
            lineTo(w * 0.5f, h * 0.83f)
            lineTo(w * 0.75f, h * 0.58f)
        }
        drawPath(up, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(down, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun GlobeIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.Globe, tint, size, modifier)

@Composable
fun ClockIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.Clock, tint, size, modifier)

@Composable
fun EyeIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.Eye, tint, size, modifier)

@Composable
fun SortIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.Sort, tint, size, modifier)

@Composable
fun FlagIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.Flag, tint, size, modifier)

@Composable
fun RepeatIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.Repeat, tint, size, modifier)

@Composable
fun SelectIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.SelectCircle, tint, size, modifier)

@Composable
fun AddListIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) =
    SizedIcon(AppIcons.AddList, tint, size, modifier)

@Composable
fun CheckMark(tint: Color, modifier: Modifier = Modifier, size: Dp = 14.dp, strokeWidth: Dp = 2.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.55f)
            lineTo(w * 0.42f, h * 0.8f)
            lineTo(w * 0.85f, h * 0.22f)
        }
        drawPath(path, tint, style = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
