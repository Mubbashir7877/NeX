package com.pck.nex.widget

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.pck.nex.graphics.buildBackground
import com.pck.nex.graphics.patterns.PatternRegistry

object WidgetPatternRenderer {

    fun renderToBitmap(seed: Long, typeId: Int, widthPx: Int, heightPx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val androidCanvas = android.graphics.Canvas(bitmap)
        val composeCanvas = androidx.compose.ui.graphics.Canvas(androidCanvas)
        val bg = buildBackground(seed, forcedTypeId = typeId)

        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = composeCanvas,
            size = Size(widthPx.toFloat(), heightPx.toFloat())
        ) {
            drawRect(bg.a)
            PatternRegistry.get(bg.type)?.draw(this, bg)
        }

        return bitmap
    }
}
