package com.example.planear.data.di

import com.example.planear.data.ar.ArRepositoryImpl
import com.example.planear.domain.repository.ArRepository

class AppContainer {

    val arRepository: ArRepository by lazy {
        ArRepositoryImpl()
    }
}
