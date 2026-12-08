package com.example.traders.core.network.di

import android.content.Context
import com.example.traders.core.network.NetworkModule
import com.example.traders.core.session.SessionManager
import com.example.traders.core.session.ShopLocalStore
import com.example.traders.data.model.respository.AppRepository
import com.example.traders.data.model.respository.AuthRepository

object AppContainer {

    private lateinit var appContext: Context

    /** Call once from MainActivity before using the repositories. */
    fun init(context: Context) {
        if (!::appContext.isInitialized) appContext = context.applicationContext
    }

    val authRepository by lazy {
        AuthRepository(sessionManager = SessionManager(appContext))
    }

    val appRepository by lazy {
        AppRepository(api = NetworkModule.api, localStore = ShopLocalStore(appContext))
    }
}
