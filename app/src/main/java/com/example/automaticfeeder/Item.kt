package com.example.automaticfeeder

import android.content.Context
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.sql.Time
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAmount

@Entity(tableName = "task_item_table")
class Item(
    @ColumnInfo(name = "time") var time: String,
    @ColumnInfo(name = "amount") var amount: Int,
    @ColumnInfo(name = "isOn") var isOn: Boolean,
    //@ColumnInfo(name = "completedDateString") var completedDateString: String?,
    @PrimaryKey(autoGenerate = true) var id: Int = 0
)
{

    fun dueTime(): LocalTime? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        LocalTime.parse(time, timeFormatter)
    } else {
        TODO("VERSION.SDK_INT < O")
    }

    fun imageColor(context: Context): Int = if(isOn) purple(context) else black(context)

    private fun purple(context: Context) = ContextCompat.getColor(context, com.google.android.material.R.color.material_blue_grey_800)
    private fun black(context: Context) = ContextCompat.getColor(context, R.color.black)

    companion object {
        val timeFormatter: DateTimeFormatter = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            DateTimeFormatter.ISO_TIME
        } else {
            TODO("VERSION.SDK_INT < O")
        }
        val dateFormatter: DateTimeFormatter = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            DateTimeFormatter.ISO_DATE
        } else {
            TODO("VERSION.SDK_INT < O")
        }
    }
}