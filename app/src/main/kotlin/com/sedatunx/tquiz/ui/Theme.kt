package com.sedatunx.tquiz.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sedatunx.tquiz.R

/** Modern ve canlı tipografi: Plus Jakarta Sans. */
val GeminiSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val TQuizTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = GeminiSans,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = GeminiSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.5.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.15).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = GeminiSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = GeminiSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

/**
 * Canlı açık mod renk paleti:
 * Fıstık yeşili, mavi, sarı, turuncu, kırmızı ve net siyah dengesi.
 * Renk geçişli arka plan üzerinde yarı saydam ferah kartlar öne çıkar.
 */
object Palette {
    // Düz, yumuşak ve beyaz kartları net gösteren ferah açık mavi-gri zemin
    val Bg = Color(0xFFDEE5EE)
    val BgGradTop = Color(0xFFDEE5EE)
    val BgGradMid = Color(0xFFDEE5EE)
    val BgGradBottom = Color(0xFFDEE5EE)

    val AuraBlue = Color.Transparent
    val AuraPistachio = Color.Transparent
    val AuraYellow = Color.Transparent
    val AuraOrange = Color.Transparent
    val AuraRed = Color.Transparent

    // Kart yüzeyleri (düz açık mavi-gri zemin üzerinde belirgin temiz beyaz)
    val Card = Color(0xFFFFFFFF)
    val CardBorder = Color(0xB8FFFFFF)
    val SurfaceRaised = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFE2E8F0)

    // Yoğun blur + optik kırılmalı cam içi yüzeyler
    val GlassWell = Color(0x9EFFFFFF)
    val GlassWellStrong = Color(0xD4FFFFFF)
    val GlassInfoWell = Color(0x222563EB)
    val GlassIconWell = Color(0x18111827)

    // Siyah ve gri metin hiyerarşisi
    val Ink = Color(0xFF111827)           // Net koyu siyah
    val InkSoft = Color(0xFF334155)       // Koyu arduvaz
    val Placeholder = Color(0xFF64748B)
    val OnAccent = Color(0xFFFFFFFF)

    // Mavi (ana aksiyon / soru sayısı)
    val Primary = Color(0xFF2563EB)
    val PrimaryDark = Color(0xFF1D4ED8)
    val PrimarySoft = Color(0xFFDBEAFE)
    val BlueChipBg = Color(0xFFE0EEFF)

    // Fıstık yeşili (çözüldü / durum)
    val Pistachio = Color(0xFF84CC16)
    val PistachioDark = Color(0xFF3F6212)
    val PistachioOn = Color(0xFF142603)
    val PistachioSoft = Color(0xEBF3FDE3)
    val PistachioBorder = Color(0xFFA8E05F)
    val PistachioChipBg = Color(0xFFECFCCB)

    // Sarı (tarih / bilgi)
    val Yellow = Color(0xFFFACC15)
    val YellowDark = Color(0xFF854D0E)
    val YellowChipBg = Color(0xFFFEF9C3)

    // Turuncu (süre / çözülecek)
    val Orange = Color(0xFFF97316)
    val OrangeDark = Color(0xFF9A3412)
    val OrangeOn = Color(0xFFFFFFFF)
    val OrangeSoft = Color(0xEBFFF4E5)
    val OrangeBorder = Color(0xFFFDBA74)
    val OrangeChipBg = Color(0xFFFFEDD5)

    // Kırmızı (uyarı / kapat / aktif nokta)
    val Red = Color(0xFFEF4444)
    val RedDark = Color(0xFFB91C1C)
    val RedChipBg = Color(0xFFFEE2E2)

    // Mor (grupta başlat butonu / dersler sekmesi)
    val Purple = Color(0xFF7C3AED)
    val PurpleDark = Color(0xFF6D28D9)
    val PurpleChipBg = Color(0xFFEDE9FE)

    // İkincil nötr siyah-yumuşak yüzey
    val SecondaryBtnBg = Color(0xFFF1F5F9)
    val SecondaryBtnInk = Color(0xFF111827)

    // Geriye dönük uyumluluk / kısa takma adlar
    val Green = Pistachio
    val GreenDark = PistachioDark
    val Amber = Orange
    val Danger = Red
}

@Composable
fun TQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.Primary,
            onPrimary = Palette.OnAccent,
            primaryContainer = Palette.PrimarySoft,
            onPrimaryContainer = Palette.PrimaryDark,
            secondary = Palette.Pistachio,
            tertiary = Palette.Orange,
            background = Palette.Bg,
            surface = Palette.Card,
            surfaceVariant = Palette.SecondaryBtnBg,
            onSurface = Palette.Ink,
            onSurfaceVariant = Palette.InkSoft,
            onBackground = Palette.Ink,
            outline = Palette.CardBorder,
            error = Palette.Red
        ),
        typography = TQuizTypography,
        content = content
    )
}
