// Modified in the anonymousik/androidtvremote-magicmod fork: documents and configures MAGIC sensitivity.
package com.hari.androidtvremote.ui.app

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hari.androidtvremote.magic.MagicControlMode
import com.hari.androidtvremote.R

@Preview(showBackground = true)
@Composable
fun RemoteControlSettingsScreenPreview() {
    RemoteControlSettingsScreen(
        defaultPadMode = RemotePadMode.DPad,
        hapticsEnabled = true,
        keepScreenAwake = true,
        remoteShelfMode = RemoteShelfMode.Applications,
        remoteApps = resolveRemoteShortcutApps(defaultRemoteShortcutOrder()),
        onBack = {},
        onDefaultPadModeChange = {},
        magicSensitivity = 1f,
        onMagicSensitivityChange = {},
        magicDeadZone = 5f,
        onMagicDeadZoneChange = {},
        magicControlMode = MagicControlMode.D_PAD,
        supportsVirtualCursor = false,
        onMagicControlModeChange = {},
        onHapticsChange = {},
        onKeepScreenAwakeChange = {},
        onRemoteShelfModeChange = {},
        onOpenQuickLaunchOrder = {},
        onOpenManageShortcuts = {},
        onOpenCustomizeLayout = {}
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteControlSettingsScreen(
    defaultPadMode: RemotePadMode,
    hapticsEnabled: Boolean,
    keepScreenAwake: Boolean,
    remoteShelfMode: RemoteShelfMode,
    remoteApps: List<RemoteShortcutApp>,
    onBack: () -> Unit,
    onDefaultPadModeChange: (RemotePadMode) -> Unit,
    magicSensitivity: Float,
    onMagicSensitivityChange: (Float) -> Unit,
    magicDeadZone: Float,
    onMagicDeadZoneChange: (Float) -> Unit,
    magicControlMode: MagicControlMode,
    supportsVirtualCursor: Boolean,
    onMagicControlModeChange: (MagicControlMode) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onKeepScreenAwakeChange: (Boolean) -> Unit,
    onRemoteShelfModeChange: (RemoteShelfMode) -> Unit,
    onOpenQuickLaunchOrder: () -> Unit = {},
    onOpenManageShortcuts: () -> Unit = {},
    onOpenCustomizeLayout: () -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState()
    )

    AppBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                SettingsTopBar(
                    title = stringResource(R.string.remote_controls),
                    onBack = onBack,
                    scrollBehavior = scrollBehavior
                )
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                item {
                    SettingSubtitle(text = stringResource(R.string.remote_layout))
                }
                item {
                    DefaultPadModeSelector(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        defaultPadMode = defaultPadMode.primaryMode(),
                        onDefaultPadModeChange = onDefaultPadModeChange
                    )
                }

                item {
                    SettingSubtitle(text = stringResource(R.string.remote_controls))
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.magic_output),
                        desc = stringResource(R.string.magic_output_desc)
                    )
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.magic_dpad),
                        desc = stringResource(R.string.magic_dpad_desc),
                        icon = Icons.Filled.GridView,
                        onClick = { onMagicControlModeChange(MagicControlMode.D_PAD) },
                        action = {
                            RadioButton(
                                selected = magicControlMode == MagicControlMode.D_PAD,
                                onClick = { onMagicControlModeChange(MagicControlMode.D_PAD) }
                            )
                        }
                    )
                }
                item {
                    SettingItemRow(
                        enabled = supportsVirtualCursor,
                        title = stringResource(R.string.magic_cursor),
                        desc = if (supportsVirtualCursor) {
                            stringResource(R.string.magic_cursor_available)
                        } else {
                            stringResource(R.string.magic_cursor_unavailable)
                        },
                        icon = Icons.Filled.TouchApp,
                        onClick = {
                            if (supportsVirtualCursor) {
                                onMagicControlModeChange(MagicControlMode.VIRTUAL_CURSOR)
                            }
                        },
                        action = {
                            RadioButton(
                                selected = magicControlMode == MagicControlMode.VIRTUAL_CURSOR,
                                onClick = {
                                    if (supportsVirtualCursor) {
                                        onMagicControlModeChange(MagicControlMode.VIRTUAL_CURSOR)
                                    }
                                },
                                enabled = supportsVirtualCursor
                            )
                        }
                    )
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.motion_mapping),
                        desc = stringResource(R.string.motion_mapping_desc),
                        icon = Icons.Filled.GridView
                    )
                }
                item {
                    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                        Text(
                            text = stringResource(R.string.sensitivity_format, (magicSensitivity * 100).roundToInt()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = magicSensitivity,
                            onValueChange = onMagicSensitivityChange,
                            valueRange = 0.5f..2f,
                            steps = 5
                        )
                    }
                }
                item {
                    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                        Text(
                            text = stringResource(R.string.dead_zone_format, magicDeadZone.roundToInt()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = magicDeadZone,
                            onValueChange = onMagicDeadZoneChange,
                            valueRange = 2f..10f,
                            steps = 7
                        )
                    }
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.haptic_feedback),
                        desc = stringResource(R.string.haptic_feedback_desc),
                        icon = Icons.Filled.TouchApp,
                        onClick = { onHapticsChange(!hapticsEnabled) },
                        action = {
                            Switch(
                                checked = hapticsEnabled,
                                onCheckedChange = onHapticsChange
                            )
                        }
                    )
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.keep_screen_awake),
                        desc = stringResource(R.string.keep_screen_awake_desc),
                        icon = Icons.Filled.Tv,
                        onClick = { onKeepScreenAwakeChange(!keepScreenAwake) },
                        action = {
                            Switch(
                                checked = keepScreenAwake,
                                onCheckedChange = onKeepScreenAwakeChange
                            )
                        }
                    )
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.top_strip),
                        desc = stringResource(remoteShelfMode.descriptionRes),
                        icon = Icons.Filled.Apps,
                    )
                }
                item {
                    ThemeChipRow(
                        options = RemoteShelfMode.entries,
                        selected = remoteShelfMode,
                        labelOf = { stringResource(it.labelRes) },
                        onSelect = onRemoteShelfModeChange
                    )
                }
                item {
                    SettingSubtitle(text = stringResource(R.string.manage_applications))
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.quick_launch_order),
                        desc = if (remoteShelfMode == RemoteShelfMode.Applications) {
                            stringResource(R.string.quick_launch_order_desc)
                        } else {
                            stringResource(R.string.quick_launch_order_desc_future)
                        },
                        icon = Icons.Filled.Apps,
                        onClick = onOpenQuickLaunchOrder
                    )
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.custom_shortcuts),
                        desc = stringResource(R.string.custom_shortcuts_desc),
                        icon = Icons.Filled.AddCircle,
                        onClick = onOpenManageShortcuts
                    )
                }
                item {
                    SettingItemRow(
                        title = stringResource(R.string.customize_layout),
                        desc = stringResource(R.string.customize_layout_desc),
                        icon = Icons.Filled.Dashboard,
                        onClick = onOpenCustomizeLayout
                    )
                }
            }
        }
    }
}




@Composable
private fun DefaultPadModeSelector(
    modifier: Modifier = Modifier,
    defaultPadMode: RemotePadMode,
    onDefaultPadModeChange: (RemotePadMode) -> Unit
) {
    val layoutModes = remember {
        listOf(RemotePadMode.Touchpad, RemotePadMode.DPad)
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        layoutModes.forEach { mode ->
            val isSelected = defaultPadMode == mode
            FilledTonalButton(
                onClick = { onDefaultPadModeChange(mode) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (mode == RemotePadMode.Touchpad) {
                            Icons.Filled.TouchApp
                        } else {
                            Icons.Filled.GridView
                        },
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(mode.labelRes),
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun <T> ThemeChipRow(
    options: List<T>,
    selected: T,
    labelOf: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    .then(
                        if (isSelected) Modifier.border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        ) else Modifier
                    )
                    .clickable { onSelect(option) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelOf(option),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
