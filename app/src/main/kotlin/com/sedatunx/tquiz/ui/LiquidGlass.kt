package com.sedatunx.tquiz.ui

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.min

/**
 * Ortak gerçek zamanlı Liquid Glass parametreleri:
 * - Gölge ve düz kenar çizgisi olmadan yoğun backdrop blur
 * - Altından kartlar geçerken konveks mercek + prizmatik renk kırılması (AGSL, API 33+)
 * - API 31–32 cihazlarda donanımsal RenderEffect blur + yumuşak optik yansıma
 * - API 26–30 cihazlarda yüksek okunabilirlikli buzlu cam geri dönüşü
 */
@Immutable
data class GlassStyle(
    val blurRadius: Dp,
    val bevelWidth: Dp,
    val refraction: Dp,
    val chromatic: Dp,
    val tintTop: Color,
    val tintMid: Color,
    val tintBottom: Color,
    val sheenAlpha: Float,
    val fallbackTintTop: Color,
    val fallbackTintMid: Color,
    val fallbackTintBottom: Color
) {
    companion object {
        /** Alt kontrol çubuğu: renkli zemini canlı geçiren yoğun blur ve kırılma. */
        val Bar = GlassStyle(
            blurRadius = 24.dp,
            bevelWidth = 24.dp,
            refraction = 22.dp,
            chromatic = 4.0.dp,
            tintTop = Color(0x62FFFFFF),
            tintMid = Color(0x46F8FAFC),
            tintBottom = Color(0x5CFFFFFF),
            sheenAlpha = 0.30f,
            fallbackTintTop = Color(0xE8FFFFFF),
            fallbackTintMid = Color(0xDCF4F7FB),
            fallbackTintBottom = Color(0xE8FFFFFF)
        )

        /** Açılan paneller: net okunabilirlik + canlı renk kırılması. */
        val Panel = GlassStyle(
            blurRadius = 28.dp,
            bevelWidth = 26.dp,
            refraction = 20.dp,
            chromatic = 3.2.dp,
            tintTop = Color(0x8EFFFFFF),
            tintMid = Color(0x78F8FAFC),
            tintBottom = Color(0x88FFFFFF),
            sheenAlpha = 0.26f,
            fallbackTintTop = Color(0xF2FFFFFF),
            fallbackTintMid = Color(0xEAF5F7FA),
            fallbackTintBottom = Color(0xF2FFFFFF)
        )

        /** Üstteki yükleniyor ve yukarı çıkma damlaları: güçlü mercek ve prizma kırılması. */
        val Orb = GlassStyle(
            blurRadius = 20.dp,
            bevelWidth = 18.dp,
            refraction = 22.dp,
            chromatic = 4.5.dp,
            tintTop = Color(0x5EFFFFFF),
            tintMid = Color(0x40F8FAFC),
            tintBottom = Color(0x58FFFFFF),
            sheenAlpha = 0.36f,
            fallbackTintTop = Color(0xE8FFFFFF),
            fallbackTintMid = Color(0xDCF4F7FB),
            fallbackTintBottom = Color(0xE8FFFFFF)
        )
    }
}

/**
 * Arka plan katmanını tek seferde yakalayıp tüm cam yüzeyler ve sistem UI kenar blur'ları ile paylaşır.
 */
@Stable
class LiquidGlassState internal constructor(
    internal val backdropLayer: GraphicsLayer,
    private val contentVersionProvider: () -> Int
) {
    internal var sourceOriginInRoot by mutableStateOf(Offset.Zero)
    internal var sourceSize by mutableStateOf(IntSize.Zero)

    /** Çizim fazında okunarak yalnızca kaydırma / veri değiştiğinde cam katmanını yeniler. */
    internal fun readContentVersion(): Int = contentVersionProvider()
}

