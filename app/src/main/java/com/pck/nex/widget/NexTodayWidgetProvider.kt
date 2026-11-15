package com.pck.nex.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.pck.nex.MainActivity
import com.pck.nex.NeXApp
import com.pck.nex.R
import com.pck.nex.graphics.PatternType
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.UUID

class NeXTodayWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        scheduleMidnightAlarm(context)
    }

    override fun onDisabled(context: Context) {
        cancelMidnightAlarm(context)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateOne(context, appWidgetManager, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_WIDGET_TASK -> {
                val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: return
                when (intent.getStringExtra(EXTRA_ACTION)) {
                    ACTION_VALUE_TOGGLE -> handleToggle(context, taskId)
                    ACTION_VALUE_SHIFT_UP -> handleShift(context, taskId, -1)
                    ACTION_VALUE_SHIFT_DOWN -> handleShift(context, taskId, 1)
                }
                refreshAll(context)
            }

            ACTION_REFRESH_BACKGROUND -> {
                val today = LocalDate.now()
                val newSeed = System.currentTimeMillis()
                val newType = (newSeed % PatternType.entries.size).toInt()
                val app = context.applicationContext as NeXApp
                runBlocking { app.dayRepo.updateBackground(today, newSeed, newType) }
                refreshAll(context)
            }

            ACTION_MIDNIGHT_REFRESH -> {
                refreshAll(context)
                scheduleMidnightAlarm(context) // reschedule for next day
            }

            ACTION_REFRESH,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                refreshAll(context)
            }
        }
    }

    private fun refreshAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, NeXTodayWidgetProvider::class.java))
        ids.forEach { updateOne(context, mgr, it) }
    }

    private fun updateOne(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val app = context.applicationContext as NeXApp
        val repo = app.dayRepo
        val today = LocalDate.now()

        val day = runBlocking { repo.getOrCreate(today) }

        val views = RemoteViews(context.packageName, R.layout.widget_nex_4x5)

        val label = today.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
        views.setTextViewText(R.id.w_date, label)

        // Render pattern to bitmap for widget background
        val dm = context.resources.displayMetrics
        val widthPx = (220 * dm.density).toInt().coerceAtLeast(320)
        val heightPx = (360 * dm.density).toInt().coerceAtLeast(480)
        val bgBitmap = WidgetPatternRenderer.renderToBitmap(day.backgroundSeed, day.backgroundType, widthPx, heightPx)
        views.setImageViewBitmap(R.id.w_bg_image, bgBitmap)

        views.setOnClickPendingIntent(
            R.id.w_refresh,
            pendingBroadcast(context, ACTION_REFRESH_BACKGROUND, reqCode = 100 + appWidgetId)
        )

        views.setOnClickPendingIntent(
            R.id.w_open_app_area,
            pendingOpenApp(context)
        )

        // List adapter
        val svc = Intent(context, NeXWidgetService::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        views.setRemoteAdapter(R.id.w_list, svc)
        views.setEmptyView(R.id.w_list, R.id.w_empty)

        // Single pending intent template for all row actions (toggle/shift up/shift down)
        val template = Intent(context, NeXTodayWidgetProvider::class.java).apply {
            action = ACTION_WIDGET_TASK
        }
        val templatePI = PendingIntent.getBroadcast(
            context,
            200 + appWidgetId,
            template,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        views.setPendingIntentTemplate(R.id.w_list, templatePI)

        appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetId, R.id.w_list)
        appWidgetManager.updateAppWidget(appWidgetId, views)

        views.setOnClickPendingIntent(
            R.id.w_add,
            pendingOpenAddTask(context)
        )
    }

    private fun pendingOpenApp(context: Context): PendingIntent {
        val i = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, 999, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun pendingBroadcast(context: Context, action: String, reqCode: Int): PendingIntent {
        val i = Intent(context, NeXTodayWidgetProvider::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context, reqCode, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun pendingOpenAddTask(context: Context): PendingIntent {
        val i = Intent(context, AddTaskActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        return PendingIntent.getActivity(
            context, 888, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_REFRESH = "com.pck.nex.widget.ACTION_REFRESH"
        const val ACTION_REFRESH_BACKGROUND = "com.pck.nex.widget.ACTION_REFRESH_BACKGROUND"
        const val ACTION_WIDGET_TASK = "com.pck.nex.widget.ACTION_WIDGET_TASK"
        const val ACTION_MIDNIGHT_REFRESH = "com.pck.nex.widget.ACTION_MIDNIGHT_REFRESH"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_ACTION = "extra_action"
        const val ACTION_VALUE_TOGGLE = "toggle"
        const val ACTION_VALUE_SHIFT_UP = "shift_up"
        const val ACTION_VALUE_SHIFT_DOWN = "shift_down"

        private const val MIDNIGHT_ALARM_REQ = 301

        fun scheduleMidnightAlarm(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            // Next 12:01 AM
            val next = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 1)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                // If that moment has already passed today, move to tomorrow
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val pi = PendingIntent.getBroadcast(
                context,
                MIDNIGHT_ALARM_REQ,
                Intent(context, NeXTodayWidgetProvider::class.java).apply {
                    action = ACTION_MIDNIGHT_REFRESH
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    am.canScheduleExactAlarms()
                } else true

                if (canExact) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
                } else {
                    // Fallback: still schedule, just not exact (permission not granted)
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
                }
            } catch (_: SecurityException) {
                am.set(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
            }
        }

        fun cancelMidnightAlarm(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pi = PendingIntent.getBroadcast(
                context,
                MIDNIGHT_ALARM_REQ,
                Intent(context, NeXTodayWidgetProvider::class.java).apply {
                    action = ACTION_MIDNIGHT_REFRESH
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
        }

        fun handleToggle(context: Context, taskId: String) {
            val app = context.applicationContext as NeXApp
            runBlocking { app.dayRepo.setTaskDone(UUID.fromString(taskId), true) }
        }

        fun handleShift(context: Context, taskId: String, delta: Int) {
            val app = context.applicationContext as NeXApp
            runBlocking {
                app.dayRepo.shiftTaskOrder(LocalDate.now(), UUID.fromString(taskId), delta)
            }
        }
    }
}
