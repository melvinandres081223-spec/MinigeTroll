package com.melvin.minigetroll.game

/**
 * Virtual 16:9 coordinate space for Stage 3 (Invisible Blocks, Reverse-Gravity Zone, Fake Save Ambush).
 */
object Stage3Data {
    const val PLAYER_START_X = 52f
    const val PLAYER_START_Y = 476f

    val solidPlatforms = listOf(
        // Starting platform (before first pit)
        Stage1Data.PlatformRect(left = 24f, top = 520f, right = 186f, bottom = 650f),
        // Second platform (real SAVE box right after first obstacle)
        Stage1Data.PlatformRect(left = 376f, top = 496f, right = 540f, bottom = 650f),
        // Middle floor under & after Reverse-Gravity Zone
        Stage1Data.PlatformRect(left = 540f, top = 520f, right = 860f, bottom = 650f),
        // Ceiling stone beam above Reverse-Gravity Zone (holds ceiling spikes)
        Stage1Data.PlatformRect(left = 595f, top = 60f, right = 805f, bottom = 108f),
        // Final platform (Fake Save? ambush + EXIT door)
        Stage1Data.PlatformRect(left = 910f, top = 520f, right = 1256f, bottom = 650f)
    )

    // Trap 1: Invisible Jump-Blocker Blocks floating mid-air above the first pit (x: 186..376)
    val invisibleBlockerBlocks = listOf(
        Stage1Data.PlatformRect(left = 202f, top = 368f, right = 296f, bottom = 414f),
        Stage1Data.PlatformRect(left = 304f, top = 326f, right = 368f, bottom = 372f)
    )

    // Real SAVE box after the first obstacle
    const val SAVE_BOX_X = 442f
    const val SAVE_BOX_Y = 442f
    const val SAVE_BOX_SIZE = 42f
    const val SAVE_RESPAWN_X = 447f
    const val SAVE_RESPAWN_Y = 456f

    // Trap 2: Glowing purple Reverse-Gravity Zone in the middle of the stage
    const val GRAVITY_ZONE_LEFT = 610f
    const val GRAVITY_ZONE_TOP = 108f
    const val GRAVITY_ZONE_RIGHT = 790f
    const val GRAVITY_ZONE_BOTTOM = 520f

    // Downward-pointing ceiling spikes above the Reverse-Gravity Zone
    val ceilingSpikes = Stage1Data.SpikeStrip(
        left = 604f,
        baseY = 108f,
        count = 6,
        spikeWidth = 32f,
        spikeHeight = 40f
    )

    // Trap 3: Decoy red "SAVE?" box near the end that launches a fast horizontal 5GAL gallon
    const val FAKE_SAVE_X = 974f
    const val FAKE_SAVE_Y = 466f
    const val FAKE_SAVE_SIZE = 42f

    const val AMBUSH_GALLON_START_X = 1265f
    const val AMBUSH_GALLON_Y = 446f
    const val AMBUSH_GALLON_SPEED_X = -650f

    // Real EXIT door at the end of Stage 3
    val exitDoor = Stage1Data.PlatformRect(
        left = 1172f,
        top = 420f,
        right = 1236f,
        bottom = 520f
    )
}
