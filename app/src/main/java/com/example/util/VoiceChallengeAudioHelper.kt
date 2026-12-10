package com.example.util

import android.content.Context
import android.media.AudioAttributes as PlatformAudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

data class RecordedVoiceClip(
    val audioBase64: String,
    val durationSec: Long
)

class VoiceRecorderController(private val appContext: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): Result<Unit> {
        stopAndDiscard()
        return runCatching {
            val file = File(appContext.cacheDir, "voice_challenge_${UUID.randomUUID()}.m4a")
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioChannels(1)
                setAudioSamplingRate(16_000)
                setAudioEncodingBitRate(20_000)
                setMaxDuration(35_000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = rec
            outputFile = file
            startedAtMs = System.currentTimeMillis()
        }.onFailure {
            stopAndDiscard()
        }
    }

    fun currentAmplitudeNormalized(): Float {
        val amp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
        return (amp / 18_000f).coerceIn(0.08f, 1f)
    }

    fun elapsedSeconds(): Long {
        if (startedAtMs <= 0L) return 0L
        return ((System.currentTimeMillis() - startedAtMs) / 1000L).coerceAtLeast(0L)
    }

    suspend fun stopAndEncode(): Result<RecordedVoiceClip> = withContext(Dispatchers.IO) {
        val file = outputFile
        val rec = recorder
        val duration = elapsedSeconds().coerceIn(1L, 45L)
        recorder = null
        outputFile = null
        startedAtMs = 0L

        try {
            runCatching { rec?.stop() }
            runCatching { rec?.release() }

            if (file == null || !file.exists() || file.length() < 400L) {
                return@withContext Result.failure(IllegalStateException("التسجيل الصوتي قصير جداً، حاول مجدداً"))
            }
            val bytes = file.readBytes()
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (encoded.length > 175_000) {
                return@withContext Result.failure(IllegalStateException("حجم المقطع الصوتي تجاوز الحد المسموح، اجعله أقصر من 30 ثانية"))
            }
            Result.success(RecordedVoiceClip(audioBase64 = encoded, durationSec = duration))
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { file?.delete() }
        }
    }

    fun stopAndDiscard() {
        val file = outputFile
        val rec = recorder
        recorder = null
        outputFile = null
        startedAtMs = 0L
        runCatching { rec?.stop() }
        runCatching { rec?.release() }
        runCatching { file?.delete() }
    }
}

