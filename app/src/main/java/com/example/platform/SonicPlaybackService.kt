package com.example.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.Icon
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.graphics.createBitmap
import com.example.MainActivity
import com.example.util.YouTubeUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL

sealed class PlaybackNotificationAction {
    data object PREVIOUS : PlaybackNotificationAction()
    data object TOGGLE_PLAY_PAUSE : PlaybackNotificationAction()
    data object NEXT : PlaybackNotificationAction()
    data object STOP : PlaybackNotificationAction()
    data class SEEK_TO(val positionSeconds: Int) : PlaybackNotificationAction()
}

object SonicPlaybackControlBus {
    private val _actions = MutableSharedFlow<PlaybackNotificationAction>(extraBufferCapacity = 12)
    val actions: SharedFlow<PlaybackNotificationAction> = _actions.asSharedFlow()

    fun dispatch(action: PlaybackNotificationAction) {
        _actions.tryEmit(action)
    }
}

/**
 * Foreground Media Playback Service with real MediaSession + MediaStyle lock-screen popup,
 * AudioFocus hold, Low-Latency Wi-Fi lock, and Partial WakeLock for zero screen-off audio lag.
 */
class SonicPlaybackService : Service() {

    companion object {
        const val CHANNEL_ID = "sonic_home_playback_channel"
        const val NOTIFICATION_ID = 4109

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_ARTIST = "extra_artist"
        const val EXTRA_ALBUM = "extra_album"
        const val EXTRA_IS_PLAYING = "extra_is_playing"
        const val EXTRA_ELAPSED_SEC = "extra_elapsed_sec"
        const val EXTRA_TOTAL_SEC = "extra_total_sec"
        const val EXTRA_THUMBNAIL_URL = "extra_thumbnail_url"

        private const val ACTION_UPDATE = "com.example.action.UPDATE_PLAYBACK"
        private const val ACTION_PREV = "com.example.action.PREV_TRACK"
        private const val ACTION_TOGGLE = "com.example.action.TOGGLE_PLAY"
        private const val ACTION_NEXT = "com.example.action.NEXT_TRACK"
        private const val ACTION_STOP = "com.example.action.STOP_SERVICE"

        fun syncState(
            context: Context,
            shouldRun: Boolean,
            title: String,
            artist: String,
            album: String = "AURASONIC",
            isPlaying: Boolean,
            elapsedSeconds: Int = 0,
            totalSeconds: Int = 0,
            thumbnailUrl: String? = null
        ) {
            if (!shouldRun) {
                runCatching {
                    context.stopService(Intent(context, SonicPlaybackService::class.java))
                }
                return
            }

            val intent = Intent(context, SonicPlaybackService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_ARTIST, artist)
                putExtra(EXTRA_ALBUM, album)
                putExtra(EXTRA_IS_PLAYING, isPlaying)
                putExtra(EXTRA_ELAPSED_SEC, elapsedSeconds)
                putExtra(EXTRA_TOTAL_SEC, totalSeconds)
                putExtra(EXTRA_THUMBNAIL_URL, thumbnailUrl.orEmpty())
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var mediaSession: MediaSession? = null

    private var lastTitle: String = "AURASONIC Music"
    private var lastArtist: String = "Home Theatre Audio"
    private var lastAlbum: String = "AURASONIC"
    private var lastIsPlaying: Boolean = true
    private var lastElapsedSec: Int = 0
    private var lastTotalSec: Int = 0
    private var lastThumbUrl: String = ""
    private var cachedThumbUrl: String = ""
    private var cachedArtwork: Bitmap? = null
    private var artworkFetchJob: Job? = null
    private var fallbackArtwork: Bitmap? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
        initMediaSession()
        acquireLocks()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PREV -> {
                SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.PREVIOUS)
                return START_STICKY
            }
            ACTION_TOGGLE -> {
                SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.TOGGLE_PLAY_PAUSE)
                return START_STICKY
            }
            ACTION_NEXT -> {
                SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.NEXT)
                return START_STICKY
            }
            ACTION_STOP -> {
                SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.STOP)
                stopSelfSafely()
                return START_NOT_STICKY
            }
        }

        lastTitle = intent?.getStringExtra(EXTRA_TITLE)?.takeIf { it.isNotBlank() } ?: "AURASONIC Music"
        lastArtist = intent?.getStringExtra(EXTRA_ARTIST)?.takeIf { it.isNotBlank() } ?: "Home Theatre Audio"
        lastAlbum = intent?.getStringExtra(EXTRA_ALBUM)?.takeIf { it.isNotBlank() } ?: "AURASONIC"
        lastIsPlaying = intent?.getBooleanExtra(EXTRA_IS_PLAYING, true) ?: true
        lastElapsedSec = (intent?.getIntExtra(EXTRA_ELAPSED_SEC, 0) ?: 0).coerceAtLeast(0)
        lastTotalSec = (intent?.getIntExtra(EXTRA_TOTAL_SEC, 0) ?: 0).coerceAtLeast(0)
        val thumbUrl = intent?.getStringExtra(EXTRA_THUMBNAIL_URL).orEmpty()

        refreshWakeLock()

        if (thumbUrl != lastThumbUrl) {
            lastThumbUrl = thumbUrl
            if (thumbUrl.isNotBlank() && thumbUrl != cachedThumbUrl) {
                fetchArtworkAsync(thumbUrl)
            } else if (thumbUrl.isBlank()) {
                cachedThumbUrl = ""
                cachedArtwork = null
            }
        }

        updateMediaSessionState()
        publishForegroundNotification()

        return START_STICKY
    }

    private fun initMediaSession() {
        runCatching {
            val openAppIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val sessionPi = PendingIntent.getActivity(
                this,
                200,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            mediaSession = MediaSession(this, "SonicHomeMediaSession").apply {
                setSessionActivity(sessionPi)
                setCallback(object : MediaSession.Callback() {
                    override fun onPlay() {
                        if (!lastIsPlaying) {
                            SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.TOGGLE_PLAY_PAUSE)
                        }
                    }

                    override fun onPause() {
                        if (lastIsPlaying) {
                            SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.TOGGLE_PLAY_PAUSE)
                        }
                    }

                    override fun onSkipToNext() {
                        SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.NEXT)
                    }

                    override fun onSkipToPrevious() {
                        SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.PREVIOUS)
                    }

                    override fun onSeekTo(pos: Long) {
                        val sec = (pos / 1000L).toInt().coerceAtLeast(0)
                        SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.SEEK_TO(sec))
                    }

                    override fun onStop() {
                        SonicPlaybackControlBus.dispatch(PlaybackNotificationAction.STOP)
                        stopSelfSafely()
                    }
                })
                isActive = true
            }
        }
    }

    private fun updateMediaSessionState() {
        val session = mediaSession ?: return
        val artBitmap = cachedArtwork ?: getOrCreateFallbackArtwork()

        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, lastTitle)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, lastArtist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, lastAlbum)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, lastTotalSec.coerceAtLeast(0) * 1000L)
            .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artBitmap)
            .build()
        session.setMetadata(metadata)

        val pbState = if (lastIsPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        val speed = if (lastIsPlaying) 1.0f else 0.0f
        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_STOP

        val playbackState = PlaybackState.Builder()
            .setActions(actions)
            .setState(pbState, lastElapsedSec * 1000L, speed, SystemClock.elapsedRealtime())
            .build()
        session.setPlaybackState(playbackState)
    }

    private fun fetchArtworkAsync(urlStr: String) {
        artworkFetchJob?.cancel()
        artworkFetchJob = serviceScope.launch(Dispatchers.IO) {
            val candidates = YouTubeUtils.thumbnailCandidateUrls(
                videoId = YouTubeUtils.extractVideoId(urlStr),
                preferredUrl = urlStr
            ).ifEmpty { listOf(urlStr) }

            var loadedBmp: Bitmap? = null
            for (candidate in candidates) {
                loadedBmp = runCatching {
                    val conn = (URL(candidate).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5000
                        readTimeout = 5000
                        doInput = true
                    }
                    try {
                        conn.connect()
                        if (conn.responseCode in 200..299) {
                            conn.inputStream.use { stream ->
                                BitmapFactory.decodeStream(stream)
                            }
                        } else {
                            null
                        }
                    } finally {
                        conn.disconnect()
                    }
                }.getOrNull()
                if (loadedBmp != null) break
            }

            if (loadedBmp != null) {
                launch(Dispatchers.Main) {
                    cachedThumbUrl = urlStr
                    cachedArtwork = loadedBmp
                    updateMediaSessionState()
                    publishForegroundNotification()
                }
            }
        }
    }

    private fun getOrCreateFallbackArtwork(): Bitmap {
        fallbackArtwork?.let { return it }
        val size = 256
        val bmp = createBitmap(size, size)
        val canvas = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                intArrayOf(0xFF060B18.toInt(), 0xFF1E1B4B.toInt(), 0xFF0F2942.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = 0xFF00E5FF.toInt()
        }
        canvas.drawCircle(size / 2f, size / 2f, 76f, ringPaint)
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0xFFA855F7.toInt()
        }
        canvas.drawCircle(size / 2f, size / 2f, 26f, innerPaint)
        fallbackArtwork = bmp
        return bmp
    }

    private fun publishForegroundNotification() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun acquireLocks() {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SonicHome:PlaybackWakeLock").apply {
                setReferenceCounted(false)
                acquire(3 * 60 * 60 * 1000L) // up to 3 hours continuously
            }
        }
        runCatching {
            val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val lockMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                WifiManager.WIFI_MODE_FULL_LOW_LATENCY
            } else {
                @Suppress("DEPRECATION")
                WifiManager.WIFI_MODE_FULL_HIGH_PERF
            }
            wifiLock = wm.createWifiLock(lockMode, "SonicHome:LowLatencyWifiLock").apply {
                setReferenceCounted(false)
                acquire()
            }
        }
    }

    private fun refreshWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(3 * 60 * 60 * 1000L)
            }
        }
    }

    private fun releaseLocks() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        runCatching {
            if (wifiLock?.isHeld == true) wifiLock?.release()
        }
        wakeLock = null
        wifiLock = null
    }

    private fun stopSelfSafely() {
        releaseLocks()
        mediaSession?.isActive = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        artworkFetchJob?.cancel()
        serviceScope.cancel()
        releaseLocks()
        runCatching {
            mediaSession?.isActive = false
            mediaSession?.release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "AURASONIC Media Controls",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Lock-screen music controls and lag-free screen-off audio playback"
                    setShowBadge(false)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            this,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPi = serviceActionPendingIntent(101, ACTION_PREV)
        val togglePi = serviceActionPendingIntent(102, ACTION_TOGGLE)
        val nextPi = serviceActionPendingIntent(103, ACTION_NEXT)
        val stopPi = serviceActionPendingIntent(104, ACTION_STOP)

        val artBitmap = cachedArtwork ?: getOrCreateFallbackArtwork()

        @Suppress("DEPRECATION")
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            Notification.Builder(this)
        }

        val prevAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_media_previous),
            "Previous",
            prevPi
        ).build()

        val playPauseAction = Notification.Action.Builder(
            Icon.createWithResource(
                this,
                if (lastIsPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
            ),
            if (lastIsPlaying) "Pause" else "Play",
            togglePi
        ).build()

        val nextAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_media_next),
            "Next",
            nextPi
        ).build()

        val stopAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
            "Stop",
            stopPi
        ).build()

        val mediaStyle = Notification.MediaStyle()
            .setShowActionsInCompactView(0, 1, 2)
        mediaSession?.let { mediaStyle.setMediaSession(it.sessionToken) }

        return builder
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setLargeIcon(artBitmap)
            .setContentTitle(lastTitle)
            .setContentText(lastArtist)
            .setSubText(lastAlbum)
            .setContentIntent(contentPi)
            .setOngoing(lastIsPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .addAction(stopAction)
            .setStyle(mediaStyle)
            .build()
    }

    private fun serviceActionPendingIntent(requestCode: Int, action: String): PendingIntent {
        val intent = Intent(this, SonicPlaybackService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
