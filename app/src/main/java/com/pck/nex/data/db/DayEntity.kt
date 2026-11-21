package com.pck.nex.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "days")
data class DayEntity(
    @PrimaryKey val date: String, // yyyy-MM-dd
    val backgroundSeed: Long,
    val backgroundType: Int,
    val isArchived: Boolean = false,
    val manuallyRestoredUntil: Long? = null
) {
    companion object {
        fun forDate(date: LocalDate): DayEntity {
            val seed = date.toEpochDay() * 1103515245L + 12345L
            return DayEntity(date.toString(), seed, (seed % 16).toInt())
        }
    }
}
