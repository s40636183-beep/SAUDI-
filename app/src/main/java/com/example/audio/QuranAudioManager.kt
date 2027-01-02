package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadedAudioEntity
import com.example.data.model.MuezzinVoice
import com.example.data.model.ReciterInfo
import com.example.data.model.SurahMeta
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class AudioPlaybackState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val titleAr: String = "",
    val titleEn: String = "",
    val subtitleAr: String = "",
    val subtitleEn: String = "",
    val reciterId: String? = null,
    val surahNumber: Int? = null,
    val isMujawwad: Boolean = false,
    val isOfflineFile: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val speed: Float = 1.0f,
    val repeatOne: Boolean = false,
    val errorMessage: String? = null
)

class QuranAudioManager(
    private val context: Context,
    private val downloadDao: DownloadDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var onCompletedNext: (() -> Unit)? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Float>> = _downloadProgress.asStateFlow()

    private val _downloadError = MutableStateFlow<String?>(null)
    val downloadError: StateFlow<String?> = _downloadError.asStateFlow()

    fun setOnCompletedNext(callback: (() -> Unit)?) {
        onCompletedNext = callback
    }

    fun clearDownloadError() {
        _downloadError.value = null
    }

    fun clearPlaybackError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun playSurah(
        reciter: ReciterInfo,
        surah: SurahMeta,
        useMujawwad: Boolean = false,
        volume: Float = 1.0f
    ) {
        scope.launch {
            val key = buildDownloadKey(reciter.id, surah.number, useMujawwad)
            val downloaded = withContext(Dispatchers.IO) { downloadDao.getByKey(key) }
            val localFile = downloaded?.filePath?.let { File(it) }?.takeIf { it.exists() && it.length() > 1000L }

            val sourceUrl = localFile?.absolutePath ?: reciter.buildSurahUrl(surah.number, useMujawwad)
            val isOffline = localFile != null

            startMediaPlayer(
                source = sourceUrl,
                titleAr = "سورة ${surah.nameAr}",
                titleEn = "Surah ${surah.nameEn}",
                subtitleAr = reciter.nameAr + if (useMujawwad && reciter.hasMujawwad) " • مجود" else " • مرتل",
                subtitleEn = reciter.nameEn + if (useMujawwad && reciter.hasMujawwad) " • Mujawwad" else " • Murattal",
                reciterId = reciter.id,
                surahNumber = surah.number,
                isMujawwad = useMujawwad,
                isOffline = isOffline,
                volume = volume
            )
        }
    }

    fun playMuezzinPreview(voice: MuezzinVoice, volume: Float = 0.85f) {
        startMediaPlayer(
            source = voice.audioUrl,
            titleAr = voice.nameAr,
            titleEn = voice.nameEn,
            subtitleAr = voice.originAr,
            subtitleEn = voice.originEn,
            reciterId = null,
            surahNumber = null,
            isMujawwad = false,
            isOffline = false,
            volume = volume
        )
    }

    private fun startMediaPlayer(
        source: String,
        titleAr: String,
        titleEn: String,
        subtitleAr: String,
        subtitleEn: String,
        reciterId: String?,
        surahNumber: Int?,
        isMujawwad: Boolean,
        isOffline: Boolean,
        volume: Float
    ) {
        stopInternal(keepState = false)
        _state.value = AudioPlaybackState(
            isActive = true,
            isPlaying = false,
            isBuffering = true,
            titleAr = titleAr,
            titleEn = titleEn,
            subtitleAr = subtitleAr,
            subtitleEn = subtitleEn,
            reciterId = reciterId,
            surahNumber = surahNumber,
            isMujawwad = isMujawwad,
            isOfflineFile = isOffline,
            speed = _state.value.speed,
            repeatOne = _state.value.repeatOne
        )

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setVolume(volume.coerceIn(0f, 1f), volume.coerceIn(0f, 1f))
                setDataSource(source)
                setOnPreparedListener { player ->
                    player.start()
                    try {
                        player.playbackParams = player.playbackParams.setSpeed(_state.value.speed)
                    } catch (_: Exception) {
                        // Some devices ignore speed on stream init
                    }
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = player.duration.coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    startProgressPolling()
                }
                setOnCompletionListener { player ->
                    if (_state.value.repeatOne) {
                        player.seekTo(0)
                        player.start()
                    } else if (onCompletedNext != null && _state.value.surahNumber != null) {
                        onCompletedNext?.invoke()
                    } else {
                        _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "تعذر تشغيل الصوت، تحقق من اتصال الإنترنت أو جرّب التحميل دون إنترنت"
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "تعذر تحميل الملف الصوتي"
                )
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startProgressPolling()
            }
        } catch (_: Exception) {
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        try {
            val safePos = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
            mp.seekTo(safePos)
            _state.update { it.copy(positionMs = safePos) }
        } catch (_: Exception) {
        }
    }

    fun cycleSpeed() {
        val nextSpeed = when (_state.value.speed) {
            1.0f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 0.75f
            else -> 1.0f
        }
        _state.update { it.copy(speed = nextSpeed) }
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.playbackParams = it.playbackParams.setSpeed(nextSpeed)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun toggleRepeat() {
        _state.update { it.copy(repeatOne = !it.repeatOne) }
    }

    fun stopAndDismiss() {
        stopInternal(keepState = false)
        _state.value = AudioPlaybackState()
    }

    private fun stopInternal(keepState: Boolean) {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        if (!keepState) {
            _state.update { it.copy(isPlaying = false, isBuffering = false) }
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    try {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(it.durationMs)
                            )
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(400)
            }
        }
    }

    fun downloadSurah(reciter: ReciterInfo, surah: SurahMeta, useMujawwad: Boolean = false) {
        val key = buildDownloadKey(reciter.id, surah.number, useMujawwad)
        if (_downloadProgress.value.containsKey(key)) return

        scope.launch(Dispatchers.IO) {
            _downloadProgress.update { it + (key to 0.02f) }
            try {
                val dir = File(context.filesDir, "audio").apply { mkdirs() }
                val outFile = File(dir, "$key.mp3")
                val url = reciter.buildSurahUrl(surah.number, useMujawwad)
                val req = Request.Builder().url(url).build()
                httpClient.newCall(req).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty body")
                    val totalBytes = body.contentLength()
                    body.byteStream().use { input ->
                        FileOutputStream(outFile).use { output ->
                            val buffer = ByteArray(8192)
                            var copied = 0L
                            var read: Int
                            while (input.read(buffer).also { read = it } != -1) {
                                output.write(buffer, 0, read)
                                copied += read
                                if (totalBytes > 0) {
                                    val pct = (copied.toFloat() / totalBytes.toFloat()).coerceIn(0.02f, 0.99f)
                                    _downloadProgress.update { it + (key to pct) }
                                }
                            }
                        }
                    }
                }
                downloadDao.upsertDownload(
                    DownloadedAudioEntity(
                        downloadKey = key,
                        reciterId = reciter.id,
                        reciterNameAr = reciter.nameAr,
                        reciterNameEn = reciter.nameEn,
                        surahNumber = surah.number,
                        surahNameAr = surah.nameAr,
                        surahNameEn = surah.nameEn,
                        isMujawwad = useMujawwad && reciter.hasMujawwad,
                        filePath = outFile.absolutePath,
                        fileSizeBytes = outFile.length()
                    )
                )
            } catch (e: Exception) {
                _downloadError.value = "تعذر تحميل سورة ${surah.nameAr} — تحقق من اتصال الإنترنت"
            } finally {
                _downloadProgress.update { it - key }
            }
        }
    }

    fun deleteDownload(entity: DownloadedAudioEntity) {
        scope.launch(Dispatchers.IO) {
            try {
                File(entity.filePath).delete()
            } catch (_: Exception) {
            }
            downloadDao.deleteByKey(entity.downloadKey)
        }
    }

    fun buildDownloadKey(reciterId: String, surahNumber: Int, isMujawwad: Boolean): String =
        "${reciterId}_${surahNumber}_${if (isMujawwad) "mj" else "mr"}"

    fun release() {
        stopInternal(keepState = false)
    }
}
