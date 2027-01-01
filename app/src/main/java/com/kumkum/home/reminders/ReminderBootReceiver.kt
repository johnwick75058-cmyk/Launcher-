package com.kumkum.home.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kumkum.home.data.PreferencesStore
import com.kumkum.home.study.StudyAlarmScheduler
import com.kumkum.home.study.StudyTimerLogic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Re-registers pending one-shot Important Day and Study Timer alarms after reboot or time changes.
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
                val store = PreferencesStore(context)
                val days = store.getImportantDaysOnce()
                ReminderScheduler.syncAllAlarms(context, days)

                val now = System.currentTimeMillis()
                store.updateStudyData { current ->
                    val (checked, _) = StudyTimerLogic.completeIfExpired(current, now)
                    checked.activeEndsAtMillis?.let { endAt ->
                        if (endAt > now) {
                            StudyAlarmScheduler.scheduleCompletion(context, endAt)
                        }
                    }
                    checked
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