@Composable
fun rememberLiquidGlassState(contentVersion: () -> Int): LiquidGlassState {
    val backdropLayer = rememberGraphicsLayer()
    return remember(backdropLayer, contentVersion) {
        LiquidGlassState(backdropLayer, contentVersion)
    }
}

/** Kaydırılan içerik (arka plan + kart listesi) üzerine uygulanır. */
fun Modifier.liquidGlassSource(state: LiquidGlassState): Modifier = this
    .onGloballyPositioned { coords ->
        state.sourceOriginInRoot = coords.positionInRoot()
        state.sourceSize = coords.size
    }
    .drawWithContent {
        state.backdropLayer.record {
            this@drawWithContent.drawContent()
        }
        drawLayer(state.backdropLayer)
    }

/**
 * Sistem çubuklarının (durum çubuğu ve alt gezinme çubuğu) altında kayan kartları
 * dikişsiz şekilde blurlaştırarak ikonlarla çakışmayı önler.
 */
fun Modifier.liquidEdgeBlur(
    state: LiquidGlassState,
    isTop: Boolean,
    blurRadius: Dp = 14.dp
): Modifier = composed {
    val density = LocalDensity.current
    val localLayer = rememberGraphicsLayer()
    val blurPx = with(density) { blurRadius.toPx() }
    val hasHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    var originInRoot by remember { mutableStateOf(Offset.Zero) }

    val blurEffect = remember(blurPx, hasHardwareBlur) {
        if (hasHardwareBlur) {
            AndroidRenderEffect
                .createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        } else {
            null
        }
    }

    val maskBrush = remember(isTop) {
        if (isTop) {
            Brush.verticalGradient(
                0f to Color.Black,
                0.58f to Color.Black.copy(alpha = 0.88f),
                1f to Color.Transparent
            )
        } else {
            Brush.verticalGradient(
                0f to Color.Transparent,
                0.42f to Color.Black.copy(alpha = 0.88f),
                1f to Color.Black
            )
        }
    }

    val fallbackVeil = remember(isTop) {
        if (isTop) {
            Brush.verticalGradient(
                listOf(Color(0xD8DEE5EE), Color(0x88DEE5EE), Color.Transparent)
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.Transparent, Color(0x88DEE5EE), Color(0xD8DEE5EE))
            )
        }
    }

    val tintVeil = remember(isTop) {
        if (isTop) {
            Brush.verticalGradient(listOf(Color(0x42FFFFFF), Color.Transparent))
        } else {
            Brush.verticalGradient(listOf(Color.Transparent, Color(0x42FFFFFF)))
        }
    }

    this
        .onGloballyPositioned { coords ->
            originInRoot = coords.positionInRoot()
        }
        .graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawWithContent {
            state.readContentVersion()

            val w = size.width
            val h = size.height
            if (w < 1f || h < 1f || state.sourceSize.width < 1 || state.sourceSize.height < 1) return@drawWithContent

            if (blurEffect != null) {
                val pad = ceil(blurPx * 1.15f).toInt().coerceAtLeast(12)
                val totalW = ceil(w).toInt() + pad * 2
                val totalH = ceil(h).toInt() + pad * 2
                val dx = originInRoot.x - state.sourceOriginInRoot.x
                val dy = originInRoot.y - state.sourceOriginInRoot.y

                localLayer.renderEffect = blurEffect
                localLayer.record(size = IntSize(totalW, totalH)) {
                    clipRect(0f, 0f, totalW.toFloat(), totalH.toFloat()) {
                        translate(left = pad - dx, top = pad - dy) {
                            drawLayer(state.backdropLayer)
                        }
                    }
                }
                translate(left = -pad.toFloat(), top = -pad.toFloat()) {
                    drawLayer(localLayer)
                }
                drawRect(brush = tintVeil)
                drawRect(brush = maskBrush, blendMode = BlendMode.DstIn)
            } else {
                drawRect(brush = fallbackVeil)
            }
        }
}

