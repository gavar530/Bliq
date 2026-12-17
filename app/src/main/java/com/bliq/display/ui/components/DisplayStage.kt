package com.bliq.display.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.LiveTokens
import com.bliq.display.model.TextAnimationType
import com.bliq.display.ui.i18n.LocalBliqStrings
import com.bliq.display.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val STAGE_PADDING_DP = 16
private const val MAX_TEXT_STRIP_WIDTH_PX = 60_000
private const val MIN_AUTO_SP = 12f
private const val MAX_AUTO_SP = 340f

private fun cyclePhase(t: Double, periodSec: Double): Float =
    ((t / periodSec) % 1.0).toFloat()

private fun trianglePhase(t: Double, halfPeriodSec: Double): Float {
    val x = (t / halfPeriodSec) % 2.0
    return (if (x < 1.0) x else 2.0 - x).toFloat()
}

private fun sinF(x: Double): Float = sin(x).toFloat()

private fun fitFontSizeSp(
    measurer: TextMeasurer,
    text: String,
    baseStyle: TextStyle,
    maxWidthPx: Int,
    maxHeightPx: Int,
    singleLine: Boolean
): Float {
    if (maxWidthPx <= 0 || maxHeightPx <= 0) return MIN_AUTO_SP
    return runCatching {
        val widestWords = text.split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedByDescending { it.length }
            .take(3)

        fun fits(fontSp: Float): Boolean {
            val style = baseStyle.copy(fontSize = fontSp.sp)
            if (singleLine) {
                val one = measurer.measure(
                    text = text,
                    style = style,
                    softWrap = false,
                    maxLines = 1
                )
                return one.size.width <= maxWidthPx && one.size.height <= maxHeightPx
            }
            val wrapped = measurer.measure(
                text = text,
                style = style,
                constraints = Constraints(maxWidth = maxWidthPx)
            )
            if (wrapped.size.height > maxHeightPx) return false
            for (word in widestWords) {
                val w = measurer.measure(
                    text = word,
                    style = style,
                    softWrap = false,
                    maxLines = 1
                ).size.width
                if (w > maxWidthPx) return false
            }
            return true
        }

        var low = MIN_AUTO_SP
        var high = MAX_AUTO_SP
        when {
            fits(high) -> high
            !fits(low) -> low
            else -> {
                repeat(10) {
                    val mid = (low + high) / 2f
                    if (fits(mid)) low = mid else high = mid
                }
                low
            }
        }
    }.getOrDefault(MIN_AUTO_SP)
}

@Composable
private fun StageText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = style,
        modifier = modifier.padding(horizontal = STAGE_PADDING_DP.dp)
    )
}

/**
 * Core display canvas used by live previews, demo cards, and full-screen stage.
 * - Live tokens {time}, {time12}, {date}, {day} refresh once per second when present.
 * - Supports 30s Peak Brightness visual boost (high-luminance crisp halo).
 * - Battery-aware: frame clock only runs when an animation or strobe is active.
 */
