
package com.pck.nex.graphics

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

object BgColors {
    private val palette=listOf(


        // Dark neutrals
        Color(0xFF0B1220), Color(0xFF111827), Color(0xFF1F2937),

        // Dark chroma (still subdued)
        Color(0xFF1E3A8A), Color(0xFF0F766E),
        Color(0xFF166534), Color(0xFF6FA8A1),
        Color(0xFF8A6C01 ), Color(0xFF100B36),
        Color(0xFF36072F), Color(0xFF280B36),
        Color(0XFF4D1702), Color(0xFF7F1D1D),

        // Mid tones (muted)
        Color(0xFFF520D5),
        Color(0xFF1D4ED8), // blue-700
        Color(0xFF0284C7), // sky-600
        Color(0xFF0D9488), // teal-600
        Color(0xFF16A34A), // green-600
        Color(0xFF1CB302 ),
        Color(0xFFF5E642),
        Color(0xFF475569), // blue-gray slate (great structural neutral)
        Color(0xFF5A6B8A), // desaturated denim blue
        Color(0xFF6B7280), // true mid gray (anchor tone)
        Color(0xFF6A7F6E), // eucalyptus green (cool organic)
        Color(0xFF7A8450), // olive moss (earthy mid)
        Color(0xFF8B6F5A), // clay brown (warm balance)
        Color(0xFF8A5A6D), // muted rose-plum
        Color(0xFF8F7A99), // dusty violet-gray
        Color(0xFF9CA3AF), // soft steel (light-leaning mid)
        Color(0xFF7B8C8E), // weathered teal-gray

        Color(0xFFD97706), // amber-600
        Color(0xFFDC2626), // red-600
        Color(0xFF7C3AED), // violet-600

        // Light neutrals (used carefully)
        Color(0xFFE5E7EB),
        Color(0xFFFC9292 ),
        Color(0xFFFCB092 ),
        Color(0xFFC1F5B8 ),
        Color(0xFFF7EF8F ),
        Color(0xFFA1FFFC ),
        Color(0xFFFFA3EA),
        Color(0xFFA9ADFC ),
        Color(0xFFFFF7ED),
        // Expanded range – cool, earthy, and atmospheric
        Color(0xFF2A2F3A), // gunmetal slate (dark neutral anchor)
        Color(0xFF3A4F7A), // muted steel blue
        Color(0xFF4B5563), // cool stone gray (mid neutral)
        Color(0xFF5B6E4F), // moss olive (organic green-brown)
        Color(0xFF6B4E71), // smoky mauve (low-chroma purple)
        Color(0xFF7A6F5D), // warm taupe (earth balance)
        Color(0xFF8FA3A6), // desaturated cyan-gray
        Color(0xFFB6A8C9), // dusty lavender (soft contrast)
        Color(0xFFD6C7B8), // parchment sand (warm light neutral)
        Color(0xFFE6EDF3) // cool off-white (high-value contrast)



    )

    fun pickHarmoniousPair(seed:Long):Pair<Color,Color>{
        val rnd=Random(seed)
        val a=palette[rnd.nextInt(palette.size)]
        val b=palette.filter{it!=a}[rnd.nextInt(palette.size-1)]
        return a to b
    }
}
