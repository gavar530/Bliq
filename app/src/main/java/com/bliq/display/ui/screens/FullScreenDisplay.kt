package com.bliq.display.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import com.bliq.display.ui.components.DisplayStage
import kotlinx.coroutines.delay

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
    var showOverlay by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var isTouchLocked by remember(config.touchLockInFullScreen) {
        mutableStateOf(config.touchLockInFullScreen)
    }
    var transientBanner by remember { mutableStateOf<String?>(null) }
    var brightness by remember {
        val current = activity?.window?.attributes?.screenBrightness ?: -1f
        mutableFloatStateOf(if (current in 0.1f..1.0f) current else 1.0f)
    }

    BackHandler {
        if (isTouchLocked) {
            transientBanner = "Touch Locked • Long-press anywhere to unlock"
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
            delay(1_600L)
            transientBanner = null
        }
    }

    // Screen orientation (restored on exit).
    DisposableEffect(activity, config.orientationMode) {
        val previousOrientation = activity?.requestedOrientation
            ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (activity != null) {
            runCatching {
                activity.requestedOrientation = when (config.orientationMode) {
                    ScreenOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    ScreenOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    ScreenOrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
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

    // Brightness is restored to the system value only when leaving full screen.
    DisposableEffect(activity) {
        val window = activity?.window
        val previousBrightness = window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        onDispose {
            if (window != null) {
                val params = window.attributes
                params.screenBrightness = previousBrightness
                window.attributes = params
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
                            transientBanner = "Touch Locked • Long-press anywhere to unlock"
                        } else {
                            showOverlay = !showOverlay
                        }
                    },
                    onDoubleTap = {
                        if (!isTouchLocked) {
                            isPaused = !isPaused
                            transientBanner = if (isPaused) "Paused" else "Resumed"
                        } else {
                            transientBanner = "Touch Locked • Long-press anywhere to unlock"
                        }
                    },
                    onLongPress = {
                        if (isTouchLocked) {
                            isTouchLocked = false
                            showOverlay = true
                            transientBanner = "Touch Unlocked"
                        }
                    }
                )
            }
            .pointerInput(isTouchLocked) {
                if (isTouchLocked) return@pointerInput
                detectVerticalDragGestures { _, dragAmount ->
                    val delta = -dragAmount / 900f
                    val next = (brightness + delta).coerceIn(0.1f, 1.0f)
                    brightness = next
                    activity?.window?.let { win ->
                        val lp = win.attributes
                        lp.screenBrightness = brightness
                        win.attributes = lp
                    }
                    transientBanner = "Brightness: ${(brightness * 100).toInt()}%"
                }
            }
    ) {
        DisplayStage(
            config = config,
            isPaused = isPaused,
            isPreview = false,
            modifier = Modifier.fillMaxSize()
        )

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
                text = if (isTouchLocked) {
                    "Touch Locked • Long-press to unlock"
                } else {
                    "Tap: Controls • Double-Tap: Pause • Swipe ⇅: Brightness"
                },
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
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.78f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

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
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.Black.copy(alpha = 0.82f))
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
                            contentDescription = if (isPaused) "Resume" else "Pause",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onToggleMirror) {
                        Icon(
                            imageVector = Icons.Default.Flip,
                            contentDescription = "Mirror Text",
                            tint = if (config.mirrorHorizontal) MaterialTheme.colorScheme.primary else Color.White
                        )
                    }
                    IconButton(onClick = {
                        isTouchLocked = true
                        showOverlay = false
                        transientBanner = "Touch Locked • Long-press to unlock"
                    }) {
                        Icon(
                            imageVector = if (isTouchLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Touch Lock",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    IconButton(onClick = onCycleOrientation) {
                        Icon(
                            imageVector = Icons.Default.ScreenRotation,
                            contentDescription = "Rotate Screen",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onExit) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit Full Screen",
                            tint = MaterialTheme.colorScheme.error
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
                            contentDescription = "Animation speed",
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
                        contentDescription = "Brightness",
                        tint = Color.White
                    )
                    Slider(
                        value = brightness,
                        onValueChange = { newVal ->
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
                        text = "${(brightness * 100).toInt()}%",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
