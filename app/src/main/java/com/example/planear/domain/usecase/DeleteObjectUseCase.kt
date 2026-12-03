package com.example.planear.domain.usecase

import com.example.planear.domain.repository.ArRepository

class DeleteObjectUseCase(
    private val repository: ArRepository
) {
    operator fun invoke() {
        repository.deleteObject()
    }
}
