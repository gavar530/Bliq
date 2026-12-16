package com.bliq.display.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bliq.display.ai.AiSuggestion
import com.bliq.display.ai.OfflineBliqAssistant
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.QuickPreset
import com.bliq.display.model.TextAnimationType

/**
 * Quick Preset card. The mini screen is a REAL live display (animation, glow, border and all),
 * so people see exactly what the preset does before they tap it.
 */
@Composable
fun PresetVisualCard(
    preset: QuickPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Never flash inside a list of cards.
    val cfg = if (preset.config.backgroundStyle == BackgroundStyleType.STROBE) {
        preset.config.copy(backgroundStyle = BackgroundStyleType.SOLID)
    } else {
        preset.config
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
            .width(148.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                LiveDemoStage(config = cfg, modifier = Modifier.fillMaxSize())
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = preset.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.scenarioTag,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Visual Font Card showing "Aa 123" in the actual font style + real-world use hint.
 */
@Composable
fun FontVisualCard(
    font: DisplayFontStyle,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        modifier = modifier
            .width(142.dp)
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF070B14)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aa 123",
                    style = TextStyle(
                        color = accentColor,
                        fontSize = 18.sp,
                        fontFamily = font.fontFamily,
                        fontWeight = font.defaultWeight,
                        fontStyle = if (font.defaultItalic) FontStyle.Italic else FontStyle.Normal
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = font.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = font.useCaseHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                lineHeight = 13.sp
            )
        }
    }
}

/**
 * Visual Animation Card with real-use description so users know what each motion is for.
 */
@Composable
fun AnimationVisualCard(
    animation: TextAnimationType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF070B14)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = animationSymbol(animation),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = animation.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = animation.useCaseHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun animationSymbol(type: TextAnimationType): String = when (type) {
    TextAnimationType.NONE -> "AA"
    TextAnimationType.MARQUEE_LEFT -> "«A"
    TextAnimationType.MARQUEE_RIGHT -> "A»"
    TextAnimationType.BOUNCE -> "⇅"
    TextAnimationType.PULSE -> "◎"
    TextAnimationType.BLINK -> "⚡"
    TextAnimationType.WAVE -> "〰"
    TextAnimationType.TYPEWRITER -> "A|"
    TextAnimationType.RAINBOW -> "RGB"
    TextAnimationType.SCROLL_UP -> "▲"
    TextAnimationType.SCROLL_DOWN -> "▼"
    TextAnimationType.SHAKE -> "⇄"
    TextAnimationType.ZOOM -> "⊕"
    TextAnimationType.FADE -> "◐"
    TextAnimationType.DISCO -> "✦"
}

/**
 * Real-Use Visual Effect Toggle Card: shows a mini visual preview of what the effect looks like
 * + clear real-world purpose + Switch.
 */
@Composable
fun EffectPreviewTile(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    preview: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF070B14))
                .border(
                    1.dp,
                    if (checked) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            preview()
        }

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

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun MiniLedOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 7f
        val gridColor = Color.Black.copy(alpha = 0.35f)
        var x = 0f
        while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
}

/**
 * 100% Offline AI Assistant Panel with natural prompt bar (English + Hinglish)
 * and live smart readability/battery/layout suggestions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantPanel(
    config: DisplayConfig,
    liveSuggestions: List<AiSuggestion>,
    onApplySuggestion: (AiSuggestion) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var generated by remember { mutableStateOf<AiSuggestion?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Prompt Studio Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Smart Designer",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Instant • 100% offline • English, Hinglish & हिन्दी",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it.take(160) },
                    placeholder = { Text("e.g. dukaan open board, airport pickup, पार्टी") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (prompt.isNotBlank()) {
                            generated = OfflineBliqAssistant.generateFromPrompt(prompt, config)
                        }
                    },
                    enabled = prompt.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Design Offline", fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "Quick ideas (tap one)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OfflineBliqAssistant.quickPromptChips.forEach { chip ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                prompt = chip
                                generated = OfflineBliqAssistant.generateFromPrompt(chip, config)
                            },
                            label = { Text(chip, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Generated AI Result Preview
        generated?.let { result ->
            AiSuggestionCard(
                suggestion = result,
                highlight = true,
                onApply = { onApplySuggestion(result) }
            )
        }

        // Live Smart Audit Suggestions
        if (liveSuggestions.isNotEmpty()) {
            Text(
                text = "Suggestions for your current board",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            liveSuggestions.forEach { suggestion ->
                AiSuggestionCard(
                    suggestion = suggestion,
                    highlight = false,
                    onApply = { onApplySuggestion(suggestion) }
                )
            }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BatterySaver,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Your board already has good contrast, layout and battery balance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AiSuggestionCard(
    suggestion: AiSuggestion,
    highlight: Boolean,
    onApply: () -> Unit
) {
    val preview = suggestion.previewConfig
    val bgMod = when (preview.backgroundStyle) {
        BackgroundStyleType.GRADIENT -> Modifier.background(
            Brush.linearGradient(
                listOf(
                    Color(preview.gradientPreset.startArgb.toInt()),
                    Color(preview.gradientPreset.endArgb.toInt())
                )
            )
        )
        else -> Modifier.background(preview.backgroundColor)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (highlight) 1.5.dp else 1.dp,
                color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = suggestion.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = suggestion.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Mini visual preview of how the AI suggestion will look
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .then(bgMod)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preview.effectiveText.ifBlank { "PREVIEW" }.replace("\n", " "),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        color = preview.textColor,
                        fontSize = 15.sp,
                        fontFamily = preview.fontStyle.fontFamily,
                        fontWeight = preview.fontStyle.defaultWeight
                    ),
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .graphicsLayer { scaleX = if (preview.mirrorHorizontal) -1f else 1f }
                )
            }

            Text(
                text = suggestion.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onApply,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Apply 1-Tap", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EffectBadgeLock() {
    Icon(
        imageVector = Icons.Default.Lock,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(22.dp)
    )
}

@Composable
fun EffectBadgeBattery() {
    Icon(
        imageVector = Icons.Default.BatterySaver,
        contentDescription = null,
        tint = Color(0xFF39FF14),
        modifier = Modifier.size(22.dp)
    )
}
