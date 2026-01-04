package com.example.glb3dviewer.di

import android.content.Context
import com.example.glb3dviewer.data.auth.AuthDataStore
import com.example.glb3dviewer.data.auth.AuthRepository
import com.example.glb3dviewer.data.db.AppDatabase
import com.example.glb3dviewer.data.storage.ModelStorage

class AppModule(private val appContext: Context) {

    // DB
    private val db by lazy { AppDatabase.create(appContext) }
    val modelDao by lazy { db.modelDao() }

    // Storage
    val modelStorage by lazy { ModelStorage(appContext) }

    // Auth
    val authDataStore by lazy { AuthDataStore(appContext) }
    val authRepository by lazy { AuthRepository(authDataStore) }
}