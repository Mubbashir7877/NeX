package com.pck.nex.data.repo

import com.pck.nex.data.db.DayDao
import com.pck.nex.data.db.DayEntity
import com.pck.nex.data.db.TaskEntity
import com.pck.nex.domain.model.Day
import com.pck.nex.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class DayRepository(private val dao: DayDao) {

    suspend fun addTemplateTasks(dates: List<LocalDate>, titles: List<String>) =
        dao.addTemplateTasks(dates, titles)

    suspend fun scheduleTemplate(firstDate: LocalDate, weeks: Int?, titles: List<String>) =
        dao.scheduleTemplate(firstDate, weeks, titles)

    suspend fun materializeTemplateSchedules(through: LocalDate) =
        dao.materializeTemplateSchedules(through)

    fun searchTasks(query: String): Flow<List<DayDao.TaskSearchRow>> {
        val words = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return flowOf(emptyList())
        return dao.searchableTasks().map { rows ->
            rows.filter { row -> words.all { row.title.contains(it, ignoreCase = true) } }
        }.flowOn(Dispatchers.Default)
    }

    enum class LibrarySort {
        NEWEST_TO_OLDEST,
        OLDEST_TO_NEWEST,
        TASKS_MOST_TO_LEAST
    }

    data class LibraryDay(
        val date: LocalDate,
        val backgroundSeed: Long,
        val backgroundType: Int,
        val taskCount: Int,
        val isRestored: Boolean = false
    )

    data class ArchivedDay(
        val date: LocalDate,
        val backgroundSeed: Long,
        val backgroundType: Int,
        val taskCount: Int
    )

    suspend fun getOrCreate(date: LocalDate): Day {
        materializeTemplateSchedules(date)
        val key = date.toString()
        val existing = dao.getDay(key) ?: DayEntity.forDate(date).let { day ->
            dao.insertDayIfMissing(day)
            dao.getDay(key) ?: day
        }

        return Day(
            date = date,
            tasks = emptyList(),
            backgroundSeed = existing.backgroundSeed,
            backgroundType = existing.backgroundType
        )
    }

    fun tasks(date: LocalDate): Flow<List<Task>> =
        dao.tasksForDay(date.toString()).map { list ->
            list.map { e ->
                Task(
                    id = UUID.fromString(e.id),
                    title = e.title,
                    isDone = e.isDone,
                    dueTime = e.dueTime?.let(LocalTime::parse)
                )
            }
        }

    suspend fun upsertTask(date: LocalDate, task: Task, order: Int) {
        dao.upsertTask(
            TaskEntity(
                id = task.id.toString(),
                dayDate = date.toString(),
                title = task.title,
                isDone = task.isDone,
                dueTime = task.dueTime?.toString(),
                orderIndex = order
            )
        )
    }

    suspend fun deleteTask(id: UUID) {
        dao.deleteTask(id.toString())
    }

    suspend fun updateBackground(date: LocalDate, seed: Long, type: Int) {
        val existing = dao.getDay(date.toString())
        val entity = if (existing != null) {
            existing.copy(backgroundSeed = seed, backgroundType = type)
        } else {
            DayEntity(date.toString(), seed, type)
        }
        dao.upsertDay(entity)
    }

    fun libraryDays(sort: LibrarySort): Flow<List<LibraryDay>> {
        val flow = when (sort) {
            LibrarySort.NEWEST_TO_OLDEST -> dao.libraryDaysNewest()
            LibrarySort.OLDEST_TO_NEWEST -> dao.libraryDaysOldest()
            LibrarySort.TASKS_MOST_TO_LEAST -> dao.libraryDaysMostTasks()
        }
        val nowMs = System.currentTimeMillis()
        return flow.map { rows ->
            rows.map { r ->
                LibraryDay(
                    date = LocalDate.parse(r.date),
                    backgroundSeed = r.backgroundSeed,
                    backgroundType = r.backgroundType,
                    taskCount = r.taskCount,
                    isRestored = r.manuallyRestoredUntil != null && r.manuallyRestoredUntil > nowMs
                )
            }
        }
    }

    fun archivedDays(): Flow<List<ArchivedDay>> =
        dao.archivedDays().map { rows ->
            rows.map { r ->
                ArchivedDay(
                    date = LocalDate.parse(r.date),
                    backgroundSeed = r.backgroundSeed,
                    backgroundType = r.backgroundType,
                    taskCount = r.taskCount
                )
            }
        }

    suspend fun restoreDay(date: LocalDate) {
        val until = System.currentTimeMillis() + 24L * 60 * 60 * 1000
        dao.restoreDay(date.toString(), until)
    }

    suspend fun archiveDays(dates: List<LocalDate>) {
        dao.archiveDays(dates.map { it.toString() })
    }

    suspend fun autoArchiveOldDays(today: LocalDate) {
        val cutoff = today.minusDays(30).toString()
        dao.archiveDaysOlderThan(cutoff, System.currentTimeMillis())
    }

    suspend fun previousDayWithTasks(fromDate: LocalDate): LocalDate? {
        val s = dao.previousDayWithTasks(fromDate.toString()) ?: return null
        return LocalDate.parse(s)
    }

    // -------------------------
    // Widget helpers
    // -------------------------

    suspend fun uncheckedTasksForToday(date: LocalDate): List<Task> {
        materializeTemplateSchedules(date)
        return dao.uncheckedTasksForDay(date.toString()).map { e ->
            Task(
                id = UUID.fromString(e.id),
                title = e.title,
                isDone = e.isDone,
                dueTime = e.dueTime?.let(LocalTime::parse)
            )
        }
    }

    suspend fun setTaskDone(taskId: UUID, done: Boolean) {
        dao.setTaskDone(taskId.toString(), done)
    }

    suspend fun shiftTaskOrder(date: LocalDate, taskId: UUID, delta: Int) {
        val tasks = dao.getTasksForDayOnce(date.toString())
        val idx = tasks.indexOfFirst { it.id == taskId.toString() }
        if (idx < 0) return
        val swapIdx = idx + delta
        if (swapIdx < 0 || swapIdx >= tasks.size) return
        val aOrder = tasks[idx].orderIndex
        val bOrder = tasks[swapIdx].orderIndex
        dao.setTaskOrder(tasks[idx].id, bOrder)
        dao.setTaskOrder(tasks[swapIdx].id, aOrder)
    }

}
