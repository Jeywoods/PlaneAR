package com.example.planear

import android.app.Application
import com.example.planear.data.di.AppContainer

class PlaneARApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = AppContainer()
    }
}
