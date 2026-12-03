package com.example.planear.domain.model

data class PlaneInfo(
    val id: String,
    val type: PlaneType,
    val isTracking: Boolean
)

enum class PlaneType {
    HORIZONTAL,
    VERTICAL,
    UNKNOWN
}