package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformKind
import com.melvin.minigetroll.game.Stage1Data.PlatformRect

/**
 * Exact 8 Level Devil blueprint stages (Stages 1-8) + Level Select Door Hub descriptors.
 */
object Stage1To8Data {

    val stageNames = mapOf(
        1 to "SHIFTING SLABS",
        2 to "SPIKE WAVES",
        3 to "CHASING WALL",
        4 to "LETHAL COINS",
        5 to "REVERSE ISLANDS",
        6 to "SHIFTING SPRINGS",
        7 to "PORTAL MAZE",
        8 to "DEVIL FINALE"
    )

    // ==================== LEVEL SELECT DOOR HUB ====================
    object Hub {
        const val START_X = 690f
        const val START_Y = 590f
        val solids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 78f, PlatformKind.CEILING),
            PlatformRect(24f, 630f, 1256f, 720f),
            PlatformRect(135f, 465f, 1145f, 495f),
            PlatformRect(245f, 300f, 1035f, 330f)
        )

        fun doorRectForStage(stage: Int): PlatformRect {
            val col = (stage - 1) % 7
            val row = (stage - 1) / 7
            val spacingX = if (row == 0) 116f else 148f
            val startX = if (row == 0) 264f else 160f
            val left = startX + col * spacingX
            val bottom = when (row) {
                0 -> 300f
                1 -> 465f
                else -> 630f
            }
            return PlatformRect(left, bottom - 84f, left + 56f, bottom)
        }
    }

    // ==================== STAGE 1: Shifting Floor Slabs ====================
    object Stage1 {
        const val START_X = 72f
        const val START_Y = 500f
        val fixedSolids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 130f, PlatformKind.CEILING),
            PlatformRect(24f, 540f, 280f, 720f),
            PlatformRect(540f, 540f, 750f, 720f),
            PlatformRect(990f, 540f, 1256f, 720f)
        )
        val slab1Init = PlatformRect(280f, 540f, 500f, 720f)
        const val SLAB1_SHIFT_X = 100f
        const val SLAB1_TRIGGER_X = 295f

        val slab2Init = PlatformRect(750f, 540f, 960f, 720f)
        const val SLAB2_SHIFT_X = -110f
        const val SLAB2_TRIGGER_X = 740f

        val exitDoor = PlatformRect(1140f, 440f, 1204f, 540f)
    }

    // ==================== STAGE 2: Rolling Spike Waves ====================
    object Stage2 {
        const val START_X = 1148f
        const val START_Y = 500f
        val solids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 160f, PlatformKind.CEILING),
            PlatformRect(24f, 540f, 1256f, 720f)
        )
        const val FLOOR_Y = 540f
        const val WAVE1_TRIGGER_X = 680f
        const val WAVE1_START_X = 220f
        const val WAVE1_VX = 270f

        const val WAVE2_TRIGGER_X = 360f
        const val WAVE2_START_X = 590f
        const val WAVE2_VX = -410f

        val exitDoor = PlatformRect(68f, 440f, 132f, 540f)
    }

    // ==================== STAGE 3: Chasing Spike Wall & Fake Door Spikes ====================
    object Stage3 {
        const val START_X = 1110f
        const val START_Y = 500f
        val solids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 160f, PlatformKind.CEILING),
            PlatformRect(24f, 540f, 1256f, 720f)
        )
        const val FLOOR_Y = 540f
        const val WALL_TRIGGER_X = 1070f
        const val WALL_START_X = 1220f
        const val WALL_WIDTH = 44f

        const val DOOR_SPIKES_TRIGGER_X = 320f
        const val DOOR_SPIKES_LEFT = 152f
        const val DOOR_SPIKES_COUNT = 3
        const val DOOR_SPIKES_WIDTH = 30f
        const val DOOR_SPIKES_HEIGHT = 44f
        const val DOOR_SPIKES_HOLD_SECONDS = 1.0f

        val exitDoor = PlatformRect(68f, 440f, 132f, 540f)
    }

    // ==================== STAGE 4: Lethal Troll Coins ====================
    object Stage4 {
        const val START_X = 64f
        const val START_Y = 540f
        val solids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 110f, PlatformKind.CEILING),
            PlatformRect(24f, 580f, 280f, 720f),
            PlatformRect(280f, 515f, 470f, 720f),
            PlatformRect(470f, 450f, 660f, 720f),
            PlatformRect(660f, 385f, 860f, 720f),
            PlatformRect(860f, 320f, 1256f, 720f)
        )
        val staticCoins = listOf(
            Pair(245f, 505f),
            Pair(375f, 465f),
            Pair(435f, 420f),
            Pair(565f, 400f),
            Pair(625f, 355f),
            Pair(755f, 335f),
            Pair(820f, 290f),
            Pair(970f, 270f),
            Pair(1055f, 270f)
        )
        const val FINAL_STAIRS_TRIGGER_X = 720f
        const val FINAL_STAIRS_TRIGGER_Y = 400f
        const val COIN_WALL_START_X = 520f
        const val COIN_WALL_VX = 270f
        const val COIN_RADIUS = 13f

        val exitDoor = PlatformRect(1156f, 220f, 1220f, 320f)
    }

    // ==================== STAGE 5: Reverse-Control Islands ====================
    object Stage5 {
        const val START_X = 72f
        const val START_Y = 470f
        val solids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 96f, PlatformKind.CEILING),
            PlatformRect(24f, 510f, 230f, 556f),
            PlatformRect(310f, 480f, 510f, 526f),
            PlatformRect(600f, 450f, 800f, 496f),
            PlatformRect(890f, 480f, 1256f, 526f)
        )
        val checkpointXs = listOf(270f, 555f, 845f)
        val exitDoor = PlatformRect(1152f, 380f, 1216f, 480f)
    }

    // ==================== STAGE 6: Shifting Bounce Springs ====================
    object Stage6 {
        const val START_X = 72f
        const val START_Y = 500f
        val solids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 96f, PlatformKind.CEILING),
            PlatformRect(24f, 540f, 185f, 720f),
            PlatformRect(1095f, 460f, 1256f, 720f)
        )
        val initialSpringXs = listOf(240f, 440f, 640f, 840f)
        val springShiftDeltas = listOf(64f, 0f, 64f, 128f)
        const val SPRING_TOP = 540f
        const val SPRING_WIDTH = 64f
        const val SPRING_HEIGHT = 22f
        const val SPRING_LAUNCH_VY = -790f
        const val SHIFT_TRIGGER_X = 335f

        val exitDoor = PlatformRect(1152f, 360f, 1216f, 460f)
    }

    // ==================== STAGE 7: Animated Warp Portal Maze ====================
    object Stage7 {
        const val START_X = 72f
        const val START_Y = 540f
        val solids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 96f, PlatformKind.CEILING),
            PlatformRect(24f, 580f, 300f, 624f),
            PlatformRect(24f, 270f, 320f, 310f),
            PlatformRect(440f, 220f, 780f, 260f),
            PlatformRect(450f, 530f, 820f, 570f),
            PlatformRect(920f, 440f, 1256f, 480f),
            PlatformRect(930f, 220f, 1256f, 260f)
        )

        data class PortalNodeSpec(
            val id: Int,
            val rect: PlatformRect,
            val destX: Float,
            val destY: Float,
            val isSingleUse: Boolean = true,
            val isShifting: Boolean = false,
            val shiftOffsetX: Float = 0f
        )

        val portals = listOf(
            // Portal 0: bottom-left -> top-left
            PortalNodeSpec(0, PlatformRect(210f, 492f, 254f, 580f), destX = 68f, destY = 230f),
            // Portal 1: top-left -> center-top
            PortalNodeSpec(1, PlatformRect(250f, 182f, 294f, 270f), destX = 480f, destY = 180f),
            // Portal 2: center-top -> lower-mid
            PortalNodeSpec(2, PlatformRect(710f, 132f, 754f, 220f), destX = 490f, destY = 490f),
            // Portal 3: lower-mid -> mid-right (shifting portal!)
            PortalNodeSpec(3, PlatformRect(700f, 442f, 744f, 530f), destX = 960f, destY = 400f, isSingleUse = false, isShifting = true, shiftOffsetX = -135f),
            // Portal 4: mid-right -> decoy back to bottom-left (troll single-use!)
            PortalNodeSpec(4, PlatformRect(1010f, 352f, 1054f, 440f), destX = 80f, destY = 540f),
            // Portal 5: far mid-right -> top-right EXIT balcony
            PortalNodeSpec(5, PlatformRect(1175f, 352f, 1219f, 440f), destX = 970f, destY = 180f)
        )

        val exitDoor = PlatformRect(1160f, 120f, 1224f, 220f)
    }

    // ==================== STAGE 8: Level Devil 10-Phase Finale ====================
    object Stage8 {
        const val START_X = 82f
        const val START_Y = 500f
        val mainSolids = listOf(
            PlatformRect(0f, 0f, 24f, 720f, PlatformKind.WALL),
            PlatformRect(1256f, 0f, 1280f, 720f, PlatformKind.WALL),
            PlatformRect(0f, 0f, 1280f, 140f, PlatformKind.CEILING),
            PlatformRect(210f, 540f, 1256f, 720f)
        )
        val leftSlidingFloor = PlatformRect(24f, 540f, 210f, 720f)
        const val FLOOR_Y = 540f

        val sawTriggersX = listOf(190f, 380f, 560f)
        val sawStartXs = listOf(350f, 550f, 760f)
        const val SAW_RADIUS = 24f
        const val SAW_VX = -245f

        const val SPIKE_WAVE_TRIGGER_X = 640f
        const val SPIKE_WAVE_LEFT = 320f
        const val SPIKE_WAVE_COUNT = 19
        const val SPIKE_WAVE_WIDTH = 30f
        const val SPIKE_WAVE_HEIGHT = 42f

        const val BAIT_PORTAL_X = 980f
        const val BAIT_PORTAL_W = 46f
        const val BAIT_PORTAL_H = 88f

        const val RIGHT_DOOR_X = 1140f
        const val LEFT_DOOR_X = 58f
        const val DOOR_TOP = 440f
        const val DOOR_WIDTH = 64f
        const val DOOR_HEIGHT = 100f
        const val RIGHT_DOOR_TRIGGER_X = 1050f
        const val LEFT_FLOOR_SLIDE_TRIGGER_X = 245f
    }
}

