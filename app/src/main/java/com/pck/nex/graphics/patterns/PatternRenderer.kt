
package com.pck.nex.graphics.patterns

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pck.nex.graphics.NexBackground
import com.pck.nex.graphics.PatternType

interface PatternRenderer{
    val type:PatternType
    fun draw(scope:DrawScope, background:NexBackground)
}
