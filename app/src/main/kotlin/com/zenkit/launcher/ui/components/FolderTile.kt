package com.zenkit.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.ui.FolderSummary
import com.zenkit.launcher.ui.theme.LauncherDesign

/** 桌面文件夹方块：2×2 应用图标预览 + 文件夹名称，点击打开文件夹面板。 */
@Composable
fun FolderTile(
    summary: FolderSummary,
    iconDp: Int,
    iconShape: IconShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    val previewShape = RoundedCornerShape((iconDp * 0.24f).dp)
    val description = stringResource(R.string.folder_app_count, summary.apps.size)
    Column(
        modifier = modifier
            .pressable(
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                pressedScale = 0.94f,
                contentDescription = "${summary.folder.name} $description",
            )
            .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconDp.dp)
                .clip(previewShape)
                .background(palette.card)
                .border(BorderStroke(1.dp, palette.cardBorder), previewShape)
                .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            val previews = summary.apps.take(4)
            val mini = ((iconDp - 22f) / 2f).coerceAtLeast(14f).dp
            if (previews.size == 1) {
                AppIcon(app = previews.first(), size = mini, iconShape = iconShape)
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    previews.chunked(2).forEach { rowApps ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            rowApps.forEach { app ->
                                AppIcon(app = app, size = mini, iconShape = iconShape)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = summary.folder.name,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurface,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
