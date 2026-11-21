package com.pck.nex

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pck.nex.data.db.NeXDatabase
import com.pck.nex.data.repo.DayRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TemplateScheduleTest {
    @Test
    fun weeklySchedulesStopAtTheirLimitAndDoNotRecreateDeletedTasks() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, NeXDatabase::class.java).build()
        try {
            val repo = DayRepository(database.dayDao())
            val firstDate = LocalDate.now().plusDays(2)
            val secondDate = firstDate.plusWeeks(1)
            val thirdDate = firstDate.plusWeeks(2)

            repo.scheduleTemplate(firstDate, 2, listOf("Finite"))
            repo.scheduleTemplate(firstDate, null, listOf("Ongoing"))
            repo.getOrCreate(thirdDate)

            assertEquals(listOf("Finite", "Ongoing"), repo.tasks(firstDate).first().map { it.title })
            assertEquals(listOf("Finite", "Ongoing"), repo.tasks(secondDate).first().map { it.title })
            assertEquals(listOf("Ongoing"), repo.tasks(thirdDate).first().map { it.title })
            assertEquals(emptyList<String>(), repo.tasks(firstDate.plusDays(1)).first().map { it.title })

            repo.deleteTask(repo.tasks(thirdDate).first().single().id)
            repo.getOrCreate(thirdDate)
            assertEquals(emptyList<String>(), repo.tasks(thirdDate).first().map { it.title })

            val laterDate = thirdDate.plusWeeks(5)
            assertEquals(listOf("Ongoing"), repo.uncheckedTasksForToday(laterDate).map { it.title })
        } finally {
            database.close()
        }
    }
}
