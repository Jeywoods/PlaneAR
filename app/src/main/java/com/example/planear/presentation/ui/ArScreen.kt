package com.example.planear.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.planear.presentation.ui.components.ArScene

@Composable
fun ArScreen(
    planeCount: Int,
    isObjectPlaced: Boolean,
    onDeleteObject: () -> Unit,
    onPlaneCountChanged: (Int) -> Unit,
    clearObjectRequest: Int,
    onObjectPlacedChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101214))
    ) {
        ArScene(
            modifier = Modifier.fillMaxSize(),
            clearObjectRequest = clearObjectRequest,
            onPlaneCountChanged = onPlaneCountChanged,
            onObjectPlacedChanged = onObjectPlacedChanged
        )

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp),
            color = Color(0xDD202428),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 18.dp,
                    vertical = 14.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "PlaneAR",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Text(
                    text = "Плоскостей: $planeCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB8C5CC)
                )
            }
        }

        Text(
            text = if (isObjectPlaced) {
                "Объект размещён"
            } else if (planeCount > 0) {
                "Коснитесь найденной поверхности"
            } else {
                "Наведите камеру на поверхность"
            },
            modifier = Modifier
                .align(Alignment.Center)
                .background(
                    Color(0xCC202428),
                    RoundedCornerShape(12.dp)
                )
                .padding(
                    horizontal = 18.dp,
                    vertical = 12.dp
                ),
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = onDeleteObject,
            enabled = isObjectPlaced,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE0E5E8),
                contentColor = Color(0xFF171A1C),
                disabledContainerColor = Color(0xFF343A3E),
                disabledContentColor = Color(0xFF858D92)
            )
        ) {
            Text("Удалить объект")
        }
    }
}
