package com.example.automaticfeeder

import android.os.Build
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.time.LocalDate

class ItemViewModel(private val repository: ItemRepository): ViewModel()
{
    val taskItems: LiveData<List<Item>> = repository.allTaskItems.asLiveData()
    var itemsAsString = ""

    fun addTaskItem(taskItem: Item) = viewModelScope.launch {
        repository.insertTaskItem(taskItem)
    }

    fun updateTaskItem(taskItem: Item) = viewModelScope.launch {
        repository.updateTaskItem(taskItem)
    }

    fun deleteTaskItem(taskItem: Item) = viewModelScope.launch  {
        repository.deleteTaskItem(taskItem)
    }
    suspend fun getAllItemsAsString() {
        val allItemsList = repository.getAllTaskItemsSync()

        // Konwersja listy rekordów na pojedynczy String
        itemsAsString = ""
        for (item in allItemsList) {
            if(item.isOn)
                itemsAsString += ("${item.time}, ${item.amount}\n")
            // Dodaj odpowiednie pola do StringBuilder, zależnie od struktury Twojego obiektu Item
        }
    }
}

class ItemModelFactory(private val repository: ItemRepository) : ViewModelProvider.Factory
{
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(ItemViewModel::class.java))
            return ItemViewModel(repository) as T

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}