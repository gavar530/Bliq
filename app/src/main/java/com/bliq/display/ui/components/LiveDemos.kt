package com.bliq.display.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.TextAnimationType

/**
 * A small REAL animated display. Every "this is what the feature does" picture in the app uses it,
 * so what people see in the demo is exactly what they get on the full screen.
 */
@Composable
fun LiveDemoStage(config: DisplayConfig, modifier: Modifier = Modifier) {
    DisplayStage(
        config = config,
        isPreview = true,
        showPreviewBadge = false,
        modifier = modifier
    )
}

object DemoConfigs {
    /** Neutral demo board with every effect off, so a demo changes exactly one thing. */
    fun plain(text: String = "BLIQ"): DisplayConfig = DisplayConfig(
        text = text,
        textColorArgb = 0xFF93C5FDL,
        backgroundColorArgb = 0xFF090D1AL,
        backgroundStyle = BackgroundStyleType.SOLID,
        animation = TextAnimationType.NONE,
        animationSpeed = 1.2f,
        autoFitSize = true,
        neonGlow = false,
        ledMatrixOverlay = false,
        neonBorder = false,
        mirrorHorizontal = false,
        allCaps = false,
        oledBatterySaver = false
    )

    fun sampleTextFor(animation: TextAnimationType): String = when (animation) {
        TextAnimationType.SCROLL_UP, TextAnimationType.SCROLL_DOWN -> "SALE\n50% OFF"
        TextAnimationType.MARQUEE_LEFT, TextAnimationType.MARQUEE_RIGHT -> "WELCOME • OPEN NOW"
        TextAnimationType.TYPEWRITER -> "Hello there!"
        TextAnimationType.WAVE -> "PARTY"
        else -> "HELLO"
    }
}

/** Animation picker card that plays the real animation, using the user's own colors and font. */
@Composable
fun AnimationDemoCard(
    animation: TextAnimationType,
    selected: Boolean,
    style: DisplayConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Never let demo cards flash, even if the user's own board uses Flash background.
    val safeBackground = if (style.backgroundStyle == BackgroundStyleType.STROBE) {
        BackgroundStyleType.SOLID
    } else {
        style.backgroundStyle
    }
    val demo = style.copy(
        text = DemoConfigs.sampleTextFor(animation),
        backgroundStyle = safeBackground,
        animation = animation,
        animationSpeed = 1.2f,
        autoFitSize = true,
        mirrorHorizontal = false,
        neonBorder = false,
        ledMatrixOverlay = false,
        allCaps = false,
        oledBatterySaver = false
    )
    val shape = RoundedCornerShape(16.dp)
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        modifier = modifier
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                LiveDemoStage(config = demo, modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = animation.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = animation.useCaseHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** All animations as a 2-column grid of live demos (safe inside a scrolling column). */
@Composable
fun AnimationDemoGrid(
    current: DisplayConfig,
    onSelect: (TextAnimationType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TextAnimationType.entries.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { anim ->
                    AnimationDemoCard(
                        animation = anim,
                        selected = current.animation == anim,
                        style = current,
                        onClick = { onSelect(anim) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** Two live mini-screens side by side: the same board without and with a feature. */
@Composable
fun BeforeAfterDemo(
    withoutFeature: DisplayConfig,
    withFeature: DisplayConfig,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DemoPane(label = "WITHOUT", config = withoutFeature, modifier = Modifier.weight(1f))
        DemoPane(label = "WITH", config = withFeature, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun DemoPane(label: String, config: DisplayConfig, modifier: Modifier) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(10.dp))
        ) {
            LiveDemoStage(config = config, modifier = Modifier.fillMaxSize())
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}

/** For features that have no visual output (touch lock, backup): an icon + one clear sentence. */
@Composable
fun IconDemoPanel(
    icon: ImageVector,
    caption: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF070B14))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.88f),
            lineHeight = 16.sp
        )
    }
}

/** Setting row = title + one-line purpose + switch + a live WITHOUT/WITH demo underneath. */
@Composable
fun FeatureToggleTile(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    demo: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
        demo()
    }
}
