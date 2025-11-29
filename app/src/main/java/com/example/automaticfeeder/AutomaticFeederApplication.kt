package com.example.automaticfeeder

import android.app.Application

class AutomaticFeederApplication : Application() {
    private val database by lazy { ItemDatabase.getDatabase(this) }
    val repository by lazy { ItemRepository(database.taskItemDao()) }
}