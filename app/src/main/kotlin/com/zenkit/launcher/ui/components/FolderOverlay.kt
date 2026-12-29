package com.zenkit.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.ui.FolderSummary
import com.zenkit.launcher.ui.theme.LauncherDesign

/** 文件夹展开面板：标题、应用网格、解散文件夹按钮；长按应用可移出或执行其他操作。 */
@Composable
fun FolderOverlay(
    summary: FolderSummary,
    iconDp: Int,
    iconShape: IconShape,
    onDismiss: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onOpenActions: (AppEntry) -> Unit,
    onDeleteFolder: () -> Unit,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.scrim)
                .clickable(interactionSource = scrimInteraction, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 40.dp)
                    .heightIn(max = 560.dp)
                    .clickable(interactionSource = cardInteraction, indication = null, onClick = {}),
                shape = RoundedCornerShape(30.dp),
                color = palette.card,
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, palette.cardBorder),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = summary.folder.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = stringResource(R.string.folder_app_count, summary.apps.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedText,
                            )
                        }
                        CircleIconButton(
                            contentDescription = stringResource(R.string.action_close),
                            onClick = onDismiss,
                        ) { tint -> CloseGlyph(Modifier.size(18.dp), tint) }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        itemsIndexed(summary.apps, key = { _, app -> app.key }) { index, app ->
                            AppTile(
                                app = app,
                                iconDp = iconDp,
                                iconShape = iconShape,
                                index = index,
                                onClick = { onLaunch(app) },
                                onLongClick = { onOpenActions(app) },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LauncherActionButton(
                        text = stringResource(R.string.folder_delete),
                        onClick = onDeleteFolder,
                        modifier = Modifier.fillMaxWidth(),
                        primary = false,
                    )
                }
            }
        }
    }
}

/** 文件夹选择对话框内容：可滚动列表展示已有文件夹并支持输入新名称。 */
@Composable
fun FolderPickerContent(
    folders: List<com.zenkit.launcher.domain.AppFolder>,
    newName: String,
    onNewNameChange: (String) -> Unit,
    onSelectFolder: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LauncherDesign.palette
    Column(modifier = modifier) {
        if (folders.isNotEmpty()) {
            Text(
                text = stringResource(R.string.folder_picker_existing),
                style = MaterialTheme.typography.labelMedium,
                color = palette.mutedText,
            )
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                folders.forEach { folder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressable(
                                onClick = { onSelectFolder(folder.id) },
                                shape = RoundedCornerShape(12.dp),
                                pressedScale = 0.98f,
                                contentDescription = folder.name,
                            )
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FolderGlyph(Modifier.size(18.dp), palette.mutedText)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                        )
                        Text(
                            text = stringResource(R.string.folder_app_count, folder.packages.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedText,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Text(
            text = stringResource(R.string.folder_picker_new_hint),
            style = MaterialTheme.typography.labelMedium,
            color = palette.mutedText,
        )
        Spacer(Modifier.height(6.dp))
        androidx.compose.material3.OutlinedTextField(
            value = newName,
            onValueChange = onNewNameChange,
            singleLine = true,
            placeholder = { Text(text = stringResource(R.string.folder_name_default)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
