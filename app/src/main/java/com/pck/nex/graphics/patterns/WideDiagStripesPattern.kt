
package com.pck.nex.graphics.patterns

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType
import kotlin.math.PI
import kotlin.math.min
import kotlin.random.Random

object WideDiagStripesPattern:PatternRenderer{
override val type=PatternType.WIDE_DIAG_STRIPES

override fun draw(scope:DrawScope, background:NexBackground){
with(scope){
val w=size.width
val h=size.height
val rnd=Random(background.seed)
val a=background.a
val b=background.b

                stripe(step = min(w, h) / 4.5f, angleRad = PI.toFloat() / -9f, thick = min(w, h) / 30f,color = b,scope = scope)

}
}
}
