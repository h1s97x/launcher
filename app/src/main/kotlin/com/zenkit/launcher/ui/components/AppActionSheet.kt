package com.zenkit.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenkit.launcher.R
import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.IconShape
import com.zenkit.launcher.ui.theme.LauncherDesign

/** 长按应用后的底部操作面板：打开、应用信息、重命名、隐藏、固定/移除底栏、卸载。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
    app: AppEntry,
    iconShape: IconShape,
    isPinned: Boolean,
    isDockFull: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onRename: () -> Unit,
    onMoveToFolder: (() -> Unit)? = null,
    onRemoveFromFolder: (() -> Unit)? = null,
    onHide: () -> Unit,
    onToggleDock: () -> Unit,
    onUninstall: () -> Unit,
) {
    val palette = LauncherDesign.palette
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.card,
        contentColor = colors.onSurface,
        scrimColor = palette.scrim,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app = app, size = 54.dp, iconShape = iconShape)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            SheetAction(
                label = stringResource(R.string.action_open),
                onClick = onOpen,
            ) { tint -> PlayGlyph(Modifier.size(20.dp), tint) }
            SheetAction(
                label = stringResource(R.string.action_app_info),
                onClick = onAppInfo,
            ) { tint -> InfoGlyph(Modifier.size(20.dp), tint) }
            SheetAction(
                label = stringResource(R.string.action_rename),
                onClick = onRename,
            ) { tint -> EditGlyph(Modifier.size(20.dp), tint) }
            if (onMoveToFolder != null) {
                SheetAction(
                    label = stringResource(R.string.action_move_to_folder),
                    onClick = onMoveToFolder,
                ) { tint -> FolderGlyph(Modifier.size(20.dp), tint) }
            }
            if (onRemoveFromFolder != null) {
                SheetAction(
                    label = stringResource(R.string.action_remove_from_folder),
                    onClick = onRemoveFromFolder,
                ) { tint -> FolderGlyph(Modifier.size(20.dp), tint) }
            }
            SheetAction(
                label = stringResource(R.string.action_hide),
                onClick = onHide,
            ) { tint -> EyeOffGlyph(Modifier.size(20.dp), tint) }
            SheetAction(
                label = stringResource(if (isPinned) R.string.action_unpin_dock else R.string.action_pin_dock),
                onClick = onToggleDock,
                tint = if (!isPinned && isDockFull) palette.mutedText else colors.onSurface,
                iconBackground = if (!isPinned && isDockFull) palette.card else palette.innerTile,
            ) { tint -> PinGlyph(Modifier.size(20.dp), tint) }
            SheetAction(
                label = stringResource(R.string.action_uninstall),
                onClick = onUninstall,
                tint = colors.error,
                iconBackground = palette.errorSoft,
            ) { tint -> TrashGlyph(Modifier.size(20.dp), tint) }
        }
    }
}

@Composable
private fun SheetAction(
    label: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    iconBackground: Color = LauncherDesign.palette.innerTile,
    icon: @Composable (Color) -> Unit,
) {
    val palette = LauncherDesign.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .pressable(
                onClick = onClick,
                shape = RoundedCornerShape(18.dp),
                pressedScale = 0.97f,
                contentDescription = label,
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            icon(tint)
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
        )
    }
}
