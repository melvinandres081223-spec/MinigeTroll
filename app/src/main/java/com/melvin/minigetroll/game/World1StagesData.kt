package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformRect
import com.melvin.minigetroll.game.Stage1Data.SpikeStrip

/**
 * Geometry and trap layouts for World 1 Stages 4 through 10 (1280x720 virtual space).
 */
object World1StagesData {

    data class ConveyorSpec(
        val rect: PlatformRect,
        val pushSpeed: Float
    )

    data class LaserSpec(
        val x: Float,
        val top: Float,
        val bottom: Float,
        val phaseOffset: Float
    )

    // ==================== STAGE 4: Gallon Barrage & Fake Save ====================
    object Stage4 {
        const val START_X = 56f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 260f, 650f),
            PlatformRect(310f, 500f, 700f, 650f),
            PlatformRect(520f, 376f, 660f, 406f), // Upper ledge hiding real SAVE
            PlatformRect(980f, 496f, 1250f, 650f)
        )
        val disappearingBridge = PlatformRect(700f, 500f, 940f, 532f)
        const val FAKE_SAVE_X = 564f
        const val FAKE_SAVE_Y = 446f
        const val REAL_SAVE_X = 568f
        const val REAL_SAVE_Y = 322f
        const val REAL_SAVE_RESPAWN_X = 540f
        const val REAL_SAVE_RESPAWN_Y = 336f
        val exitDoor = PlatformRect(1168f, 396f, 1232f, 496f)
        const val GALLON_LOW_Y = 428f
        const val GALLON_HIGH_Y = 336f
        const val GALLON_SPEED_X = -430f
    }

    // ==================== STAGE 5: Conveyor Floors & Slippery Jumps ====================
    object Stage5 {
        const val START_X = 54f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 180f, 650f),
            PlatformRect(560f, 496f, 730f, 650f), // Safe Save island
            PlatformRect(1110f, 500f, 1256f, 650f)
        )
        val conveyors = listOf(
            ConveyorSpec(PlatformRect(220f, 520f, 520f, 558f), pushSpeed = 195f),
            ConveyorSpec(PlatformRect(770f, 510f, 1070f, 548f), pushSpeed = -205f)
        )
        val conveyorSpikes = SpikeStrip(left = 468f, baseY = 520f, count = 2, spikeWidth = 26f, spikeHeight = 38f)
        const val SAVE_X = 620f
        const val SAVE_Y = 442f
        const val SAVE_RESPAWN_X = 584f
        const val SAVE_RESPAWN_Y = 456f

        val droppingCeilingSpikes = SpikeStrip(left = 1030f, baseY = 120f, count = 4, spikeWidth = 30f, spikeHeight = 40f)
        const val CEILING_SPIKES_INIT_Y = 120f
        const val CEILING_SPIKES_TARGET_Y = 300f
        const val CEILING_SPIKES_TRIGGER_X = 1015f
        val exitDoor = PlatformRect(1180f, 400f, 1244f, 500f)
    }

    // ==================== STAGE 6: Invisible Maze & Fake Exit ====================
    object Stage6 {
        const val START_X = 56f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 190f, 650f),
            PlatformRect(556f, 456f, 684f, 510f), // Middle visible Save island
            PlatformRect(1130f, 336f, 1256f, 368f) // Upper-right real EXIT ledge
        )
        val invisibleMazeBlocks = listOf(
            PlatformRect(245f, 486f, 345f, 518f),
            PlatformRect(400f, 430f, 500f, 462f),
            PlatformRect(370f, 310f, 450f, 344f), // Troll overhead bonk block
            PlatformRect(740f, 420f, 840f, 452f),
            PlatformRect(895f, 468f, 995f, 500f)
        )
        val pitSpikes = listOf(
            SpikeStrip(left = 200f, baseY = 716f, count = 26, spikeWidth = 33f, spikeHeight = 36f)
        )
        const val SAVE_X = 600f
        const val SAVE_Y = 402f
        const val SAVE_RESPAWN_X = 568f
        const val SAVE_RESPAWN_Y = 416f

        val fakeExitFloor = PlatformRect(1070f, 520f, 1185f, 556f)
        val fakeExitDoor = PlatformRect(1100f, 420f, 1164f, 520f)
        val fakeExitPitSpikes = SpikeStrip(left = 1075f, baseY = 708f, count = 3, spikeWidth = 34f, spikeHeight = 40f)
        val realExitDoor = PlatformRect(1176f, 236f, 1240f, 336f)
    }

    // ==================== STAGE 7: Double Reverse-Gravity ====================
    object Stage7 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 160f, 650f),
            // Zone 1 floor & ceiling
            PlatformRect(190f, 520f, 540f, 650f),
            PlatformRect(190f, 60f, 540f, 108f),
            // Middle Save island
            PlatformRect(560f, 496f, 710f, 650f),
            // Zone 2 floor & ceiling
            PlatformRect(730f, 520f, 1090f, 650f),
            PlatformRect(730f, 60f, 1090f, 108f),
            // Final EXIT ledge
            PlatformRect(1120f, 480f, 1256f, 650f)
        )
        val gravityZones = listOf(
            PlatformRect(205f, 108f, 525f, 520f),
            PlatformRect(745f, 108f, 1075f, 520f)
        )
        val floorSpikes = listOf(
            SpikeStrip(left = 310f, baseY = 520f, count = 4, spikeWidth = 30f, spikeHeight = 38f),
            SpikeStrip(left = 760f, baseY = 520f, count = 3, spikeWidth = 30f, spikeHeight = 38f),
            SpikeStrip(left = 980f, baseY = 520f, count = 3, spikeWidth = 30f, spikeHeight = 38f)
        )
        val ceilingSpikes = listOf(
            SpikeStrip(left = 205f, baseY = 108f, count = 3, spikeWidth = 32f, spikeHeight = 38f),
            SpikeStrip(left = 430f, baseY = 108f, count = 3, spikeWidth = 32f, spikeHeight = 38f),
            SpikeStrip(left = 860f, baseY = 108f, count = 4, spikeWidth = 32f, spikeHeight = 38f)
        )
        const val SAVE_X = 614f
        const val SAVE_Y = 442f
        const val SAVE_RESPAWN_X = 580f
        const val SAVE_RESPAWN_Y = 456f
        val exitDoor = PlatformRect(1172f, 380f, 1236f, 480f)
    }

    // ==================== STAGE 8: Crumbling Tower ====================
    object Stage8 {
        const val START_X = 80f
        const val START_Y = 566f
        val solids = listOf(
            PlatformRect(40f, 610f, 280f, 700f), // Base floor
            PlatformRect(730f, 280f, 870f, 312f), // Mid-climb Save ledge
            PlatformRect(1080f, 184f, 1248f, 220f) // Top EXIT ledge
        )
        val crumblePlatforms = listOf(
            PlatformRect(310f, 540f, 450f, 568f),
            PlatformRect(140f, 460f, 280f, 488f),
            PlatformRect(340f, 380f, 480f, 408f),
            PlatformRect(540f, 320f, 680f, 348f),
            PlatformRect(910f, 224f, 1040f, 252f)
        )
        const val CRUMBLE_DELAY = 0.40f
        const val CRUMBLE_RESPAWN = 2.2f
        const val SAVE_X = 780f
        const val SAVE_Y = 226f
        const val SAVE_RESPAWN_X = 746f
        const val SAVE_RESPAWN_Y = 240f
        val exitDoor = PlatformRect(1164f, 84f, 1228f, 184f)
        val rainLanesX = listOf(230f, 400f, 590f, 830f, 970f)
    }

    // ==================== STAGE 9: Laser & Speed Trap Gauntlet ====================
    object Stage9 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 180f, 650f),
            PlatformRect(230f, 500f, 390f, 650f),
            PlatformRect(440f, 480f, 600f, 650f),
            PlatformRect(645f, 500f, 790f, 650f), // Save island
            PlatformRect(830f, 510f, 1256f, 650f) // Final sprint
        )
        val lasers = listOf(
            LaserSpec(x = 310f, top = 160f, bottom = 500f, phaseOffset = 0.0f),
            LaserSpec(x = 520f, top = 140f, bottom = 480f, phaseOffset = 0.95f)
        )
        const val SAVE_X = 696f
        const val SAVE_Y = 446f
        const val SAVE_RESPAWN_X = 662f
        const val SAVE_RESPAWN_Y = 460f
        val sprintSpikes = listOf(
            SpikeStrip(left = 945f, baseY = 510f, count = 1, spikeWidth = 28f, spikeHeight = 36f),
            SpikeStrip(left = 1065f, baseY = 510f, count = 1, spikeWidth = 28f, spikeHeight = 36f)
        )
        const val WALL_TRIGGER_X = 795f
        const val WALL_START_X = 630f
        const val WALL_SPEED = 255f
        const val WALL_WIDTH = 44f
        val exitDoor = PlatformRect(1172f, 410f, 1236f, 510f)
    }

    // ==================== STAGE 10: World 1 Boss — Giant Angry Gallon King ====================
    object Stage10 {
        const val START_X = 70f
        const val START_Y = 496f
        val leftSafeFloor = PlatformRect(24f, 540f, 315f, 650f)
        val bossPedestal = PlatformRect(925f, 540f, 1256f, 650f)
        val droppableFloors = listOf(
            PlatformRect(325f, 540f, 615f, 650f),
            PlatformRect(625f, 540f, 915f, 650f)
        )
        const val BOSS_X = 980f
        const val BOSS_Y = 240f
        const val BOSS_WIDTH = 190f
        const val BOSS_HEIGHT = 300f
        const val BOSS_MAX_HP = 30
        val victoryExitDoor = PlatformRect(1120f, 440f, 1184f, 540f)
    }

    val stageNames = mapOf(
        1 to "THE CLASSIC TROLL",
        2 to "SLAM & RUN",
        3 to "GRAVITY TROLL",
        4 to "GALLON BARRAGE",
        5 to "CONVEYOR CHAOS",
        6 to "INVISIBLE MAZE",
        7 to "DOUBLE GRAVITY",
        8 to "CRUMBLING TOWER",
        9 to "LASER GAUNTLET",
        10 to "GALLON KING BOSS"
    )
}
