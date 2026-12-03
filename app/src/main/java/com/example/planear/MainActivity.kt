package com.example.planear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.planear.presentation.ui.ArScreen
import com.example.planear.presentation.viewmodel.ArViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ArViewModel by viewModels {
        object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                val application =
                    application as PlaneARApplication

                return ArViewModel(
                    repository =
                        application.container.arRepository
                ) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsState()

            ArScreen(
                planeCount = uiState.planeCount,
                isObjectPlaced = uiState.isObjectPlaced,
                clearObjectRequest = uiState.clearObjectRequest,
                onPlaneCountChanged =
                    viewModel::onPlaneCountChanged,
                onObjectPlacedChanged =
                    viewModel::onObjectPlacedChanged,
                onDeleteObject =
                    viewModel::deleteObject
            )
        }
    }
}
