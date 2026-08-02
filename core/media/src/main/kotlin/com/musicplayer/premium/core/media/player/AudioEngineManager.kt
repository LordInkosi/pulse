package com.musicplayer.premium.core.media.player

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import androidx.media3.common.C
import com.musicplayer.premium.core.domain.repository.ReplayGainMode
import com.musicplayer.premium.core.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class HiResInfo(
    val deviceSupportsHiRes: Boolean = false,
    val nativeSampleRate: Int = 44100,
    val supportedEncodings: List<Int> = emptyList(),
    val maxBitDepth: Int = 16
)

data class AudioEngineState(
    val highResEnabled: Boolean = true,
    val crossfadeEnabled: Boolean = false,
    val crossfadeDurationMs: Int = 3000,
    val volumeNormalizationEnabled: Boolean = false,
    val replayGainMode: ReplayGainMode = ReplayGainMode.OFF,
    val hiResInfo: HiResInfo = HiResInfo()
)

@Singleton
class AudioEngineManager @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository
) {
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _engineState = MutableStateFlow(AudioEngineState())
    val engineState: StateFlow<AudioEngineState> = _engineState.asStateFlow()

    private val _hiResInfo = MutableStateFlow(HiResInfo())
    val hiResInfo: StateFlow<HiResInfo> = _hiResInfo.asStateFlow()

    init {
        detectDeviceHiResCapability()
        observeSettings()
    }

    private fun detectDeviceHiResCapability() {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val nativeSampleRate = try {
            AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)
        } catch (_: Exception) {
            44100
        }

        val supportedEncodings = mutableListOf<Int>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            for (device in devices) {
                if (device.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER ||
                    device.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE ||
                    device.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                    device.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    device.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
                    device.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                    device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                ) {
                    supportedEncodings.addAll(device.encodings.toList())
                }
            }
        }

        val supportsHiRes = supportedEncodings.any { enc ->
            enc == C.ENCODING_PCM_FLOAT ||
            enc == C.ENCODING_PCM_24BIT ||
            enc == C.ENCODING_PCM_32BIT
        } || nativeSampleRate > 44100

        val maxBitDepth = when {
            supportedEncodings.contains(C.ENCODING_PCM_32BIT) -> 32
            supportedEncodings.contains(C.ENCODING_PCM_24BIT) -> 24
            supportedEncodings.contains(C.ENCODING_PCM_FLOAT) -> 24
            else -> 16
        }

        val info = HiResInfo(
            deviceSupportsHiRes = supportsHiRes,
            nativeSampleRate = nativeSampleRate,
            supportedEncodings = supportedEncodings,
            maxBitDepth = maxBitDepth
        )
        _hiResInfo.value = info
    }

    private fun observeSettings() {
        scope.launch {
            combine(
                settingsRepository.highResEnabled,
                settingsRepository.crossfadeEnabled,
                settingsRepository.crossfadeDuration,
                settingsRepository.volumeNormalization,
                settingsRepository.replayGainMode
            ) { highRes, crossfadeEnabled, crossfadeDuration, volumeNorm, replayGain ->
                AudioEngineState(
                    highResEnabled = highRes,
                    crossfadeEnabled = crossfadeEnabled,
                    crossfadeDurationMs = crossfadeDuration,
                    volumeNormalizationEnabled = volumeNorm,
                    replayGainMode = replayGain,
                    hiResInfo = _hiResInfo.value
                )
            }.collect { newState ->
                _engineState.value = newState
            }
        }
    }

    fun calculateReplayGainVolume(gainDb: Float?, preampDb: Float = 0f): Float {
        if (gainDb == null) return 1.0f
        val totalDb = gainDb + preampDb
        val gain = Math.pow(10.0, totalDb / 20.0).toFloat()
        return gain.coerceIn(0.01f, 1.0f)
    }

    fun getEffectiveVolumeForTrack(
        trackGainDb: Float?,
        albumGainDb: Float?,
        state: AudioEngineState = _engineState.value
    ): Float {
        if (!state.volumeNormalizationEnabled || state.replayGainMode == ReplayGainMode.OFF) {
            return 1.0f
        }
        val gain = when (state.replayGainMode) {
            ReplayGainMode.TRACK -> trackGainDb
            ReplayGainMode.ALBUM -> albumGainDb ?: trackGainDb
            ReplayGainMode.OFF -> null
        }
        return calculateReplayGainVolume(gain)
    }
}
