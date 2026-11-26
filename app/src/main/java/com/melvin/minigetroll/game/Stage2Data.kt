package com.melvin.minigetroll.game

/**
 * Multi-tiered 3-story puzzle chamber for Stage 2:
 * Top bridge with moving spikes -> Right drop shaft -> Mid slamming ceiling block & Save -> Left drop shaft -> Basement moving door.
 */
object Stage2Data {
    const val PLAYER_START_X = 64f
    const val PLAYER_START_Y = 176f

    val solidPlatforms = listOf(
        // Tier 1 (Top Story): Start & Moving Spikes Bridge & Right Landing
        Stage1Data.PlatformRect(left = 24f, top = 220f, right = 200f, bottom = 254f),
        Stage1Data.PlatformRect(left = 200f, top = 220f, right = 580f, bottom = 254f),
        Stage1Data.PlatformRect(left = 635f, top = 220f, right = 1045f, bottom = 254f),
        // Tier 2 (Middle Story): Right catch & Slamming Block + Save Balcony
        Stage1Data.PlatformRect(left = 950f, top = 420f, right = 1256f, bottom = 454f),
        Stage1Data.PlatformRect(left = 330f, top = 420f, right = 900f, bottom = 454f),
        // Tier 3 (Basement): Left catch, pit floor, and right EXIT ledge
        Stage1Data.PlatformRect(left = 24f, top = 620f, right = 560f, bottom = 668f),
        Stage1Data.PlatformRect(left = 560f, top = 706f, right = 760f, bottom = 720f),
        Stage1Data.PlatformRect(left = 760f, top = 620f, right = 1256f, bottom = 668f)
    )

    // Real "SAVE" box on the middle story after clearing the slamming ceiling block
    const val SAVE_BOX_X = 415f
    const val SAVE_BOX_Y = 366f
    const val SAVE_BOX_SIZE = 42f
    const val SAVE_RESPAWN_X = 420f
    const val SAVE_RESPAWN_Y = 380f

    // Trap 1: Moving Spikes patrolling horizontally across the upper bridge
    const val MOVING_SPIKES_MIN_X = 230f
    const val MOVING_SPIKES_MAX_X = 490f
    const val MOVING_SPIKES_BASE_Y = 220f
    const val MOVING_SPIKES_COUNT = 2
    const val MOVING_SPIKES_WIDTH = 26f
    const val MOVING_SPIKES_HEIGHT = 38f
    const val MOVING_SPIKES_SPEED = 175f

    // Trap 2: Heavy stone ceiling block suspended under upper story above middle platform
    const val SLAM_BLOCK_X = 670f
    const val SLAM_BLOCK_REST_Y = 254f
    const val SLAM_BLOCK_WIDTH = 96f
    const val SLAM_BLOCK_HEIGHT = 64f
    const val SLAM_BLOCK_FLOOR_Y = 420f
    const val SLAM_BLOCK_TRIGGER_LEFT = 655f
    const val SLAM_BLOCK_TRIGGER_RIGHT = 780f

    // Trap 3: Hidden basement spike pit cover + Troll Moving EXIT Door
    val hiddenPitCover = Stage1Data.PlatformRect(
        left = 560f,
        top = 620f,
        right = 760f,
        bottom = 652f
    )
    val hiddenPitSpikes = Stage1Data.SpikeStrip(
        left = 564f,
        baseY = 706f,
        count = 6,
        spikeWidth = 32f,
        spikeHeight = 40f
    )

    const val DOOR_INIT_LEFT = 610f
    const val DOOR_INIT_TOP = 520f
    const val DOOR_WIDTH = 64f
    const val DOOR_HEIGHT = 100f
    const val DOOR_TARGET_LEFT = 1150f
    const val DOOR_TARGET_TOP = 520f
    const val DOOR_TRIGGER_DISTANCE = 120f
}
