package com.sedatunx.tquiz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sedatunx.tquiz.data.DersOption
import java.text.NumberFormat
import java.util.Locale

private val DersTrLocale: Locale = Locale.forLanguageTag("tr-TR")

internal data class DersAccent(
    val activeBg: Color,
    val activeFg: Color,
    val chipBg: Color,
    val chipText: Color,
    val dot: Color
)

internal fun dersAccent(name: String?): DersAccent = when (name) {
    null -> DersAccent(
        activeBg = Palette.Purple,
        activeFg = Palette.OnAccent,
        chipBg = Palette.PurpleChipBg,
        chipText = Palette.PurpleDark,
        dot = Palette.Purple
    )
    "Tarih" -> DersAccent(
        activeBg = Palette.Orange,
        activeFg = Palette.OrangeOn,
        chipBg = Palette.OrangeChipBg,
        chipText = Palette.OrangeDark,
        dot = Palette.Orange
    )
    "Coğrafya" -> DersAccent(
        activeBg = Palette.Pistachio,
        activeFg = Palette.PistachioOn,
        chipBg = Palette.PistachioChipBg,
        chipText = Palette.PistachioDark,
        dot = Palette.Pistachio
    )
    "Türkçe" -> DersAccent(
        activeBg = Palette.Red,
        activeFg = Palette.OnAccent,
        chipBg = Palette.RedChipBg,
        chipText = Palette.RedDark,
        dot = Palette.Red
    )
    "Vatandaşlık" -> DersAccent(
        activeBg = Palette.Primary,
        activeFg = Palette.OnAccent,
        chipBg = Palette.BlueChipBg,
        chipText = Palette.PrimaryDark,
        dot = Palette.Primary
    )
    "Matematik" -> DersAccent(
        activeBg = Palette.Purple,
        activeFg = Palette.OnAccent,
        chipBg = Palette.PurpleChipBg,
        chipText = Palette.PurpleDark,
        dot = Palette.Purple
    )
    "Genel Kültür" -> DersAccent(
        activeBg = Palette.Yellow,
        activeFg = Palette.Ink,
        chipBg = Palette.YellowChipBg,
        chipText = Palette.YellowDark,
        dot = Palette.Yellow
    )
    else -> DersAccent(
        activeBg = Palette.Ink,
        activeFg = Palette.OnAccent,
        chipBg = Palette.SecondaryBtnBg,
        chipText = Palette.InkSoft,
        dot = Palette.InkSoft
    )
}

@Composable
internal fun DersPanel(
    glassState: LiquidGlassState,
    total: Int,
    options: List<DersOption>,
    selectedDers: String?,
    onSelect: (String?) -> Unit
) {
    val nf = remember { NumberFormat.getIntegerInstance(DersTrLocale) }
    val selectedCount = remember(options, selectedDers, total) {
        if (selectedDers == null) total else options.firstOrNull { it.name == selectedDers }?.count ?: 0
    }
    val allEntries = remember(total, options) {
        buildList {
            add(DersOption(name = "Tümü", count = total) to null)
            options.forEach { opt -> add(opt to opt.name) }
        }
    }

    PanelCard(glassState) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                PanelTitle("Dersler")
                Text(
                    text = if (selectedDers == null) {
                        "Tüm dersler · ${nf.format(total)} quiz"
                    } else {
                        "$selectedDers · ${nf.format(selectedCount)} quiz"
                    },
                    color = Palette.InkSoft,
                    fontFamily = GeminiSans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            if (selectedDers != null) {
                Box(
                    Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ders_reset_button")
                        .tap { onSelect(null) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Sıfırla",
                        color = Palette.Red,
                        fontFamily = GeminiSans,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .heightIn(max = 310.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allEntries.chunked(2).forEach { pair ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { (option, value) ->
                        DersTile(
                            label = option.name,
                            countText = "${nf.format(option.count)} quiz",
                            selected = selectedDers == value,
                            accent = dersAccent(value),
                            isAll = value == null,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(value) }
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DersTile(
    label: String,
    countText: String,
    selected: Boolean,
    accent: DersAccent,
    isAll: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (selected) accent.activeBg else Palette.GlassWell
    val titleColor = if (selected) accent.activeFg else Palette.Ink
    val countColor = if (selected) accent.activeFg.copy(alpha = 0.85f) else Palette.InkSoft
    val badgeBg = if (selected) accent.activeFg.copy(alpha = 0.18f) else accent.chipBg
    val iconTint = if (selected) accent.activeFg else accent.chipText

    Row(
        modifier
            .heightIn(min = 52.dp)
            .testTag("ders_chip_${label.lowercase(DersTrLocale).replace(' ', '_')}")
            .pressable(onClick = onClick)
            .background(bg, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(28.dp)
                .background(badgeBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isAll) {
                Icon(Ico.Book, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
            } else if (selected) {
                Icon(Ico.Check, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
            } else {
                Box(Modifier.size(9.dp).background(accent.dot, CircleShape))
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                color = titleColor,
                fontFamily = GeminiSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = countText,
                color = countColor,
                fontFamily = GeminiSans,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
