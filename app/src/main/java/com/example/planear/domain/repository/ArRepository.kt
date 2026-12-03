package com.example.planear.domain.repository

interface ArRepository {

    fun getActivePlaneCount(): Int

    fun placeObject(
        screenX: Float,
        screenY: Float
    )

    fun deleteObject()
}