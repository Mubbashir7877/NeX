
package com.pck.nex.graphics

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

object BgColors {
    private val palette=listOf(



        Color(0xFF0B1220), Color(0xFF111827), Color(0xFF1F2937),
        Color(0xFF2A2F3A), Color(0xFF100B36), Color(0xFF280B36),

        Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0284C7),
        Color(0xFF3A4F7A), Color(0xFF5A6B8A), Color(0xFFA9ADFC),

        Color(0xFF0F766E), Color(0xFF0D9488), Color(0xFF6FA8A1),
        Color(0xFF8FA3A6), Color(0xFF7B8C8E), Color(0xFFA1FFFC),

        Color(0xFF166534), Color(0xFF16A34A), Color(0xFF1CB302),
        Color(0xFF6A7F6E), Color(0xFF5B6E4F), Color(0xFFC1F5B8),

        Color(0xFF8A6C01), Color(0xFFD97706), Color(0xFFF5E642),
        Color(0xFF7A8450), Color(0xFFF7EF8F), Color(0xFFFCB092),

        Color(0xFF4D1702), Color(0xFF8B6F5A), Color(0xFF7A6F5D),
        Color(0xFFC77570), Color(0xFFE8A37A), Color(0xFFE5E7EB),

        Color(0xFF7F1D1D), Color(0xFFDC2626), Color(0xFFFC9292),

        Color(0xFF36072F), Color(0xFFF520D5), Color(0xFFFFA3EA),

        Color(0xFF7C3AED), Color(0xFF6B4E71), Color(0xFF8F7A99),
        Color(0xFF8A5A6D), Color(0xFFB6A8C9), Color(0xFFE6EDF3),

        Color(0xFF475569), Color(0xFF6B7280), Color(0xFF4B5563),
        Color(0xD7722339), Color(0xFF9CA3FA), Color(0xFF73B981)



    )

    fun pickHarmoniousPair(seed:Long):Pair<Color,Color>{
        val rnd=Random(seed)
        val a=palette[rnd.nextInt(palette.size)]
        val b=palette.filter{it!=a}[rnd.nextInt(palette.size-1)]
        return a to b
    }
}
