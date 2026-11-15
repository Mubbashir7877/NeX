
package com.pck.nex.graphics

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pck.nex.graphics.patterns.PatternRegistry
import kotlin.random.Random

enum class PatternType(val id: Int) {
    DIAG_STRIPES(0),
    WIDE_DIAG_STRIPES(1),
    H_STRIPES(2),
    V_STRIPES(3),
    CHECKER(4),
    DOTS_GRID(5),
    DOTS_RANDOM(6),
    TRI_TILING(7),
    DIAMOND_TILING(8),
    CROSSHATCH(9),
    ZIGZAG(10),
    WAVES(11),
    CONCENTRIC_CIRCLES(12),
    RINGS_OFFCENTER(13),
    GRID_LINES(14),
    GRID_BLOCKS(15),
    QUADS_RANDOM(16),
    ARCS(17),
    SUNBURST(18),
    LOWPOLY_LITE(19),
    HEXAGON_GRID(20),
    SPIRAL(21),
    BRICKWALL(22),
    STAR_GRID(23),
    CORNER_FANS(24),
    SCATTERED_LINES(25),
    POLKA_VARIED(26),
    CIRCUIT_TRACES(27),
    LEAF_TILING(28),
    NESTED_DIAMONDS(29),
}

data class NexBackground(
    val seed: Long,
    val type: PatternType,
    val a: Color,
    val b: Color
)

fun buildBackground(seed: Long, forcedTypeId: Int? = null): NexBackground {
    val rnd = Random(seed)

    val type = forcedTypeId?.let { id ->
        PatternType.entries.firstOrNull { it.id == id }
            ?: PatternType.entries[rnd.nextInt(PatternType.entries.size)]
    } ?: PatternType.entries[rnd.nextInt(PatternType.entries.size)]

    val (a,b) = BgColors.pickHarmoniousPair(seed)

    return NexBackground(seed,type,a,b)
}


@Composable
fun NexBackgroundCanvas(modifier: Modifier, background: NexBackground) {
    Canvas(modifier = modifier) {
        drawRect(background.a)
        PatternRegistry.get(background.type)?.draw(this, background)
    }

}

fun patternCount(): Int = PatternType.entries.size
