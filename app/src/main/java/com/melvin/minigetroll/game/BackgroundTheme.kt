package com.melvin.minigetroll.game

enum class BackgroundTheme(
    val displayName: String,
    val baseColor: Int
) {
    MIDNIGHT_CYBER("Midnight Cyber", 0xFF181A20.toInt()),
    WATER_STATION_LAB("Water Station Lab", 0xFF0F2027.toInt()),
    SUNSET_LAVA("Sunset Lava", 0xFF2B121A.toInt()),
    TOXIC_SEWER("Toxic Sewer", 0xFF13261C.toInt()),
    SYNTHWAVE_GRID("Synthwave Grid", 0xFF1F1135.toInt()),
    RETRO_GAMEBOY("Retro GameBoy", 0xFF1E241B.toInt());

    fun next(): BackgroundTheme {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun randomExcluding(current: BackgroundTheme, rng: kotlin.random.Random): BackgroundTheme {
            val candidates = entries.filter { it != current }
            return candidates[rng.nextInt(candidates.size)]
        }
    }
}
