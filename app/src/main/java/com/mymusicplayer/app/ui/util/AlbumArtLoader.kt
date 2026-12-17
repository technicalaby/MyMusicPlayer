package com.mymusicplayer.app.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.mymusicplayer.app.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections

class AlbumArtLoader(private val context: Context) {

    private val cache = LruCache<Long, ImageBitmap>(48)
    private val missingArtKeys = Collections.synchronizedSet(mutableSetOf<Long>())

    suspend fun loadAlbumArt(song: Song): ImageBitmap? {
        val cacheKey = if (song.albumId > 0L) song.albumId else -song.id
        cache.get(cacheKey)?.let { return it }
        if (cacheKey in missingArtKeys) return null

        return withContext(Dispatchers.IO) {
            cache.get(cacheKey)?.let { return@withContext it }

            val bitmap = decodeAlbumBitmap(song)
            if (bitmap != null) {
                val imageBitmap = bitmap.asImageBitmap()
                cache.put(cacheKey, imageBitmap)
                imageBitmap
            } else {
                missingArtKeys.add(cacheKey)
                null
            }
        }
    }

    private fun decodeAlbumBitmap(song: Song): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                return context.contentResolver.loadThumbnail(
                    song.contentUri,
                    Size(512, 512),
                    null
                )
            } catch (_: Exception) {
                // Fall back to album art URI or embedded metadata
            }
        }

        if (song.albumId > 0L) {
            try {
                context.contentResolver.openInputStream(song.albumArtUri)?.use { stream ->
                    val options = BitmapFactory.Options().apply {
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    BitmapFactory.decodeStream(stream, null, options)?.let { return it }
                }
            } catch (_: Exception) {
                // Fall back to embedded artwork
            }
        }

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, song.contentUri)
            val embedded = retriever.embeddedPicture
            if (embedded != null) {
                decodeSampledBytes(embedded, 512, 512)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun decodeSampledBytes(data: ByteArray, reqWidth: Int, reqHeight: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(data, 0, data.size, bounds)

        var inSampleSize = 1
        val height = bounds.outHeight
        val width = bounds.outWidth
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }

        val decodeOptions = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeByteArray(data, 0, data.size, decodeOptions)
    }
}
