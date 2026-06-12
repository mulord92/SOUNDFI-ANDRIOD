package com.example.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SoundPlayerManager(private val context: Context, private val onProgressTick: (Long) -> Unit) {
    private var mediaPlayer: MediaPlayer? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null

    // Player State Flows
    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentPosition = MutableStateFlow(0)
    val currentPosition: StateFlow<Int> = _currentPosition

    private val _duration = MutableStateFlow(0)
    val duration: StateFlow<Int> = _duration

    private val _isShuffled = MutableStateFlow(false)
    val isShuffled: StateFlow<Boolean> = _isShuffled

    private val _isRepeated = MutableStateFlow(false)
    val isRepeated: StateFlow<Boolean> = _isRepeated

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Available Playlist
    val playlist = listOf(
        Track(
            id = "surah_rahman",
            title = "Quran Recitation (Surah Ar-Rahman)",
            artist = "Sheikh Mishary bin Rashid Alafasy",
            audioUrl = "https://download.quranicaudio.com/quran/mishari_rabia_al3afasy/055.mp3",
            coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAlHXqMxdaVhzaAU6kPsdAt4z_RuuxCyotFvrqi7Qk0s9eD82y8fFT_4sPeUDZo95vw4JGcMrndAKUamifJ_ybeuU_iA-pNdkA9fHxvhIsDT75DGwdnMX14-nbWTc15a349vCzNQulw0-YfDM4x22G1hhuwgklmbCmU96Cglm7-DbWiQ3HXauDbfIdNeswC7cgdoU2JoHbSbKUCFT4YGTIuDa7n9d0qIyDONKMEVXF1SOB7Hm6iRvDR7plREjKYfL56HvfE-3Ups6k",
            costGold = "0.42 FBT/min"
        ),
        Track(
            id = "surah_mulk",
            title = "Quran Recitation (Surah Al-Mulk)",
            artist = "Sheikh Mishary bin Rashid Alafasy",
            audioUrl = "https://download.quranicaudio.com/quran/mishari_rabia_al3afasy/067.mp3",
            coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAV6gy2xzBGud45n10K1DgMdvzUpoTZRfoDikxeE-3eBsca-e4e8p33_uxSa8LoKD1mlHOrCJ1mL7bb76_6K5vMHrH1iIizJNInxayKwIExHZ38LaQlwr9EjJqMdO_IbfcrDNEdEeZO6AvLpFn0OWii-7pXJF62IqGlJp1fctlk0yLBu19DguPc_Sp4LT0Oy6WZD74sHhKqXJT0PTvnUZDIvJaqmv1g4Dn1SiIsVEEc-AXlghMhIIrkwW8A9B1EMh4Je2CthMYtOGo",
            costGold = "0.50 FBT/min"
        ),
        Track(
            id = "fajr_reflections",
            title = "Fajr Reflections (Surah Ad-Duha)",
            artist = "Sheikh Mishary Alafasy",
            audioUrl = "https://download.quranicaudio.com/quran/mishari_rabia_al3afasy/093.mp3",
            coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAUWFbPjBZ8b1JRLaxrOvPMGA7bdnk433ssAnGg9UaytppLjDDFWYJ_AMIag1dMNWMYBxmOtkcRfKsUo1ZEky-_qjhqZLe1lAmIEVJguQ-4e597VSTOn_93O92riwJfRZMqoB6U0aPLPlYm0HQuUc0RItlcGF9gMZ29hniagiTA1yCUxjMFmfpII3tPZ6J_0K9hPzXPxaSd9IcH8N2w00ZXIglKWS2kn6mdZkbpCZNsWajukoJdUCU7NH90PPTFNcD4skHG8oX2Po0",
            costGold = "0.25 FBT/min"
        ),
        Track(
            id = "kids_umma",
            title = "Juz Amma - Kids (Surah An-Nas)",
            artist = "Sheikh Mishary Alafasy",
            audioUrl = "https://download.quranicaudio.com/quran/mishari_rabia_al3afasy/114.mp3",
            coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA_1cvyoeRNwYqMMEGAWPoUEfqWBwKskm29nvyokT75BAxl4lHphC6qpHaN_ajJzySEKUjttWuXL93yTSUAF2gfgMJHVAVfLFKslb7UOVeb0i4Y3jMWpLs8BO070JXaPpjoJ1CioZZEx2l0a6nL43tm4hTL8KdvH63kcrOfe23Ov71YkH8WVO35rMis8VTwlOsYSG3VYZHxfuWeBdpsHOTJRqbgehugn2qKY_esO0WkSIglW8_yL5yjF4kyCJJCgMkfULQJ3KlyFbk",
            costGold = "0.30 FBT/min"
        ),
        Track(
            id = "morning_dua",
            title = "Morning Dua (Serene Adhkar)",
            artist = "Safa Records",
            audioUrl = "https://download.quranicaudio.com/quran/mishari_rabia_al3afasy/001.mp3",
            coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuC3OP7axEie1ScWq2zN0SawtjGT3YVTr792B2qrOKX6e4RnobnOX-PVlyrqj_NmzH-aMDP9qGeDds4mf5r6p3kRXTk-ekQfFoSqXzs_jxr3VNT135wTZkfcJMrwTml7KlbSlk1sF_1oFQxdy7AUvrM-bfcnkniWy5NWw5DgQzt7_apJj3ZY6czOn-I904W7GxUS_IhDSZ9EkCU5li-OMtyPj61BH7pC7RiXItwi3KfoR1fWUkF2L0HLsEGMYOxxqesfdC54g-zNKGg",
            costGold = "0.38 FBT/min"
        ),
        Track(
            id = "medina_nights",
            title = "Medina Nights (Spiritual Ambient)",
            artist = "Hassan Soul",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCAkW-9cu_b2MfIg2ZbRUbKKlvKksL_nRQIebQ9rdCrFCeObNNcaMTMjSUpWryrhnagDvK_DB8650ouJfAwvDvARRwicVxTV86V1rM0Q9ytQWyrwzI9-hph2F-mv8OXzZlMuL4Wc8c_R_Soqg3if6ab411g0d2-JAjfN-ACVOA_NYsZID0uLjMYh3VJ2_3Q_DNOCi0uP0T86PU0CGkigrOJ15CJcMwBS3uL1od8LcZGRbwjvr27rZYy2wtO6zpQouROhxjWXt7xiL8",
            costGold = "0.45 FBT/min"
        ),
        Track(
            id = "desert_whispers",
            title = "Desert Whispers (Acoustic Oud)",
            artist = "Zoya Khan",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAcUuCSEN7tVqXl01z2VW9kHh5amAF6XX5VwgP8-1zVVsqq9uCjVJfSWjk5MyxsJTogDyj3uvrAYu8IIqnO17ZxOJyfiTZcBhRtXzaIbIxU42Vw_yCtDBqz7KfiDMq18gNDhodBdDdRfmbD4sBkLyCDdn12EUsPAHNTYuseUVz9OFCX13flsFakmWT2eJjddbXKYENvR-1cf8AxklfNN6yMmOPhjCsfj9xdOKqPkG2T8UOAjgdzMKrEuz3-GUTcUHvG2GmuJa5Vt4A",
            costGold = "0.38 FBT/min"
        )
    )

    init {
        // Set Surah Ar-Rahman as current default track
        _currentTrack.value = playlist[0]
    }

    fun playTrack(track: Track) {
        if (_currentTrack.value?.id == track.id && mediaPlayer != null) {
            if (!mediaPlayer!!.isPlaying) {
                resume()
            }
            return
        }

        stopProgressUpdates()
        _isLoading.value = true
        _currentTrack.value = track

        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(track.audioUrl)
            setOnPreparedListener { mp ->
                _isLoading.value = false
                _duration.value = mp.duration
                mp.start()
                _isPlaying.value = true
                startProgressUpdates()
            }
            setOnCompletionListener {
                if (_isRepeated.value) {
                    seekTo(0)
                    start()
                } else {
                    skipNext()
                }
            }
            setOnErrorListener { _, what, extra ->
                Log.e("SoundPlayerManager", "MediaPlayer error: $what, $extra")
                _isLoading.value = false
                false
            }
            prepareAsync()
        }
    }

    fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            _isPlaying.value = false
            stopProgressUpdates()
        }
    }

    fun resume() {
        if (mediaPlayer != null && !mediaPlayer!!.isPlaying) {
            mediaPlayer?.start()
            _isPlaying.value = true
            startProgressUpdates()
        } else if (mediaPlayer == null && _currentTrack.value != null) {
            playTrack(_currentTrack.value!!)
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.seekTo(positionMs)
        _currentPosition.value = positionMs
    }

    fun skipNext() {
        val current = _currentTrack.value ?: return
        val list = playlist
        val index = list.indexOfFirst { it.id == current.id }
        if (index != -1) {
            val nextIndex = if (_isShuffled.value) {
                list.indices.random()
            } else {
                (index + 1) % list.size
            }
            playTrack(list[nextIndex])
        }
    }

    fun skipPrevious() {
        val current = _currentTrack.value ?: return
        val list = playlist
        val index = list.indexOfFirst { it.id == current.id }
        if (index != -1) {
            val prevIndex = if (index - 1 < 0) list.size - 1 else index - 1
            playTrack(list[prevIndex])
        }
    }

    fun toggleShuffle() {
        _isShuffled.value = !_isShuffled.value
    }

    fun toggleRepeat() {
        _isRepeated.value = !_isRepeated.value
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = coroutineScope.launch {
            while (isActive) {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        _currentPosition.value = mp.currentPosition
                        onProgressTick(1) // Tick 1 second
                    }
                }
                delay(1000)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopProgressUpdates()
        mediaPlayer?.release()
        mediaPlayer = null
        coroutineScope.cancel()
    }
}
