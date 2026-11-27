package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformKind
import com.melvin.minigetroll.game.Stage1Data.PlatformRect
import com.melvin.minigetroll.game.Stage1Data.SpikeStrip

/**
 * Multi-tiered puzzle chamber layouts for World 1 Stages 4 through 10 (1280x720 virtual space).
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

    // ==================== STAGE 4: Gallon Barrage & Shifting Vault ====================
    object Stage4 {
        const val START_X = 64f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 320f, 680f), // Start lower-left
            PlatformRect(360f, 470f, 540f, 504f), // Mid-left step (holds Fake SAVE? decoy)
            PlatformRect(120f, 330f, 440f, 364f), // Upper-left balcony (Real SAVE)
            PlatformRect(560f, 260f, 1180f, 296f), // Upper-right switch gallery
            PlatformRect(1180f, 72f, 1216f, 470f, PlatformKind.WALL), // Right gallery wall
            PlatformRect(480f, 600f, 620f, 640f), // Lower drop catch before shifting bridge
            PlatformRect(1050f, 600f, 1256f, 680f) // Lower-right gated EXIT alcove
        )
        val disappearingBridge = PlatformRect(840f, 600f, 1020f, 632f)
        const val FAKE_SAVE_X = 375f
        const val FAKE_SAVE_Y = 416f
        const val REAL_SAVE_X = 160f
        const val REAL_SAVE_Y = 276f
        const val REAL_SAVE_RESPAWN_X = 215f
        const val REAL_SAVE_RESPAWN_Y = 290f
        val exitDoor = PlatformRect(1165f, 500f, 1229f, 600f)
        const val GALLON_LOW_Y = 524f
        const val GALLON_HIGH_Y = 184f
        const val GALLON_SPEED_X = -430f
    }

    // ==================== STAGE 5: Conveyor Labyrinth ====================
    object Stage5 {
        const val START_X = 1150f
        const val START_Y = 136f
        val solids = listOf(
            // Top Tier (start right, fight left conveyor)
            PlatformRect(1020f, 180f, 1256f, 216f),
            PlatformRect(180f, 180f, 340f, 216f), // Bait "HERE" trap ledge
            // Mid Tier (drop left shaft, save, cross right conveyor)
            PlatformRect(120f, 410f, 380f, 446f),
            // Basement Tier (drop right shaft, fight conveyor + dropping spikes to bottom-left EXIT)
            PlatformRect(940f, 610f, 1256f, 670f),
            PlatformRect(24f, 610f, 420f, 670f)
        )
        val conveyors = listOf(
            ConveyorSpec(PlatformRect(460f, 180f, 1020f, 218f), pushSpeed = -195f),
            ConveyorSpec(PlatformRect(430f, 410f, 940f, 448f), pushSpeed = 205f),
            ConveyorSpec(PlatformRect(450f, 610f, 890f, 648f), pushSpeed = 190f)
        )
        val conveyorSpikes = SpikeStrip(left = 885f, baseY = 410f, count = 2, spikeWidth = 26f, spikeHeight = 38f)
        const val SAVE_X = 165f
        const val SAVE_Y = 356f
        const val SAVE_RESPAWN_X = 225f
        const val SAVE_RESPAWN_Y = 370f

        val droppingCeilingSpikes = SpikeStrip(left = 510f, baseY = 448f, count = 4, spikeWidth = 30f, spikeHeight = 40f)
        const val CEILING_SPIKES_INIT_Y = 448f
        const val CEILING_SPIKES_TARGET_Y = 518f
        const val CEILING_SPIKES_TRIGGER_X = 680f
        val exitDoor = PlatformRect(60f, 510f, 124f, 610f)
    }

    // ==================== STAGE 6: Invisible Maze Tower ====================
    object Stage6 {
        const val START_X = 64f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 210f, 680f), // Bottom-left start
            PlatformRect(565f, 440f, 715f, 476f), // Middle visible Save island
            PlatformRect(120f, 220f, 490f, 256f), // Top-left paired switch balcony
            PlatformRect(1080f, 240f, 1256f, 276f) // Upper-right real EXIT balcony
        )
        val invisibleMazeBlocks = listOf(
            PlatformRect(250f, 530f, 360f, 562f),
            PlatformRect(410f, 460f, 520f, 492f),
            PlatformRect(380f, 330f, 465f, 364f), // Troll overhead bonk block
            PlatformRect(745f, 350f, 855f, 382f),
            PlatformRect(580f, 260f, 700f, 292f),
            PlatformRect(870f, 280f, 1000f, 312f)
        )
        val pitSpikes = listOf(
            SpikeStrip(left = 215f, baseY = 716f, count = 25, spikeWidth = 34f, spikeHeight = 36f)
        )
        const val SAVE_X = 620f
        const val SAVE_Y = 386f
        const val SAVE_RESPAWN_X = 580f
        const val SAVE_RESPAWN_Y = 400f

        val fakeExitFloor = PlatformRect(1065f, 520f, 1205f, 556f)
        val fakeExitDoor = PlatformRect(1100f, 420f, 1164f, 520f)
        val fakeExitPitSpikes = SpikeStrip(left = 1070f, baseY = 716f, count = 4, spikeWidth = 34f, spikeHeight = 40f)
        val realExitDoor = PlatformRect(1170f, 140f, 1234f, 240f)
    }

    // ==================== STAGE 7: Gravity Switchback ====================
    object Stage7 {
        const val START_X = 56f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 180f, 680f), // Bottom-left start
            // Reverse-Gravity Zone 1 floor & ceiling
            PlatformRect(180f, 600f, 410f, 680f),
            PlatformRect(180f, 72f, 410f, 108f, PlatformKind.CEILING),
            // Upper-center Save catwalk
            PlatformRect(410f, 230f, 720f, 266f),
            // Reverse-Gravity Zone 2 floor & ceiling
            PlatformRect(720f, 600f, 980f, 680f),
            PlatformRect(720f, 72f, 980f, 108f, PlatformKind.CEILING),
            // Upper-right switch balcony (leaves x=1175..1256 open drop shaft!)
            PlatformRect(980f, 240f, 1175f, 276f),
            // Lower-right catch & backtrack floor to gated EXIT sanctuary
            PlatformRect(980f, 600f, 1256f, 680f),
            PlatformRect(440f, 600f, 720f, 680f)
        )
        val gravityZones = listOf(
            PlatformRect(185f, 108f, 405f, 600f),
            PlatformRect(725f, 108f, 975f, 600f)
        )
        val floorSpikes = listOf(
            SpikeStrip(left = 260f, baseY = 600f, count = 3, spikeWidth = 30f, spikeHeight = 38f),
            SpikeStrip(left = 740f, baseY = 600f, count = 2, spikeWidth = 30f, spikeHeight = 38f)
        )
        val ceilingSpikes = listOf(
            SpikeStrip(left = 190f, baseY = 108f, count = 2, spikeWidth = 30f, spikeHeight = 38f),
            SpikeStrip(left = 835f, baseY = 108f, count = 3, spikeWidth = 30f, spikeHeight = 38f)
        )
        const val SAVE_X = 540f
        const val SAVE_Y = 176f
        const val SAVE_RESPAWN_X = 485f
        const val SAVE_RESPAWN_Y = 190f
        val exitDoor = PlatformRect(475f, 500f, 539f, 600f)
    }

    // ==================== STAGE 8: Crumbling Wrap Tower ====================
    object Stage8 {
        const val START_X = 64f
        const val START_Y = 566f
        val solids = listOf(
            PlatformRect(24f, 610f, 250f, 690f), // Base floor
            PlatformRect(730f, 270f, 895f, 306f), // Mid-right Save balcony
            // Hidden lower-right EXIT alcove (open only on right side facing wrap shaft 1075..1256!)
            PlatformRect(850f, 380f, 1070f, 412f, PlatformKind.CEILING),
            PlatformRect(850f, 560f, 1070f, 600f)
        )
        val crumblePlatforms = listOf(
            PlatformRect(290f, 530f, 420f, 558f),
            PlatformRect(100f, 440f, 230f, 468f),
            PlatformRect(300f, 350f, 430f, 378f),
            PlatformRect(520f, 290f, 660f, 318f),
            PlatformRect(920f, 210f, 1055f, 238f)
        )
        const val CRUMBLE_DELAY = 0.40f
        const val CRUMBLE_RESPAWN = 2.2f
        const val SAVE_X = 795f
        const val SAVE_Y = 216f
        const val SAVE_RESPAWN_X = 755f
        const val SAVE_RESPAWN_Y = 230f
        val exitDoor = PlatformRect(910f, 460f, 974f, 560f)
        val rainLanesX = listOf(220f, 380f, 580f, 810f, 990f)
    }

    // ==================== STAGE 9: Laser Lockdown ====================
    object Stage9 {
        const val START_X = 56f
        const val START_Y = 166f
        val solids = listOf(
            // Upper Story Laser Stealth Corridor
            PlatformRect(24f, 210f, 190f, 246f),
            PlatformRect(220f, 210f, 450f, 246f),
            PlatformRect(490f, 210f, 740f, 246f),
            PlatformRect(780f, 210f, 1140f, 246f),
            // Story Divider (right of left shaft x=165..1256)
            PlatformRect(165f, 360f, 1256f, 396f, PlatformKind.WALL),
            // Lower Sprint Floor (left drop catch -> sprint right to EXIT)
            PlatformRect(24f, 600f, 1256f, 680f)
        )
        val lasers = listOf(
            LaserSpec(x = 340f, top = 72f, bottom = 210f, phaseOffset = 0.0f),
            LaserSpec(x = 620f, top = 72f, bottom = 210f, phaseOffset = 0.95f)
        )
        const val SAVE_X = 285f
        const val SAVE_Y = 546f
        const val SAVE_RESPAWN_X = 220f
        const val SAVE_RESPAWN_Y = 560f
        val sprintSpikes = listOf(
            SpikeStrip(left = 590f, baseY = 600f, count = 1, spikeWidth = 28f, spikeHeight = 36f),
            SpikeStrip(left = 800f, baseY = 600f, count = 1, spikeWidth = 28f, spikeHeight = 36f),
            SpikeStrip(left = 965f, baseY = 600f, count = 1, spikeWidth = 28f, spikeHeight = 36f)
        )
        const val WALL_TRIGGER_X = 395f
        const val WALL_START_X = 36f
        const val WALL_SPEED = 245f
        const val WALL_WIDTH = 44f
        val exitDoor = PlatformRect(1164f, 500f, 1228f, 600f)
    }

    // ==================== STAGE 10: World 1 Boss — Gallon King Citadel ====================
    object Stage10 {
        const val START_X = 70f
        const val START_Y = 536f
        val leftSafeFloor = PlatformRect(24f, 580f, 335f, 680f)
        val bossPedestal = PlatformRect(870f, 580f, 1256f, 680f)
        val upperPlatforms = listOf(
            PlatformRect(45f, 455f, 225f, 487f), // Left dodge balcony (125px up, 110px open right)
            PlatformRect(340f, 330f, 630f, 362f), // Center high catwalk (125px up, 115px gap)
            PlatformRect(700f, 435f, 845f, 467f) // Right sniper perch
        )
        val droppableFloors = listOf(
            PlatformRect(345f, 580f, 595f, 680f),
            PlatformRect(605f, 580f, 860f, 680f)
        )
        const val BOSS_X = 955f
        const val BOSS_Y = 280f
        const val BOSS_WIDTH = 190f
        const val BOSS_HEIGHT = 300f
        const val BOSS_MAX_HP = 6
        val zapSwitches = listOf(
            PlatformRect(112f, 425f, 164f, 455f),
            PlatformRect(460f, 300f, 512f, 330f),
            PlatformRect(748f, 405f, 800f, 435f)
        )
        val victoryExitDoor = PlatformRect(1140f, 480f, 1204f, 580f)
    }

    val stageNames = mapOf(
        1 to "SHIFTING SLABS",
        2 to "SPIKE WAVES",
        3 to "CHASING WALL",
        4 to "LETHAL COINS",
        5 to "REVERSE ISLANDS",
        6 to "SHIFTING SPRINGS",
        7 to "PORTAL MAZE",
        8 to "DEVIL FINALE",
        9 to "U-TURN CHAMBER",
        10 to "GALLON KING CITADEL"
    )
}
