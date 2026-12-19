package com.sedatunx.tquiz.data

import java.text.Normalizer
import java.util.Locale

/** Başlık temizleme ve Türkçe karakter duyarsız arama metni üretimi. */
object TextUtils {
    private val TR: Locale = Locale.forLanguageTag("tr-TR")

    private val TITLE_RE = Regex("'\\s*([\\s\\S]*?)\\s*'\\s*testi", RegexOption.IGNORE_CASE)
    private val TAIL_RE = Regex("['\"]?\\s*testi\\b[\\s\\S]*$", RegexOption.IGNORE_CASE)
    private val URL_RE = Regex("https?://\\S+", RegexOption.IGNORE_CASE)
    private val MENTION_RE = Regex("@\\S+")
    private val SPACES_RE = Regex("\\s{2,}")

    fun norm(input: String): String {
        val lowered = Normalizer.normalize(input, Normalizer.Form.NFKC).lowercase(TR)
        val decomposed = Normalizer.normalize(lowered, Normalizer.Form.NFD)
        val sb = StringBuilder(decomposed.length)
        for (ch in decomposed) {
            if (Character.getType(ch) == Character.NON_SPACING_MARK.toInt()) continue
            sb.append(if (ch == 'ı') 'i' else ch)
        }
        return sb.toString()
    }

    fun cleanTitle(raw: String): String {
        if (raw.isBlank()) return "İsimsiz Quiz"
        val m = TITLE_RE.find(raw)
        var t = if (m != null) m.groupValues[1] else raw.replace(TAIL_RE, "")
        t = t.replace(URL_RE, " ").replace(MENTION_RE, " ")
        t = trimDecor(t)
        t = t.replace(SPACES_RE, " ").trim()
        if (t.isNotEmpty()) return t
        val inner = m?.groupValues?.get(1)?.trim()
        return if (!inner.isNullOrEmpty()) inner else raw
    }

    private fun trimDecor(s: String): String {
        val cps = s.codePoints().toArray()
        var start = 0
        var end = cps.size
        while (start < end && isDecor(cps[start])) start++
        while (end > start && (isDecor(cps[end - 1]) || isTrailPunct(cps[end - 1]))) end--
        return String(cps, start, end - start)
    }

    private fun isTrailPunct(cp: Int): Boolean =
        cp == '-'.code || cp == 0x2013 || cp == 0x2014 || cp == '/'.code || cp == '|'.code || cp == ':'.code

    private fun isDecor(cp: Int): Boolean {
        if (Character.isWhitespace(cp) || Character.isSpaceChar(cp)) return true
        if (cp == '\''.code || cp == '"'.code || cp == 0xFE0F || cp == 0x200D || cp == 0x20E3) return true
        if (cp == 0x203C || cp == 0x2049 || cp == 0x2122 || cp == 0x2139 || cp == 0x24C2) return true
        if (cp in 0x1F000..0x1FAFF) return true
        if (cp in 0x2190..0x21FF) return true
        if (cp in 0x2300..0x23FF) return true
        if (cp in 0x2600..0x27BF) return true
        if (cp in 0x2B00..0x2BFF) return true
        return Character.getType(cp) == Character.OTHER_SYMBOL.toInt()
    }
}
