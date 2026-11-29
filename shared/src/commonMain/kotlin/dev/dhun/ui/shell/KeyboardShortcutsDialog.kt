package dev.dhun.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import dev.dhun.design.DhunColors
import dev.dhun.design.DhunIcon
import dev.dhun.design.DhunIconView
import dev.dhun.design.DhunShapes
import dev.dhun.design.DhunSpacing
import dev.dhun.design.components.DhunTextButton
import dev.dhun.design.components.GlassDialog

private data class ShortcutBinding(val keys: String, val description: String)

private data class ShortcutGroup(val title: String, val items: List<ShortcutBinding>)

private val SHORTCUT_GROUPS = listOf(
    ShortcutGroup(
        title = "Playback",
        items = listOf(
            ShortcutBinding("Space", "Play or pause"),
            ShortcutBinding("← / →", "Seek backward or forward"),
            ShortcutBinding("P / N or Ctrl + ← / →", "Previous or next track"),
            ShortcutBinding("S", "Toggle shuffle"),
            ShortcutBinding("R", "Cycle repeat mode"),
        ),
    ),
    ShortcutGroup(
        title = "Audio & Views",
        items = listOf(
            ShortcutBinding("↑ / ↓", "Volume up or down"),
            ShortcutBinding("M", "Mute or unmute"),
            ShortcutBinding("F", "Expand or collapse Now Playing"),
            ShortcutBinding("L", "Toggle lyrics view"),
        ),
    ),
    ShortcutGroup(
        title = "Navigation & App",
        items = listOf(
            ShortcutBinding("Ctrl + F", "Open and focus Search"),
            ShortcutBinding("Esc", "Close overlay or go back"),
            ShortcutBinding("? / F1", "Show keyboard shortcuts"),
            ShortcutBinding("Ctrl + Q", "Quit DHUN"),
        ),
    ),
)

@Composable
internal fun KeyboardShortcutsDialog(onDismiss: () -> Unit) {
    GlassDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().heightIn(max = DhunSpacing.dialogBodyMaxHeight),
        maxWidth = DhunSpacing.dialogWideMaxWidth,
        contentPadding = PaddingValues(
            horizontal = DhunSpacing.dialogContentHorizontalPadding,
            vertical = DhunSpacing.dialogContentVerticalPadding,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = DhunSpacing.dialogBodyMaxHeight),
            verticalArrangement = Arrangement.spacedBy(DhunSpacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DhunSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(DhunSpacing.dialogIconBadgeSize)
                        .clip(CircleShape)
                        .background(DhunColors.surfaceElevated),
                    contentAlignment = Alignment.Center,
                ) {
                    DhunIconView(
                        icon = DhunIcon.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(DhunSpacing.iconSizeSm),
                        tint = DhunColors.accent,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(DhunSpacing.xs)) {
                    Text(
                        text = "Desktop controls",
                        style = MaterialTheme.typography.labelMedium,
                        color = DhunColors.accent,
                    )
                    Text(
                        text = "Keyboard shortcuts",
                        style = MaterialTheme.typography.titleMedium,
                        color = DhunColors.textPrimary,
                        modifier = Modifier.semantics { heading() },
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DhunSpacing.sm),
            ) {
                SHORTCUT_GROUPS.forEach { group ->
                    Column(verticalArrangement = Arrangement.spacedBy(DhunSpacing.xs)) {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = DhunColors.textSecondary,
                        )
                        group.items.forEach { binding ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = binding.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DhunColors.textPrimary,
                                    modifier = Modifier.weight(1f).padding(end = DhunSpacing.md),
                                )
                                Text(
                                    text = binding.keys,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = DhunColors.textPrimary,
                                    modifier = Modifier
                                        .clip(DhunShapes.small)
                                        .background(DhunColors.surfaceVariant.copy(alpha = 0.7f))
                                        .border(
                                            BorderStroke(DhunSpacing.border, DhunColors.glassEdge),
                                            DhunShapes.small,
                                        )
                                        .padding(horizontal = DhunSpacing.sm, vertical = DhunSpacing.iconStroke),
                                )
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Spacer(modifier = Modifier.weight(1f))
                DhunTextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    }
}
