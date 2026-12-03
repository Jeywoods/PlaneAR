package com.example.planear.domain.usecase

import com.example.planear.domain.repository.ArRepository

class ObservePlanesUseCase(
    private val repository: ArRepository
) {

    operator fun invoke(): Int {
        return repository.getActivePlaneCount()
    }
}