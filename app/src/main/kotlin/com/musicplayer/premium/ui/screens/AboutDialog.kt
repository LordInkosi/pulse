package com.musicplayer.premium.ui.screens

import android.content.pm.PackageInfo
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.musicplayer.premium.BuildConfig
import com.musicplayer.premium.core.ui.theme.*

@Composable
fun AboutInstitutionDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = PulseShapes.ExtraLargeRounded,
            color = PulseTheme.colors.background,
            contentColor = PulseTheme.colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(PulseSpacing.M)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pulse+",
                        style = PulseTypography.headlineMedium.copy(color = PulseTheme.colors.primaryAccent)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fechar")
                    }
                }
                
                Spacer(modifier = Modifier.height(PulseSpacing.M))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = PulseSpacing.XXL)
                ) {
                    AboutSection("Versão", "Pulse+ v2.5 Release A (Build ${BuildConfig.VERSION_CODE})")
                    
                    Spacer(modifier = Modifier.height(PulseSpacing.L))
                    
                    AboutSection(
                        "Arquitetura",
                        "• Clean Architecture\n• MVVM\n• Hilt (DI)\n• Room Database\n• Media3 (ExoPlayer)\n• Kotlin Co-routines & Flows\n• Jetpack Compose"
                    )
                    
                    Spacer(modifier = Modifier.height(PulseSpacing.L))
                    
                    AboutSection(
                        "Módulos do Sistema",
                        "• core:data\n• core:media\n• core:audio\n• core:ui\n• feature:library\n• feature:player\n• feature:playlist\n• feature:search\n• feature:backup"
                    )
                    
                    Spacer(modifier = Modifier.height(PulseSpacing.L))
                    
                    AboutSection(
                        "Recursos Principais",
                        "✓ Reprodução em Background Resiliente\n✓ Suporte ReplayGain Automático\n✓ Equalizador com Bandas Customizadas\n✓ Backup Criptografado\n✓ Scanner Inteligente de Arquivos\n✓ Design System Pulse 2.0\n✓ Temas Dinâmicos\n✓ Hub de Playlists"
                    )
                    
                    Spacer(modifier = Modifier.height(PulseSpacing.L))
                    
                    AboutSection(
                        "Informações do Banco & Sistema",
                        "Versão do Room: 3\nScanner: Otimizado (I/O transferido p/ IO Thread)"
                    )

                    Spacer(modifier = Modifier.height(PulseSpacing.L))

                    AboutSection(
                        "Créditos & Links",
                        "Licenças Open Source: Libs Apache 2.0, Media3, Coil, Dagger-Hilt.\n\nCopyright © 2026 Pulse+ Team. Todos os direitos reservados."
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutSection(title: String, content: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = PulseTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = PulseTheme.colors.textSecondary,
            modifier = Modifier.padding(bottom = PulseSpacing.S)
        )
        Text(
            text = content,
            style = PulseTypography.bodyMedium,
            color = PulseTheme.colors.textPrimary,
            lineHeight = 22.sp
        )
    }
}
