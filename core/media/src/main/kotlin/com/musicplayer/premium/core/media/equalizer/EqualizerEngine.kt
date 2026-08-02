package com.musicplayer.premium.core.media.equalizer

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class EqualizerBand(
    val index: Int,
    val centerFreqHz: Int,
    val minLevelMb: Short,
    val maxLevelMb: Short,
    val currentLevelMb: Short
)

data class EqualizerState(
    val isEnabled: Boolean = false,
    val currentPresetName: String = "Normal",
    val presets: List<String> = emptyList(),
    val bands: List<EqualizerBand> = emptyList(),
    val bassBoostStrength: Short = 0,
    val virtualizerStrength: Short = 0,
    val volumeGainMb: Int = 0, // Pre-Amp / Loudness Gain em mB (0..2000 mB)
    val pitch: Float = 1.0f,
    val isBassBoostSupported: Boolean = false,
    val isVirtualizerSupported: Boolean = false,
    val isLoudnessSupported: Boolean = false
)

@Singleton
class EqualizerEngine @Inject constructor(
    private val exoPlayer: ExoPlayer
) {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onAudioSessionIdChanged(audioSessionId: Int) {
            if (audioSessionId != 0 && audioSessionId != -1) {
                initAudioEffects(audioSessionId)
            }
        }
    }

    init {
        exoPlayer.addListener(playerListener)
        val audioSessionId = exoPlayer.audioSessionId
        if (audioSessionId != 0 && audioSessionId != -1) {
            initAudioEffects(audioSessionId)
        }
    }

    @Synchronized
    fun initAudioEffects(audioSessionId: Int) {
        release()
        try {
            val eq = Equalizer(0, audioSessionId).apply { enabled = _state.value.isEnabled }
            equalizer = eq

            val bb = try {
                BassBoost(0, audioSessionId).apply {
                    enabled = _state.value.isEnabled
                    if (strengthSupported) {
                        setStrength(_state.value.bassBoostStrength)
                    }
                }
            } catch (e: Exception) { null }
            bassBoost = bb

            val virt = try {
                Virtualizer(0, audioSessionId).apply {
                    enabled = _state.value.isEnabled
                    if (strengthSupported) {
                        setStrength(_state.value.virtualizerStrength)
                    }
                }
            } catch (e: Exception) { null }
            virtualizer = virt

            val loud = try {
                LoudnessEnhancer(audioSessionId).apply {
                    enabled = _state.value.isEnabled
                    setTargetGain(_state.value.volumeGainMb)
                }
            } catch (e: Exception) { null }
            loudnessEnhancer = loud

            val bandCount = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minLevel = range[0]
            val maxLevel = range[1]

            val bandsList = (0 until bandCount).map { bandIdx ->
                val freq = eq.getCenterFreq(bandIdx.toShort()) / 1000
                val level = eq.getBandLevel(bandIdx.toShort())
                EqualizerBand(
                    index = bandIdx,
                    centerFreqHz = freq,
                    minLevelMb = minLevel,
                    maxLevelMb = maxLevel,
                    currentLevelMb = level
                )
            }

            val presetCount = eq.numberOfPresets.toInt()
            val presetNames = (0 until presetCount).map { eq.getPresetName(it.toShort()) } + "Personalizado"

            _state.value = _state.value.copy(
                presets = presetNames,
                bands = bandsList,
                isBassBoostSupported = bb?.strengthSupported ?: false,
                isVirtualizerSupported = virt?.strengthSupported ?: false,
                isLoudnessSupported = loud != null
            )
        } catch (e: Exception) {
            // Ignorar falhas em dispositivos sem suporte DSP estendido
        }
    }

    fun toggleEnabled(enabled: Boolean) {
        try {
            if (!enabled) {
                val eq = equalizer
                if (eq != null) {
                    val bandCount = eq.numberOfBands.toInt()
                    for (i in 0 until bandCount) {
                        eq.setBandLevel(i.toShort(), 0)
                    }
                }
                bassBoost?.setStrength(0)
                virtualizer?.setStrength(0)
                loudnessEnhancer?.setTargetGain(0)

                val currentSpeed = exoPlayer.playbackParameters.speed
                exoPlayer.playbackParameters = PlaybackParameters(currentSpeed, 1.0f)

                equalizer?.enabled = false
                bassBoost?.enabled = false
                virtualizer?.enabled = false
                loudnessEnhancer?.enabled = false
            } else {
                equalizer?.enabled = true
                bassBoost?.enabled = true
                virtualizer?.enabled = true
                loudnessEnhancer?.enabled = true

                val eq = equalizer
                val currentState = _state.value
                if (eq != null) {
                    currentState.bands.forEach { band ->
                        eq.setBandLevel(band.index.toShort(), band.currentLevelMb)
                    }
                }
                bassBoost?.setStrength(currentState.bassBoostStrength)
                virtualizer?.setStrength(currentState.virtualizerStrength)
                loudnessEnhancer?.setTargetGain(currentState.volumeGainMb)

                val currentSpeed = exoPlayer.playbackParameters.speed
                exoPlayer.playbackParameters = PlaybackParameters(currentSpeed, currentState.pitch)
            }
            _state.value = _state.value.copy(isEnabled = enabled)
        } catch (e: Exception) { }
    }

    fun resetToDefault() {
        try {
            val eq = equalizer
            if (eq != null && _state.value.isEnabled) {
                val bandCount = eq.numberOfBands.toInt()
                for (i in 0 until bandCount) {
                    eq.setBandLevel(i.toShort(), 0)
                }
            }
            if (_state.value.isEnabled) {
                bassBoost?.setStrength(0)
                virtualizer?.setStrength(0)
                loudnessEnhancer?.setTargetGain(0)
                val currentSpeed = exoPlayer.playbackParameters.speed
                exoPlayer.playbackParameters = PlaybackParameters(currentSpeed, 1.0f)
            }

            val updatedBands = _state.value.bands.map { it.copy(currentLevelMb = 0) }

            _state.value = _state.value.copy(
                currentPresetName = "Normal",
                bands = updatedBands,
                bassBoostStrength = 0,
                virtualizerStrength = 0,
                volumeGainMb = 0,
                pitch = 1.0f
            )
        } catch (e: Exception) { }
    }

    fun setBandLevel(bandIndex: Int, levelMb: Short) {
        try {
            if (_state.value.isEnabled) {
                equalizer?.setBandLevel(bandIndex.toShort(), levelMb)
            }
            val updatedBands = _state.value.bands.map {
                if (it.index == bandIndex) it.copy(currentLevelMb = levelMb) else it
            }
            _state.value = _state.value.copy(
                bands = updatedBands,
                currentPresetName = "Personalizado"
            )
        } catch (e: Exception) { }
    }

    fun setPreset(presetName: String) {
        try {
            val eq = equalizer ?: return
            val presetIndex = _state.value.presets.indexOf(presetName)
            if (presetIndex >= 0 && presetIndex < eq.numberOfPresets) {
                if (_state.value.isEnabled) {
                    eq.usePreset(presetIndex.toShort())
                }
                val updatedBands = _state.value.bands.map { band ->
                    band.copy(currentLevelMb = eq.getBandLevel(band.index.toShort()))
                }
                _state.value = _state.value.copy(
                    currentPresetName = presetName,
                    bands = updatedBands
                )
            }
        } catch (e: Exception) { }
    }

    fun setBassBoostStrength(strength: Short) {
        try {
            if (_state.value.isEnabled) {
                bassBoost?.setStrength(strength)
            }
            _state.value = _state.value.copy(bassBoostStrength = strength)
        } catch (e: Exception) { }
    }

    fun setVirtualizerStrength(strength: Short) {
        try {
            if (_state.value.isEnabled) {
                virtualizer?.setStrength(strength)
            }
            _state.value = _state.value.copy(virtualizerStrength = strength)
        } catch (e: Exception) { }
    }

    fun setVolumeGainMb(gainMb: Int) {
        try {
            if (_state.value.isEnabled) {
                loudnessEnhancer?.setTargetGain(gainMb)
            }
            _state.value = _state.value.copy(volumeGainMb = gainMb)
        } catch (e: Exception) { }
    }

    fun setPitch(pitch: Float) {
        try {
            if (_state.value.isEnabled) {
                val currentSpeed = exoPlayer.playbackParameters.speed
                exoPlayer.playbackParameters = PlaybackParameters(currentSpeed, pitch.coerceIn(0.5f, 2.0f))
            }
            _state.value = _state.value.copy(pitch = pitch)
        } catch (e: Exception) { }
    }

    fun release() {
        try {
            equalizer?.release()
            equalizer = null
            bassBoost?.release()
            bassBoost = null
            virtualizer?.release()
            virtualizer = null
            loudnessEnhancer?.release()
            loudnessEnhancer = null
        } catch (e: Exception) { }
    }
}
