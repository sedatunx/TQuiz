package com.sedatunx.tquiz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sedatunx.tquiz.data.Quiz

/**
 * Canlı ama düzenli ve kompakt quiz kartı:
 * Renkli ikon rozetleri (mavi soru, turuncu süre, sarı tarih, fıstık yeşili çözüldü, turuncu planlı)
 * ve renk geçişli arka plan üzerinde ferah beyaz cam yüzey.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizCard(
    quiz: Quiz,
    solved: Boolean,
    planned: Boolean,
    onStart: (Quiz) -> Unit,
    onGroup: (Quiz) -> Unit,
    onPlan: (Quiz) -> Unit,
    onToggle: (Quiz) -> Unit
) {
    val bg = when {
        solved -> Palette.PistachioSoft
        planned -> Palette.OrangeSoft
        else -> Palette.Card
    }
    val border = when {
        solved -> Palette.PistachioBorder
        planned -> Palette.OrangeBorder
        else -> Palette.CardBorder
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(bg)
            .border(1.dp, border, CardShape)
            .padding(start = 14.dp, end = 14.dp, top = 11.dp, bottom = 4.dp)
    ) {
        Text(
            text = quiz.baslik,
            color = Palette.Ink,
            fontFamily = GeminiSans,
            fontSize = 14.sp,
            lineHeight = 18.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.15).sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(7.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (quiz.ders.isNotEmpty()) {
                val accent = dersAccent(quiz.ders)
                ColorMetaChip(Ico.Book, quiz.ders, accent.chipBg, accent.chipText, accent.chipText)
            }
            ColorMetaChip(Ico.List, "${quiz.soru ?: "?"} soru", Palette.BlueChipBg, Palette.PrimaryDark, Palette.Primary)
            if (quiz.sureText.isNotEmpty()) {
                ColorMetaChip(Ico.Clock, quiz.sureText, Palette.OrangeChipBg, Palette.OrangeDark, Palette.Orange)
            }
            if (quiz.tarihText.isNotEmpty()) {
                ColorMetaChip(Ico.Calendar, quiz.tarihText, Palette.YellowChipBg, Palette.YellowDark, Color(0xFFCA8A04))
            }
            if (planned) {
                ColorMetaChip(Ico.BookmarkFilled, "Planlı", Palette.OrangeChipBg, Palette.OrangeDark, Palette.Orange)
            }
            if (solved) {
                ColorMetaChip(Ico.Check, "Çözüldü", Palette.PistachioChipBg, Palette.PistachioDark, Palette.Pistachio)
            }
        }

        Spacer(Modifier.height(2.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StartButton(Modifier.weight(1f)) { onStart(quiz) }
            GroupButton(Modifier.weight(1f)) { onGroup(quiz) }
            PlanButton(planned) { onPlan(quiz) }
            SolveButton(solved) { onToggle(quiz) }
        }
    }
}

@Composable
private fun ColorMetaChip(
    icon: ImageVector,
    text: String,
    bg: Color,
    textColor: Color,
    iconColor: Color
) {
    Row(
        Modifier
            .background(bg, RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = iconColor, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            color = textColor,
            fontFamily = GeminiSans,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun StartButton(modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .minimumInteractiveComponentSize()
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(35.dp)
                .background(Palette.Primary, CircleShape),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Ico.Play, null, tint = Palette.OnAccent, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Başlat",
                color = Palette.OnAccent,
                fontFamily = GeminiSans,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GroupButton(modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .minimumInteractiveComponentSize()
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(35.dp)
                .background(Palette.Purple, CircleShape),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Ico.Users, null, tint = Palette.OnAccent, modifier = Modifier.size(13.5.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Grupta",
                color = Palette.OnAccent,
                fontFamily = GeminiSans,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PlanButton(planned: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .minimumInteractiveComponentSize()
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(35.dp)
                .background(if (planned) Palette.Orange else Palette.OrangeChipBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (planned) Ico.BookmarkFilled else Ico.Bookmark,
                contentDescription = "Çözülecekler",
                tint = if (planned) Palette.OrangeOn else Palette.OrangeDark,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SolveButton(solved: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .minimumInteractiveComponentSize()
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(35.dp)
                .background(if (solved) Palette.Pistachio else Palette.PistachioChipBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Ico.Check,
                contentDescription = "Çözüldü",
                tint = if (solved) Palette.PistachioOn else Palette.PistachioDark,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
