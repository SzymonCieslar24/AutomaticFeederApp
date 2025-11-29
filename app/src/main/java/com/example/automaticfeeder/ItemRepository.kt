package com.example.automaticfeeder

import androidx.annotation.WorkerThread
import kotlinx.coroutines.flow.Flow

class ItemRepository(private val taskItemDao: ItemDao)
{
    val allTaskItems: Flow<List<Item>> = taskItemDao.allTaskItems()

    @WorkerThread
    suspend fun insertTaskItem(taskItem: Item)
    {
        taskItemDao.insertTaskItem(taskItem)
    }

    @WorkerThread
    suspend fun updateTaskItem(taskItem: Item)
    {
        taskItemDao.updateTaskItem(taskItem)
    }

    @WorkerThread
    suspend fun deleteTaskItem(taskItem: Item)
    {
        taskItemDao.deleteTaskItem(taskItem)
    }

    @WorkerThread
    suspend fun getAllTaskItemsSync(): List<Item> {
        return taskItemDao.getAllTaskItemsSync()
    }
}