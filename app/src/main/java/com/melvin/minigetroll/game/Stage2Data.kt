package com.melvin.minigetroll.game

/**
 * Virtual 16:9 coordinate space for Stage 2 (IWBTG-style traps + Save Box).
 */
object Stage2Data {
    const val PLAYER_START_X = 56f
    const val PLAYER_START_Y = 476f

    val solidPlatforms = listOf(
        // Left starting platform
        Stage1Data.PlatformRect(left = 24f, top = 520f, right = 180f, bottom = 650f),
        // First bridge (patrolled by Moving Spikes)
        Stage1Data.PlatformRect(left = 180f, top = 520f, right = 436f, bottom = 556f),
        // Middle platform (Save Box + Slamming Ceiling Block)
        Stage1Data.PlatformRect(left = 480f, top = 500f, right = 820f, bottom = 650f),
        // Pre-door ledge on the right
        Stage1Data.PlatformRect(left = 880f, top = 520f, right = 990f, bottom = 650f),
        // Far-right catch ledge after hidden spike pit
        Stage1Data.PlatformRect(left = 1162f, top = 496f, right = 1264f, bottom = 650f),
        // Spike pit floor (below hidden cover)
        Stage1Data.PlatformRect(left = 990f, top = 638f, right = 1162f, bottom = 680f)
    )

    // Real "SAVE" box halfway across the stage on the middle platform
    const val SAVE_BOX_X = 532f
    const val SAVE_BOX_Y = 446f
    const val SAVE_BOX_SIZE = 42f
    const val SAVE_RESPAWN_X = 537f
    const val SAVE_RESPAWN_Y = 460f

    // Trap 1: Moving Spikes patrolling horizontally across the first bridge
    const val MOVING_SPIKES_MIN_X = 196f
    const val MOVING_SPIKES_MAX_X = 372f
    const val MOVING_SPIKES_BASE_Y = 520f
    const val MOVING_SPIKES_COUNT = 2
    const val MOVING_SPIKES_WIDTH = 26f
    const val MOVING_SPIKES_HEIGHT = 38f
    const val MOVING_SPIKES_SPEED = 170f

    // Trap 2: Heavy stone ceiling block above middle platform
    const val SLAM_BLOCK_X = 640f
    const val SLAM_BLOCK_REST_Y = 140f
    const val SLAM_BLOCK_WIDTH = 100f
    const val SLAM_BLOCK_HEIGHT = 72f
    const val SLAM_BLOCK_FLOOR_Y = 500f
    const val SLAM_BLOCK_TRIGGER_LEFT = 628f
    const val SLAM_BLOCK_TRIGGER_RIGHT = 752f

    // Trap 3: Hidden spike pit cover + Troll Moving EXIT Door
    val hiddenPitCover = Stage1Data.PlatformRect(
        left = 990f,
        top = 520f,
        right = 1162f,
        bottom = 552f
    )
    val hiddenPitSpikes = Stage1Data.SpikeStrip(
        left = 994f,
        baseY = 638f,
        count = 5,
        spikeWidth = 33f,
        spikeHeight = 40f
    )

    const val DOOR_INIT_LEFT = 1000f
    const val DOOR_INIT_TOP = 420f
    const val DOOR_WIDTH = 64f
    const val DOOR_HEIGHT = 100f
    const val DOOR_TARGET_LEFT = 1184f
    const val DOOR_TARGET_TOP = 396f
    const val DOOR_TRIGGER_DISTANCE = 120f
}
