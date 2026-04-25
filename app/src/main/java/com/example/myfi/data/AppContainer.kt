package com.example.myfi.data

import android.content.Context

interface MyFiContainer {
    val repository: MyFiRepository
}

class AppContainer(context: Context) : MyFiContainer {
    override val repository: MyFiRepository by lazy {
        AppRepository(AppDatabase.getDatabase(context).dao())
    }
}