
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

// Each cell draws a vesica-piscis leaf from two overlapping arcs.
// Even rows: horizontal leaf. Odd rows: vertical leaf.
object LeafTilingPattern : PatternRenderer {
    override val type = PatternType.LEAF_TILING

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val a = background.a
            val b = background.b

            val step = min(w, h) / 5f
            val r = step * 0.5f
            val sw = r * 0.08f

            var row = 0
            var cy = step / 2f
            while (cy < h + step) {
                var cx = step / 2f
                while (cx < w + step) {
                    if (row % 2 == 0) {
                        // Horizontal leaf: two arcs from circles centered at (cx±r/2, cy)
                        drawArc(b, -60f, 120f, false,
                            Offset(cx - 1.5f * r, cy - r), Size(2f * r, 2f * r),
                            style = Stroke(width = sw))
                        drawArc(b, 120f, 120f, false,
                            Offset(cx - 0.5f * r, cy - r), Size(2f * r, 2f * r),
                            style = Stroke(width = sw))
                    } else {
                        // Vertical leaf: two arcs from circles centered at (cx, cy±r/2)
                        drawArc(b, 30f, 120f, false,
                            Offset(cx - r, cy - 1.5f * r), Size(2f * r, 2f * r),
                            style = Stroke(width = sw))
                        drawArc(b, 210f, 120f, false,
                            Offset(cx - r, cy - 0.5f * r), Size(2f * r, 2f * r),
                            style = Stroke(width = sw))
                    }
                    cx += step
                }
                cy += step
                row++
            }
        }
    }
}
