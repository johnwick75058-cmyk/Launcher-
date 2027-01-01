package com.kumkum.home.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kumkum.home.data.PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Re-registers pending one-shot Important Day alarms after device reboot or clock change.
 */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val days = PreferencesStore(context).getImportantDaysOnce()
                ReminderScheduler.syncAllAlarms(context, days)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