class VoicePlayerController(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val playToken = AtomicLong(0L)

    private var prepareJob: Job? = null
    private var exoPlayer: ExoPlayer? = null
    private var fallbackMediaPlayer: MediaPlayer? = null
    private var currentFile: File? = null

    @Volatile
    var activeMessageId: String? = null
        private set

    fun playBase64(
        messageId: String,
        audioBase64: String,
        onPrepared: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        stopInternal(resetToken = false)
        val token = playToken.incrementAndGet()
        if (audioBase64.isBlank()) {
            onError("المقطع الصوتي فارغ")
            return
        }

        activeMessageId = messageId
        prepareJob = scope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                decodeAndPersistAudio(audioBase64, token)
            }

            if (token != playToken.get()) {
                fileResult.getOrNull()?.let { runCatching { it.delete() } }
                return@launch
            }

            fileResult.onSuccess { audioFile ->
                currentFile = audioFile
                startWithExoPlayer(
                    token = token,
                    audioFile = audioFile,
                    onPrepared = onPrepared,
                    onCompleted = onCompleted,
                    onError = onError
                )
            }.onFailure { err ->
                stopInternal(resetToken = false)
                onError(err.localizedMessage ?: "تعذر فك تشفير الملف الصوتي")
            }
        }
    }

    private fun decodeAndPersistAudio(rawBase64: String, token: Long): Result<File> {
        return try {
            val stripped = rawBase64.trim()
                .substringAfter("base64,", rawBase64.trim())
                .filterNot { it.isWhitespace() }
            if (stripped.isBlank()) {
                return Result.failure(IllegalArgumentException("بيانات الصوت فارغة"))
            }

            val bytes = runCatching { Base64.decode(stripped, Base64.NO_WRAP) }
                .recoverCatching { Base64.decode(stripped, Base64.DEFAULT) }
                .recoverCatching { Base64.decode(stripped, Base64.URL_SAFE) }
                .getOrThrow()

            if (bytes.size < 32) {
                return Result.failure(IllegalStateException("المقطع الصوتي تالف أو قصير جداً"))
            }

            val voiceDir = File(appContext.cacheDir, "voice_playback").apply {
                if (!exists()) mkdirs()
                listFiles()?.forEach { old ->
                    if (System.currentTimeMillis() - old.lastModified() > 20 * 60 * 1000L) {
                        runCatching { old.delete() }
                    }
                }
            }
            val outFile = File(voiceDir, "play_voice_${token}_${UUID.randomUUID()}.m4a")
            FileOutputStream(outFile).use { fos ->
                fos.write(bytes)
                fos.flush()
                runCatching { fos.fd.sync() }
            }
            if (!outFile.exists() || outFile.length() < 32L) {
                runCatching { outFile.delete() }
                return Result.failure(IllegalStateException("تعذر حفظ الملف الصوتي مؤقتاً للتشغيل"))
            }
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @OptIn(UnstableApi::class)
    private fun startWithExoPlayer(
        token: Long,
        audioFile: File,
        onPrepared: () -> Unit,
        onCompleted: () -> Unit,
        onError: (String) -> Unit
    ) {
        var didNotifyPrepared = false
        var finishedOrFailed = false
        try {
            val audioAttrs = Media3AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build()

            val player = ExoPlayer.Builder(appContext)
                .setAudioAttributes(audioAttrs, true)
                .setHandleAudioBecomingNoisy(true)
                .build()

            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (token != playToken.get() || finishedOrFailed) return
                    when (playbackState) {
                        Player.STATE_READY -> {
                            if (!didNotifyPrepared) {
                                didNotifyPrepared = true
                                onPrepared()
                            }
                        }
                        Player.STATE_ENDED -> {
                            finishedOrFailed = true
                            stop()
                            onCompleted()
                        }
                        else -> Unit
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    if (token != playToken.get() || finishedOrFailed) return
                    exoPlayer = null
                    runCatching { player.release() }
                    // Fallback to platform MediaPlayer on the exact same synced file
                    startWithPlatformFallback(
                        token = token,
                        audioFile = audioFile,
                        onPrepared = onPrepared,
                        onCompleted = onCompleted,
                        onError = onError
                    )
                }
            })

            exoPlayer = player
            player.setMediaItem(MediaItem.fromUri(Uri.fromFile(audioFile)))
            player.prepare()
            player.playWhenReady = true
        } catch (_: Exception) {
            if (token == playToken.get()) {
                startWithPlatformFallback(
                    token = token,
                    audioFile = audioFile,
                    onPrepared = onPrepared,
                    onCompleted = onCompleted,
                    onError = onError
                )
            }
        }
    }

    private fun startWithPlatformFallback(
        token: Long,
        audioFile: File,
        onPrepared: () -> Unit,
        onCompleted: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (token != playToken.get() || !audioFile.exists()) {
            stop()
            onError("تعذر تشغيل المقطع الصوتي")
            return
        }
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    PlatformAudioAttributes.Builder()
                        .setUsage(PlatformAudioAttributes.USAGE_MEDIA)
                        .setContentType(PlatformAudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(audioFile.absolutePath)
                setOnPreparedListener {
                    if (token != playToken.get()) return@setOnPreparedListener
                    it.start()
                    onPrepared()
                }
                setOnCompletionListener {
                    if (token != playToken.get()) return@setOnCompletionListener
                    stop()
                    onCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    if (token != playToken.get()) return@setOnErrorListener true
                    stop()
                    onError("تعذر فتح أو تشغيل المقطع الصوتي")
                    true
                }
                prepareAsync()
            }
            fallbackMediaPlayer = mp
        } catch (e: Exception) {
            stop()
            onError(e.localizedMessage ?: "تعذر تشغيل المقطع الصوتي")
        }
    }

    fun currentPositionFraction(): Float {
        exoPlayer?.let { exo ->
            return runCatching {
                val dur = exo.duration
                if (dur > 0L && dur != C.TIME_UNSET) {
                    (exo.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                } else 0f
            }.getOrDefault(0f)
        }
        val mp = fallbackMediaPlayer ?: return 0f
        return runCatching {
            val dur = mp.duration
            if (dur > 0) (mp.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
        }.getOrDefault(0f)
    }

    fun stop() {
        stopInternal(resetToken = true)
    }

    private fun stopInternal(resetToken: Boolean) {
        if (resetToken) {
            playToken.incrementAndGet()
        }
        prepareJob?.cancel()
        prepareJob = null
        activeMessageId = null

        val exo = exoPlayer
        exoPlayer = null
        if (exo != null) {
            runCatching { exo.stop() }
            runCatching { exo.release() }
        }

        val mp = fallbackMediaPlayer
        fallbackMediaPlayer = null
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }

        val file = currentFile
        currentFile = null
        if (file != null) {
            runCatching { file.delete() }
        }
    }
}
