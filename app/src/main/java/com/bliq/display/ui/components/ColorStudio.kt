package com.bliq.display.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.ColorCategory
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.GradientPreset
import com.bliq.display.ui.i18n.LocalBliqStrings
import com.bliq.display.ui.theme.glassPanel

/**
 * Modern Glassmorphic Color Studio:
 * 1. Curated 1-Tap Designer Pairs (live mini preview pills)
 * 2. One-Tap Swap (Text <-> Background)
 * 3. Categorized Swatches (Studio, Sky & Pink, Vivid, High Contrast)
 * 4. Background Mode selector (Solid, Gradient, Flash) + Modern Gradient Tiles
 */
@Composable
fun ColorStudioPanel(
    config: DisplayConfig,
    onUpdateConfig: ((DisplayConfig) -> DisplayConfig) -> Unit,
    onOpenTextColorPicker: () -> Unit,
    onOpenBgColorPicker: () -> Unit,
    onRequestFlashWarning: () -> Unit
) {
    val s = LocalBliqStrings.current
    var selectedCategory by remember { mutableStateOf(ColorCategory.STUDIO) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(shape = RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Swap Colors button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.colorStudioTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(
                onClick = {
                    onUpdateConfig {
                        it.copy(
                            textColorArgb = it.backgroundColorArgb,
                            backgroundColorArgb = it.textColorArgb,
                            backgroundStyle = BackgroundStyleType.SOLID,
                            oledBatterySaver = false
                        )
                    }
                }
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(s.swapColors, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        // 1. Curated Designer Color Pairs
        Text(
            text = s.curatedPairs,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(DisplayConfig.CURATED_PAIRS) { pair ->
                val bgMod = if (pair.useGradient != null) {
                    Modifier.background(
                        Brush.linearGradient(
                            listOf(
                                Color(pair.useGradient.startArgb.toInt()),
                                Color(pair.useGradient.endArgb.toInt())
                            )
                        )
                    )
                } else {
                    Modifier.background(Color(pair.bgArgb.toInt()))
                }
                val isActive = config.textColorArgb == pair.textArgb &&
                    ((pair.useGradient != null && config.backgroundStyle == BackgroundStyleType.GRADIENT && config.gradientPreset == pair.useGradient) ||
                        (pair.useGradient == null && config.backgroundStyle == BackgroundStyleType.SOLID && config.backgroundColorArgb == pair.bgArgb))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(92.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onUpdateConfig {
                                it.copy(
                                    textColorArgb = pair.textArgb,
                                    backgroundColorArgb = pair.bgArgb,
                                    backgroundStyle = if (pair.useGradient != null) BackgroundStyleType.GRADIENT else BackgroundStyleType.SOLID,
                                    gradientPreset = pair.useGradient ?: it.gradientPreset,
                                    neonGlow = pair.neonGlow,
                                    oledBatterySaver = (pair.bgArgb and 0xFFFFFFL) == 0L && pair.useGradient == null
                                )
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .then(bgMod)
                            .border(
                                width = if (isActive) 2.5.dp else 1.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aa",
                            color = Color(pair.textArgb.toInt()),
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (s.isHindi) pair.nameHi else pair.name,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Palette Category Selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ColorCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.displayLabel(s.isHindi), style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // 3. Text Color Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.textColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = DisplayConfig.formatHexColor(config.textColorArgb),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        ModernSwatchRow(
            swatches = selectedCategory.swatches,
            selectedArgb = config.textColorArgb,
            customLabel = s.customColor,
            onSelect = { argb -> onUpdateConfig { it.copy(textColorArgb = argb) } },
            onOpenCustom = onOpenTextColorPicker
        )

        // 4. Background Mode & Picker
        Text(
            text = s.backgroundTitle,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BackgroundStyleType.entries.forEach { bgStyle ->
                FilterChip(
                    selected = config.backgroundStyle == bgStyle,
                    onClick = {
                        if (bgStyle == BackgroundStyleType.STROBE &&
                            config.backgroundStyle != BackgroundStyleType.STROBE
                        ) {
                            onRequestFlashWarning()
                        } else {
                            onUpdateConfig { it.copy(backgroundStyle = bgStyle) }
                        }
                    },
                    label = { Text(bgStyle.displayLabel(s.isHindi)) }
                )
            }
        }

        if (config.backgroundStyle == BackgroundStyleType.GRADIENT) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(GradientPreset.entries) { grad ->
                    val isSelected = config.gradientPreset == grad
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clickable {
                                onUpdateConfig { it.copy(gradientPreset = grad) }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(grad.startArgb.toInt()), Color(grad.endArgb.toInt()))
                                    )
                                )
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = grad.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            ModernSwatchRow(
                swatches = selectedCategory.swatches,
                selectedArgb = config.backgroundColorArgb,
                customLabel = s.customColor,
                onSelect = { argb ->
                    onUpdateConfig {
                        it.copy(
                            backgroundColorArgb = argb,
                            oledBatterySaver = (argb and 0xFFFFFFL) == 0L && it.oledBatterySaver
                        )
                    }
                },
                onOpenCustom = onOpenBgColorPicker
            )
        }
    }
}

@Composable
private fun ModernSwatchRow(
    swatches: List<Long>,
    selectedArgb: Long,
    customLabel: String,
    onSelect: (Long) -> Unit,
    onOpenCustom: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenCustom)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = customLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = customLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        items(swatches) { argb ->
            val selected = argb == selectedArgb
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(argb.toInt()))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelect(argb) },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    val isLightSwatch = ((argb shr 16) and 0xFF) + ((argb shr 8) and 0xFF) + (argb and 0xFF) > 380
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isLightSwatch) Color.Black else Color.White)
                    )
                }
            }
        }
    }
}
