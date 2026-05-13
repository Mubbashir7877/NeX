package com.pck.nex.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pck.nex.data.prefs.PrefsDataStore
import com.pck.nex.notifications.NotificationUtils
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime

class TomorrowReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val UNIQUE_NAME = "nex_tomorrow_reminder_worker"
        private const val NOTIF_ID = 900001
    }

    override suspend fun doWork(): Result {
        val prefs = PrefsDataStore(applicationContext)
        val enabled = (prefs.reminderEnabled.first() == 1)
        if (!enabled) return Result.success()

        val minuteOfDay = prefs.reminderMinuteOfDay.first()
        val now = LocalDateTime.now()
        val minutesNow = now.hour * 60 + now.minute

        // Only run AFTER configured time
        if (minutesNow < minuteOfDay) return Result.success()

        val app = applicationContext as com.pck.nex.NeXApp
        val repo = app.dayRepo

        val today = LocalDate.now()

        repo.autoArchiveOldDays(today)

        val tasks = repo.uncheckedTasksForToday(today)

        if (tasks.isNotEmpty()) {
            NotificationUtils.notifyReminder(
                applicationContext,
                900002,
                "Finish your tasks",
                "Try to finish your tasks."
            )
        }

        return Result.success()
    }
}
