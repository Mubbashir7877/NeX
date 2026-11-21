package com.pck.nex.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "template_schedules")
data class TemplateScheduleEntity(
    @PrimaryKey val id: String,
    val taskTitlesJson: String,
    val nextEpochDay: Long,
    val lastEpochDay: Long?
)