/**
 * Gerçek zamanlı yoğun blur ve ışık kırılması uygulayan cam yüzey modifier'ı.
 * Gölge ve düz kenar çizgisi içermez; kenarlar alttaki kartların bükülmesi ve Fresnel ışımasıyla ayrılır.
 */
fun Modifier.liquidGlass(
    state: LiquidGlassState,
    shape: Shape,
    cornerRadius: Dp?,
    style: GlassStyle
): Modifier = composed {
    val density = LocalDensity.current
    val localLayer = rememberGraphicsLayer()
    val effectCache = remember { LiquidGlassEffectCache() }
    var originInRoot by remember { mutableStateOf(Offset.Zero) }

    val blurPx = with(density) { style.blurRadius.toPx() }
    val bevelPx = with(density) { style.bevelWidth.toPx() }
    val refractPx = with(density) { style.refraction.toPx() }
    val chromaticPx = with(density) { style.chromatic.toPx() }
    val cornerPxFixed = cornerRadius?.let { with(density) { it.toPx() } }

    val hasHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val tintBrush = remember(style, hasHardwareBlur) {
        if (hasHardwareBlur) {
            Brush.linearGradient(listOf(style.tintTop, style.tintMid, style.tintBottom))
        } else {
            Brush.linearGradient(
                listOf(style.fallbackTintTop, style.fallbackTintMid, style.fallbackTintBottom)
            )
        }
    }

    this
        .onGloballyPositioned { coords ->
            originInRoot = coords.positionInRoot()
        }
        .clip(shape)
        .drawWithContent {
            // Draw fazında içerik versiyonunu okuyarak kaydırmada yeniden kompozisyon olmadan güncellenir.
            state.readContentVersion()

            val w = size.width
            val h = size.height
            if (w >= 1f && h >= 1f && hasHardwareBlur && state.sourceSize.width >= 1 && state.sourceSize.height >= 1) {
                val pad = ceil(blurPx * 1.15f + refractPx + chromaticPx).toInt().coerceAtLeast(16)
                val totalW = ceil(w).toInt() + pad * 2
                val totalH = ceil(h).toInt() + pad * 2
                val dx = originInRoot.x - state.sourceOriginInRoot.x
                val dy = originInRoot.y - state.sourceOriginInRoot.y
                val resolvedCorner = (cornerPxFixed ?: (min(w, h) * 0.5f))
                    .coerceAtMost(min(w, h) * 0.5f)

                val composeEffect = effectCache.getOrCreate(
                    width = w,
                    height = h,
                    pad = pad.toFloat(),
                    totalW = totalW.toFloat(),
                    totalH = totalH.toFloat(),
                    cornerPx = resolvedCorner,
                    blurPx = blurPx,
                    bevelPx = bevelPx,
                    refractPx = refractPx,
                    chromaticPx = chromaticPx
                )
                localLayer.renderEffect = composeEffect
                localLayer.record(size = IntSize(totalW, totalH)) {
                    clipRect(0f, 0f, totalW.toFloat(), totalH.toFloat()) {
                        translate(left = pad - dx, top = pad - dy) {
                            drawLayer(state.backdropLayer)
                        }
                    }
                }
                translate(left = -pad.toFloat(), top = -pad.toFloat()) {
                    drawLayer(localLayer)
                }
            }

            // Yarı saydam buzlu renk örtüsü (blur/kırılma görünür kalırken metin ve ikonlar net okunur).
            drawRect(brush = tintBrush)

            // Yumuşak diyagonal iç cam yansıması (çizgi/gölge yerine ferah cam hacmi).
            val sheen = style.sheenAlpha
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = sheen),
                        Color.Transparent,
                        Color(0xFFE3DCFC).copy(alpha = sheen * 0.50f)
                    ),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )
            // Üst-sol odaklanmış hafif kostik parlaklık.
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = sheen * 0.62f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.22f, h * 0.14f),
                    radius = maxOf(w, h) * 0.6f
                )
            )

            drawContent()
        }
}

