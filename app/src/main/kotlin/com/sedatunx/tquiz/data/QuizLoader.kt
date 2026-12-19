package com.sedatunx.tquiz.data

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import java.io.InputStreamReader
import java.time.OffsetDateTime
import java.time.ZoneId

/** assets/quizler.json dosyasını akış (stream) halinde okur; 10 bin kayıt birkaç yüz ms sürer. */
object QuizLoader {
    private const val FILE = "quizler.json"
    private val MONTHS = arrayOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara")

    fun load(context: Context): List<Quiz> {
        val zone = ZoneId.systemDefault()
        val out = ArrayList<Quiz>(11_000)
        val seen = HashSet<String>(16_384)

        context.assets.open(FILE).use { stream ->
            JsonReader(InputStreamReader(stream, Charsets.UTF_8).buffered(1 shl 16)).use { r ->
                r.beginArray()
                while (r.hasNext()) {
                    var tarih = ""
                    var ad = ""
                    var kod = ""
                    var link = ""
                    var ders = ""
                    var soru: Int? = null
                    var sure: Int? = null

                    r.beginObject()
                    while (r.hasNext()) {
                        when (r.nextName()) {
                            "tarih" -> tarih = readString(r)
                            "ad" -> ad = readString(r)
                            "kod" -> kod = readString(r)
                            "link" -> link = readString(r)
                            "ders" -> ders = readString(r)
                            "soru" -> soru = readInt(r)
                            "sure" -> sure = readInt(r)
                            else -> r.skipValue()
                        }
                    }
                    r.endObject()

                    val code = kod.trim()
                    // Aynı kod ikinci kez gelirse atla (liste anahtarları benzersiz olmalı).
                    if (code.isEmpty() || !seen.add(code)) continue

                    val title = TextUtils.cleanTitle(ad)
                    out.add(
                        Quiz(
                            kod = code,
                            baslik = title,
                            soru = soru,
                            sure = sure,
                            sureText = formatSure(sure),
                            tarihText = formatDate(tarih, zone),
                            link = link.ifBlank { "https://t.me/QuizBot?start=$code" },
                            groupLink = "https://t.me/QuizBot?startgroup=$code",
                            search = TextUtils.norm(ad),
                            ders = ders.trim()
                        )
                    )
                }
                r.endArray()
            }
        }
        return out
    }

    private fun readString(r: JsonReader): String = when (r.peek()) {
        JsonToken.NULL -> { r.nextNull(); "" }
        JsonToken.STRING, JsonToken.NUMBER, JsonToken.BOOLEAN -> r.nextString()
        else -> { r.skipValue(); "" }
    }

    private fun readInt(r: JsonReader): Int? = when (r.peek()) {
        JsonToken.NULL -> { r.nextNull(); null }
        JsonToken.NUMBER -> r.nextDouble().toInt()
        JsonToken.STRING -> r.nextString().trim().toIntOrNull()
        else -> { r.skipValue(); null }
    }

    private fun formatSure(sure: Int?): String {
        if (sure == null) return ""
        if (sure < 60) return "$sure sn"
        val m = sure / 60
        val s = sure % 60
        return if (s == 0) "$m dk" else "$m dk $s sn"
    }

    private fun formatDate(iso: String, zone: ZoneId): String {
        if (iso.isBlank()) return ""
        return try {
            val d = OffsetDateTime.parse(iso).atZoneSameInstant(zone)
            val day = d.dayOfMonth
            "${if (day < 10) "0$day" else "$day"} ${MONTHS[d.monthValue - 1]} ${d.year}"
        } catch (e: Exception) {
            iso.take(10)
        }
    }
}
