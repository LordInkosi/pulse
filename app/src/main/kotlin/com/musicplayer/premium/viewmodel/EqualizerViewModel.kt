package com.musicplayer.premium.viewmodel

import androidx.lifecycle.ViewModel
import com.musicplayer.premium.core.media.equalizer.EqualizerEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EqualizerViewModel @Inject constructor(
    private val equalizerEngine: EqualizerEngine
) : ViewModel() {

    val equalizerState = equalizerEngine.state

    fun toggleEnabled(enabled: Boolean) {
        equalizerEngine.toggleEnabled(enabled)
    }

    fun resetToDefault() {
        equalizerEngine.resetToDefault()
    }

    fun setBandLevel(bandIndex: Int, levelMb: Short) {
        equalizerEngine.setBandLevel(bandIndex, levelMb)
    }

    fun setPreset(presetName: String) {
        equalizerEngine.setPreset(presetName)
    }

    fun setBassBoost(strength: Short) {
        equalizerEngine.setBassBoostStrength(strength)
    }

    fun setVirtualizer(strength: Short) {
        equalizerEngine.setVirtualizerStrength(strength)
    }

    fun setVolumeGain(gainMb: Int) {
        equalizerEngine.setVolumeGainMb(gainMb)
    }

    fun setPitch(pitch: Float) {
        equalizerEngine.setPitch(pitch)
    }
}
