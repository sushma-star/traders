package com.example.traders.core.network.di

import com.example.traders.core.network.NetworkModule
import com.example.traders.data.model.respository.DashboardRepository

object AppContainer {

    val dashboardRepository by lazy{
        DashboardRepository(
            api = NetworkModule.api
        )
    }
}