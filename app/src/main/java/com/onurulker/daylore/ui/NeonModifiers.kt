package com.onurulker.daylore.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Gerçek BlurMaskFilter ile neon parlama kenarlığı.
 * Referans dosyadan alınmıştır (ai_studio_code (3).kt).
 */
fun Modifier.neonBorder(
    color: Color,
    cornerRadius: Dp,
    blurRadius: Dp = 8.dp,
    borderWidth: Dp = 2.dp
): Modifier = this.drawBehind {
    val paint = Paint().apply {
        this.color = color
        this.style = PaintingStyle.Stroke
        this.strokeWidth = borderWidth.toPx()
        this.asFrameworkPaint().apply {
            maskFilter = android.graphics.BlurMaskFilter(
                blurRadius.toPx(),
                android.graphics.BlurMaskFilter.Blur.OUTER
            )
        }
    }
    drawIntoCanvas { canvas ->
        canvas.drawRoundRect(
            left   = 0f,
            top    = 0f,
            right  = size.width,
            bottom = size.height,
            radiusX = cornerRadius.toPx(),
            radiusY = cornerRadius.toPx(),
            paint   = paint
        )
    }
    // Keskin iç kenarlık
    drawRoundRect(
        color        = color,
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style        = Stroke(width = borderWidth.toPx())
    )
}
