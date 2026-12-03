package com.example.planear.data.ar

import com.example.planear.domain.repository.ArRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ArRepositoryImpl : ArRepository {

    private val _activePlaneCount = MutableStateFlow(0)
    override val activePlaneCount: StateFlow<Int> =
        _activePlaneCount.asStateFlow()

    private val _isObjectPlaced = MutableStateFlow(false)
    override val isObjectPlaced: StateFlow<Boolean> =
        _isObjectPlaced.asStateFlow()

    override fun updatePlaneCount(count: Int) {
        _activePlaneCount.value = count.coerceAtLeast(0)
    }

    override fun updateObjectPlaced(isPlaced: Boolean) {
        _isObjectPlaced.value = isPlaced
    }

    override fun deleteObject() {
        _isObjectPlaced.value = false
    }
}
