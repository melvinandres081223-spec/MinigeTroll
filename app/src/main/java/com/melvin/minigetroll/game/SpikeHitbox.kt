package com.melvin.minigetroll.game

/**
 * Forgiving spike collision utility: every spike tooth's lethal hitbox is inset by ~30%
 * from the visual triangle edges so grazing outer tip/corner pixels feels fair.
 */
internal object SpikeHitbox {

    private const val EDGE_INSET_RATIO = 0.30f
    private const val HEIGHT_CORE_RATIO = 0.70f

    fun hitsDirectionalSpikes(
        pL: Float,
        pT: Float,
        pR: Float,
        pB: Float,
        left: Float,
        baseY: Float,
        count: Int,
        spikeWidth: Float,
        spikeHeight: Float,
        dir: SpikeDir = SpikeDir.UP
    ): Boolean {
        if (spikeHeight <= 2f || spikeWidth <= 2f || count <= 0) return false
        val sideInset = spikeWidth * EDGE_INSET_RATIO
        val coreDepth = spikeHeight * HEIGHT_CORE_RATIO
        val baseInset = 2f

        for (i in 0 until count) {
            val hit = when (dir) {
                SpikeDir.UP -> {
                    val sl = left + i * spikeWidth
                    val sr = sl + spikeWidth
                    rectsOverlap(pL, pT, pR, pB, sl + sideInset, baseY - coreDepth, sr - sideInset, baseY - baseInset)
                }
                SpikeDir.DOWN -> {
                    val sl = left + i * spikeWidth
                    val sr = sl + spikeWidth
                    rectsOverlap(pL, pT, pR, pB, sl + sideInset, baseY + baseInset, sr - sideInset, baseY + coreDepth)
                }
                SpikeDir.LEFT -> {
                    val st = baseY + i * spikeWidth
                    val sb = st + spikeWidth
                    rectsOverlap(pL, pT, pR, pB, left - coreDepth, st + sideInset, left - baseInset, sb - sideInset)
                }
                SpikeDir.RIGHT -> {
                    val st = baseY + i * spikeWidth
                    val sb = st + spikeWidth
                    rectsOverlap(pL, pT, pR, pB, left + baseInset, st + sideInset, left + coreDepth, sb - sideInset)
                }
            }
            if (hit) return true
        }
        return false
    }

    fun rectsOverlap(
        l1: Float, t1: Float, r1: Float, b1: Float,
        l2: Float, t2: Float, r2: Float, b2: Float
    ): Boolean {
        return l1 < r2 && r1 > l2 && t1 < b2 && b1 > t2
    }

    fun circleRectOverlap(cx: Float, cy: Float, radius: Float, l: Float, t: Float, r: Float, b: Float): Boolean {
        val nearestX = cx.coerceIn(l, r)
        val nearestY = cy.coerceIn(t, b)
        val dx = cx - nearestX
        val dy = cy - nearestY
        return dx * dx + dy * dy <= radius * radius
    }
}
