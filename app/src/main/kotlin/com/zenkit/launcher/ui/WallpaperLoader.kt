package com.zenkit.launcher.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * 读取用户通过系统文件选择器选中的壁纸图片；解码在 IO 线程完成并限制最长边，
 * 失败（文件被删、权限失效等）返回 null，由界面回退到渐变背景。
 */
@Composable
fun rememberWallpaperBitmap(
    uri: String?,
    maxDimension: Int = 2400,
    onFailure: (() -> Unit)? = null,
): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember(uri, maxDimension) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(uri, maxDimension) {
        bitmap = if (uri.isNullOrBlank()) {
            null
        } else {
            val loaded = withContext(Dispatchers.IO) { loadWallpaperBitmap(context, uri, maxDimension) }
            if (loaded == null) onFailure?.invoke()
            loaded
        }
    }
    return bitmap
}

private fun loadWallpaperBitmap(context: Context, uriString: String, maxDimension: Int): ImageBitmap? = runCatching {
    val uri = Uri.parse(uriString)
    val resolver = context.contentResolver
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(resolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val longest = maxOf(width, height)
            if (longest > maxDimension) {
                val scale = maxDimension.toFloat() / longest
                decoder.setTargetSize(
                    (width * scale).roundToInt().coerceAtLeast(1),
                    (height * scale).roundToInt().coerceAtLeast(1),
                )
            }
        }.asImageBitmap()
    } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        if (longest <= 0) return@runCatching null
        var sample = 1
        while (longest / (sample * 2) >= maxDimension) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: return@runCatching null
        bitmap.asImageBitmap()
    }
}.getOrNull()