@Composable
fun DisplayStage(
    config: DisplayConfig,
    isPaused: Boolean = false,
    isPreview: Boolean = false,
    showPreviewBadge: Boolean = true,
    peakBoostActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safeConfig = remember(config) { config.sanitized() }
    val strings = LocalBliqStrings.current
    val glass = LocalGlassTokens.current

    val rawText = safeConfig.effectiveText
    val hasLiveTokens = remember(rawText) { LiveTokens.hasTokens(rawText) }
    val nowMillis by produceState(System.currentTimeMillis(), hasLiveTokens) {
        if (hasLiveTokens) {
            while (true) {
                value = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }
    val expandedText = if (hasLiveTokens) LiveTokens.expand(rawText, nowMillis) else rawText
    val displayText = (if (safeConfig.allCaps) expandedText.uppercase() else expandedText)
        .ifBlank { "TYPE HERE" }
    val animation = safeConfig.animation

    var timeScaled by remember { mutableDoubleStateOf(0.0) }
    val speedState = rememberUpdatedState(safeConfig.animationSpeed)
    val needsClock = animation != TextAnimationType.NONE ||
        safeConfig.backgroundStyle == BackgroundStyleType.STROBE

    LaunchedEffect(isPaused, needsClock) {
        if (isPaused || !needsClock) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000.0).coerceIn(0.0, 0.1)
            last = now
            timeScaled = (timeScaled + dt * speedState.value) % 100_000.0
        }
    }
    val clock: () -> Double = { timeScaled }

    val bgModifier = when {
        animation == TextAnimationType.DISCO -> Modifier.drawBehind {
            drawRect(Color.hsv(cyclePhase(clock(), 4.0) * 360f, 0.85f, 0.45f))
        }
        safeConfig.backgroundStyle == BackgroundStyleType.SOLID ->
            Modifier.background(safeConfig.backgroundColor)
        safeConfig.backgroundStyle == BackgroundStyleType.GRADIENT -> Modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    Color(safeConfig.gradientPreset.startArgb.toInt()),
                    Color(safeConfig.gradientPreset.endArgb.toInt())
                )
            )
        )
        else -> Modifier.drawBehind {
            val flashOn = trianglePhase(clock(), 1.1) > 0.5f
            drawRect(
                if (flashOn) safeConfig.backgroundColor
                else safeConfig.textColor.copy(alpha = 0.25f)
            )
        }
    }

    val stageShape = if (isPreview) RoundedCornerShape(22.dp) else RoundedCornerShape(0.dp)
    val borderModifier = if (safeConfig.neonBorder) {
        Modifier.border(
            width = if (isPreview) 3.dp else 6.dp,
            brush = Brush.linearGradient(
                listOf(safeConfig.textColor, Color(0xFFE88EC0), safeConfig.textColor)
            ),
            shape = stageShape
        )
    } else if (isPreview) {
        Modifier.border(
            width = 1.dp,
            color = glass.stageFrameBorder,
            shape = stageShape
        )
    } else {
        Modifier
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(stageShape)
            .then(bgModifier)
            .then(borderModifier)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        val systemDensity = LocalDensity.current
        val stageDensity = remember(systemDensity.density) { Density(systemDensity.density, 1f) }
        val boxWidthPx = with(systemDensity) { maxWidth.toPx() }.coerceAtLeast(1f)
        val boxHeightPx = with(systemDensity) { maxHeight.toPx() }.coerceAtLeast(1f)

        CompositionLocalProvider(LocalDensity provides stageDensity) {
            val textMeasurer = rememberTextMeasurer()

            val resolvedTextColor = if (animation == TextAnimationType.RAINBOW) {
                Color.hsv(cyclePhase(clock(), 3.0) * 360f, 0.92f, 1.0f)
            } else {
                safeConfig.textColor
            }

            val glowShadow = when {
                peakBoostActive -> Shadow(
                    color = resolvedTextColor.copy(alpha = 0.98f),
                    offset = Offset.Zero,
                    blurRadius = if (isPreview) 24f else 58f
                )
                safeConfig.neonGlow -> Shadow(
                    color = resolvedTextColor.copy(alpha = 0.85f),
                    offset = Offset.Zero,
                    blurRadius = if (isPreview) 20f else 46f
                )
                else -> null
            }

            val baseStyle = TextStyle(
                color = resolvedTextColor,
                fontFamily = safeConfig.fontStyle.fontFamily,
                fontWeight = safeConfig.fontStyle.defaultWeight,
                fontStyle = if (safeConfig.fontStyle.defaultItalic) FontStyle.Italic else FontStyle.Normal,
                letterSpacing = safeConfig.letterSpacingSp.sp,
                shadow = glowShadow,
                textAlign = TextAlign.Center
            )

            val isMarquee = animation == TextAnimationType.MARQUEE_LEFT ||
                animation == TextAnimationType.MARQUEE_RIGHT
            val isVerticalScroll = animation == TextAnimationType.SCROLL_UP ||
                animation == TextAnimationType.SCROLL_DOWN
            val isWaveRow = animation == TextAnimationType.WAVE &&
                displayText.length <= 28 && !displayText.contains('\n')

            val padPx = with(stageDensity) { STAGE_PADDING_DP.dp.toPx() }
            val animMargin = if (animation == TextAnimationType.PULSE) 0.9f else 1f
            val usableWidthPx = ((boxWidthPx - 2f * padPx) * 0.95f * animMargin).toInt().coerceAtLeast(8)
            val usableHeightPx = (boxHeightPx * 0.86f * animMargin).toInt().coerceAtLeast(8)

            val fontSp = remember(
                displayText,
                safeConfig.fontStyle,
                safeConfig.letterSpacingSp,
                safeConfig.autoFitSize,
                safeConfig.manualFontSizeSp,
                animation,
                boxWidthPx,
                boxHeightPx,
                isPreview
            ) {
                when {
                    !safeConfig.autoFitSize -> {
                        val scale = if (isPreview) 0.42f else 1.0f
                        (safeConfig.manualFontSizeSp * scale).coerceIn(12f, 340f)
                    }
                    isMarquee -> with(stageDensity) {
                        (boxHeightPx * 0.64f).toSp().value
                    }.coerceIn(16f, 320f)
                    isVerticalScroll -> {
                        val lineCount = displayText.count { it == '\n' } + 1
                        fitFontSizeSp(
                            measurer = textMeasurer,
                            text = displayText,
                            baseStyle = baseStyle,
                            maxWidthPx = usableWidthPx,
                            maxHeightPx = (boxHeightPx * 0.33f * lineCount.coerceIn(1, 6)).toInt(),
                            singleLine = false
                        )
                    }
                    isWaveRow -> fitFontSizeSp(
                        measurer = textMeasurer,
                        text = displayText,
                        baseStyle = baseStyle,
                        maxWidthPx = (usableWidthPx * 0.95f).toInt(),
                        maxHeightPx = usableHeightPx,
                        singleLine = true
                    )
                    else -> fitFontSizeSp(
                        measurer = textMeasurer,
                        text = displayText,
                        baseStyle = baseStyle,
                        maxWidthPx = usableWidthPx,
                        maxHeightPx = usableHeightPx,
                        singleLine = false
                    )
                }
            }

            val textStyle = baseStyle.copy(fontSize = fontSp.sp)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = if (safeConfig.mirrorHorizontal) -1f else 1f },
                contentAlignment = Alignment.Center
            ) {
                when (animation) {
                    TextAnimationType.MARQUEE_LEFT,
                    TextAnimationType.MARQUEE_RIGHT -> {
                        val singleLineText = displayText.replace("\n", "   ")
                        val strip = remember(singleLineText, textStyle) {
                            runCatching {
                                var layout = textMeasurer.measure(
                                    text = singleLineText,
                                    style = textStyle,
                                    softWrap = false,
                                    maxLines = 1
                                )
                                if (layout.size.width > MAX_TEXT_STRIP_WIDTH_PX) {
                                    val shrunkSp = (fontSp * MAX_TEXT_STRIP_WIDTH_PX / layout.size.width)
                                        .coerceAtLeast(10f)
                                    layout = textMeasurer.measure(
                                        text = singleLineText,
                                        style = textStyle.copy(fontSize = shrunkSp.sp),
                                        softWrap = false,
                                        maxLines = 1
                                    )
                                }
                                layout
                            }.getOrNull()
                        }
                        if (strip == null) {
                            StageText(singleLineText, textStyle)
                        } else {
                            val goesLeft = animation == TextAnimationType.MARQUEE_LEFT
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val textW = strip.size.width.toFloat()
                                val textH = strip.size.height.toFloat()
                                val travel = size.width + textW
                                if (travel > 1f) {
                                    val pxPerSec = size.width.toDouble() * 0.35
                                    val dist = ((clock() * pxPerSec) % travel.toDouble()).toFloat()
                                    val x = if (goesLeft) size.width - dist else -textW + dist
                                    drawText(
                                        textLayoutResult = strip,
                                        topLeft = Offset(x, (size.height - textH) / 2f)
                                    )
                                }
                            }
                        }
                    }

                    TextAnimationType.SCROLL_UP,
                    TextAnimationType.SCROLL_DOWN -> {
                        val block = remember(displayText, textStyle, usableWidthPx) {
                            runCatching {
                                textMeasurer.measure(
                                    text = displayText,
                                    style = textStyle,
                                    constraints = Constraints(maxWidth = usableWidthPx)
                                )
                            }.getOrNull()
                        }
                        if (block == null) {
                            StageText(displayText, textStyle)
                        } else {
                            val goesUp = animation == TextAnimationType.SCROLL_UP
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val blockW = block.size.width.toFloat()
                                val blockH = block.size.height.toFloat()
                                val travel = size.height + blockH
                                if (travel > 1f) {
                                    val pxPerSec = size.height.toDouble() * 0.25
                                    val dist = ((clock() * pxPerSec) % travel.toDouble()).toFloat()
                                    val y = if (goesUp) size.height - dist else -blockH + dist
                                    drawText(
                                        textLayoutResult = block,
                                        topLeft = Offset((size.width - blockW) / 2f, y)
                                    )
                                }
                            }
                        }
                    }

                    TextAnimationType.BOUNCE -> StageText(
                        text = displayText,
                        style = textStyle,
                        modifier = Modifier.graphicsLayer {
                            val up = sinF(trianglePhase(clock(), 1.1).toDouble() * PI)
                            translationY = -up * boxHeightPx * 0.14f
                        }
                    )

                    TextAnimationType.PULSE -> StageText(
                        text = displayText,
                        style = textStyle,
                        modifier = Modifier.graphicsLayer {
                            val s = 0.88f + trianglePhase(clock(), 1.1) * 0.20f
                            scaleX = s
                            scaleY = s
                        }
                    )

                    TextAnimationType.BLINK -> StageText(
                        text = displayText,
                        style = textStyle,
                        modifier = Modifier.graphicsLayer {
                            alpha = if (trianglePhase(clock(), 1.1) > 0.35f) 1f else 0.08f
                        }
                    )

                    TextAnimationType.SHAKE -> StageText(
                        text = displayText,
                        style = textStyle,
                        modifier = Modifier.graphicsLayer {
                            val t = clock()
                            translationX = sinF(t * 2.0 * PI * 5.0) * boxWidthPx * 0.012f
                            translationY = sinF(t * 2.0 * PI * 7.0) * boxHeightPx * 0.010f
                        }
                    )

                    TextAnimationType.ZOOM -> StageText(
                        text = displayText,
                        style = textStyle,
                        modifier = Modifier.graphicsLayer {
                            val c = min(1f, cyclePhase(clock(), 2.4) * 1.25f)
                            val eased = 1f - (1f - c) * (1f - c)
                            val s = 0.15f + 0.85f * eased
                            scaleX = s
                            scaleY = s
                            alpha = max(0.1f, eased)
                        }
                    )

                    TextAnimationType.FADE -> StageText(
                        text = displayText,
                        style = textStyle,
                        modifier = Modifier.graphicsLayer {
                            val p = trianglePhase(clock(), 1.6)
                            val smooth = p * p * (3f - 2f * p)
                            alpha = 0.10f + 0.90f * smooth
                        }
                    )

                    TextAnimationType.TYPEWRITER -> {
                        val length = displayText.length
                        var visible = ((clock() * 8.0) % (length + 6).toDouble()).toInt()
                            .coerceIn(1, max(1, length))
                        if (visible in 1 until length && Character.isHighSurrogate(displayText[visible - 1])) {
                            visible += 1
                        }
                        val hiddenStyle = SpanStyle(
                            color = Color.Transparent,
                            shadow = Shadow(Color.Transparent, Offset.Zero, 0f)
                        )
                        val typed = buildAnnotatedString {
                            append(displayText.substring(0, visible))
                            withStyle(hiddenStyle) { append(displayText.substring(visible)) }
                        }
                        Text(
                            text = typed,
                            style = textStyle,
                            modifier = Modifier.padding(horizontal = STAGE_PADDING_DP.dp)
                        )
                    }

                    TextAnimationType.WAVE -> {
                        if (isWaveRow) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                displayText.forEachIndexed { index, ch ->
                                    Text(
                                        text = ch.toString(),
                                        style = textStyle,
                                        modifier = Modifier.graphicsLayer {
                                            val phase = clock() / 2.4 * 2.0 * PI + index * 0.55
                                            translationY = sinF(phase) * boxHeightPx * 0.08f
                                        }
                                    )
                                }
                            }
                        } else {
                            StageText(
                                text = displayText,
                                style = textStyle,
                                modifier = Modifier.graphicsLayer {
                                    translationY = sinF(clock() / 2.4 * 2.0 * PI) * boxHeightPx * 0.07f
                                }
                            )
                        }
                    }

                    TextAnimationType.NONE,
                    TextAnimationType.RAINBOW,
                    TextAnimationType.DISCO -> StageText(displayText, textStyle)
                }
            }

            if (safeConfig.ledMatrixOverlay) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = if (isPreview) 10f else 18f
                    val stroke = if (isPreview) 1.5f else 2.5f
                    val gridColor = Color.Black.copy(alpha = 0.28f)
                    var x = 0f
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = stroke)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke)
                        y += step
                    }
                }
            }

            if (isPreview && showPreviewBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.58f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = strings.tapForFullScreen,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
