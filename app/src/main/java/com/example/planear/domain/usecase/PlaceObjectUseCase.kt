package com.example.planear.domain.usecase

import com.example.planear.domain.repository.ArRepository

class PlaceObjectUseCase(
    private val repository: ArRepository
) {
    operator fun invoke() {
        repository.updateObjectPlaced(true)
    }
}
