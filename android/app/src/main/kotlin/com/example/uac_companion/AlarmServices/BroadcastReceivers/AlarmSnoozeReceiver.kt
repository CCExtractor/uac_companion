package com.ccextractor.uac_companion

import com.ccextractor.uac_companion.Utils.Preferences

import android.app.*
import android.content.*
import android.os.Build
import android.util.Log
import com.ccextractor.uac_companion.communication.WatchAlarmSender
import kotlin.math.abs

class AlarmSnoozeReceiver : BroadcastReceiver() {
    final val TAG = "AlarmSnoozeReceiver"
// Handles snooze action for alarms - reschedules alarm after configured snooze duration
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarmId", -1)
        // ... later in code:
        putExtra("alarmId", alarmId)  // Cleaner than intent.getIntExtra("alarmId", -1)
         val uniqueSyncId = intent.getStringExtra("uniqueSyncId") ?: ""
        val hour = intent.getIntExtra("hour", -1)
        val minute = intent.getIntExtra("minute", -1)
        // val isSnoozed = intent.getBooleanExtra("isSnoozed", false)       
        val fromPhone = intent.getBooleanExtra("fromPhone", false)

        if (!fromPhone) {
            WatchAlarmSender.sendActionToPhone(context, "snooze", uniqueSyncId)
        }

        Log.d(TAG, "Snoozing & uniqueSyncId: $uniqueSyncId for +5 minute...")

        // Stop current sound/vibration/notification
        AlarmServiceHolder.ringtone?.stop()
        AlarmServiceHolder.ringtone = null // added 
        AlarmServiceHolder.vibrator?.cancel()
        AlarmServiceHolder.vibrator = null // added
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID)

        // Reschedule the alarm 5 minute ahead
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // val triggerAtMillis = System.currentTimeMillis() + 300_000
        
        //Preferences.kt added and AlarmSnoozeReceiver updated.
        val snoozeMinutes = Preferences.getSnoozeDurationMinutes(context)
        val triggerAtMillis = System.currentTimeMillis() + snoozeMinutes * 60 * 1000


        val snoozeIntent = Intent(context, AlarmBroadcastReceiver::class.java).apply {
            putExtra("alarmId", intent.getIntExtra("alarmId", -1))  // Preserve original alarmId
            putExtra("uniqueSyncId", uniqueSyncId)
            putExtra("hour", hour)
            putExtra("minute", minute)
            putExtra("days", intent.getStringExtra("days") ?: "")  // ← ADD THIS (optional)
            putExtra("isSnoozed", true)
            action = "com.ccextractor.uac_companion.ALARM_TRIGGERED_$uniqueSyncId"
        }
        val snoozeRequestCode = abs(uniqueSyncId.hashCode()) + 1
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            // alarmId,
            snoozeRequestCode,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, snoozePendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, snoozePendingIntent)
        }

        Log.d(TAG, "→ Snoozed alarmId=$uniqueSyncId to $triggerAtMillis")
    }
}