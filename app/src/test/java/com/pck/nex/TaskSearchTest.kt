package com.pck.nex

import com.pck.nex.data.db.DayDao
import com.pck.nex.data.repo.DayRepository
import java.lang.reflect.Proxy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskSearchTest {
    private val rows = listOf(
        DayDao.TaskSearchRow("1", "2026-11-13", "Buy groceries after work", false),
        DayDao.TaskSearchRow("2", "2026-10-01", "Buy birthday gift", true),
        DayDao.TaskSearchRow("3", "2026-09-01", "Finish homework", false)
    )

    private val dao = Proxy.newProxyInstance(
        DayDao::class.java.classLoader,
        arrayOf(DayDao::class.java)
    ) { _, method, _ ->
        check(method.name == "searchableTasks")
        flowOf(rows)
    } as DayDao
    private val repo = DayRepository(dao)

    @Test
    fun matchesEveryWordIgnoringCaseOrderAndExtraWhitespace() = runBlocking {
        assertEquals(listOf(rows[0]), repo.searchTasks("  WORK   buy  ").first())
    }

    @Test
    fun includesArchivedTasksAndPreservesDatesAndFullTitles() = runBlocking {
        assertEquals(rows.take(2), repo.searchTasks("buy").first())
    }

    @Test
    fun supportsPartialWordsAndTreatsPunctuationLiterally() = runBlocking {
        assertEquals(listOf(rows[1]), repo.searchTasks("birth").first())
        assertEquals(emptyList<DayDao.TaskSearchRow>(), repo.searchTasks("%").first())
    }

    @Test
    fun blankOrUnmatchedQueriesHaveNoResults() = runBlocking {
        assertEquals(emptyList<DayDao.TaskSearchRow>(), repo.searchTasks("  ").first())
        assertEquals(emptyList<DayDao.TaskSearchRow>(), repo.searchTasks("buy missing").first())
    }
}
