package com.example.planear.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planear.domain.repository.ArRepository
import com.example.planear.domain.usecase.DeleteObjectUseCase
import com.example.planear.domain.usecase.ObservePlanesUseCase
import com.example.planear.domain.usecase.PlaceObjectUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ArUiState(
    val planeCount: Int = 0,
    val isObjectPlaced: Boolean = false,
    val clearObjectRequest: Int = 0
)

class ArViewModel(
    private val repository: ArRepository
) : ViewModel() {

    private val observePlanesUseCase =
        ObservePlanesUseCase(repository)

    private val placeObjectUseCase =
        PlaceObjectUseCase(repository)

    private val deleteObjectUseCase =
        DeleteObjectUseCase(repository)

    private val _uiState = MutableStateFlow(ArUiState())
    val uiState: StateFlow<ArUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observePlanesUseCase(),
                repository.isObjectPlaced
            ) { planeCount, isObjectPlaced ->
                _uiState.value.copy(
                    planeCount = planeCount,
                    isObjectPlaced = isObjectPlaced
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun onPlaneCountChanged(count: Int) {
        repository.updatePlaneCount(count)
    }

    fun onObjectPlacedChanged(isPlaced: Boolean) {
        if (isPlaced) {
            placeObjectUseCase()
        } else {
            repository.updateObjectPlaced(false)
        }
    }

    fun deleteObject() {
        deleteObjectUseCase()

        _uiState.value = _uiState.value.copy(
            isObjectPlaced = false,
            clearObjectRequest =
                _uiState.value.clearObjectRequest + 1
        )
    }
}
