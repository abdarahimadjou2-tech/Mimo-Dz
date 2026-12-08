package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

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

class VoicePlayerController(private val appContext: Context) {
    private var player: MediaPlayer? = null
    private var currentFile: File? = null
    var activeMessageId: String? = null
        private set

    fun playBase64(
        messageId: String,
        audioBase64: String,
        onPrepared: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        stop()
        if (audioBase64.isBlank()) {
            onError("ملف صوتي فارغ")
            return
        }
        try {
            val bytes = Base64.decode(audioBase64, Base64.DEFAULT)
            val temp = File(appContext.cacheDir, "play_voice_${UUID.randomUUID()}.m4a")
            temp.writeBytes(bytes)

            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(temp.absolutePath)
                setOnPreparedListener {
                    it.start()
                    onPrepared()
                }
                setOnCompletionListener {
                    stop()
                    onCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onError("تعذر تشغيل المقطع الصوتي")
                    true
                }
                prepareAsync()
            }
            player = mp
            currentFile = temp
            activeMessageId = messageId
        } catch (e: Exception) {
            stop()
            onError(e.localizedMessage ?: "تعذر تشغيل الصوت")
        }
    }

    fun currentPositionFraction(): Float {
        val p = player ?: return 0f
        return runCatching {
            val dur = p.duration
            if (dur > 0) (p.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
        }.getOrDefault(0f)
    }

    fun stop() {
        val p = player
        val file = currentFile
        player = null
        currentFile = null
        activeMessageId = null
        runCatching {
            if (p?.isPlaying == true) p.stop()
        }
        runCatching { p?.release() }
        runCatching { file?.delete() }
    }
}
