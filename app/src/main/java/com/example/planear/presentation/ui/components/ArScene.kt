
package com.example.planear.presentation.ui.components

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.math.Position
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener

private const val TAG = "PlaneAR"
private const val MODEL_PATH = "models/sofa.glb"

@Composable
fun ArScene(
    modifier: Modifier = Modifier,
    clearObjectRequest: Int,
    onPlaneCountChanged: (Int) -> Unit,
    onObjectPlacedChanged: (Boolean) -> Unit
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)

    val modelInstance = rememberModelInstance(
        modelLoader,
        MODEL_PATH
    )

    var anchor by remember {
        mutableStateOf<Anchor?>(null)
    }

    var previousClearRequest by remember {
        mutableIntStateOf(clearObjectRequest)
    }

    val latestFrame = remember {
        arrayOfNulls<Frame>(1)
    }

    val frameCounter = remember {
        intArrayOf(0)
    }

    val lastCameraTrackingState = remember {
        arrayOfNulls<TrackingState>(1)
    }

    val lastPlaneSummary = remember {
        arrayOfNulls<String>(1)
    }

    val lastPlaneCount = remember {
        intArrayOf(-1)
    }

    LaunchedEffect(clearObjectRequest) {
        if (clearObjectRequest != previousClearRequest) {
            anchor?.detach()
            anchor = null

            onObjectPlacedChanged(false)

            previousClearRequest = clearObjectRequest

            Log.i(TAG, "Object removed")
        }
    }

    ARSceneView(
        modifier = modifier,
        engine = engine,
        modelLoader = modelLoader,
        planeRenderer = true,

        sessionConfiguration = { _, config ->
            config.planeFindingMode =
                Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL

            config.focusMode = Config.FocusMode.AUTO

            Log.i(
                TAG,
                "ARCore configuration: " +
                        "planeFindingMode=${config.planeFindingMode}, " +
                        "focusMode=${config.focusMode}"
            )
        },

        onSessionCreated = {
            Log.i(TAG, "ARCore session created")
        },

        onSessionResumed = {
            Log.i(TAG, "ARCore session resumed")
        },

        onSessionPaused = {
            Log.i(TAG, "ARCore session paused")
        },

        onSessionFailed = { exception ->
            Log.e(TAG, "ARCore session failed", exception)
        },

        onSessionUpdated = { session, frame ->
            latestFrame[0] = frame
            frameCounter[0]++

            if (frameCounter[0] == 120) {
                val activeConfig = session.config

                Log.i(
                    TAG,
                    "ACTIVE ARCORE CONFIG: " +
                            "planeFindingMode=${activeConfig.planeFindingMode}, " +
                            "focusMode=${activeConfig.focusMode}"
                )
            }

            val camera = frame.camera
            val cameraState = camera.trackingState
            val failureReason = camera.trackingFailureReason

            val allPlanes = session.getAllTrackables(
                Plane::class.java
            )

            // Учитываем временно приостановленные плоскости.
            // Исключаем только остановленные и поглощённые плоскости.
            val detectedPlanes = allPlanes.filter { plane ->
                plane.trackingState != TrackingState.STOPPED &&
                        plane.subsumedBy == null
            }

            val trackingPlanes = detectedPlanes.count {
                it.trackingState == TrackingState.TRACKING
            }

            val pausedPlanes = detectedPlanes.count {
                it.trackingState == TrackingState.PAUSED
            }

            val stoppedPlanes = allPlanes.count {
                it.trackingState == TrackingState.STOPPED
            }

            // Обновляем счётчик обнаруженных плоскостей.
            if (lastPlaneCount[0] != detectedPlanes.size) {
                lastPlaneCount[0] = detectedPlanes.size

                onPlaneCountChanged(detectedPlanes.size)

                Log.i(
                    TAG,
                    "Detected plane count changed: ${detectedPlanes.size}"
                )
            }

            // Формируем сводку по состояниям плоскостей.
            val planeSummary = detectedPlanes
                .map { plane ->
                    "${plane.type}:${plane.trackingState}"
                }
                .sorted()
                .joinToString(separator = ", ")

            // Подробный лог только при изменении состава или состояний.
            if (lastPlaneSummary[0] != planeSummary) {
                lastPlaneSummary[0] = planeSummary

                Log.i(
                    TAG,
                    "Plane states changed: " +
                            (planeSummary.ifEmpty { "NO PLANES" })
                )
            }

            // Изменение состояния камеры.
            if (lastCameraTrackingState[0] != cameraState) {
                lastCameraTrackingState[0] = cameraState

                Log.i(
                    TAG,
                    "Camera tracking changed: $cameraState, " +
                            "failureReason=$failureReason"
                )
            }

            // Периодическая диагностика.
            if (frameCounter[0] % 120 == 0) {
                Log.d(
                    TAG,
                    "AR diagnostic: " +
                            "frame=${frameCounter[0]}, " +
                            "camera=$cameraState, " +
                            "failureReason=$failureReason, " +
                            "allPlanes=${allPlanes.size}, " +
                            "detectedPlanes=${detectedPlanes.size}, " +
                            "trackingPlanes=$trackingPlanes, " +
                            "pausedPlanes=$pausedPlanes, " +
                            "stoppedPlanes=$stoppedPlanes"
                )

                detectedPlanes.forEach { plane ->
                    Log.d(
                        TAG,
                        "Plane details: " +
                                "type=${plane.type}, " +
                                "state=${plane.trackingState}, " +
                                "extentX=${"%.2f".format(plane.extentX)}, " +
                                "extentZ=${"%.2f".format(plane.extentZ)}"
                    )
                }
            }
        },

        onGestureListener = rememberOnGestureListener(
            onSingleTapConfirmed = { event, node ->
                if (anchor == null && node == null) {
                    val hit = latestFrame[0]
                        ?.hitTest(event.x, event.y)
                        ?.firstOrNull { result ->
                            val trackable = result.trackable

                            trackable is Plane &&
                                    trackable.trackingState ==
                                    TrackingState.TRACKING &&
                                    trackable.isPoseInPolygon(
                                        result.hitPose
                                    )
                        }

                    hit?.createAnchor()?.let { newAnchor ->
                        anchor = newAnchor
                        onObjectPlacedChanged(true)

                        Log.i(TAG, "Sofa placed on plane")
                    } ?: run {
                        Log.d(
                            TAG,
                            "Tap did not hit a tracked plane"
                        )
                    }
                }
            }
        )
    ) {
        if (anchor != null && modelInstance != null) {
            AnchorNode(anchor = anchor!!) {
                ModelNode(
                    modelInstance = modelInstance,
                    scaleToUnits = 1.5f,
                    centerOrigin = Position(0f, -1f, 0f)
                )
            }
        }
    }
}
