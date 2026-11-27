package com.melvin.minigetroll.game

/**
 * Virtual 16:9 coordinate space and shared geometry primitives.
 */
object Stage1Data {
    const val WORLD_WIDTH = 1280f
    const val WORLD_HEIGHT = 720f

    const val PLAYER_START_X = 64f
    const val PLAYER_START_Y = 556f
    const val PLAYER_WIDTH = 32f
    const val PLAYER_HEIGHT = 40f

    data class PlatformRect(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
        val kind: PlatformKind = PlatformKind.STONE
    ) {
        val width: Float get() = right - left
        val height: Float get() = bottom - top
    }

    enum class PlatformKind {
        STONE,
        FAKE_GREEN_BRIDGE,
        WALL,
        CEILING
    }

    data class SpikeStrip(
        val left: Float,
        val baseY: Float,
        val count: Int,
        val spikeWidth: Float = 28f,
        val spikeHeight: Float = 40f
    ) {
        val right: Float get() = left + count * spikeWidth
    }

    val solidPlatforms = listOf(
        // Lower-left starting floor
        PlatformRect(left = 24f, top = 600f, right = 320f, bottom = 680f),
        // Lower-middle safe floor (after fake green bridge)
        PlatformRect(left = 480f, top = 600f, right = 740f, bottom = 680f),
        // Lower-right exit corridor floor
        PlatformRect(left = 830f, top = 600f, right = 1256f, bottom = 680f),
        // Stepping ledge 1 (105px up from lower floor, 100px open right of upper balcony)
        PlatformRect(left = 660f, top = 495f, right = 810f, bottom = 528f),
        // Stepping ledge 2 (80px up from Step 1, 65px below upper story)
        PlatformRect(left = 820f, top = 415f, right = 950f, bottom = 448f),
        // Optional upper-right "HERE" trap ledge (152px / 3.8x clearance above lower floor)
        PlatformRect(left = 1010f, top = 415f, right = 1230f, bottom = 448f, kind = PlatformKind.CEILING),
        // Upper story balcony (U-turn corridor leading left to paired switches)
        PlatformRect(left = 24f, top = 350f, right = 710f, bottom = 386f)
    )

    // Trap 1: Normal-looking green bridge platform that suddenly falls when stepped on
    val fakeFloorInitial = PlatformRect(
        left = 320f,
        top = 600f,
        right = 480f,
        bottom = 632f,
        kind = PlatformKind.FAKE_GREEN_BRIDGE
    )

    // Trap 2: Floating blue "5GAL" water gallon on the upper story that drops when player walks underneath
    const val GALLON_INIT_X = 560f
    const val GALLON_INIT_Y = 92f
    const val GALLON_WIDTH = 56f
    const val GALLON_HEIGHT = 76f
    const val GALLON_TRIGGER_LEFT = 515f
    const val GALLON_TRIGGER_RIGHT = 655f
    const val GALLON_LAND_Y = 350f

    // Trap 3: Hidden red spikes in open-sky section of lower floor before the gated EXIT alcove
    val popupSpikesSpec = SpikeStrip(
        left = 885f,
        baseY = 600f,
        count = 3,
        spikeWidth = 28f,
        spikeHeight = 36f
    )
    const val POPUP_SPIKES_TRIGGER_X = 850f

    // Static pit warning spikes below lower gaps
    val pitSpikes = listOf(
        SpikeStrip(left = 328f, baseY = 716f, count = 4, spikeWidth = 36f, spikeHeight = 36f),
        SpikeStrip(left = 744f, baseY = 716f, count = 3, spikeWidth = 28f, spikeHeight = 36f)
    )

    // EXIT door behind the Yellow Energy Gate on the lower-right alcove
    val exitDoor = PlatformRect(
        left = 1164f,
        top = 512f,
        right = 1226f,
        bottom = 600f
    )
}
