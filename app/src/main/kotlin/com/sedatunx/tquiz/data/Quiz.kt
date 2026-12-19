package com.sedatunx.tquiz.data

import androidx.compose.runtime.Immutable

@Immutable
data class Quiz(
    val kod: String,
    val baslik: String,
    val soru: Int?,
    val sure: Int?,
    val sureText: String,
    val tarihText: String,
    val link: String,
    val groupLink: String,
    val search: String,
    val ders: String = ""
)

@Immutable
data class DersOption(
    val name: String,
    val count: Int
)

enum class SoruFilter(val label: String) {
    ALL("Tümü"),
    R0_15("0–15"),
    R16_30("16–30"),
    R31_54("31–54"),
    R55_65("55–65 · GK"),
    R66_99("66–99"),
    R100("100+");

    fun matches(soru: Int?): Boolean {
        val n = soru ?: 0
        return when (this) {
            ALL -> true
            R0_15 -> n <= 15
            R16_30 -> n in 16..30
            R31_54 -> n in 31..54
            R55_65 -> n in 55..65
            R66_99 -> n in 66..99
            R100 -> n >= 100
        }
    }
}

enum class SureFilter(val label: String) {
    ALL("Tümü"),
    S10("10 sn"),
    S15("15 sn"),
    S30("30 sn"),
    S45("45 sn"),
    S60("1 dk"),
    LONG("2 dk ve üzeri");

    fun matches(sure: Int?): Boolean {
        val d = sure ?: 0
        return when (this) {
            ALL -> true
            S10 -> d == 10
            S15 -> d == 15
            S30 -> d == 30
            S45 -> d == 45
            S60 -> d == 60
            LONG -> d > 60
        }
    }
}

enum class DurumFilter(val label: String) {
    ALL("Tümü"),
    UNSOLVED("Çözülmemiş"),
    SOLVED("Çözülen"),
    PLANNED("Çözülecekler")
}

enum class SiraMode(val label: String) {
    CHRONO("Kronolojik"),
    SHUFFLE("Karışık")
}
