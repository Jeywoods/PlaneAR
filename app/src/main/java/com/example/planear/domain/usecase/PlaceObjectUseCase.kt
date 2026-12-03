package com.example.planear.domain.usecase

import com.example.planear.domain.repository.ArRepository

class PlaceObjectUseCase(
    private val repository: ArRepository
) {

    operator fun invoke(
        screenX: Float,
        screenY: Float
    ) {
        repository.placeObject(screenX, screenY)
    }
}