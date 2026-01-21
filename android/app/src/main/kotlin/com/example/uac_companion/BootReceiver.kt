package com.ccextractor.uac_companion

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "BOOT_COMPLETED received")

            val restoreIntent = Intent(context, MainActivity::class.java).apply {
                action = "RESTORE_ALARMS_AFTER_BOOT"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(restoreIntent)
        }
    }
}
