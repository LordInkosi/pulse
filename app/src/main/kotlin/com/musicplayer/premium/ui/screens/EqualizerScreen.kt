package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.EqualizerViewModel
import kotlin.math.roundToInt

@Composable
fun EqualizerScreen(
    onBackClick: () -> Unit = {},
    viewModel: EqualizerViewModel = hiltViewModel()
) {
    val eqState by viewModel.equalizerState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabeçalho
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceCharcoal)
                        .border(0.5.dp, GoldMuted, CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Gold)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Equalizador Pro",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "Processamento Digital DSP & Efeitos",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.resetToDefault() },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SurfaceCharcoal)
                        .border(0.5.dp, GoldMuted, CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Restaurar Padrão", tint = Gold, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Switch Mestre ON/OFF
                Switch(
                    checked = eqState.isEnabled,
                    onCheckedChange = { viewModel.toggleEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = Gold,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = SurfaceCharcoal
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Presets Chips Carousel + Botão Restaurar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PRESETS PREDEFINIDOS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Gold,
                letterSpacing = 1.5.sp
            )

            Text(
                text = "Restaurar Padrão",
                fontSize = 11.sp,
                color = Gold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { viewModel.resetToDefault() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(eqState.presets) { presetName ->
                val isSelected = eqState.currentPresetName == presetName
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setPreset(presetName) },
                    label = { Text(presetName, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = Color.Black,
                        containerColor = SurfaceCharcoal,
                        labelColor = TextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = GoldMuted,
                        selectedBorderColor = Gold
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sliders das Frequências (Bandas DSP)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(0.5.dp, GoldMuted, RoundedCornerShape(24.dp)),
            color = CardBackground
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bandas de Frequência", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
                    }
                    Text(if (eqState.isEnabled) "ATIVADO" else "DESATIVADO", fontSize = 10.sp, color = if (eqState.isEnabled) Gold else TextMuted, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (eqState.bands.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Inicie a reprodução de uma faixa para ativar o equalizador DSP.", color = TextSecondary, fontSize = 13.sp)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        eqState.bands.forEach { band ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                val dbValue = (band.currentLevelMb / 100f).roundToInt()
                                Text(
                                    text = if (dbValue > 0) "+$dbValue" else "$dbValue",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (dbValue != 0) Gold else TextSecondary
                                )

                                Slider(
                                    value = band.currentLevelMb.toFloat(),
                                    onValueChange = { newValue ->
                                        viewModel.setBandLevel(band.index, newValue.toInt().toShort())
                                    },
                                    valueRange = band.minLevelMb.toFloat()..band.maxLevelMb.toFloat(),
                                    enabled = eqState.isEnabled,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Gold,
                                        activeTrackColor = Gold,
                                        inactiveTrackColor = SurfaceCharcoal
                                    ),
                                    modifier = Modifier.weight(1f)
                                )

                                val label = if (band.centerFreqHz >= 1000) "${band.centerFreqHz / 1000}k" else "${band.centerFreqHz}"
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Controles de Efeitos Adicionais (Graves, Agudos/Surround, Pre-Amp, Tom)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Bass Boost
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp)),
                color = CardBackground
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ganho de Graves (Bass Boost)", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        }
                        val percent = ((eqState.bassBoostStrength.toFloat() / 1000f) * 100).roundToInt()
                        Text("$percent%", fontSize = 12.sp, color = Gold, fontWeight = FontWeight.Bold)
                    }

                    Slider(
                        value = eqState.bassBoostStrength.toFloat(),
                        onValueChange = { viewModel.setBassBoost(it.toInt().toShort()) },
                        valueRange = 0f..1000f,
                        enabled = eqState.isEnabled && eqState.isBassBoostSupported,
                        colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold, inactiveTrackColor = SurfaceCharcoal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 2. Agudos & Surround 3D (Virtualizer)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp)),
                color = CardBackground
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SurroundSound, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Realce de Agudos & Espacialização 3D", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        }
                        val percent = ((eqState.virtualizerStrength.toFloat() / 1000f) * 100).roundToInt()
                        Text("$percent%", fontSize = 12.sp, color = Gold, fontWeight = FontWeight.Bold)
                    }

                    Slider(
                        value = eqState.virtualizerStrength.toFloat(),
                        onValueChange = { viewModel.setVirtualizer(it.toInt().toShort()) },
                        valueRange = 0f..1000f,
                        enabled = eqState.isEnabled && eqState.isVirtualizerSupported,
                        colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold, inactiveTrackColor = SurfaceCharcoal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. Pre-Amp Gain / Volume Boost
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp)),
                color = CardBackground
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ganho Pre-Amp / Amplificador Limite", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        }
                        val gainDb = (eqState.volumeGainMb / 100f).roundToInt()
                        Text("+$gainDb dB", fontSize = 12.sp, color = Gold, fontWeight = FontWeight.Bold)
                    }

                    Slider(
                        value = eqState.volumeGainMb.toFloat(),
                        onValueChange = { viewModel.setVolumeGain(it.toInt()) },
                        valueRange = 0f..2000f,
                        enabled = eqState.isEnabled && eqState.isLoudnessSupported,
                        colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold, inactiveTrackColor = SurfaceCharcoal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 4. Tom da Música (Pitch Shift)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp)),
                color = CardBackground
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tom / Afinação da Música (Pitch)", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        }
                        val pitchText = String.format("%.2fx", eqState.pitch)
                        Text(pitchText, fontSize = 12.sp, color = Gold, fontWeight = FontWeight.Bold)
                    }

                    Slider(
                        value = eqState.pitch,
                        onValueChange = { viewModel.setPitch(it) },
                        valueRange = 0.5f..1.5f,
                        enabled = eqState.isEnabled,
                        colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold, inactiveTrackColor = SurfaceCharcoal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}
