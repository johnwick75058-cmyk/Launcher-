package com.kumkum.home.vansh

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.kumkum.home.data.PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Activated automatically when google-services.json is added to the project root.
 * Processes only verified FCM data messages from Vansh's account.
 */
class VanshMessagingService : FirebaseMessagingService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val data = remoteMessage.data
        if (data.isEmpty()) return

        serviceScope.launch {
            val store = PreferencesStore(applicationContext)
            val allowedSender = store.getVanshSenderAccountOnce()
            val message = VanshMessageProcessor.parseAndValidate(
                data = data,
                allowedSenderAccount = allowedSender,
                nowMillis = System.currentTimeMillis()
            ) ?: return@launch

            store.saveVanshMessage(message)
            VanshMessageProcessor.postPrivacyNotification(applicationContext)
        }
    }
}
