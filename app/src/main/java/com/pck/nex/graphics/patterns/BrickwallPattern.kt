
package com.pck.nex.graphics.patterns

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.*
import kotlin.random.Random

object BrickwallPattern : PatternRenderer {
    override val type = PatternType.BRICKWALL

    override fun draw(scope: DrawScope, background: NexBackground) {
        with(scope) {
            val w = size.width
            val h = size.height
            val a = background.a
            val b = background.b

            val bW = min(w, h) / 3f
            val bH = bW / 2.2f
            val sw = max(1.5f, min(w, h) * 0.008f)

            var row = 0
            var y = 0f
            while (y < h + bH) {
                val xOffset = if (row % 2 == 1) bW / 2f else 0f
                var x = xOffset - bW
                while (x < w + bW) {
                    drawRect(
                        color = b,
                        topLeft = Offset(x + sw / 2f, y + sw / 2f),
                        size = Size(bW - sw, bH - sw),
                        style = Stroke(width = sw)
                    )
                    x += bW
                }
                y += bH
                row++
            }
        }
    }
}
