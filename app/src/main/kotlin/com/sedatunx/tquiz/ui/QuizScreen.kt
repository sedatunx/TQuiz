package com.sedatunx.tquiz.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sedatunx.tquiz.QuizViewModel
import com.sedatunx.tquiz.data.DurumFilter
import com.sedatunx.tquiz.data.Quiz
import com.sedatunx.tquiz.data.SiraMode
import com.sedatunx.tquiz.data.SoruFilter
import com.sedatunx.tquiz.data.SureFilter
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

private const val GITHUB_URL = "https://github.com/sedatunx/TQuiz"

private val BarHeight = 56.dp

private enum class Panel { NONE, STATUS, DERS, SEARCH, INFO, EXIT }

private val TrLocale: Locale = Locale.forLanguageTag("tr-TR")

/* ---------------------------------------------------------------------------------------------
 *  Temiz, düz ve yumuşak oldukça açık arka plan
 * ------------------------------------------------------------------------------------------- */

@Composable
private fun ColorfulGradientBackdrop(modifier: Modifier = Modifier) {
    Spacer(modifier.background(Palette.Bg))
}

/* ---------------------------------------------------------------------------------------------
 *  Ana ekran (tam ekran, renk geçişli açık mod, altta cam kontrol çubuğu)
 * ------------------------------------------------------------------------------------------- */

