package com.sipun.playora

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.media.MediaMetadataRetriever
import androidx.core.graphics.applyCanvas
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.get
import coil3.ImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.decode.ContentMetadata
import coil3.decode.DecodeResult
import coil3.decode.DecodeUtils
import coil3.decode.Decoder
import coil3.decode.ImageSource
import coil3.disk.DiskCache
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import coil3.request.maxBitmapSize
import coil3.size.Precision
import coil3.size.Size
import coil3.size.pxOrElse
import coil3.toAndroidUri
import coil3.util.component1
import coil3.util.component2
import com.sipun.nextlib.mediainfo.MediaThumbnailRetriever
import okio.FileSystem
import kotlin.math.abs
import kotlin.math.roundToInt

class VideoThumbnailDecoder(
    private val source: ImageSource,
    private val options: Options,
    private val strategy: ThumbnailStrategy,
    private val diskCache: Lazy<DiskCache?>,
) : Decoder {

    private val diskCacheKey: String
        get() = options.diskCacheKey ?: run {
            val metadata = source.metadata
            when {
                metadata is ContentMetadata -> metadata.uri.toAndroidUri().toString()
                source.fileSystem === FileSystem.SYSTEM -> source.file().toFile().path
                else -> error(message = "Not supported")
            }
        }

    override suspend fun decode(): DecodeResult {
        readFromDiskCache()?.use { snapshot ->
            val file = snapshot.data.toFile()

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            file.inputStream().use {
                BitmapFactory.decodeStream(
                    it,
                    null,
                    boundsOpts,
                )
            }
            val cachedWidth = boundsOpts.outWidth
            val cachedHeight = boundsOpts.outHeight

            val requestedWidth = options.size.width.pxOrElse { 0 }
            val requestedHeight = options.size.height.pxOrElse { 0 }

            val cacheIsSufficient = (requestedWidth == 0 || requestedWidth <= cachedWidth) &&
                    (requestedHeight == 0 || requestedHeight <= cachedHeight)

            if (cacheIsSufficient) {
                val dstSize = computeDstSize(
                    srcWidth = cachedWidth,
                    srcHeight = cachedHeight,
                )
                val sampledBitmap = file.inputStream().use { BitmapFactory.decodeStream(it) }
                val normalizedBitmap = normalizeBitmap(
                    inBitmap = sampledBitmap,
                    srcWidth = cachedWidth,
                    srcHeight = cachedHeight,
                    dstSize = dstSize,
                )
                return DecodeResult(
                    image = normalizedBitmap.toDrawable(options.context.resources).asImage(),
                    isSampled = DecodeUtils.computeSizeMultiplier(
                        srcWidth = cachedWidth,
                        srcHeight = cachedHeight,
                        dstWidth = normalizedBitmap.width,
                        dstHeight = normalizedBitmap.height,
                        scale = options.scale,
                        maxSize = options.maxBitmapSize,
                    ) < 1.0,
                )
            }
        }

        val rawBitmap = MediaMetadataRetriever().use { nativeRetriever ->
            val ffmpegRetriever = try {
                MediaThumbnailRetriever()
            } catch (_: Throwable) {
                null
            }
            try {
                val systemRetriever = runCatching {
                    nativeRetriever.apply { setDataSource(source = source) }
                }.getOrNull()
                val fallbackRetriever = if (ffmpegRetriever != null) {
                    try {
                        ffmpegRetriever.setDataSource(source = source)
                        ffmpegRetriever
                    } catch (_: Throwable) {
                        null
                    }
                } else {
                    null
                }

                val embeddedPicture =
                    runCatching { systemRetriever?.embeddedPicture }.getOrNull()
                        ?: fallbackRetriever?.getEmbeddedPicture()
                val embeddedPictureBitmap = embeddedPicture?.let { pictureBytes ->
                    BitmapFactory.decodeByteArray(
                        pictureBytes,
                        0,
                        pictureBytes.size,
                    )
                }

                if (embeddedPictureBitmap != null) return@use embeddedPictureBitmap

                val videoDuration = runCatching {
                    systemRetriever?.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull()?.takeIf { it > 0 }
                }.getOrNull() ?: fallbackRetriever?.durationMillis ?: 0L

                fun frameAt(timeUs: Long): Bitmap? =
                    runCatching { systemRetriever?.getFrameAtTime(timeUs) }.getOrNull()
                        ?: fallbackRetriever?.getFrameAtTime(timeUs)

                return@use when (strategy) {
                    is ThumbnailStrategy.FirstFrame -> {
                        frameAt(0)
                    }

                    is ThumbnailStrategy.FrameAtPercentage -> {
                        val timeUs = (videoDuration * strategy.percentage * 1000).toLong()
                        frameAt(timeUs)
                    }

                    is ThumbnailStrategy.Hybrid -> {
                        val firstFrame = frameAt(0)
                        if (firstFrame == null || isSolidColor(bitmap = firstFrame)) {
                            val timeUs = (videoDuration * strategy.percentage * 1000).toLong()
                            frameAt(timeUs)
                        } else {
                            firstFrame
                        }
                    }
                } ?: throw IllegalStateException("Failed to get video thumbnail.")
            } finally {
                try {
                    ffmpegRetriever?.close()
                } catch (_: Throwable) {
                }
            }
        }

        val srcWidth = rawBitmap.width
        val srcHeight = rawBitmap.height
        val dstSize = computeDstSize(
            srcWidth = srcWidth,
            srcHeight = srcHeight,
        )
        val scaledBitmap = normalizeBitmap(
            inBitmap = rawBitmap,
            srcWidth = srcWidth,
            srcHeight = srcHeight,
            dstSize = dstSize,
        )

        writeToDiskCache(inBitmap = scaledBitmap)

        return DecodeResult(
            image = scaledBitmap.toDrawable(options.context.resources).asImage(),
            isSampled = DecodeUtils.computeSizeMultiplier(
                srcWidth = srcWidth,
                srcHeight = srcHeight,
                dstWidth = scaledBitmap.width,
                dstHeight = scaledBitmap.height,
                scale = options.scale,
                maxSize = options.maxBitmapSize,
            ) < 1.0,
        )
    }

    private fun MediaMetadataRetriever.setDataSource(source: ImageSource) {
        val metadata = source.metadata
        when {
            metadata is ContentMetadata -> {
                setDataSource(
                    options.context,
                    metadata.uri.toAndroidUri(),
                )
            }

            source.fileSystem === FileSystem.SYSTEM -> {
                setDataSource(source.file().toFile().path)
            }

            else -> error(message = "Not supported")
        }
    }

    private fun MediaThumbnailRetriever.setDataSource(source: ImageSource) {
        val metadata = source.metadata
        when {
            metadata is ContentMetadata -> {

                setDataSource(metadata.assetFileDescriptor.parcelFileDescriptor)
            }

            source.fileSystem === FileSystem.SYSTEM -> {
                setDataSource(source.file().toFile().path)
            }

            else -> error(message = "Not supported")
        }
    }

    private fun readFromDiskCache(): DiskCache.Snapshot? =
        if (options.diskCachePolicy.readEnabled) {
            diskCache.value?.openSnapshot(key = diskCacheKey)
        } else {
            null
        }

    private fun writeToDiskCache(inBitmap: Bitmap) {
        if (!options.diskCachePolicy.writeEnabled) return
        val editor = diskCache.value?.openEditor(key = diskCacheKey) ?: return
        try {
            editor.data.toFile().outputStream().use { output ->
                inBitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    output,
                )
            }
            editor.commit()
        } catch (_: Exception) {
            try {
                editor.abort()
            } catch (_: Throwable) {
            }
        }
    }

    private fun normalizeBitmap(
        inBitmap: Bitmap,
        srcWidth: Int,
        srcHeight: Int,
        dstSize: Size,
    ): Bitmap {
        val scale = DecodeUtils.computeSizeMultiplier(
            srcWidth = srcWidth,
            srcHeight = srcHeight,
            dstWidth = dstSize.width.pxOrElse { inBitmap.width },
            dstHeight = dstSize.height.pxOrElse { inBitmap.height },
            scale = options.scale,
            maxSize = options.maxBitmapSize,
        ).toFloat()

        if (scale == 1f) return inBitmap

        val dstWidth = (scale * inBitmap.width).roundToInt()
        val dstHeight = (scale * inBitmap.height).roundToInt()

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val outBitmap = createBitmap(
            width = dstWidth,
            height = dstHeight,
            config =
                inBitmap.config ?: Bitmap.Config.ARGB_8888,
        )
        outBitmap.applyCanvas {
            scale(
                scale,
                scale,
            )
            drawBitmap(
                inBitmap,
                0f,
                0f,
                paint,
            )
        }
        inBitmap.recycle()
        return outBitmap
    }

    @OptIn(ExperimentalCoilApi::class)
    private fun computeDstSize(srcWidth: Int, srcHeight: Int): Size {
        if (srcWidth <= 0 || srcHeight <= 0) return Size.ORIGINAL

        val (dstWidth, dstHeight) = DecodeUtils.computeDstSize(
            srcWidth = srcWidth,
            srcHeight = srcHeight,
            targetSize = options.size,
            scale = options.scale,
            maxSize = options.maxBitmapSize,
        )
        val rawScale = DecodeUtils.computeSizeMultiplier(
            srcWidth = srcWidth,
            srcHeight = srcHeight,
            dstWidth = dstWidth,
            dstHeight = dstHeight,
            scale = options.scale,
            maxSize = options.maxBitmapSize,
        )
        val finalScale = if (options.precision == Precision.INEXACT) {
            rawScale.coerceAtMost(maximumValue = 1.0)
        } else {
            rawScale
        }
        return Size(
            (finalScale * srcWidth).roundToInt(),
            (finalScale * srcHeight).roundToInt(),
        )
    }

    class Factory(private val thumbnailStrategy: () -> ThumbnailStrategy) : Decoder.Factory {
        override fun create(
            result: SourceFetchResult,
            options: Options,
            imageLoader: ImageLoader,
        ): Decoder? {
            if (!isApplicable(result.mimeType)) return null
            return VideoThumbnailDecoder(
                source = result.source,
                options = options,
                strategy = thumbnailStrategy(),
                diskCache = lazy { imageLoader.diskCache },
            )
        }

        private fun isApplicable(mimeType: String?): Boolean =
            mimeType != null && mimeType.startsWith(prefix = "video/")
    }
}

