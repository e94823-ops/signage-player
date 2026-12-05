package com.signage.player

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Opens the player when the stick finishes starting up, or after the app is updated.
 *
 * Fire OS 8 (Android 11 based) may block apps from opening themselves from the
 * background. If the player does not appear after a restart on a given stick,
 * install the free "Launch on Boot" app and point it at this app as a backup.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.i("SignagePlayer", "Received ${intent.action}; starting player")
        val launch = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        runCatching { context.startActivity(launch) }
            .onFailure { Log.w("SignagePlayer", "Could not start player at boot", it) }
    }
}