@Composable
fun QuizScreen(vm: QuizViewModel = viewModel()) {
    val context = LocalContext.current
    val activity = context as? Activity
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    val visible by vm.visible.collectAsStateWithLifecycle()
    val solved by vm.solved.collectAsStateWithLifecycle()
    val planned by vm.planned.collectAsStateWithLifecycle()
    val total by vm.total.collectAsStateWithLifecycle()
    val solvedCount by vm.solvedCount.collectAsStateWithLifecycle()
    val plannedCount by vm.plannedCount.collectAsStateWithLifecycle()
    val soru by vm.soru.collectAsStateWithLifecycle()
    val sure by vm.sure.collectAsStateWithLifecycle()
    val durum by vm.durum.collectAsStateWithLifecycle()
    val ders by vm.ders.collectAsStateWithLifecycle()
    val dersOptions by vm.dersOptions.collectAsStateWithLifecycle()
    val sira by vm.sira.collectAsStateWithLifecycle()
    val seed by vm.seed.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf(vm.initialQuery) }
    var panel by rememberSaveable { mutableStateOf(Panel.NONE) }
    var showLoadDone by remember { mutableStateOf(false) }
    var loadDonePlayed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.setQuery(query) }
    LaunchedEffect(Unit) { vm.events.collect { Toast.makeText(context, it, Toast.LENGTH_LONG).show() } }
    LaunchedEffect(visible != null) {
        if (visible != null && !loadDonePlayed) {
            loadDonePlayed = true
            showLoadDone = true
            delay(650)
            showLoadDone = false
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) vm.exportData(uri) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) vm.importData(uri) }
    val onExport = {
        if (solved.isEmpty() && planned.isEmpty()) Toast.makeText(context, "Yedeklenecek işaret yok", Toast.LENGTH_SHORT).show()
        else {
            val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
            exportLauncher.launch("tquiz_yedek_$stamp.json")
        }
    }
    val onImport = { importLauncher.launch(arrayOf("*/*")) }

    val listState = rememberLazyListState()
    BackHandler(enabled = panel != Panel.NONE) {
        panel = Panel.NONE
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.filter { it }.collect { focus.clearFocus() }
    }
    var filtersSeen by remember { mutableStateOf(false) }
    LaunchedEffect(query, soru, sure, durum, ders, sira, seed) {
        if (!filtersSeen) {
            filtersSeen = true
            return@LaunchedEffect
        }
        if (listState.firstVisibleItemIndex > 0) listState.scrollToItem(0)
    }
    LaunchedEffect(panel) {
        if (panel != Panel.SEARCH) { keyboard?.hide(); focus.clearFocus() }
    }

    val onStart = remember(context) { { q: Quiz -> openTelegram(context, q, group = false) } }
    val onGroup = remember(context) { { q: Quiz -> openTelegram(context, q, group = true) } }
    val onToggle = remember(vm) { { q: Quiz -> vm.toggleSolved(q.kod) } }
    val onPlan = remember(vm) { { q: Quiz -> vm.togglePlanned(q.kod) } }
    val filterCount = listOf(soru != SoruFilter.ALL, sure != SureFilter.ALL, durum != DurumFilter.ALL, ders != null).count { it }
    val filterActive = filterCount > 0 || sira != SiraMode.CHRONO
    val clearAll = { query = ""; vm.setQuery(""); vm.clearFilters(); vm.setSira(SiraMode.CHRONO) }
    val list = visible

    var restored by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(list) {
        if (list != null && !restored) {
            val saved = vm.lastKod
            if (saved != null) {
                val idx = list.indexOfFirst { it.kod == saved }
                if (idx >= 0) listState.scrollToItem(idx)
            }
            restored = true
        }
    }
    fun confirmExit() {
        val idx = listState.firstVisibleItemIndex
        vm.saveSession(if (idx >= 0) list?.getOrNull(idx)?.kod else null)
        activity?.finish()
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val glassState = rememberLiquidGlassState {
        listState.firstVisibleItemIndex * 100_000 +
            listState.firstVisibleItemScrollOffset +
            (list?.size ?: -1) * 7 +
            solvedCount * 13 +
            plannedCount * 19 +
            panel.ordinal * 3
    }

    Box(Modifier.fillMaxSize()) {
        // Renk geçişli canlı zemin ve kart listesi tek katmanda yakalanır;
        // cam yüzeyler buradan yoğun blur + optik kırılma örnekler.
        Box(Modifier.fillMaxSize().liquidGlassSource(glassState)) {
            ColorfulGradientBackdrop(Modifier.fillMaxSize())

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = statusTop + 14.dp,
                    bottom = navBottom + 20.dp + BarHeight + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                when {
                    list == null -> items(7, key = { "sk$it" }, contentType = { "skeleton" }) { SkeletonCard() }
                    list.isEmpty() -> item(key = "empty", contentType = { "empty" }) { EmptyState(onClear = clearAll) }
                    else -> items(list, key = { it.kod }, contentType = { "quiz" }) { q ->
                        QuizCard(q, q.kod in solved, q.kod in planned, onStart, onGroup, onPlan, onToggle)
                    }
                }
            }
        }

        // Sistem durum ve gezinme çubukları altında kartları yumuşakça blurlaştıran geçiş bantları.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(statusTop + 26.dp)
                .liquidEdgeBlur(glassState, isTop = true, blurRadius = 14.dp)
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(navBottom + 28.dp)
                .liquidEdgeBlur(glassState, isTop = false, blurRadius = 14.dp)
        )

        val scrolledPastFirst by remember {
            derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 120 }
        }
        var scrollPulse by remember { mutableStateOf(0) }
        var showScrollTop by remember { mutableStateOf(false) }
        LaunchedEffect(listState, scrolledPastFirst) {
            if (!scrolledPastFirst) {
                showScrollTop = false
                return@LaunchedEffect
            }
            snapshotFlow { listState.isScrollInProgress }
                .distinctUntilChanged()
                .filter { it }
                .collect { scrollPulse++ }
        }
        LaunchedEffect(scrolledPastFirst, scrollPulse, list != null) {
            if (scrolledPastFirst && list != null && scrollPulse > 0) {
                showScrollTop = true
                delay(1800)
                showScrollTop = false
            } else if (!scrolledPastFirst) {
                showScrollTop = false
            }
        }

        AnimatedVisibility(
            visible = list == null || showLoadDone,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = statusTop + 7.dp),
            enter = fadeIn(tween(150)), exit = fadeOut(tween(240))
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .liquidGlass(glassState, CircleShape, cornerRadius = null, style = GlassStyle.Orb),
                contentAlignment = Alignment.Center
            ) {
                if (list == null) Spinner(Modifier.size(23.dp))
                else Icon(Ico.Check, contentDescription = "Yüklendi", tint = Palette.PistachioDark, modifier = Modifier.size(20.dp))
            }
        }

        AnimatedVisibility(
            visible = list != null && !showLoadDone && showScrollTop,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = statusTop + 7.dp),
            enter = fadeIn(tween(150)) + slideInVertically(tween(190)) { -it / 2 },
            exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { -it / 2 }
        ) {
            Box(
                Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .testTag("scroll_top_button")
                    .pressable {
                        showScrollTop = false
                        scope.launch { listState.animateScrollToItem(0) }
                    }
                    .liquidGlass(glassState, CircleShape, cornerRadius = null, style = GlassStyle.Orb),
                contentAlignment = Alignment.Center
            ) {
                Icon(Ico.ArrowUp, contentDescription = "Başa dön", tint = Palette.Primary, modifier = Modifier.size(20.dp))
            }
        }

        if (panel != Panel.NONE) Box(Modifier.fillMaxSize().tap { panel = Panel.NONE })

        // Alt kontrol çubuğu konumu birebir korundu.
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(targetState = panel, transitionSpec = {
                val origin = TransformOrigin(0.5f, 1f)
                val ease = FastOutSlowInEasing
                (fadeIn(tween(180)) +
                    slideInVertically(tween(220, easing = ease)) { it / 6 } +
                    scaleIn(tween(220, easing = ease), initialScale = 0.95f, transformOrigin = origin)) togetherWith
                    (fadeOut(tween(140)) +
                        slideOutVertically(tween(180, easing = ease)) { it / 6 } +
                        scaleOut(tween(180, easing = ease), targetScale = 0.95f, transformOrigin = origin)) using
                    SizeTransform(clip = false) { _, _ -> tween(220, easing = ease) }
            }, label = "panel") { p ->
                when (p) {
                    Panel.NONE -> Spacer(Modifier.height(0.dp))
                    Panel.STATUS -> StatusPanel(glassState, total, list?.size ?: 0, solvedCount, plannedCount, durum, onDurum = vm::setDurum)
                    Panel.DERS -> DersPanel(
                        glassState = glassState,
                        total = total,
                        options = dersOptions,
                        selectedDers = ders,
                        onSelect = vm::setDers
                    )
                    Panel.SEARCH -> SearchFilterPanel(
                        glassState = glassState,
                        query = query,
                        onQuery = { query = it; vm.setQuery(it) },
                        soru = soru,
                        sure = sure,
                        sira = sira,
                        active = filterActive || query.isNotBlank(),
                        onSoru = vm::setSoru,
                        onSure = vm::setSure,
                        onSira = vm::setSira,
                        onReset = clearAll
                    )
                    Panel.INFO -> InfoBackupPanel(
                        glassState = glassState,
                        onGithub = { openUrl(context, GITHUB_URL) }, onExport = onExport, onImport = onImport
                    )
                    Panel.EXIT -> ExitPanel(
                        glassState = glassState,
                        onCancel = { panel = Panel.NONE },
                        onConfirm = { panel = Panel.NONE; confirmExit() }
                    )
                }
            }

            Spacer(Modifier.height(9.dp))
            BottomBar(
                glassState = glassState,
                panel = panel,
                statusDot = durum != DurumFilter.ALL,
                dersDot = ders != null,
                searchDot = query.isNotBlank() || soru != SoruFilter.ALL || sure != SureFilter.ALL || sira != SiraMode.CHRONO,
                onStatus = { panel = if (panel == Panel.STATUS) Panel.NONE else Panel.STATUS },
                onDers = { panel = if (panel == Panel.DERS) Panel.NONE else Panel.DERS },
                onSearch = { panel = if (panel == Panel.SEARCH) Panel.NONE else Panel.SEARCH },
                onInfo = { panel = if (panel == Panel.INFO) Panel.NONE else Panel.INFO },
                onClose = { panel = if (panel == Panel.EXIT) Panel.NONE else Panel.EXIT }
            )
        }
    }
}

