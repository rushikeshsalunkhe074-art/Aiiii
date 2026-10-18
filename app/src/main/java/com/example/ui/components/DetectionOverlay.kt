package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.ui.viewmodel.SimulatedDetection

@Composable
fun DetectionOverlay(
    detections: List<SimulatedDetection>,
    isMonitoringActive: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isMonitoringActive) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Draw HUD grid lines & targeting reticle in corner
        val cornerLen = 18.dp.toPx()
        val gridColor = CyberCyan.copy(alpha = 0.15f)

        // Subtle crosshair in center
        drawLine(
            color = gridColor,
            start = Offset(canvasWidth / 2f - 20f, canvasHeight / 2f),
            end = Offset(canvasWidth / 2f + 20f, canvasHeight / 2f),
            strokeWidth = 1.5f
        )
        drawLine(
            color = gridColor,
            start = Offset(canvasWidth / 2f, canvasHeight / 2f - 20f),
            end = Offset(canvasWidth / 2f, canvasHeight / 2f + 20f),
            strokeWidth = 1.5f
        )

        detections.forEach { det ->
            val left = det.x * canvasWidth
            val top = det.y * canvasHeight
            val width = det.width * canvasWidth
            val height = det.height * canvasHeight

            val strokeColor = when (det.status) {
                "VERIFIED" -> VerifiedGreen
                "UNCERTAIN" -> WarningAmber
                else -> AlertRed
            }

            // Draw bounding box rectangle
            drawRect(
                color = strokeColor.copy(alpha = 0.12f),
                topLeft = Offset(left, top),
                size = Size(width, height)
            )

            drawRect(
                color = strokeColor,
                topLeft = Offset(left, top),
                size = Size(width, height),
                style = Stroke(width = 2.5f)
            )

            // Draw high-tech HUD brackets on the four corners of bounding box
            val bracketLen = width.coerceAtMost(height) * 0.22f
            val path = Path().apply {
                // Top-left
                moveTo(left, top + bracketLen)
                lineTo(left, top)
                lineTo(left + bracketLen, top)

                // Top-right
                moveTo(left + width - bracketLen, top)
                lineTo(left + width, top)
                lineTo(left + width, top + bracketLen)

                // Bottom-left
                moveTo(left, top + height - bracketLen)
                lineTo(left, top + height)
                lineTo(left + bracketLen, top + height)

                // Bottom-right
                moveTo(left + width - bracketLen, top + height)
                lineTo(left + width, top + height)
                lineTo(left + width, top + height - bracketLen)
            }
            drawPath(path = path, color = strokeColor, style = Stroke(width = 4.5f))

            // Upper face scanning reticle circle
            val faceCenterX = left + width * 0.5f
            val faceCenterY = top + height * 0.28f
            val faceRadius = width * 0.22f

            drawCircle(
                color = strokeColor.copy(alpha = 0.4f),
                center = Offset(faceCenterX, faceCenterY),
                radius = faceRadius,
                style = Stroke(width = 1.5f)
            )
        }
    }
}
