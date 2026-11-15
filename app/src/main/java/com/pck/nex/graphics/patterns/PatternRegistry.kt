
package com.pck.nex.graphics.patterns
import com.pck.nex.graphics.PatternType

object PatternRegistry{
private val patterns=mutableMapOf<PatternType,PatternRenderer>()
fun register(p:PatternRenderer){patterns[p.type]=p}
fun get(type:PatternType)=patterns[type]
init{
register(DiagStripesPattern)
register(WideDiagStripesPattern)
register(HStripesPattern)
register(VStripesPattern)
register(CheckerPattern)
register(DotsGridPattern)
register(DotsRandomPattern)
register(TriTilingPattern)
register(DiamondTilingPattern)
register(CrosshatchPattern)
register(ZigzagPattern)
register(WavesPattern)
register(ConcentricCirclesPattern)
register(RingsOffcenterPattern)
register(GridLinesPattern)
register(GridBlocksPattern)
register(QuadsRandomPattern)
register(ArcsPattern)
register(SunburstPattern)
register(LowpolyLitePattern)
register(HexagonGridPattern)
register(SpiralPattern)
register(BrickwallPattern)
register(StarGridPattern)
register(CornerFansPattern)
register(ScatteredLinesPattern)
register(PolkaVariedPattern)
register(CircuitTracesPattern)
register(LeafTilingPattern)
register(NestedDiamondsPattern)
}
}
