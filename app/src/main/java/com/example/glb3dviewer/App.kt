package com.example.glb3dviewer

import android.app.Application
import com.example.glb3dviewer.di.AppModule

class App : Application() {
    lateinit var module: AppModule
        private set

    override fun onCreate() {
        super.onCreate()
        module = AppModule(this)
    }
}