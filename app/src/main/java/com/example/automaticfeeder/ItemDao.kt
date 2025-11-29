package com.example.automaticfeeder

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao
{
    @Query("SELECT * FROM task_item_table ORDER BY time ASC")
    fun allTaskItems(): Flow<List<Item>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTaskItem(taskItem: Item)

    @Update
    suspend fun updateTaskItem(taskItem: Item)

    @Delete
    suspend fun deleteTaskItem(taskItem: Item)

    @Query("SELECT * FROM task_item_table ORDER BY time ASC")
    suspend fun getAllTaskItemsSync(): List<Item>
}