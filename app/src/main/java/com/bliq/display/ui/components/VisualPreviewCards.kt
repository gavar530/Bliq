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
import androidx.compose.ui.graphics.Color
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
import com.bliq.display.ui.i18n.LocalBliqStrings
import com.bliq.display.ui.theme.glassPanel

/**
 * Glassmorphic Quick Preset Card with REAL live display preview.
 */
@Composable
fun PresetVisualCard(
    preset: QuickPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = if (preset.config.backgroundStyle == BackgroundStyleType.STROBE) {
        preset.config.copy(backgroundStyle = BackgroundStyleType.SOLID)
    } else {
        preset.config
    }

    Column(
        modifier = modifier
            .width(152.dp)
            .glassPanel(shape = RoundedCornerShape(18.dp), elevated = true)
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .clip(RoundedCornerShape(12.dp))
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

/**
 * Glassmorphic Visual Font Card showing "Aa 123" in the actual font style + real-use hint.
 */
@Composable
fun FontVisualCard(
    font: DisplayFontStyle,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(144.dp)
            .glassPanel(shape = RoundedCornerShape(16.dp), highlighted = selected)
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0A0D18)),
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

@Composable
fun AnimationVisualCard(
    animation: TextAnimationType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBliqStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glassPanel(shape = RoundedCornerShape(16.dp), highlighted = selected)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0A0D18)),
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
                text = animation.displayLabel(s.isHindi),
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
            .glassPanel(shape = RoundedCornerShape(16.dp), highlighted = checked)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A0D18))
                .border(
                    1.dp,
                    if (checked) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.14f),
                    RoundedCornerShape(12.dp)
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
 * Upgraded v4.0 Offline AI Studio Panel:
 * - Natural prompt input (English, Hinglish & Hindi)
 * - Generates 3 live visual variations (Signature, Daylight Max, Minimal OLED)
 * - 8-point Live Board Intelligence Audit
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantPanel(
    config: DisplayConfig,
    liveSuggestions: List<AiSuggestion>,
    onApplySuggestion: (AiSuggestion) -> Unit
) {
    val s = LocalBliqStrings.current
    var prompt by remember { mutableStateOf("") }
    var variations by remember { mutableStateOf<List<AiSuggestion>>(emptyList()) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Glass AI Prompt Studio Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassPanel(shape = RoundedCornerShape(22.dp), elevated = true)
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
                        text = s.aiTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.aiSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it.take(180) },
                placeholder = { Text(s.aiPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (prompt.isNotBlank()) {
                        variations = OfflineBliqAssistant.generateVariations(prompt, config, s.isHindi)
                    }
                },
                enabled = prompt.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(s.aiGenerateBtn, fontWeight = FontWeight.Bold)
            }

            Text(
                text = s.aiQuickPrompts,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OfflineBliqAssistant.quickPromptChips(s.isHindi).forEach { chip ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            prompt = chip
                            variations = OfflineBliqAssistant.generateVariations(chip, config, s.isHindi)
                        },
                        label = { Text(chip, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        // 3 Generated AI Variations with Live Previews
        if (variations.isNotEmpty()) {
            Text(
                text = s.aiVariationsTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            variations.forEachIndexed { idx, result ->
                AiSuggestionCard(
                    suggestion = result,
                    highlight = idx == 0,
                    applyLabel = s.aiApplyBtn,
                    onApply = { onApplySuggestion(result) }
                )
            }
        }

        // Live Smart Audit Suggestions
        if (liveSuggestions.isNotEmpty()) {
            Text(
                text = s.aiLiveAuditTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            liveSuggestions.forEach { suggestion ->
                AiSuggestionCard(
                    suggestion = suggestion,
                    highlight = false,
                    applyLabel = s.aiApplyBtn,
                    onApply = { onApplySuggestion(suggestion) }
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassPanel(shape = RoundedCornerShape(18.dp))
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
                    text = s.aiAllGood,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AiSuggestionCard(
    suggestion: AiSuggestion,
    highlight: Boolean,
    applyLabel: String,
    onApply: () -> Unit
) {
    val preview = suggestion.previewConfig
    val safePreview = if (preview.backgroundStyle == BackgroundStyleType.STROBE) {
        preview.copy(backgroundStyle = BackgroundStyleType.SOLID)
    } else {
        preview
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(shape = RoundedCornerShape(18.dp), elevated = highlight, highlighted = highlight)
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            LiveDemoStage(config = safePreview, modifier = Modifier.fillMaxSize())
        }

        Text(
            text = suggestion.reason,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = onApply,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(applyLabel, fontWeight = FontWeight.Bold)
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
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp)
    )
}