private inline fun <T> MediaMetadataRetriever.use(block: (MediaMetadataRetriever) -> T): T {
    try {
        return block(this)
    } finally {
        close()
    }
}

sealed class ThumbnailStrategy {
    data object FirstFrame : ThumbnailStrategy()
    data class FrameAtPercentage(val percentage: Float = 0.33f) : ThumbnailStrategy()
    data class Hybrid(val percentage: Float = 0.33f) : ThumbnailStrategy()
}

private fun isSolidColor(bitmap: Bitmap, threshold: Float = 0.7f): Boolean {
    val width = bitmap.width
    val height = bitmap.height

    val marginX = width / 10
    val marginY = height / 10
    val sampleAreaRight = width - marginX
    val sampleAreaBottom = height - marginY

    val gridSize = 10
    val stepX = (sampleAreaRight - marginX) / gridSize
    val stepY = (sampleAreaBottom - marginY) / gridSize

    if (stepX <= 0 || stepY <= 0) return false

    val sampledColors = mutableListOf<Int>()

    for (x in 0 until gridSize) {
        for (y in 0 until gridSize) {
            val pixelX = marginX + x * stepX
            val pixelY = marginY + y * stepY
            if (pixelX < width && pixelY < height) {
                sampledColors.add(element = bitmap[pixelX, pixelY])
            }
        }
    }

    if (sampledColors.isEmpty()) return false

    val referenceColor = sampledColors[0]
    val referenceR = (referenceColor shr 16) and 0xFF
    val referenceG = (referenceColor shr 8) and 0xFF
    val referenceB = referenceColor and 0xFF

    val tolerance = 30
    val similarCount = sampledColors.count { color ->
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF

        abs(n = r - referenceR) <= tolerance &&
                abs(n = g - referenceG) <= tolerance &&
                abs(n = b - referenceB) <= tolerance
    }

    val similarityRatio = similarCount.toFloat() / sampledColors.size
    return similarityRatio >= threshold
}
