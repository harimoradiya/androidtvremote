package com.hari.androidtvremote.ui.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.StringRes
import com.hari.androidtvremote.R

enum class HomeTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    Remote(R.string.home, Icons.Filled.Tv),
    Cast(R.string.cast, Icons.Filled.Cast)
}

enum class RemotePadMode(@StringRes val labelRes: Int, val icon: ImageVector) {
    Touchpad(R.string.touchpad_mode, Icons.Filled.TouchApp),
    DPad(R.string.dpad_mode, Icons.Filled.GridView),
    // NumberPad is intentionally disabled and may be reintroduced in a future release.
    NumberPad(R.string.number_pad_mode, Icons.Filled.Apps)
}

enum class CastTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    Photos(R.string.photos, Icons.Filled.PhotoLibrary),
    Videos(R.string.videos, Icons.Filled.VideoLibrary),
    Audio(R.string.audio, Icons.Filled.Headphones),
    Display(R.string.display, Icons.Filled.Cast)
}

enum class MediaKind(val label: String, val placeholderIcon: ImageVector) {
    Photo("Photo", Icons.Filled.PhotoLibrary),
    Video("Video", Icons.Filled.VideoLibrary),
    Audio("Audio", Icons.Filled.GraphicEq)
}

data class DeviceUiModel(
    val id: String,
    val name: String,
    val type: String,
    val ipAddress: String,
    val isPaired: Boolean,
    val supportsCast: Boolean,
    val accent: Color,
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false
)

data class MediaItemUi(
    val id: Long,
    val title: String,
    val subtitle: String,
    val uri: String,
    val thumbnailUri: String? = null,  // video thumbnail, album art, or photo uri
    val mimeType: String,
    val kind: MediaKind,
    val durationMs: Long = 0L,
    val collectionId: String? = null
)

data class QuickAppChip(
    val name: String,
    val accent: Color
)

data class RemoteControlItem(
    val label: String,
    val icon: ImageVector
)

fun RemotePadMode.next(): RemotePadMode {
    val nextIndex = (ordinal + 1) % RemotePadMode.entries.size
    return RemotePadMode.entries[nextIndex]
}

fun RemotePadMode.primaryMode(): RemotePadMode = when (this) {
    RemotePadMode.NumberPad -> RemotePadMode.DPad
    else -> this
}

/**
 * Toggles between [RemotePadMode.DPad] and [RemotePadMode.Touchpad] only.
 * Number pad is intentionally disabled and may be reintroduced in a future release.
 */
fun RemotePadMode.toggleNumberPad(primaryMode: RemotePadMode): RemotePadMode = when (this) {
    RemotePadMode.DPad -> RemotePadMode.Touchpad
    RemotePadMode.Touchpad -> RemotePadMode.DPad
    // NumberPad is intentionally disabled — fall back to DPad.
    RemotePadMode.NumberPad -> RemotePadMode.DPad
}
