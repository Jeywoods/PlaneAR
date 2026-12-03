
package com.example.planear.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface ArRepository {

    val activePlaneCount: StateFlow<Int>

    val isObjectPlaced: StateFlow<Boolean>

    fun updatePlaneCount(count: Int)

    fun updateObjectPlaced(isPlaced: Boolean)

    fun deleteObject()
}