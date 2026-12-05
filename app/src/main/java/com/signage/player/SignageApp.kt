package com.signage.player

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log
import kotlin.system.exitProcess

/**
 * Restarts the player a few seconds after the app crashes, so a screen does not
 * sit on the Fire TV home screen until someone notices.
 *
 * To avoid an endless crash-restart loop, it stops restarting after
 * [MAX_RESTARTS] crashes within [WINDOW_MS]. The count starts again once that
 * window has passed, so a one-off crash days later is still recovered.
 */
class SignageApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            Log.e(TAG, "App crashed", error)
            runCatching { scheduleRestartIfAllowed() }
            if (previous != null) previous.uncaughtException(thread, error) else exitProcess(2)
        }
    }

    private fun scheduleRestartIfAllowed() {
        val sp = getSharedPreferences("crash", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val windowStart = sp.getLong(KEY_WINDOW_START, 0L)
        val count = if (now - windowStart > WINDOW_MS) 0 else sp.getInt(KEY_COUNT, 0)
        val newWindowStart = if (count == 0) now else windowStart
        sp.edit()
            .putLong(KEY_WINDOW_START, newWindowStart)
            .putInt(KEY_COUNT, count + 1)
            .commit() // commit, not apply: the process is about to die

        if (count + 1 > MAX_RESTARTS) {
            Log.e(TAG, "Crashed ${count + 1} times in a short time; not restarting")
            return
        }

        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        var flags = PendingIntent.FLAG_CANCEL_CURRENT
        if (Build.VERSION.SDK_INT >= 23) flags = flags or PendingIntent.FLAG_IMMUTABLE
        val pending = PendingIntent.getActivity(this, 0, intent, flags)
        val alarms = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.set(
            AlarmManager.ELAPSED_REALTIME,
            SystemClock.elapsedRealtime() + RESTART_DELAY_MS,
            pending
        )
        Log.i(TAG, "Restart scheduled")
    }

    companion object {
        private const val TAG = "SignagePlayer"
        private const val KEY_WINDOW_START = "window_start"
        private const val KEY_COUNT = "count"
        private const val MAX_RESTARTS = 3
        private const val WINDOW_MS = 10 * 60_000L
        private const val RESTART_DELAY_MS = 3_000L
    }
}