private class LiquidGlassEffectCache {
    private var lastKey: EffectKey? = null
    private var cachedEffect: androidx.compose.ui.graphics.RenderEffect? = null
    private var agslUnavailable = false

    fun getOrCreate(
        width: Float,
        height: Float,
        pad: Float,
        totalW: Float,
        totalH: Float,
        cornerPx: Float,
        blurPx: Float,
        bevelPx: Float,
        refractPx: Float,
        chromaticPx: Float
    ): androidx.compose.ui.graphics.RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null

        val key = EffectKey(
            w = width.toInt(),
            h = height.toInt(),
            pad = pad.toInt(),
            corner = (cornerPx * 10f).toInt(),
            blur = (blurPx * 10f).toInt(),
            bevel = (bevelPx * 10f).toInt(),
            refract = (refractPx * 10f).toInt(),
            chromatic = (chromaticPx * 10f).toInt()
        )
        if (key == lastKey && cachedEffect != null) return cachedEffect

        val blur = AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
        val finalEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !agslUnavailable) {
            createRefractionEffect(
                blur = blur,
                originX = pad,
                originY = pad,
                width = width,
                height = height,
                totalW = totalW,
                totalH = totalH,
                cornerPx = cornerPx,
                bevelPx = bevelPx,
                refractPx = refractPx,
                chromaticPx = chromaticPx
            ) ?: run {
                agslUnavailable = true
                blur
            }
        } else {
            blur
        }

        val composeEffect = finalEffect.asComposeRenderEffect()
        lastKey = key
        cachedEffect = composeEffect
        return composeEffect
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun createRefractionEffect(
        blur: AndroidRenderEffect,
        originX: Float,
        originY: Float,
        width: Float,
        height: Float,
        totalW: Float,
        totalH: Float,
        cornerPx: Float,
        bevelPx: Float,
        refractPx: Float,
        chromaticPx: Float
    ): AndroidRenderEffect? = try {
        val shader = RuntimeShader(LIQUID_GLASS_AGSL)
        shader.setFloatUniform("uOrigin", originX, originY)
        shader.setFloatUniform("uSize", width, height)
        shader.setFloatUniform("uTotalSize", totalW, totalH)
        shader.setFloatUniform("uCornerRadius", cornerPx)
        shader.setFloatUniform("uBevelWidth", bevelPx)
        shader.setFloatUniform("uRefraction", refractPx)
        shader.setFloatUniform("uChromatic", chromaticPx)
        val refraction = AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
        AndroidRenderEffect.createChainEffect(refraction, blur)
    } catch (_: Throwable) {
        null
    }

    private data class EffectKey(
        val w: Int,
        val h: Int,
        val pad: Int,
        val corner: Int,
        val blur: Int,
        val bevel: Int,
        val refract: Int,
        val chromatic: Int
    )
}

