package com.sedatunx.tquiz.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private const val UNIFIED_STROKE = 2f

private fun lineIcon(
    name: String,
    vararg paths: String,
    filled: Boolean = false
): ImageVector {
    val b = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    for (d in paths) {
        b.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = if (filled) SolidColor(Color.Black) else null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = UNIFIED_STROKE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }
    return b.build()
}

/** Tek çizgi kalınlıklı (2dp) birleşik ikon seti. */
object Ico {
    val Search = lineIcon("search", "M3.5 11 a7.5 7.5 0 1 0 15 0 a7.5 7.5 0 1 0 -15 0", "M20.5 20.5 l-4.1 -4.1")
    val Close = lineIcon("close", "M18 6 L6 18", "M6 6 l12 12")
    val Info = lineIcon("info", "M2.5 12 a9.5 9.5 0 1 0 19 0 a9.5 9.5 0 1 0 -19 0", "M12 16 v-4.5", "M12 8 h0.01")
    val Clock = lineIcon("clock", "M2.5 12 a9.5 9.5 0 1 0 19 0 a9.5 9.5 0 1 0 -19 0", "M12 6.5 v5.5 l3.5 2")
    val Calendar = lineIcon(
        "calendar",
        "M5.5 4.5 h13 a2.5 2.5 0 0 1 2.5 2.5 v11.5 a2.5 2.5 0 0 1 -2.5 2.5 H5.5 a2.5 2.5 0 0 1 -2.5 -2.5 V7 a2.5 2.5 0 0 1 2.5 -2.5 z",
        "M16 2.5 v4", "M8 2.5 v4", "M3 10 h18"
    )
    val Play = lineIcon("play", "M7 4.5 L19 12 L7 19.5 Z", filled = true)
    val Users = lineIcon(
        "users",
        "M16.5 20.5 v-1.8 a3.7 3.7 0 0 0 -3.7 -3.7 H6.2 a3.7 3.7 0 0 0 -3.7 3.7 v1.8",
        "M6 7.5 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0",
        "M21.5 20.5 v-1.8 a3.7 3.7 0 0 0 -2.6 -3.5",
        "M15.8 4.2 a3.5 3.5 0 0 1 0 6.6"
    )
    val Check = lineIcon("check", "M20 6.5 L9.5 17 L4.5 12")
    val ArrowUp = lineIcon("arrow_up", "M12 19 V5", "M5.5 11.5 L12 5 l6.5 6.5")
    val Code = lineIcon("code", "M16 18 l6 -6 -6 -6", "M8 6 l-6 6 6 6")
    val Download = lineIcon("download", "M7.5 10.5 L12 15 l4.5 -4.5", "M12 15 V3.5", "M4.5 20.5 H19.5")
    val Upload = lineIcon("upload", "M16.5 8 L12 3.5 L7.5 8", "M12 3.5 V15", "M4.5 20.5 H19.5")
    val Bookmark = lineIcon("bookmark", "M18.5 20.5 l-6.5 -4.5 -6.5 4.5 V5.5 a2 2 0 0 1 2 -2 h9 a2 2 0 0 1 2 2 z")
    val BookmarkFilled = lineIcon("bookmark_filled", "M18.5 20.5 l-6.5 -4.5 -6.5 4.5 V5.5 a2 2 0 0 1 2 -2 h9 a2 2 0 0 1 2 2 z", filled = true)
    val List = lineIcon("list", "M8.5 6.5 H20.5", "M8.5 12 H20.5", "M8.5 17.5 H20.5", "M3.5 6.5 h0.01", "M3.5 12 h0.01", "M3.5 17.5 h0.01")
    val Shuffle = lineIcon("shuffle", "M16 3.5 h4.5 v4.5", "M4 20 L20.5 3.5", "M20.5 16 v4.5 h-4.5", "M15 15 l5.5 5.5", "M4 4 l5 5")
    val Book = lineIcon(
        "book",
        "M4 5.5 A2.5 2.5 0 0 1 6.5 3 H19.5 V20.5 H6.5 A2.5 2.5 0 0 1 4 18 Z",
        "M4 18 A2.5 2.5 0 0 1 6.5 15.5 H19.5",
        "M8.5 7.5 H15.5"
    )
}
