package com.pck.nex.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DayDao {

    data class TaskSearchRow(
        val id: String,
        val date: String,
        val title: String,
        val isArchived: Boolean
    )

    @Query("""
        SELECT t.id, d.date, t.title, d.isArchived
        FROM tasks t INNER JOIN days d ON d.date = t.dayDate
        ORDER BY d.date DESC, t.orderIndex, t.id
    """)
    fun searchableTasks(): Flow<List<TaskSearchRow>>

    @Query("SELECT * FROM days WHERE date = :date")
    suspend fun getDay(date: String): DayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: DayEntity)

    @Query("SELECT * FROM tasks WHERE dayDate = :date ORDER BY orderIndex")
    fun tasksForDay(date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE dayDate = :date ORDER BY orderIndex")
    suspend fun getTasksForDayOnce(date: String): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("UPDATE tasks SET orderIndex = :order WHERE id = :id")
    suspend fun setTaskOrder(id: String, order: Int)

    // -------------------------
    // Widget support
    // -------------------------

    @Query(
        """
        SELECT * FROM tasks
        WHERE dayDate = :date AND isDone = 0
        ORDER BY orderIndex
        """
    )
    suspend fun uncheckedTasksForDay(date: String): List<TaskEntity>

    @Query("UPDATE tasks SET isDone = :isDone WHERE id = :id")
    suspend fun setTaskDone(id: String, isDone: Boolean)

    // -------- Library queries (only non-archived days with >= 1 task) --------

    data class LibraryRow(
        val date: String,
        val backgroundSeed: Long,
        val backgroundType: Int,
        val taskCount: Int,
        val manuallyRestoredUntil: Long?
    )

    @Query(
        """
        SELECT d.date AS date,
               d.backgroundSeed AS backgroundSeed,
               d.backgroundType AS backgroundType,
               COUNT(t.id) AS taskCount,
               d.manuallyRestoredUntil AS manuallyRestoredUntil
        FROM days d
        INNER JOIN tasks t ON t.dayDate = d.date
        WHERE d.isArchived = 0
        GROUP BY d.date, d.backgroundSeed, d.backgroundType
        ORDER BY d.date DESC
        """
    )
    fun libraryDaysNewest(): Flow<List<LibraryRow>>

    @Query(
        """
        SELECT d.date AS date,
               d.backgroundSeed AS backgroundSeed,
               d.backgroundType AS backgroundType,
               COUNT(t.id) AS taskCount,
               d.manuallyRestoredUntil AS manuallyRestoredUntil
        FROM days d
        INNER JOIN tasks t ON t.dayDate = d.date
        WHERE d.isArchived = 0
        GROUP BY d.date, d.backgroundSeed, d.backgroundType
        ORDER BY d.date ASC
        """
    )
    fun libraryDaysOldest(): Flow<List<LibraryRow>>

    @Query(
        """
        SELECT d.date AS date,
               d.backgroundSeed AS backgroundSeed,
               d.backgroundType AS backgroundType,
               COUNT(t.id) AS taskCount,
               d.manuallyRestoredUntil AS manuallyRestoredUntil
        FROM days d
        INNER JOIN tasks t ON t.dayDate = d.date
        WHERE d.isArchived = 0
        GROUP BY d.date, d.backgroundSeed, d.backgroundType
        ORDER BY taskCount DESC, d.date DESC
        """
    )
    fun libraryDaysMostTasks(): Flow<List<LibraryRow>>

    // -------- Archive queries --------

    data class ArchiveRow(
        val date: String,
        val backgroundSeed: Long,
        val backgroundType: Int,
        val taskCount: Int
    )

    @Query(
        """
        SELECT d.date AS date,
               d.backgroundSeed AS backgroundSeed,
               d.backgroundType AS backgroundType,
               COUNT(t.id) AS taskCount
        FROM days d
        LEFT JOIN tasks t ON t.dayDate = d.date
        WHERE d.isArchived = 1
        GROUP BY d.date, d.backgroundSeed, d.backgroundType
        ORDER BY d.date DESC
        """
    )
    fun archivedDays(): Flow<List<ArchiveRow>>

    @Query(
        """
        UPDATE days SET isArchived = 1
        WHERE date < :cutoffDate
          AND isArchived = 0
          AND (manuallyRestoredUntil IS NULL OR manuallyRestoredUntil < :nowMs)
        """
    )
    suspend fun archiveDaysOlderThan(cutoffDate: String, nowMs: Long)

    @Query("UPDATE days SET isArchived = 0, manuallyRestoredUntil = :until WHERE date = :date")
    suspend fun restoreDay(date: String, until: Long)

    @Query("UPDATE days SET isArchived = 1 WHERE date IN (:dates)")
    suspend fun archiveDays(dates: List<String>)

    // -------- Day mode: "previous day with tasks" --------

    @Query(
        """
        SELECT dayDate
        FROM tasks
        WHERE dayDate < :fromDate
        GROUP BY dayDate
        ORDER BY dayDate DESC
        LIMIT 1
        """
    )
    suspend fun previousDayWithTasks(fromDate: String): String?
}
