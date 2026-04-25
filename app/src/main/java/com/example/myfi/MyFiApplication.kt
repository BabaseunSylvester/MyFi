package com.example.myfi

import android.app.Application
import com.example.myfi.data.AppContainer
import com.example.myfi.data.MyFiContainer

class MyFiApplication : Application() {
    lateinit var container: MyFiContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}