private const val LIQUID_GLASS_AGSL = """
uniform shader content;
uniform float2 uOrigin;
uniform float2 uSize;
uniform float2 uTotalSize;
uniform float uCornerRadius;
uniform float uBevelWidth;
uniform float uRefraction;
uniform float uChromatic;

float sdRoundedBox(float2 p, float2 halfSize, float r) {
    float2 q = abs(p) - halfSize + float2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
}

half4 main(float2 fragCoord) {
    float2 halfSize = max(uSize * 0.5, float2(1.0));
    float2 center = uOrigin + halfSize;
    float2 p = fragCoord - center;
    float r = min(uCornerRadius, min(halfSize.x, halfSize.y));

    float dist = sdRoundedBox(p, halfSize, r);
    if (dist > 1.0) {
        return content.eval(clamp(fragCoord, float2(0.0), uTotalSize));
    }

    float edgeDist = max(0.0, -dist);

    // Yuvarlak dikdörtgen ve dairelerde yüzey normalini sonlu farkla hesapla.
    float eps = 1.5;
    float dx = sdRoundedBox(p + float2(eps, 0.0), halfSize, r) - sdRoundedBox(p - float2(eps, 0.0), halfSize, r);
    float dy = sdRoundedBox(p + float2(0.0, eps), halfSize, r) - sdRoundedBox(p - float2(0.0, eps), halfSize, r);
    float2 grad = float2(dx, dy);
    float gLen = length(grad);
    float2 normal = gLen > 0.0001 ? grad / gLen : float2(0.0, -1.0);

    // Eğimli cam kenarında (bevel) dıştan içe konveks kırılma eğrisi.
    float t = clamp(edgeDist / max(uBevelWidth, 1.0), 0.0, 1.0);
    float bevelCurve = pow(max(1.0 - t, 0.0001), 2.15);

    // Camın orta gövdesinde hafif kubbe büyüteç etkisi: kartlar geçerken yumuşakça bükülür.
    float2 normCenter = p / halfSize;
    float centerDistSq = dot(normCenter, normCenter);
    float domeFactor = max(0.0, 1.0 - centerDistSq * 0.85);
    float2 domeOffset = -normCenter * (domeFactor * min(uSize.x, uSize.y) * 0.032);

    // Toplam Snell kırılma vektörü.
    float2 refractOffset = -normal * (bevelCurve * uRefraction) + domeOffset;

    // Prizmatik renk ayrışması (RGB kırılma indisleri).
    float disp = bevelCurve * uChromatic;
    float2 maxCoord = max(uTotalSize - float2(1.0), float2(0.0));
    float2 coordR = clamp(fragCoord + refractOffset + normal * disp, float2(0.0), maxCoord);
    float2 coordG = clamp(fragCoord + refractOffset, float2(0.0), maxCoord);
    float2 coordB = clamp(fragCoord + refractOffset - normal * disp, float2(0.0), maxCoord);

    half4 colR = content.eval(coordR);
    half4 colG = content.eval(coordG);
    half4 colB = content.eval(coordB);
    float3 rgb = float3(float(colR.r), float(colG.g), float(colB.b));

    // Kırılan ışığın kenarlarda oluşturduğu yumuşak Fresnel / kostik ışıma (düz çizgi yok).
    float2 lightDir = normalize(float2(-0.52, -0.85));
    float fresnel = pow(max(1.0 - t, 0.0001), 3.0);
    float specTop = pow(max(dot(normal, lightDir), 0.0001), 2.0) * fresnel;
    float specBottom = pow(max(dot(normal, -lightDir), 0.0001), 2.6) * fresnel;

    float luma = dot(rgb, float3(0.299, 0.587, 0.114));
    float causticBoost = mix(0.65, 1.38, clamp(luma, 0.0, 1.0));

    rgb += float3(0.96, 0.98, 1.0) * (specTop * 0.30 * causticBoost);
    rgb += float3(0.89, 0.91, 1.0) * (specBottom * 0.18 * causticBoost);

    // Dış kırılma şeridinde ince prizmatik ışık ayrışması.
    float prismArg = (edgeDist - 2.8) / 5.5;
    float prismBand = exp(-(prismArg * prismArg)) * (1.0 - t);
    float3 prism = float3(
        0.54 + 0.44 * normal.x,
        0.64 + 0.24 * normal.y,
        0.90 - 0.32 * normal.x
    );
    rgb += (prism - float3(0.58)) * (prismBand * 0.18);

    // Blur altındaki fıstık yeşili, mavi, sarı, turuncu ve kırmızı renkleri canlı tut.
    float gray = dot(rgb, float3(0.299, 0.587, 0.114));
    rgb = mix(float3(gray), rgb, 1.42);
    rgb = clamp(rgb, 0.0, 1.0);

    return half4(half3(rgb), colG.a);
}
"""
