package com.bliq.display.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bliq.display.ai.OfflineBliqAssistant
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import com.bliq.display.ui.components.DisplayStage
import com.bliq.display.ui.i18n.LocalBliqStrings
import kotlinx.coroutines.delay

private const val PEAK_BOOST_SECONDS = 30

@Composable
fun FullScreenDisplay(
    config: DisplayConfig,
    onToggleMirror: () -> Unit,
    onCycleOrientation: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val s = LocalBliqStrings.current

    var showOverlay by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var isTouchLocked by remember(config.touchLockInFullScreen) {
        mutableStateOf(config.touchLockInFullScreen)
    }
    var transientBanner by remember { mutableStateOf<String?>(null) }

    var brightness by remember {
        val current = activity?.window?.attributes?.screenBrightness ?: -1f
        mutableFloatStateOf(if (current in 0.1f..1.0f) current else 0.85f)
    }
    var prePeakBrightness by remember { mutableFloatStateOf(brightness) }
    var peakRemainingSec by remember(config.peakBrightness30s) {
        mutableIntStateOf(if (config.peakBrightness30s) PEAK_BOOST_SECONDS else 0)
    }
    val isPeakActive = peakRemainingSec > 0

    // Smart Auto-Orientation: resolves SMART to optimal Landscape or Portrait from text & motion.
    val resolvedOrientation = remember(config.orientationMode, config.text, config.animation) {
        if (config.orientationMode == ScreenOrientationMode.SMART) {
            OfflineBliqAssistant.recommendFullScreenOrientation(config)
        } else {
            config.orientationMode
        }
    }

    BackHandler {
        if (isTouchLocked) {
            transientBanner = s.fsLockedBanner
        } else {
            onExit()
        }
    }

    LaunchedEffect(Unit) {
        delay(3_200L)
        showHint = false
    }

    LaunchedEffect(transientBanner) {
        if (transientBanner != null) {
            delay(1_800L)
            transientBanner = null
        }
    }

    // 30-Second Peak Brightness Hardware + HDR Boost Engine
    LaunchedEffect(isPeakActive) {
        val window = activity?.window ?: return@LaunchedEffect
        if (isPeakActive) {
            prePeakBrightness = brightness
            runCatching {
                val lp = window.attributes
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
                window.attributes = lp
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    window.colorMode = ActivityInfo.COLOR_MODE_HDR
                }
            }
            while (peakRemainingSec > 0) {
                delay(1_000L)
                peakRemainingSec -= 1
            }
            // Restore previous brightness & default color mode cleanly after 30s
            runCatching {
                val lp = window.attributes
                lp.screenBrightness = prePeakBrightness
                window.attributes = lp
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    window.colorMode = ActivityInfo.COLOR_MODE_DEFAULT
                }
            }
            transientBanner = s.fsPeakEnded
        }
    }

    // Screen orientation (restored on exit).
    DisposableEffect(activity, resolvedOrientation) {
        val previousOrientation = activity?.requestedOrientation
            ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (activity != null) {
            runCatching {
                activity.requestedOrientation = when (resolvedOrientation) {
                    ScreenOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    ScreenOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    ScreenOrientationMode.AUTO,
                    ScreenOrientationMode.SMART -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }
        onDispose {
            if (activity != null) {
                runCatching { activity.requestedOrientation = previousOrientation }
            }
        }
    }

    // Keep-awake flag + immersive full screen (system bars come back on exit).
    DisposableEffect(activity, config.keepScreenOn) {
        val window = activity?.window
        if (window != null) {
            if (config.keepScreenOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Brightness & HDR colorMode restored to system defaults when leaving full screen.
    DisposableEffect(activity) {
        val window = activity?.window
        val previousBrightness = window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        val previousColorMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            window?.colorMode ?: ActivityInfo.COLOR_MODE_DEFAULT
        } else {
            ActivityInfo.COLOR_MODE_DEFAULT
        }
        onDispose {
            if (window != null) {
                runCatching {
                    val params = window.attributes
                    params.screenBrightness = previousBrightness
                    window.attributes = params
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        window.colorMode = previousColorMode
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isTouchLocked) {
                detectTapGestures(
                    onTap = {
                        showHint = false
                        if (isTouchLocked) {
                            transientBanner = s.fsLockedBanner
                        } else {
                            showOverlay = !showOverlay
                        }
                    },
                    onDoubleTap = {
                        if (!isTouchLocked) {
                            isPaused = !isPaused
                            transientBanner = if (isPaused) s.fsPaused else s.fsResumed
                        } else {
                            transientBanner = s.fsLockedBanner
                        }
                    },
                    onLongPress = {
                        if (isTouchLocked) {
                            isTouchLocked = false
                            showOverlay = true
                            transientBanner = s.fsUnlockedBanner
                        }
                    }
                )
            }
            .pointerInput(isTouchLocked) {
                if (isTouchLocked) return@pointerInput
                detectVerticalDragGestures { _, dragAmount ->
                    if (peakRemainingSec > 0) peakRemainingSec = 0
                    val delta = -dragAmount / 900f
                    val next = (brightness + delta).coerceIn(0.1f, 1.0f)
                    brightness = next
                    activity?.window?.let { win ->
                        val lp = win.attributes
                        lp.screenBrightness = brightness
                        win.attributes = lp
                    }
                    transientBanner = "${s.fsBrightness}: ${(brightness * 100).toInt()}%"
                }
            }
    ) {
        DisplayStage(
            config = config,
            isPaused = isPaused,
            isPreview = false,
            peakBoostActive = isPeakActive,
            modifier = Modifier.fillMaxSize()
        )

        // Live 30s Peak Brightness Countdown Pill
        AnimatedVisibility(
            visible = isPeakActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .safeDrawingPadding()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xD91A1200))
                    .border(1.dp, Color(0xFFFFD60A), RoundedCornerShape(50))
                    .clickable { peakRemainingSec = 0 }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = Color(0xFFFFD60A),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${s.fsPeakActive} • ${peakRemainingSec}s",
                    color = Color(0xFFFFD60A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedVisibility(
            visible = showHint && !showOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(16.dp)
        ) {
            Text(
                text = if (isTouchLocked) s.fsHintLocked else s.fsHintUnlocked,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        AnimatedVisibility(
            visible = transientBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 56.dp)
        ) {
            Text(
                text = transientBanner.orEmpty(),
                color = Color(0xFF93C5FD),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.80f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Glassmorphic Floating Control Dock
        AnimatedVisibility(
            visible = showOverlay && !isTouchLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xD90A0D18))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { isPaused = !isPaused }) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) s.fsResumed else s.fsPaused,
                            tint = Color.White
                        )
                    }
                    // 30s Peak Brightness Toggle Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isPeakActive) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.12f)
                            )
                            .clickable {
                                if (isPeakActive) {
                                    peakRemainingSec = 0
                                } else {
                                    peakRemainingSec = PEAK_BOOST_SECONDS
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = s.fsPeakBtn,
                            tint = if (isPeakActive) Color.Black else Color(0xFFFFD60A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isPeakActive) "${peakRemainingSec}s" else s.fsPeakBtn,
                            color = if (isPeakActive) Color.Black else Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onToggleMirror) {
                        Icon(
                            imageVector = Icons.Default.Flip,
                            contentDescription = "Mirror",
                            tint = if (config.mirrorHorizontal) Color(0xFF6EA8FE) else Color.White
                        )
                    }
                    IconButton(onClick = {
                        isTouchLocked = true
                        showOverlay = false
                        transientBanner = s.fsLockedBanner
                    }) {
                        Icon(
                            imageVector = if (isTouchLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Touch Lock",
                            tint = Color(0xFFF5C77A)
                        )
                    }
                    IconButton(onClick = onCycleOrientation) {
                        Icon(
                            imageVector = Icons.Default.ScreenRotation,
                            contentDescription = "Rotate",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onExit) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit",
                            tint = Color(0xFFFF6B7A)
                        )
                    }
                }

                if (config.animation != TextAnimationType.NONE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = s.speedLabel,
                            tint = Color.White
                        )
                        Slider(
                            value = config.animationSpeed,
                            onValueChange = onSpeedChange,
                            valueRange = DisplayConfig.MIN_SPEED..DisplayConfig.MAX_SPEED,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = String.format(java.util.Locale.US, "%.1fx", config.animationSpeed),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BrightnessHigh,
                        contentDescription = s.fsBrightness,
                        tint = Color.White
                    )
                    Slider(
                        value = if (isPeakActive) 1.0f else brightness,
                        onValueChange = { newVal ->
                            if (peakRemainingSec > 0) peakRemainingSec = 0
                            brightness = newVal.coerceIn(0.1f, 1.0f)
                            activity?.window?.let { win ->
                                val lp = win.attributes
                                lp.screenBrightness = brightness
                                win.attributes = lp
                            }
                        },
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (isPeakActive) "PEAK" else "${(brightness * 100).toInt()}%",
                        color = if (isPeakActive) Color(0xFFFFD60A) else Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isPeakActive) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
