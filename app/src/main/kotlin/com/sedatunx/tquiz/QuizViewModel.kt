package com.sedatunx.tquiz

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sedatunx.tquiz.data.DersOption
import com.sedatunx.tquiz.data.DurumFilter
import com.sedatunx.tquiz.data.Quiz
import com.sedatunx.tquiz.data.QuizLoader
import com.sedatunx.tquiz.data.SiraMode
import com.sedatunx.tquiz.data.SoruFilter
import com.sedatunx.tquiz.data.SureFilter
import com.sedatunx.tquiz.data.TextUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import kotlin.random.Random

internal data class Criteria(
    val query: String,
    val soru: SoruFilter,
    val sure: SureFilter,
    val durum: DurumFilter,
    val ders: String?,
    val sira: SiraMode,
    val seed: Long
)

@OptIn(FlowPreview::class)
class QuizViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("tquiz_prefs", Context.MODE_PRIVATE)

    /** Son kapatmada kaydedilen arama metni (uygulama açılışında geri yüklenir). */
    val initialQuery: String = prefs.getString(KEY_QUERY, null) ?: ""

    private val all = MutableStateFlow<List<Quiz>?>(null)

    private val _solved = MutableStateFlow<Set<String>>(
        prefs.getStringSet(KEY_SOLVED, emptySet())?.toSet() ?: emptySet()
    )
    private val _planned = MutableStateFlow<Set<String>>(
        prefs.getStringSet(KEY_PLANNED, emptySet())?.toSet() ?: emptySet()
    )
    private val _query = MutableStateFlow(initialQuery)
    private val _soru = MutableStateFlow(readEnum(KEY_SORU, SoruFilter.ALL))
    private val _sure = MutableStateFlow(readEnum(KEY_SURE, SureFilter.ALL))
    private val _durum = MutableStateFlow(readEnum(KEY_DURUM, DurumFilter.ALL))
    private val _ders = MutableStateFlow<String?>(prefs.getString(KEY_DERS, null)?.takeIf { it.isNotBlank() })
    private val _sira = MutableStateFlow(SiraMode.entries.getOrNull(prefs.getInt(KEY_SIRA, 0)) ?: SiraMode.CHRONO)
    private val _seed = MutableStateFlow(prefs.getLong(KEY_SEED, 1L))

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    /** Kısa bilgi mesajları (Toast olarak gösterilir). */
    val events: SharedFlow<String> = _events.asSharedFlow()

    val solved: StateFlow<Set<String>> = _solved.asStateFlow()
    val planned: StateFlow<Set<String>> = _planned.asStateFlow()
    val soru: StateFlow<SoruFilter> = _soru.asStateFlow()
    val sure: StateFlow<SureFilter> = _sure.asStateFlow()
    val durum: StateFlow<DurumFilter> = _durum.asStateFlow()
    val ders: StateFlow<String?> = _ders.asStateFlow()
    val sira: StateFlow<SiraMode> = _sira.asStateFlow()
    val seed: StateFlow<Long> = _seed.asStateFlow()

    /** JSON'dan türetilen ders listesi ve her dersteki toplam quiz sayısı ("Diğerleri" en sonda). */
    val dersOptions: StateFlow<List<DersOption>> = all
        .map { list ->
            if (list == null) emptyList()
            else {
                val counts = LinkedHashMap<String, Int>()
                for (q in list) {
                    if (q.ders.isNotEmpty()) {
                        counts[q.ders] = (counts[q.ders] ?: 0) + 1
                    }
                }
                counts.entries
                    .map { DersOption(it.key, it.value) }
                    .sortedWith(compareBy<DersOption> { it.name.equals("Diğerleri", ignoreCase = true) }.thenByDescending { it.count })
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val total: StateFlow<Int> = all
        .map { it?.size ?: 0 }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    /** Çözülen / çözülecek sayıları (yalnızca mevcut quiz listesindekiler sayılır). */
    val solvedCount: StateFlow<Int> = combine(all, _solved) { l, set ->
        if (l == null) 0 else l.count { it.kod in set }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val plannedCount: StateFlow<Int> = combine(all, _planned) { l, set ->
        if (l == null) 0 else l.count { it.kod in set }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    /** Uygulama açılışında okunan, en son kalınan yerdeki quizin kodu. */
    val lastKod: String? = prefs.getString(KEY_LAST, null)

    private val order = combine(_sira, _seed) { m, sd -> m to sd }
    private val durumAndDers = combine(_durum, _ders) { d, ders -> d to ders }

    private val criteria = combine(_query.debounce(160), _soru, _sure, durumAndDers, order) { q, s, u, dd, o ->
        Criteria(q, s, u, dd.first, dd.second, o.first, o.second)
    }

    /** null = henüz yükleniyor. */
    val visible: StateFlow<List<Quiz>?> = combine(all, criteria, _solved, _planned) { list, c, solved, planned ->
        if (list == null) null else applyFilters(list, c, solved, planned)
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch(Dispatchers.Default) {
            all.value = try {
                QuizLoader.load(getApplication())
            } catch (t: Throwable) {
                emptyList()
            }
        }
    }

    /**
     * Oturumu kaydeder: kalınan yer (null = en üst), arama metni ve tüm filtreler.
     * Sıralama ve karışım tohumu zaten seçildiği anda kaydedilir. Kullanıcı kapatmayı onayladığında çağrılır.
     */
    fun saveSession(kod: String?) {
        val e = prefs.edit()
        if (kod == null) e.remove(KEY_LAST) else e.putString(KEY_LAST, kod)
        if (_ders.value == null) e.remove(KEY_DERS) else e.putString(KEY_DERS, _ders.value)
        e.putString(KEY_QUERY, _query.value)
            .putString(KEY_SORU, _soru.value.name)
            .putString(KEY_SURE, _sure.value.name)
            .putString(KEY_DURUM, _durum.value.name)
            .apply()
    }

    private inline fun <reified E : Enum<E>> readEnum(key: String, default: E): E {
        val name = prefs.getString(key, null) ?: return default
        return enumValues<E>().firstOrNull { it.name == name } ?: default
    }

    fun setQuery(q: String) { _query.value = q }
    fun setSoru(v: SoruFilter) { _soru.value = v }
    fun setSure(v: SureFilter) { _sure.value = v }
    fun setDurum(v: DurumFilter) { _durum.value = v }
    fun setDers(v: String?) {
        val clean = v?.takeIf { it.isNotBlank() }
        _ders.value = if (clean != null && clean == _ders.value) null else clean
    }

    /** Karışık seçilince (veya tekrar dokununca) yeni bir karışım üretilir; seçim ve karışım kalıcıdır. */
    fun setSira(m: SiraMode) {
        if (m == SiraMode.SHUFFLE) _seed.value = Random.nextLong()
        _sira.value = m
        prefs.edit().putInt(KEY_SIRA, m.ordinal).putLong(KEY_SEED, _seed.value).apply()
    }

    fun clearFilters() {
        _soru.value = SoruFilter.ALL
        _sure.value = SureFilter.ALL
        _durum.value = DurumFilter.ALL
        _ders.value = null
    }

    /** Çözüldü işareti; çözüldü olarak işaretlenen quiz çözülecekler listesinden otomatik çıkar. */
    fun toggleSolved(kod: String) {
        val nowSolved = kod !in _solved.value
        _solved.update { if (nowSolved) it + kod else it - kod }
        persistSolved()
        if (nowSolved && kod in _planned.value) {
            _planned.update { it - kod }
            persistPlanned()
        }
    }

    /** "Çözülecekler" işareti. */
    fun togglePlanned(kod: String) {
        _planned.update { if (kod in it) it - kod else it + kod }
        persistPlanned()
    }

    private fun persistSolved() {
        prefs.edit().putStringSet(KEY_SOLVED, _solved.value.toHashSet()).apply()
    }

    private fun persistPlanned() {
        prefs.edit().putStringSet(KEY_PLANNED, _planned.value.toHashSet()).apply()
    }

    /** Biçim: { aktarim_tarihi, sayi, cozulenler: [...], planlananlar: [...] } */
    fun exportData(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val solvedCodes = _solved.value.sorted()
                val plannedCodes = _planned.value.sorted()
                val json = JSONObject()
                json.put("aktarim_tarihi", Instant.now().toString())
                json.put("sayi", solvedCodes.size)
                json.put("cozulenler", JSONArray(solvedCodes))
                json.put("planlananlar", JSONArray(plannedCodes))
                val out = getApplication<Application>().contentResolver.openOutputStream(uri, "wt")
                    ?: throw IllegalStateException("stream")
                out.use { it.write(json.toString(2).toByteArray(Charsets.UTF_8)) }
                _events.emit("Yedeklendi: ${solvedCodes.size} çözülen, ${plannedCodes.size} çözülecek")
            } catch (e: Exception) {
                _events.emit("Yedekleme başarısız oldu")
            }
        }
    }

    /** Yedeği mevcut işaretlerle birleştirir (silme yapmaz). Düz kod dizisi veya { cozulenler, planlananlar } kabul eder. */
    fun importData(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val input = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("stream")
                val text = input.use { it.readBytes().toString(Charsets.UTF_8) }
                val t = text.trim().removePrefix("\uFEFF")

                val solvedArr: JSONArray?
                val plannedArr: JSONArray?
                if (t.startsWith("[")) {
                    solvedArr = JSONArray(t)
                    plannedArr = null
                } else {
                    val o = JSONObject(t)
                    solvedArr = o.optJSONArray("cozulenler")
                    plannedArr = o.optJSONArray("planlananlar")
                    if (solvedArr == null && plannedArr == null) throw IllegalArgumentException("format")
                }

                val solvedCodes = readCodes(solvedArr)
                val plannedCodes = readCodes(plannedArr)

                val newSolved = solvedCodes.filter { it !in _solved.value }.toSet()
                val newPlanned = plannedCodes.filter { it !in _planned.value }.toSet()
                val same = (solvedCodes.size - newSolved.size) + (plannedCodes.size - newPlanned.size)

                if (newSolved.isNotEmpty()) {
                    _solved.update { it + newSolved }
                    persistSolved()
                }
                if (newPlanned.isNotEmpty()) {
                    _planned.update { it + newPlanned }
                    persistPlanned()
                }
                _events.emit(
                    "Geri yüklendi: ${newSolved.size} çözülen, ${newPlanned.size} çözülecek eklendi" +
                        if (same > 0) " ($same zaten vardı)" else ""
                )
            } catch (e: Exception) {
                _events.emit("Dosya okunamadı. Geçerli bir yedek dosyası seçin")
            }
        }
    }

    private fun readCodes(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val e = arr.opt(i)
            val kod = when (e) {
                is String -> e
                is JSONObject -> e.optString("kod", "")
                else -> ""
            }.trim()
            if (kod.isNotEmpty()) out.add(kod)
        }
        return out
    }

    private fun applyFilters(list: List<Quiz>, c: Criteria, solved: Set<String>, planned: Set<String>): List<Quiz> {
        val base = filterOnly(list, c, solved, planned)
        return if (c.sira == SiraMode.SHUFFLE) shuffleStable(base, c.seed) else base
    }

    /** Aynı tohumla her zaman aynı sıra çıkar; filtre/çözüldü değişince diğer quizlerin yeri oynamaz. */
    private fun shuffleStable(list: List<Quiz>, seed: Long): List<Quiz> {
        val keys = LongArray(list.size) { mix(list[it].kod.hashCode().toLong() xor seed) }
        return list.indices.sortedBy { keys[it] }.map { list[it] }
    }

    private fun mix(x0: Long): Long {
        var x = x0 + -7046029254386353131L
        x = (x xor (x ushr 30)) * -4658895280553007687L
        x = (x xor (x ushr 27)) * -7723592293110705685L
        return x xor (x ushr 31)
    }

    private fun filterOnly(list: List<Quiz>, c: Criteria, solved: Set<String>, planned: Set<String>): List<Quiz> {
        val tokens = TextUtils.norm(c.query).split(' ').filter { it.isNotEmpty() }
        val noText = tokens.isEmpty()
        val noFilters = c.soru == SoruFilter.ALL && c.sure == SureFilter.ALL && c.durum == DurumFilter.ALL && c.ders == null
        if (noText && noFilters) return list
        return list.filter { q ->
            (noText || tokens.all { q.search.contains(it) }) &&
                (c.ders == null || q.ders == c.ders) &&
                c.soru.matches(q.soru) &&
                c.sure.matches(q.sure) &&
                when (c.durum) {
                    DurumFilter.ALL -> true
                    DurumFilter.SOLVED -> q.kod in solved
                    DurumFilter.UNSOLVED -> q.kod !in solved
                    DurumFilter.PLANNED -> q.kod in planned
                }
        }
    }

    private companion object {
        const val KEY_SOLVED = "solved_codes"
        const val KEY_PLANNED = "planned_codes"
        const val KEY_LAST = "last_position_kod"
        const val KEY_QUERY = "last_query"
        const val KEY_SORU = "last_soru"
        const val KEY_SURE = "last_sure"
        const val KEY_DURUM = "last_durum"
        const val KEY_DERS = "last_ders"
        const val KEY_SIRA = "sira_mode"
        const val KEY_SEED = "sira_seed"
    }
}
