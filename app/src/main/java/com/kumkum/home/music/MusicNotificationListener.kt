package com.kumkum.home.music

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import com.kumkum.home.data.PreferencesStore
import com.kumkum.home.model.MusicSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Event-driven NotificationListenerService using MediaSessionManager strictly to detect
 * PlaybackState.STATE_PLAYING. Does NOT read, store, or transmit any notification text.
 * Zero polling, zero wake locks.
 */
class MusicNotificationListener : NotificationListenerService() {
    private lateinit var preferencesStore: PreferencesStore
    private var sessionManager: MediaSessionManager? = null
    private val trackedControllers = LinkedHashMap<MediaController, MediaController.Callback>()
    private val playingPackages = LinkedHashMap<String, String>() // sessionTokenKey -> packageName

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        syncControllers(controllers.orEmpty())
    }

    override fun onCreate() {
        super.onCreate()
        preferencesStore = PreferencesStore(applicationContext)
        sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        val manager = sessionManager ?: return
        val component = ComponentName(this, MusicNotificationListener::class.java)
        try {
            manager.addOnActiveSessionsChangedListener(sessionsListener, component)
            syncControllers(manager.getActiveSessions(component))
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    override fun onListenerDisconnected() {
        clearControllersAndFlush()
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) {
            // Safe guard
        }
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        clearControllersAndFlush()
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) {
            // Safe guard
        }
        super.onDestroy()
    }

    // Intentionally empty: Kumkum Home never reads notification content.
    override fun onNotificationPosted(sbn: StatusBarNotification?) = Unit
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = Unit

    private fun syncControllers(activeControllers: List<MediaController>) {
        // Unregister callbacks from controllers that disappeared
        val currentSet = activeControllers.toSet()
        val removed = trackedControllers.keys.filter { it !in currentSet }
        for (controller in removed) {
            trackedControllers.remove(controller)?.let { cb ->
                try {
                    controller.unregisterCallback(cb)
                } catch (_: Exception) {
                    // Already gone
                }
            }
            playingPackages.remove(tokenKey(controller))
        }

        // Register callbacks for newly discovered controllers
        for (controller in activeControllers) {
            val pkg = controller.packageName ?: continue
            if (pkg == packageName) continue
            if (controller !in trackedControllers) {
                val callback = object : MediaController.Callback() {
                    override fun onPlaybackStateChanged(state: PlaybackState?) {
                        updateSessionState(controller, state)
                    }

                    override fun onSessionDestroyed() {
                        playingPackages.remove(tokenKey(controller))
                        trackedControllers.remove(controller)
                        flushCurrentPlaybackState()
                    }
                }
                try {
                    controller.registerCallback(callback)
                    trackedControllers[controller] = callback
                } catch (_: Exception) {
                    continue
                }
            }
            val key = tokenKey(controller)
            if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
                playingPackages[key] = pkg
            } else {
                playingPackages.remove(key)
            }
        }

        flushCurrentPlaybackState()
    }

    private fun updateSessionState(controller: MediaController, state: PlaybackState?) {
        val pkg = controller.packageName ?: return
        val key = tokenKey(controller)
        if (state?.state == PlaybackState.STATE_PLAYING) {
            playingPackages[key] = pkg
        } else {
            playingPackages.remove(key)
        }
        flushCurrentPlaybackState()
    }

    private fun clearControllersAndFlush() {
        trackedControllers.forEach { (controller, cb) ->
            try {
                controller.unregisterCallback(cb)
            } catch (_: Exception) {
                // Safe guard
            }
        }
        trackedControllers.clear()
        playingPackages.clear()
        flushCurrentPlaybackState()
    }

    private fun flushCurrentPlaybackState() {
        val activePkg = playingPackages.values.lastOrNull()
        val nextSource: MusicSource? = activePkg?.let { MusicMinutesLogic.sourceForPackage(it) }
        val now = System.currentTimeMillis()
        flushScope.launch {
            preferencesStore.updateMusicData { existing ->
                MusicMinutesLogic.flushActiveSegment(
                    data = existing,
                    nowMillis = now,
                    nextActiveSource = nextSource
                )
            }
        }
    }

    private fun tokenKey(controller: MediaController): String {
        return "${controller.packageName}:${System.identityHashCode(controller.sessionToken)}"
    }

    companion object {
        private val flushScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        fun isNotificationAccessGranted(context: Context): Boolean {
            return try {
                NotificationManagerCompat.getEnabledListenerPackages(context)
                    .contains(context.packageName)
            } catch (_: Exception) {
                false
            }
        }

        fun openNotificationAccessSettings(context: Context): Boolean {
            val intents = listOf(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
                Intent(Settings.ACTION_SETTINGS)
            )
            for (intent in intents) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(intent)
                    return true
                } catch (_: ActivityNotFoundException) {
                    // Try fallback
                } catch (_: SecurityException) {
                    // Try fallback
                }
            }
            return false
        }
    }
}
