package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LocalAudioTrack(
    val uriString: String,
    val title: String,
    val artist: String,
    val durationMs: Long
)

class AudioPlayerManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var onTrackCompleted: (() -> Unit)? = null

    fun setOnCompletionListener(listener: () -> Unit) {
        onTrackCompleted = listener
    }

    suspend fun extractMetadata(uriString: String): LocalAudioTrack = withContext(Dispatchers.IO) {
        val uri = Uri.parse(uriString)
        var title: String? = null
        var artist: String? = null
        var duration = 0L

        val retriever = MediaMetadataRetriever()
        runCatching {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        }
        runCatching { retriever.release() }

        if (title.isNullOrBlank()) {
            title = queryDisplayName(uri)
                ?.substringBeforeLast('.')
                ?.takeIf { it.isNotBlank() }
                ?: "Audio Track"
        }
        if (artist.isNullOrBlank()) {
            artist = "On This Phone"
        }

        LocalAudioTrack(
            uriString = uriString,
            title = title!!,
            artist = artist!!,
            durationMs = duration
        )
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }

    fun playUri(uriString: String): Boolean {
        release()
        return runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context, Uri.parse(uriString))
                setOnCompletionListener {
                    onTrackCompleted?.invoke()
                }
                prepare()
                start()
            }
            mediaPlayer = player
            true
        }.getOrElse {
            release()
            false
        }
    }

    fun pause() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun resume(): Boolean {
        return runCatching {
            val player = mediaPlayer ?: return false
            if (!player.isPlaying) {
                player.start()
            }
            true
        }.getOrDefault(false)
    }

    fun seekTo(positionMs: Int) {
        runCatching {
            mediaPlayer?.seekTo(positionMs.coerceAtLeast(0))
        }
    }

    fun getCurrentPositionMs(): Long {
        return runCatching {
            mediaPlayer?.currentPosition?.toLong() ?: 0L
        }.getOrDefault(0L)
    }

    fun getDurationMs(): Long {
        return runCatching {
            mediaPlayer?.duration?.toLong() ?: 0L
        }.getOrDefault(0L)
    }

    fun isActuallyPlaying(): Boolean {
        return runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)
    }

    fun release() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
