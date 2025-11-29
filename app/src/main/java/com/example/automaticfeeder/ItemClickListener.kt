package com.example.automaticfeeder

interface ItemClickListener {
    fun editTaskItem(taskItem: Item)
    fun completeTaskItem(taskItem: Item)
    fun deleteTaskItem(taskItem: Item)
}