package com.musicplayer.premium.core.media.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MusicPlaybackService : MediaSessionService() {

    @Inject lateinit var exoPlayer: ExoPlayer

    private var mediaSession: MediaSession? = null

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "aura_playback_channel_v2"
        const val NOTIFICATION_CHANNEL_NAME = "Aura Music Player Premium"
        const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        android.util.Log.e("PLAYER_CRASH_DEBUG_F1", "MusicPlaybackService.onCreate: Iniciado pela VM. Injetando ExoPlayer e estruturando.")
        super.onCreate()

        // 1. Criar o Canal de Notificação NATIVO do Android & Samsung One UI
        createNotificationChannel()

        // 2. Provedor de Notificação Media3 para Android 14/15/16 e Samsung NowBar
        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(NOTIFICATION_CHANNEL_ID)
            .build()

        setMediaNotificationProvider(notificationProvider)

        // 3. Atributos de Áudio de Mídia
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        exoPlayer.setAudioAttributes(audioAttributes, true)
        exoPlayer.setHandleAudioBecomingNoisy(true)

        android.util.Log.e("PLAYER_CRASH_DEBUG_F2", "MusicPlaybackService.onCreate: Procurando getLaunchIntentForPackage...")
        var sessionActivityIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (sessionActivityIntent == null) {
            android.util.Log.e("PLAYER_CRASH_DEBUG_F3", "MusicPlaybackService.onCreate: Intent de pacotes null, usando fallback de classe explícita.")
            sessionActivityIntent = Intent()
            sessionActivityIntent.setClassName(packageName, "com.musicplayer.premium.MainActivity")
        }
        sessionActivityIntent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP

        android.util.Log.e("PLAYER_CRASH_DEBUG_F4", "MusicPlaybackService.onCreate: Gerando PendingIntent. getActivity...")
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            sessionActivityIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        android.util.Log.e("PLAYER_CRASH_DEBUG_F5", "MusicPlaybackService.onCreate: Construindo MediaSession...")
        // 4. Criar a Sessão de Mídia Oficial reconhecida pelo Android 16 / One UI 8.5 NowBar
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(pendingIntent)
            .setCallback(object : MediaSession.Callback {})
            .build()
        android.util.Log.e("PLAYER_CRASH_DEBUG_F6", "MusicPlaybackService.onCreate: Sessão finalizada com sucesso, Service de pé.")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controles de áudio e Notificação do Aura Music Player"
                setShowBadge(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }
}
