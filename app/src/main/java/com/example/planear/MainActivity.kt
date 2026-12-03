package com.example.planear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.planear.presentation.ui.ArScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val planeCount = remember {
                mutableIntStateOf(0)
            }

            val isObjectPlaced = remember {
                mutableStateOf(false)
            }
            val clearObjectRequest = remember {
                mutableIntStateOf(0)
            }

            ArScreen(
                planeCount = planeCount.intValue,
                isObjectPlaced = isObjectPlaced.value,
                clearObjectRequest = clearObjectRequest.intValue,
                onDeleteObject = {
                    clearObjectRequest.intValue++
                },
                onPlaneCountChanged = { count ->
                    planeCount.intValue = count
                },
                onObjectPlacedChanged = { placed ->
                    isObjectPlaced.value = placed
                }
            )
        }
    }
}
