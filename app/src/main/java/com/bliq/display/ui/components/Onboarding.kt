package com.bliq.display.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.TextAnimationType

private const val ONBOARDING_PAGES = 3

private fun onboardingDemo(page: Int): DisplayConfig = when (page) {
    0 -> DemoConfigs.plain("Hello!").copy(animation = TextAnimationType.TYPEWRITER, neonGlow = true)
    1 -> DemoConfigs.plain("SALE 50% OFF").copy(
        animation = TextAnimationType.MARQUEE_LEFT,
        neonGlow = true,
        neonBorder = true,
        ledMatrixOverlay = true
    )
    else -> DemoConfigs.plain("FULL SCREEN").copy(animation = TextAnimationType.PULSE, neonGlow = true)
}

private fun onboardingTitle(page: Int): String = when (page) {
    0 -> "Type anything. See it BIG."
    1 -> "Every option shows a live preview"
    else -> "Go full screen"
}

private fun onboardingBody(page: Int): String = when (page) {
    0 -> "Words, numbers, Hindi, emoji, or live {time} and {date}. Bliq fits it to your screen automatically."
    1 -> "15 animations, fonts, colors and effects. Each card plays what it really does before you pick it. The Guide tab explains every feature."
    else -> "Tap the big button at the bottom. Then use simple gestures. Everything works offline and stays on your phone."
}

@Composable
fun OnboardingDialog(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onFinish,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    AnimatedContent(
                        targetState = page,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "OnboardingPage"
                    ) { current ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            ) {
                                LiveDemoStage(
                                    config = onboardingDemo(current),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = onboardingTitle(current),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = onboardingBody(current),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (current == ONBOARDING_PAGES - 1) {
                                Spacer(modifier = Modifier.height(18.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    GestureRow(Icons.Default.TouchApp, "Tap", "Show or hide the controls")
                                    GestureRow(Icons.Default.Pause, "Double-tap", "Pause or resume the animation")
                                    GestureRow(Icons.Default.BrightnessHigh, "Swipe up / down", "Change brightness")
                                    GestureRow(Icons.Default.Lock, "Long-press", "Unlock when Touch-Lock is on")
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(ONBOARDING_PAGES) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == page) 22.dp else 8.dp, 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == page) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFinish) {
                        Text("Skip")
                    }
                    Button(
                        onClick = {
                            if (page >= ONBOARDING_PAGES - 1) onFinish() else page += 1
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (page >= ONBOARDING_PAGES - 1) "Start" else "Next",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GestureRow(icon: ImageVector, gesture: String, effect: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column {
            Text(text = gesture, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(
                text = effect,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
