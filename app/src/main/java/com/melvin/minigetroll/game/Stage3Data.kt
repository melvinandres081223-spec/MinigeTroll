package com.melvin.minigetroll.game

/**
 * Multi-tiered chamber for Stage 3:
 * Bottom invisible-blocker jump -> Reverse-Gravity ascent shaft -> Upper Save balcony ->
 * Vertical Screen-Wrap drop shaft -> Lower-right alcove with ambush decoy -> Upper-right EXIT climb.
 */
object Stage3Data {
    const val PLAYER_START_X = 64f
    const val PLAYER_START_Y = 556f

    val solidPlatforms = listOf(
        // Bottom-left starting floor
        Stage1Data.PlatformRect(left = 24f, top = 600f, right = 200f, bottom = 680f),
        // Reverse-Gravity shaft floor & ceiling
        Stage1Data.PlatformRect(left = 360f, top = 600f, right = 580f, bottom = 680f),
        Stage1Data.PlatformRect(left = 360f, top = 72f, right = 580f, bottom = 110f, kind = Stage1Data.PlatformKind.CEILING),
        // Upper-mid Save balcony overlooking the wrap shaft
        Stage1Data.PlatformRect(left = 580f, top = 230f, right = 810f, bottom = 266f),
        // Vertical dividing wall blocking direct jump to EXIT (forces screen-wrap route)
        Stage1Data.PlatformRect(left = 1035f, top = 72f, right = 1070f, bottom = 410f, kind = Stage1Data.PlatformKind.WALL),
        // Lower-right catch alcove after wrapping through the pit
        Stage1Data.PlatformRect(left = 995f, top = 580f, right = 1256f, bottom = 630f),
        // Step-up climbing ledges to the EXIT alcove
        Stage1Data.PlatformRect(left = 1170f, top = 455f, right = 1256f, bottom = 488f),
        Stage1Data.PlatformRect(left = 1070f, top = 340f, right = 1175f, bottom = 374f)
    )

    // Trap 1: Invisible Jump-Blocker Blocks floating mid-air above the first pit (x: 200..360)
    val invisibleBlockerBlocks = listOf(
        Stage1Data.PlatformRect(left = 215f, top = 445f, right = 295f, bottom = 485f),
        Stage1Data.PlatformRect(left = 305f, top = 405f, right = 360f, bottom = 445f)
    )

    // Real SAVE box on the upper-mid balcony
    const val SAVE_BOX_X = 665f
    const val SAVE_BOX_Y = 176f
    const val SAVE_BOX_SIZE = 42f
    const val SAVE_RESPAWN_X = 615f
    const val SAVE_RESPAWN_Y = 190f

    // Trap 2: Glowing purple Reverse-Gravity shaft lifting player to the upper balcony
    const val GRAVITY_ZONE_LEFT = 360f
    const val GRAVITY_ZONE_TOP = 110f
    const val GRAVITY_ZONE_RIGHT = 580f
    const val GRAVITY_ZONE_BOTTOM = 600f

    // Downward-pointing ceiling spikes above the Reverse-Gravity shaft
    val ceilingSpikes = Stage1Data.SpikeStrip(
        left = 400f,
        baseY = 110f,
        count = 4,
        spikeWidth = 32f,
        spikeHeight = 38f
    )

    // Trap 3: Decoy box on the wrap-catch alcove that launches a fast horizontal 5GAL gallon
    const val FAKE_SAVE_X = 1070f
    const val FAKE_SAVE_Y = 526f
    const val FAKE_SAVE_SIZE = 42f

    const val AMBUSH_GALLON_START_X = 1265f
    const val AMBUSH_GALLON_Y = 504f
    const val AMBUSH_GALLON_SPEED_X = -650f

    // Real EXIT door on the upper-right climb
    val exitDoor = Stage1Data.PlatformRect(
        left = 1095f,
        top = 240f,
        right = 1159f,
        bottom = 340f
    )
}
