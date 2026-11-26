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
        PlatformRect(left = 480f, top = 600f, right = 730f, bottom = 680f),
        // Lower-right exit corridor floor
        PlatformRect(left = 830f, top = 600f, right = 1256f, bottom = 680f),
        // Mid-tier balcony step up to upper story (left side of exit alcove roof)
        PlatformRect(left = 920f, top = 476f, right = 1060f, bottom = 510f),
        // Upper-right "HERE" trap ledge forming roof over exit alcove
        PlatformRect(left = 1060f, top = 476f, right = 1256f, bottom = 510f, kind = PlatformKind.CEILING),
        // Upper story floor (U-turn corridor leading left to paired switches)
        PlatformRect(left = 24f, top = 340f, right = 840f, bottom = 376f)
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
    const val GALLON_LAND_Y = 340f

    // Trap 3: Hidden red spikes on the lower floor that suddenly pop up before the gated EXIT door
    val popupSpikesSpec = SpikeStrip(
        left = 942f,
        baseY = 600f,
        count = 3,
        spikeWidth = 28f,
        spikeHeight = 40f
    )
    const val POPUP_SPIKES_TRIGGER_X = 900f

    // Static pit warning spikes below lower gaps
    val pitSpikes = listOf(
        SpikeStrip(left = 328f, baseY = 716f, count = 4, spikeWidth = 36f, spikeHeight = 36f),
        SpikeStrip(left = 736f, baseY = 716f, count = 3, spikeWidth = 30f, spikeHeight = 36f)
    )

    // EXIT door behind the Yellow Energy Gate on the lower-right alcove
    val exitDoor = PlatformRect(
        left = 1164f,
        top = 512f,
        right = 1226f,
        bottom = 600f
    )
}
