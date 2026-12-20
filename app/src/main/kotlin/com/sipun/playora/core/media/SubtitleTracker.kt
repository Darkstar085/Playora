package com.sipun.playora.core.media

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import androidx.core.net.toUri
import com.sipun.playora.core.common.extensions.isSubtitle
import com.sipun.playora.core.model.Video
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SubtitleTracker {
    private val cache = ConcurrentHashMap<String, Boolean>()

    suspend fun hasSubtitles(context: Context, video: Video): Boolean {
        if (video.subtitleStreams.isNotEmpty()) return true
        val cacheKey = "${video.uriString}|${video.dateModified}"
        cache[cacheKey]?.let { return it }

        val detected = withContext(Dispatchers.IO) {
            hasSidecarSubtitle(video) || hasEmbeddedSubtitleTrack(context, video)
        }
        cache[cacheKey] = detected
        return detected
    }

    internal fun hasSidecarSubtitle(video: Video): Boolean {
        val parent = video.parentPath.takeIf { it.isNotBlank() } ?: return false
        val siblings = File(parent).listFiles() ?: return false
        return hasMatchingSidecarSubtitle(video.displayName, siblings.asList())
    }

    internal fun hasMatchingSidecarSubtitle(
        videoDisplayName: String,
        siblingFiles: List<File>,
    ): Boolean {
        if (videoDisplayName.isBlank()) return false
        return siblingFiles.any { file ->
            file.isSubtitle() && (
                file.nameWithoutExtension.equals(videoDisplayName, ignoreCase = true) ||
                    file.nameWithoutExtension.startsWith("$videoDisplayName.", ignoreCase = true)
                )
        }
    }

    internal fun isSubtitleMime(mime: String?): Boolean {
        val normalized = mime?.lowercase() ?: return false
        return normalized.startsWith("text/") ||
            normalized == "application/x-subrip" ||
            normalized.contains("subtitle") ||
            normalized.contains("cea-") ||
            normalized.contains("vobsub") ||
            normalized.contains("pgs") ||
            normalized.contains("dvbsub")
    }

    private fun hasEmbeddedSubtitleTrack(context: Context, video: Video): Boolean {
        val uri = video.uriString.takeIf { it.isNotBlank() }?.toUri() ?: return false
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(context, uri, null)
            (0 until extractor.trackCount).any { index ->
                val format = extractor.getTrackFormat(index)
                isSubtitleMime(format.getString(MediaFormat.KEY_MIME))
            }
        } catch (_: Throwable) {
            false
        } finally {
            try {
                extractor.release()
            } catch (_: Throwable) {
            }
        }
    }
}
