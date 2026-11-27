package com.melvin.minigetroll.game

/**
 * Clean flat 2-tone pixel-art palettes rotated per world/stage.
 */
enum class BackgroundTheme(
    val displayName: String,
    val baseColor: Int,
    val fgColor: Int,
    val subtleColor: Int,
    val doorColor: Int
) {
    WARM_TAN(
        displayName = "Warm Tan",
        baseColor = 0xFFE8A864.toInt(),
        fgColor = 0xFF8C5319.toInt(),
        subtleColor = 0xFFD99652.toInt(),
        doorColor = 0xFF5C340D.toInt()
    ),
    CLAY_SUNSET(
        displayName = "Clay Sunset",
        baseColor = 0xFFE69F73.toInt(),
        fgColor = 0xFF7C3221.toInt(),
        subtleColor = 0xFFD4895D.toInt(),
        doorColor = 0xFF4E1D12.toInt()
    ),
    MINT_POCKET(
        displayName = "Mint Pocket",
        baseColor = 0xFF9BBC0F.toInt(),
        fgColor = 0xFF284812.toInt(),
        subtleColor = 0xFF8BAC0F.toInt(),
        doorColor = 0xFF142908.toInt()
    ),
    SLATE_MONO(
        displayName = "Slate Pixel",
        baseColor = 0xFFCBD5E1.toInt(),
        fgColor = 0xFF334155.toInt(),
        subtleColor = 0xFFB8C4D4.toInt(),
        doorColor = 0xFF1E293B.toInt()
    ),
    LAVENDER_DUSK(
        displayName = "Lavender Dusk",
        baseColor = 0xFFC7B8EA.toInt(),
        fgColor = 0xFF422C73.toInt(),
        subtleColor = 0xFFB5A3DF.toInt(),
        doorColor = 0xFF27174A.toInt()
    ),
    OCEAN_DUO(
        displayName = "Ocean Duo",
        baseColor = 0xFF7CC6E8.toInt(),
        fgColor = 0xFF174A6B.toInt(),
        subtleColor = 0xFF69B4D8.toInt(),
        doorColor = 0xFF0C2D44.toInt()
    );

    fun next(): BackgroundTheme {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun forStage(stage: Int): BackgroundTheme {
            return when (stage) {
                in 1..4 -> WARM_TAN
                in 5..8 -> CLAY_SUNSET
                in 9..12 -> MINT_POCKET
                in 13..16 -> SLATE_MONO
                in 17..18 -> LAVENDER_DUSK
                else -> OCEAN_DUO
            }
        }

        fun randomExcluding(current: BackgroundTheme, rng: kotlin.random.Random): BackgroundTheme {
            val candidates = entries.filter { it != current }
            return candidates[rng.nextInt(candidates.size)]
        }
    }
}
