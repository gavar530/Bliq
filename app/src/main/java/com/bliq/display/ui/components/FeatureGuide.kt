package com.bliq.display.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.TextAnimationType

/** One feature explained: a live demo, who it is for, how to use it, and a one-tap "try it". */
data class GuideEntry(
    val title: String,
    val bestFor: String,
    val howTo: String,
    val demo: DisplayConfig? = null,
    val iconDemo: ImageVector? = null,
    val iconCaption: String = "",
    val tryTransform: ((DisplayConfig) -> DisplayConfig)? = null
)

object FeatureGuideData {
    val entries: List<GuideEntry> = listOf(
        GuideEntry(
            title = "Auto-Fit Big Text",
            bestFor = "Phone numbers, token numbers, prices, names",
            howTo = "Just type. The text grows to fill the whole screen, with no cut-off words.",
            demo = DemoConfigs.plain("98765 43210").copy(fontStyle = DisplayFontStyle.DIGITAL),
            tryTransform = { it.copy(autoFitSize = true) }
        ),
        GuideEntry(
            title = "Scrolling LED Banner",
            bestFor = "Shops, announcements, long messages",
            howTo = "Motion tab > Scroll Left. Speed can be changed live, even in full screen.",
            demo = DemoConfigs.plain("WELCOME • OPEN 9 AM - 9 PM")
                .copy(animation = TextAnimationType.MARQUEE_LEFT),
            tryTransform = { it.copy(animation = TextAnimationType.MARQUEE_LEFT, animationSpeed = 1.2f) }
        ),
        GuideEntry(
            title = "Live Clock & Date",
            bestFor = "Queue boards, shop hours, desk and event screens",
            howTo = "Type {time}, {time12}, {date} or {day} in your text, or tap the chips under the text box.",
            demo = DemoConfigs.plain("{time}\n{date}").copy(fontStyle = DisplayFontStyle.DIGITAL),
            tryTransform = { it.copy(text = "{time}\n{date}", fontStyle = DisplayFontStyle.DIGITAL) }
        ),
        GuideEntry(
            title = "Neon Glow",
            bestFor = "Dark venues, night shop signs, parties",
            howTo = "Effects tab > Neon Text Glow.",
            demo = DemoConfigs.plain("NEON").copy(neonGlow = true),
            tryTransform = { it.copy(neonGlow = true) }
        ),
        GuideEntry(
            title = "LED Dot-Matrix",
            bestFor = "Stadium and billboard look, scoreboards",
            howTo = "Effects tab > LED Dot-Matrix Overlay.",
            demo = DemoConfigs.plain("3 : 2").copy(
                fontStyle = DisplayFontStyle.DIGITAL,
                ledMatrixOverlay = true,
                neonGlow = true
            ),
            tryTransform = { it.copy(ledMatrixOverlay = true) }
        ),
        GuideEntry(
            title = "Mirror Mode (Car HUD)",
            bestFor = "Car windshield, glass doors, teleprompter",
            howTo = "Effects tab > Mirror. Place the phone on the dashboard and the reflection reads correctly.",
            demo = DemoConfigs.plain("FOLLOW ME").copy(mirrorHorizontal = true, neonGlow = true),
            tryTransform = { it.copy(mirrorHorizontal = true) }
        ),
        GuideEntry(
            title = "Taxi / Pickup Sign",
            bestFor = "Airport and station pickups",
            howTo = "Style tab > Real-Use Presets > Taxi / Pickup. High contrast, readable from far away.",
            demo = DemoConfigs.plain("AIRPORT PICKUP").copy(
                textColorArgb = 0xFF000000L,
                backgroundColorArgb = 0xFFFFD60AL,
                fontStyle = DisplayFontStyle.BOLD_SANS
            ),
            tryTransform = {
                it.copy(
                    textColorArgb = 0xFF000000L,
                    backgroundColorArgb = 0xFFFFD60AL,
                    backgroundStyle = BackgroundStyleType.SOLID,
                    neonGlow = false,
                    allCaps = true
                )
            }
        ),
        GuideEntry(
            title = "Emergency Blink",
            bestFor = "Asking for help, breakdown warning",
            howTo = "Motion tab > Blink, with a red background and white text.",
            demo = DemoConfigs.plain("NEED HELP").copy(
                textColorArgb = 0xFFFFFFFFL,
                backgroundColorArgb = 0xFFD90429L,
                animation = TextAnimationType.BLINK
            ),
            tryTransform = {
                it.copy(
                    textColorArgb = 0xFFFFFFFFL,
                    backgroundColorArgb = 0xFFD90429L,
                    backgroundStyle = BackgroundStyleType.SOLID,
                    animation = TextAnimationType.BLINK,
                    neonGlow = false
                )
            }
        ),
        GuideEntry(
            title = "Rainbow & Disco",
            bestFor = "Parties, DJ nights, birthdays",
            howTo = "Motion tab > Rainbow (text colors cycle) or Disco BG (background colors cycle).",
            demo = DemoConfigs.plain("PARTY").copy(
                animation = TextAnimationType.RAINBOW,
                neonGlow = true
            ),
            tryTransform = { it.copy(animation = TextAnimationType.RAINBOW, neonGlow = true) }
        ),
        GuideEntry(
            title = "OLED Battery Saver",
            bestFor = "Long events, signs that stay on for hours",
            howTo = "Effects tab > OLED True-Black Battery Saver. Black pixels are switched off on OLED screens.",
            demo = DemoConfigs.plain("SAVE POWER").copy(oledBatterySaver = true),
            tryTransform = { it.copy(oledBatterySaver = true, backgroundStyle = BackgroundStyleType.SOLID) }
        ),
        GuideEntry(
            title = "Touch Lock",
            bestFor = "Crowds, car dashboards, kids nearby",
            howTo = "Effects tab > Touch-Lock, or the lock button in full screen. Long-press anywhere to unlock.",
            iconDemo = Icons.Default.Lock,
            iconCaption = "Taps are ignored while locked. Long-press anywhere to unlock."
        ),
        GuideEntry(
            title = "Full-Screen Gestures",
            bestFor = "Controlling the board without opening menus",
            howTo = "Tap = controls. Double-tap = pause. Swipe up/down = brightness. Back = exit.",
            iconDemo = Icons.Default.TouchApp,
            iconCaption = "Tap: controls  |  Double-tap: pause  |  Swipe up/down: brightness"
        ),
        GuideEntry(
            title = "Smart Designer",
            bestFor = "When you do not know which style to pick",
            howTo = "Smart tab > describe the board, like \"dukaan open board\" or \"airport pickup\". Works in English, Hinglish and Hindi.",
            iconDemo = Icons.Default.AutoAwesome,
            iconCaption = "Type what you need. Get a ready-made design with a live preview."
        ),
        GuideEntry(
            title = "Private History & Encrypted Backup",
            bestFor = "Reusing old boards, moving to a new phone",
            howTo = "History (top right) > Backup. Add a passphrase to lock the file. Restore on the new phone.",
            iconDemo = Icons.Default.Backup,
            iconCaption = "Everything stays on this phone. Backup files are yours to keep."
        ),
        GuideEntry(
            title = "Readability & Battery Badges",
            bestFor = "Checking a design before you go on stage",
            howTo = "The two badges under the preview rate contrast and battery use live while you edit.",
            iconDemo = Icons.Default.BatterySaver,
            iconCaption = "Green = great. Yellow = heavy battery use. Red = hard to read."
        )
    )
}

@Composable
fun FeatureGuidePanel(
    onTry: ((DisplayConfig) -> DisplayConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Every demo below is live: it is exactly what you get on your screen. Tap TRY IT to apply a feature to your own board.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FeatureGuideData.entries.forEach { entry ->
            GuideEntryCard(entry = entry, onTry = onTry)
        }
    }
}

@Composable
private fun GuideEntryCard(
    entry: GuideEntry,
    onTry: ((DisplayConfig) -> DisplayConfig) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (entry.demo != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    LiveDemoStage(config = entry.demo, modifier = Modifier.fillMaxSize())
                }
            } else if (entry.iconDemo != null) {
                IconDemoPanel(icon = entry.iconDemo, caption = entry.iconCaption)
            }

            Text(
                text = "Best for: ${entry.bestFor}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "How: ${entry.howTo}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val transform = entry.tryTransform
            if (transform != null) {
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedButton(
                    onClick = { onTry(transform) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("TRY IT ON MY BOARD", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
