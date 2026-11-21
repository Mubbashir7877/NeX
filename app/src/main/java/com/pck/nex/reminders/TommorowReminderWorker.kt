package com.pck.nex.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pck.nex.data.prefs.PrefsDataStore
import com.pck.nex.notifications.NotificationUtils
import com.pck.nex.widget.WidgetRefresher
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
        val today = LocalDate.now()
        val app = applicationContext as com.pck.nex.NeXApp
        val repo = app.dayRepo
        repo.materializeTemplateSchedules(today.plusWeeks(1))

        // Backstop widget refresh: this worker runs every 15 min no matter what
        // (WorkManager persists across reboots/Doze without needing exact-alarm
        // permission), so it catches any midnight rollover the AlarmManager alarm
        // or DATE_CHANGED broadcast missed.
        val lastShown = prefs.widgetLastShownDate.first()
        if (lastShown != today.toString()) {
            WidgetRefresher.refreshTodayWidget(applicationContext)
            prefs.setWidgetLastShownDate(today.toString())
        }

        val enabled = (prefs.reminderEnabled.first() == 1)
        if (!enabled) return Result.success()

        val minuteOfDay = prefs.reminderMinuteOfDay.first()
        val now = LocalDateTime.now()
        val minutesNow = now.hour * 60 + now.minute

        // Only run AFTER configured time
        if (minutesNow < minuteOfDay) return Result.success()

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
