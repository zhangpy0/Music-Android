package top.zhangpy.music.player

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.ForwardingPlayer
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.OkHttpClient
import javax.inject.Inject
import top.zhangpy.music.MainActivity

/**
 * Foreground service for music playback using Media3
 * Encapsulates ExoPlayer and MediaSession
 */
@AndroidEntryPoint
class MusicPlayerService : MediaSessionService() {

    @Inject
    lateinit var okHttpClient: OkHttpClient

    @Inject
    lateinit var simpleCache: Cache

    private var mediaSession: MediaSession? = null
    private var player: Player? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        
        // 1. Initialize ExoPlayer
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()
        
        // Create Data Source Factory using the injected OkHttpClient and Cache
        val okHttpDataSourceFactory = OkHttpDataSource.Factory(okHttpClient)
        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(simpleCache)
            .setUpstreamDataSourceFactory(okHttpDataSourceFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val mediaSourceFactory = DefaultMediaSourceFactory(this)
            .setDataSourceFactory(cacheDataSourceFactory)

        val exoPlayer = ExoPlayer.Builder(this)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttributes, true) // Handle audio focus
            .setHandleAudioBecomingNoisy(true) // Handle headphone disconnect
            .build()
            
        // Wrap ExoPlayer with ForwardingPlayer to override behavior
        player = object : ForwardingPlayer(exoPlayer) {
            override fun seekToPrevious() {
                seekToPreviousMediaItem()
            }
        }

        // 2. Initialize MediaSession
        val sessionActivityPendingIntent = packageManager?.getLaunchIntentForPackage(packageName)?.let { sessionIntent ->
            PendingIntent.getActivity(
                this,
                0,
                sessionIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        mediaSession = MediaSession.Builder(this, player!!)
            .setSessionActivity(sessionActivityPendingIntent!!)
            .setCallback(MediaSessionCallback())
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        player = null
        super.onDestroy()
    }

    /**
     * Custom Callback to handle specific session commands if needed.
     * Most standard commands (play, pause, seek) are handled automatically by ExoPlayer connector.
     */
    private inner class MediaSessionCallback : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            return super.onConnect(session, controller)
        }
        
        // Add custom command handling here if needed (e.g. specialized queue manipulation)
    }

    // Explicitly add items to the player directly. 
    // The Controller can also do this, but sometimes the Service does it based on internal logic.
    @OptIn(UnstableApi::class) 
    fun setPlaylist(mediaItems: List<MediaItem>, initialIndex: Int = 0, initialPositionMs: Long = 0) {
        player?.let {
            it.setMediaItems(mediaItems, initialIndex, initialPositionMs)
            it.prepare()
            it.play()
        }
    }
}