private fun openTelegram(context: Context, quiz: Quiz, group: Boolean) {
    val key = if (group) "startgroup" else "start"
    val app = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=QuizBot&$key=${quiz.kod}"))
    val web = Intent(Intent.ACTION_VIEW, Uri.parse(if (group) quiz.groupLink else quiz.link))
    try {
        context.startActivity(app)
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(web)
        } catch (e2: ActivityNotFoundException) {
            Toast.makeText(context, "Telegram veya tarayıcı bulunamadı", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Tarayıcı bulunamadı", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun Spinner(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing)),
        label = "angle"
    )
    Canvas(modifier.graphicsLayer { rotationZ = angle }) {
        val w = 2.8.dp.toPx()
        val arcSize = Size(size.width - w, size.height - w)
        val topLeft = Offset(w / 2f, w / 2f)
        drawArc(
            color = Color(0x1F111827),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(w)
        )
        drawArc(
            color = Palette.Primary,
            startAngle = -90f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(w, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun ExitPanel(glassState: LiquidGlassState, onCancel: () -> Unit, onConfirm: () -> Unit) {
    PanelCard(glassState) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(34.dp).background(Palette.RedChipBg, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Ico.Close, contentDescription = null, tint = Palette.Red, modifier = Modifier.size(17.dp))
            }
            PanelTitle("TQuiz kapatılsın mı?")
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Son kaldığın quiz kaydedilecek. Uygulamadan çıkmak istiyor musun?",
            color = Palette.InkSoft,
            fontFamily = GeminiSans,
            fontSize = 13.5.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("exit_cancel_button")
                    .pressable(onClick = onCancel)
                    .background(Palette.GlassWellStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("Vazgeç", color = Palette.Ink, fontFamily = GeminiSans, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("exit_confirm_button")
                    .pressable(onClick = onConfirm)
                    .background(Palette.Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("Kapat", color = Palette.OnAccent, fontFamily = GeminiSans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BottomBar(
    glassState: LiquidGlassState,
    panel: Panel,
    statusDot: Boolean,
    dersDot: Boolean,
    searchDot: Boolean,
    onStatus: () -> Unit,
    onDers: () -> Unit,
    onSearch: () -> Unit,
    onInfo: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = PanelMaxWidth)
            .fillMaxWidth()
            .height(BarHeight)
            .liquidGlass(glassState, BarShape, cornerRadius = 28.dp, style = GlassStyle.Bar)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BarTab(Ico.Check, "Durum", "tab_status", panel == Panel.STATUS, Palette.PistachioDark, Palette.PistachioChipBg, statusDot, Modifier.weight(1f), onStatus)
        BarTab(Ico.Book, "Dersler", "tab_ders", panel == Panel.DERS, Palette.PurpleDark, Palette.PurpleChipBg, dersDot, Modifier.weight(1f), onDers)
        BarTab(Ico.Search, "Ara ve filtrele", "tab_search", panel == Panel.SEARCH, Palette.Primary, Palette.BlueChipBg, searchDot, Modifier.weight(1f), onSearch)
        BarTab(Ico.Info, "Bilgi ve ayarlar", "tab_info", panel == Panel.INFO, Palette.OrangeDark, Palette.OrangeChipBg, false, Modifier.weight(1f), onInfo)
        BarTab(Ico.Close, "Kapat", "tab_close", panel == Panel.EXIT, Palette.RedDark, Palette.RedChipBg, false, Modifier.weight(1f), onClose)
    }
}

@Composable
private fun BarTab(
    icon: ImageVector,
    description: String,
    tag: String,
    selected: Boolean,
    activeTint: Color,
    activeBg: Color,
    dot: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val highlight by animateColorAsState(
        if (selected) activeBg else activeBg.copy(alpha = 0f),
        tween(160),
        label = "tabBg"
    )
    val tint by animateColorAsState(
        if (selected) activeTint else Palette.Ink,
        tween(160),
        label = "tabTint"
    )
    Box(
        modifier
            .fillMaxHeight()
            .testTag(tag)
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.fillMaxSize().clip(CircleShape).background(highlight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(20.dp))
            }
            if (dot) Box(
                Modifier.align(Alignment.TopEnd)
                    .offset(x = 1.dp, y = 1.dp)
                    .size(8.dp)
                    .background(Palette.Red, CircleShape)
            )
        }
    }
}

@Composable
internal fun PanelCard(glassState: LiquidGlassState, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = PanelMaxWidth)
            .fillMaxWidth()
            .liquidGlass(glassState, PanelShape, cornerRadius = 28.dp, style = GlassStyle.Panel)
            .padding(18.dp),
        content = content
    )
}

@Composable
internal fun PanelTitle(text: String) {
    Text(
        text = text,
        color = Palette.Ink,
        fontFamily = GeminiSans,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchFilterPanel(
    glassState: LiquidGlassState,
    query: String,
    onQuery: (String) -> Unit,
    soru: SoruFilter,
    sure: SureFilter,
    sira: SiraMode,
    active: Boolean,
    onSoru: (SoruFilter) -> Unit,
    onSure: (SureFilter) -> Unit,
    onSira: (SiraMode) -> Unit,
    onReset: () -> Unit
) {
    PanelCard(glassState) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Palette.GlassWellStrong, CircleShape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Ico.Search, null, tint = Palette.Primary, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(color = Palette.Ink, fontFamily = GeminiSans, fontSize = 15.sp),
                cursorBrush = SolidColor(Palette.Primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.weight(1f).testTag("search_input"),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) Text("Quiz ara…", color = Palette.Placeholder, fontFamily = GeminiSans, fontSize = 15.sp)
                        inner()
                    }
                }
            )
            if (query.isNotEmpty()) {
                Box(
                    Modifier.minimumInteractiveComponentSize().size(32.dp).tap { onQuery("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Ico.Close, "Temizle", tint = Palette.Red, modifier = Modifier.size(16.dp))
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PanelTitle("Filtreler")
            if (active) {
                Text(
                    "Sıfırla",
                    color = Palette.Red,
                    fontFamily = GeminiSans,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.tap(onReset).padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
        Column(Modifier.heightIn(max = 270.dp).verticalScroll(rememberScrollState())) {
            FilterGroup("Sıralama", Ico.Shuffle, Palette.Orange) {
                Chip(SiraMode.CHRONO.label, sira == SiraMode.CHRONO, activeColor = Palette.Ink) { onSira(SiraMode.CHRONO) }
                Chip(SiraMode.SHUFFLE.label, sira == SiraMode.SHUFFLE, Ico.Shuffle, activeColor = Palette.Orange) { onSira(SiraMode.SHUFFLE) }
            }
            FilterGroup("Soru sayısı", Ico.List, Palette.Primary) {
                SoruFilter.entries.forEach { f -> Chip(f.label, f == soru, activeColor = Palette.Primary) { onSoru(f) } }
            }
            FilterGroup("Süre", Ico.Clock, Color(0xFFCA8A04)) {
                SureFilter.entries.forEach { f -> Chip(f.label, f == sure, activeColor = Palette.Ink) { onSure(f) } }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusPanel(
    glassState: LiquidGlassState,
    total: Int,
    results: Int,
    solved: Int,
    planned: Int,
    durum: DurumFilter,
    onDurum: (DurumFilter) -> Unit
) {
    PanelCard(glassState) {
        PanelTitle("Quiz durumu")
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatColumn("Sonuç", results, Palette.Primary, Palette.BlueChipBg, Ico.Search, Modifier.weight(1f))
            StatColumn("Toplam", total, Palette.Ink, Palette.GlassWellStrong, Ico.List, Modifier.weight(1f))
            StatColumn("Çözülen", solved, Palette.PistachioDark, Palette.PistachioChipBg, Ico.Check, Modifier.weight(1f))
            StatColumn("Planlı", planned, Palette.OrangeDark, Palette.OrangeChipBg, Ico.BookmarkFilled, Modifier.weight(1f))
        }
        FilterGroup("Durum", Ico.Check, Palette.PistachioDark) {
            DurumFilter.entries.forEach { d ->
                val activeBg = when (d) {
                    DurumFilter.SOLVED -> Palette.Pistachio
                    DurumFilter.PLANNED -> Palette.Orange
                    else -> Palette.Primary
                }
                val activeFg = if (d == DurumFilter.SOLVED) Palette.PistachioOn else Palette.OnAccent
                Chip(d.label, d == durum, activeColor = activeBg, activeText = activeFg) { onDurum(d) }
            }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: Int,
    accent: Color,
    bg: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .background(bg, RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
        Text(
            remember(value) { NumberFormat.getIntegerInstance(TrLocale).format(value) },
            color = accent,
            fontFamily = GeminiSans,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            color = Palette.InkSoft,
            fontFamily = GeminiSans,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(title: String, icon: ImageVector, iconColor: Color, content: @Composable FlowRowScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(13.dp))
            Text(
                text = title,
                color = Palette.InkSoft,
                fontFamily = GeminiSans,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun Chip(
    text: String,
    selected: Boolean,
    icon: ImageVector? = null,
    activeColor: Color = Palette.Primary,
    activeText: Color = Palette.OnAccent,
    onClick: () -> Unit
) {
    val bg = if (selected) activeColor else Palette.GlassWell
    val fg = if (selected) activeText else Palette.Ink
    Row(
        Modifier
            .pressable(onClick = onClick)
            .background(bg, CircleShape)
            .padding(horizontal = 13.dp, vertical = 8.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text,
            color = fg,
            fontFamily = GeminiSans,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

private val InfoLines = listOf(
    "Telegram QuizBot'taki, çoğunlukla KPSS konulu quizleri tek ekranda listeleyen, arayan ve filtreleyen kişisel bir arşivdir. Tüm quizleri kapsamaz.",
    "Bir quize dokunduğunuzda Telegram açılır; Telegram'ın yüklü ve hesabınızın açık olması gerekir.",
    "Çözüldü ve çözülecek işaretleri yalnızca bu cihazda saklanır. Kaybetmemek için aşağıdaki \"Yedekle\" seçeneğini kullanın."
)

private val WarningLines = listOf(
    "Uygulama içerik barındırmaz; yalnızca üçüncü kişilerin Telegram'da hazırladığı quizlerin bağlantılarını listeler.",
    "Quizlerde yayınevlerine ait görseller olabilir; telif hakkı ihlallerinden geliştirici sorumlu değildir.",
    "Quizlerin doğruluğu ve erişilebilirliği garanti edilmez."
)

@Composable
private fun InfoBackupPanel(glassState: LiquidGlassState, onGithub: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    PanelCard(glassState) {
        PanelTitle("Bilgi ve ayarlar")
        Column(
            Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()).padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Uygulama hakkında", color = Palette.Ink, fontFamily = GeminiSans, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            InfoLines.forEach { InfoBullet(it, Palette.Primary) }
            Spacer(Modifier.height(2.dp))
            Text("Uyarılar", color = Palette.Ink, fontFamily = GeminiSans, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            WarningLines.forEach { InfoBullet(it, Palette.Red) }
            Spacer(Modifier.height(2.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .pressable(onClick = onGithub)
                    .background(Palette.GlassWellStrong, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(36.dp).background(Palette.Ink, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Ico.Code, null, tint = Palette.Yellow, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Açık kaynak kod", color = Palette.Ink, fontFamily = GeminiSans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text("github.com/sedatunx/TQuiz", color = Palette.PrimaryDark, fontFamily = GeminiSans, fontSize = 12.sp)
                }
            }
            ActionRow(Ico.Download, Palette.PistachioChipBg, Palette.PistachioDark, "Yedekle", "İşaretleri dosyaya aktar", onExport)
            ActionRow(Ico.Upload, Palette.BlueChipBg, Palette.Primary, "Geri yükle", "Yedek dosyasından içe aktar", onImport)
        }
    }
}

@Composable
private fun InfoBullet(text: String, dotColor: Color) {
    Row(verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 7.dp).size(6.dp).background(dotColor, CircleShape))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Palette.InkSoft, fontFamily = GeminiSans, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    badgeBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick)
            .background(Palette.GlassWell, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(36.dp).background(badgeBg, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = Palette.Ink, fontFamily = GeminiSans, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Palette.InkSoft, fontFamily = GeminiSans, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SkeletonCard() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Palette.Card)
            .border(1.dp, Palette.CardBorder, CardShape)
            .graphicsLayer { alpha = pulse }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.fillMaxWidth(0.86f).height(14.dp).background(Palette.SurfaceMuted, CircleShape))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.width(62.dp).height(20.dp).background(Palette.BlueChipBg, RoundedCornerShape(8.dp)))
            Box(Modifier.width(50.dp).height(20.dp).background(Palette.OrangeChipBg, RoundedCornerShape(8.dp)))
            Box(Modifier.width(74.dp).height(20.dp).background(Palette.YellowChipBg, RoundedCornerShape(8.dp)))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.weight(1f).height(35.dp).background(Palette.PrimarySoft, CircleShape))
            Box(Modifier.weight(1f).height(35.dp).background(Color(0xFFEDE9FE), CircleShape))
            Box(Modifier.size(35.dp).background(Palette.OrangeChipBg, CircleShape))
            Box(Modifier.size(35.dp).background(Palette.PistachioChipBg, CircleShape))
        }
    }
}

@Composable
private fun EmptyState(onClear: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Palette.SurfaceRaised)
            .border(1.dp, Palette.CardBorder, CardShape)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(54.dp).background(Palette.YellowChipBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Ico.Search, contentDescription = null, tint = Palette.OrangeDark, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("Sonuç bulunamadı", color = Palette.Ink, fontFamily = GeminiSans, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(
            "Arama veya filtreleri değiştirmeyi deneyin.",
            color = Palette.InkSoft,
            fontFamily = GeminiSans,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .height(40.dp)
                .testTag("empty_clear_button")
                .pressable(onClick = onClear)
                .background(Palette.Primary, CircleShape)
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Filtreleri temizle", color = Palette.OnAccent, fontFamily = GeminiSans, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