// ==================== STAGE 1-8 RUNTIME STATE CLASSES ====================

data class ShiftingSlabState(
    var left: Float,
    var top: Float,
    var right: Float,
    var bottom: Float,
    val targetLeft: Float,
    var triggered: Boolean = false,
    var vanished: Boolean = false,
    var timer: Float = 0f
)

data class SpikeWaveState(
    var triggered: Boolean = false,
    var x: Float = 0f,
    var vx: Float = 0f,
    var popProgress: Float = 0f
)

data class ChasingSpikeWallState(
    var active: Boolean = false,
    var x: Float = Stage1To8Data.Stage3.WALL_START_X,
    var vx: Float = 0f
)

data class DoorPopupSpikesState(
    var triggered: Boolean = false,
    var retracted: Boolean = false,
    var timer: Float = 0f,
    var currentHeight: Float = 0f
)

data class TrollCoin(
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    val radius: Float = Stage1To8Data.Stage4.COIN_RADIUS
)

data class ShiftingSpringState(
    var x: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val targetX: Float,
    var shifted: Boolean = false
)

data class AnimatedPortalNodeState(
    val spec: Stage1To8Data.Stage7.PortalNodeSpec,
    var currentLeft: Float = spec.rect.left,
    var used: Boolean = false,
    var shifted: Boolean = false
) {
    val currentRight: Float get() = currentLeft + spec.rect.width
    val top: Float get() = spec.rect.top
    val bottom: Float get() = spec.rect.bottom
}

data class FinaleSawState(
    var triggered: Boolean = false,
    var x: Float,
    var y: Float = Stage1To8Data.Stage8.FLOOR_Y + 26f,
    var vx: Float = Stage1To8Data.Stage8.SAW_VX,
    var angle: Float = 0f
)

data class Stage8FinaleState(
    val saws: MutableList<FinaleSawState> = mutableListOf(),
    var spikeWaveTriggered: Boolean = false,
    var spikeWaveElapsed: Float = 0f,
    val spikeHeights: FloatArray = FloatArray(Stage1To8Data.Stage8.SPIKE_WAVE_COUNT),
    var baitPortalActive: Boolean = false,
    var baitPortalTop: Float = Stage1To8Data.Stage8.FLOOR_Y + 40f,
    var doorLeft: Float = Stage1To8Data.Stage8.RIGHT_DOOR_X,
    var doorTop: Float = Stage1To8Data.Stage8.DOOR_TOP,
    var doorDashedRight: Boolean = false,
    var doorOnLeftWall: Boolean = false,
    var leftFloorSlideTriggered: Boolean = false,
    var leftFloorOffsetX: Float = 0f
)
