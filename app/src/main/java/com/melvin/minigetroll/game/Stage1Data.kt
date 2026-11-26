package com.melvin.minigetroll.game

/**
 * Virtual 16:9 coordinate space for Stage 1 (auto-scaled to fit any phone screen cleanly).
 */
object Stage1Data {
    const val WORLD_WIDTH = 1280f
    const val WORLD_HEIGHT = 720f

    const val PLAYER_START_X = 96f
    const val PLAYER_START_Y = 476f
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
        FAKE_GREEN_BRIDGE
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
        // Solid starting floor
        PlatformRect(left = 36f, top = 520f, right = 300f, bottom = 650f),
        // Middle island
        PlatformRect(left = 476f, top = 496f, right = 768f, bottom = 650f),
        // Final floor leading to EXIT door
        PlatformRect(left = 886f, top = 520f, right = 1244f, bottom = 650f)
    )

    // Trap 1: Normal-looking green bridge platform that suddenly falls when stepped on
    val fakeFloorInitial = PlatformRect(
        left = 300f,
        top = 520f,
        right = 476f,
        bottom = 552f,
        kind = PlatformKind.FAKE_GREEN_BRIDGE
    )

    // Trap 2: Floating blue "5GAL" water gallon that drops rapidly when player walks underneath
    const val GALLON_INIT_X = 594f
    const val GALLON_INIT_Y = 124f
    const val GALLON_WIDTH = 56f
    const val GALLON_HEIGHT = 76f
    const val GALLON_TRIGGER_LEFT = 556f
    const val GALLON_TRIGGER_RIGHT = 688f

    // Trap 3: Hidden red spikes on the ground that suddenly pop up right before the EXIT door
    val popupSpikesSpec = SpikeStrip(
        left = 1012f,
        baseY = 520f,
        count = 3,
        spikeWidth = 28f,
        spikeHeight = 42f
    )
    const val POPUP_SPIKES_TRIGGER_X = 958f

    // Static pit warning spikes below Gap 2 to reinforce lethal chasm
    val pitSpikes = listOf(
        SpikeStrip(left = 778f, baseY = 716f, count = 3, spikeWidth = 30f, spikeHeight = 36f)
    )

    // EXIT door on the final floor
    val exitDoor = PlatformRect(
        left = 1152f,
        top = 420f,
        right = 1216f,
        bottom = 520f
    )
}
