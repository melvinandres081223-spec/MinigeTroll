package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformRect
import com.melvin.minigetroll.game.Stage1Data.SpikeStrip

/**
 * Geometry and trap layouts for World 2 Stages 11 through 20 (1280x720 virtual space).
 * World 2 features mechanical, cyber, and physics traps (no water gallons).
 */
object World2StagesData {

    data class SawSpec(
        val startX: Float,
        val startY: Float,
        val minX: Float,
        val maxX: Float,
        val minY: Float,
        val maxY: Float,
        val speedX: Float,
        val speedY: Float,
        val radius: Float
    )

    data class PortalPairSpec(
        val entryRect: PlatformRect,
        val exitRect: PlatformRect,
        val isTrollDrop: Boolean = false
    )

    data class SpringSpec(
        val rect: PlatformRect,
        val launchVy: Float
    )

    data class PistonPairSpec(
        val top: Float,
        val bottom: Float,
        val leftStartX: Float,
        val leftEndX: Float,
        val rightStartX: Float,
        val rightEndX: Float,
        val armHeight: Float,
        val phaseOffset: Float
    )

    data class MineHolderSpec(
        val blockRect: PlatformRect,
        val mineOffsetX: Float,
        val mineOffsetY: Float,
        val mineRadius: Float
    )

    // ==================== STAGE 11: Spinning Sawblades ====================
    object Stage11 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 340f, 650f),
            PlatformRect(390f, 496f, 820f, 650f),
            PlatformRect(870f, 520f, 1256f, 650f)
        )
        val saws = listOf(
            SawSpec(180f, 520f, 150f, 315f, 520f, 520f, speedX = 165f, speedY = 0f, radius = 26f),
            SawSpec(460f, 496f, 420f, 790f, 496f, 496f, speedX = 225f, speedY = 0f, radius = 28f)
        )
        const val CEILING_SAW_X = 1085f
        const val CEILING_SAW_REST_Y = 120f
        const val CEILING_SAW_TARGET_Y = 496f
        const val CEILING_SAW_RADIUS = 32f
        const val CEILING_SAW_TRIGGER_X = 1035f

        const val SAVE_X = 588f
        const val SAVE_Y = 442f
        const val SAVE_RESPAWN_X = 544f
        const val SAVE_RESPAWN_Y = 456f
        val exitDoor = PlatformRect(1176f, 420f, 1240f, 520f)
    }

    // ==================== STAGE 12: Teleportation Portals ====================
    object Stage12 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 255f, 650f),
            PlatformRect(380f, 456f, 690f, 650f), // Middle Save island
            PlatformRect(850f, 540f, 1100f, 650f), // Spike bed floor under troll portal exit
            PlatformRect(1100f, 510f, 1256f, 650f) // Safe EXIT ledge
        )
        val portalPairs = listOf(
            PortalPairSpec(
                entryRect = PlatformRect(188f, 424f, 232f, 520f),
                exitRect = PlatformRect(422f, 360f, 466f, 456f)
            ),
            PortalPairSpec(
                entryRect = PlatformRect(630f, 360f, 674f, 456f),
                exitRect = PlatformRect(950f, 310f, 994f, 406f),
                isTrollDrop = true
            )
        )
        val trollSpikes = SpikeStrip(left = 875f, baseY = 540f, count = 7, spikeWidth = 30f, spikeHeight = 38f)
        const val SAVE_X = 532f
        const val SAVE_Y = 402f
        const val SAVE_RESPAWN_X = 486f
        const val SAVE_RESPAWN_Y = 416f
        val exitDoor = PlatformRect(1176f, 410f, 1240f, 510f)
    }

    // ==================== STAGE 13: Spring Bounce Pads ====================
    object Stage13 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 220f, 650f),
            PlatformRect(310f, 430f, 495f, 650f),
            PlatformRect(580f, 490f, 760f, 650f),
            PlatformRect(560f, 60f, 770f, 102f), // Ceiling above 3rd spring
            PlatformRect(790f, 326f, 945f, 360f), // Side Save ledge
            PlatformRect(1055f, 490f, 1256f, 650f)
        )
        val springs = listOf(
            SpringSpec(PlatformRect(156f, 502f, 206f, 520f), launchVy = -760f),
            SpringSpec(PlatformRect(430f, 412f, 480f, 430f), launchVy = -760f),
            SpringSpec(PlatformRect(632f, 472f, 682f, 490f), launchVy = -960f)
        )
        val ceilingSpikes = SpikeStrip(left = 576f, baseY = 102f, count = 6, spikeWidth = 30f, spikeHeight = 38f)
        val pitSpikes = SpikeStrip(left = 775f, baseY = 716f, count = 8, spikeWidth = 32f, spikeHeight = 36f)
        const val SAVE_X = 852f
        const val SAVE_Y = 272f
        const val SAVE_RESPAWN_X = 804f
        const val SAVE_RESPAWN_Y = 286f
        val exitDoor = PlatformRect(1176f, 390f, 1240f, 490f)
    }

    // ==================== STAGE 14: Darkness / Spotlight Zone ====================
    object Stage14 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 240f, 650f),
            PlatformRect(290f, 486f, 480f, 650f),
            PlatformRect(530f, 460f, 720f, 650f),
            PlatformRect(770f, 496f, 990f, 650f),
            PlatformRect(1040f, 470f, 1256f, 650f)
        )
        val spikes = listOf(
            SpikeStrip(left = 365f, baseY = 486f, count = 2, spikeWidth = 26f, spikeHeight = 36f),
            SpikeStrip(left = 850f, baseY = 496f, count = 2, spikeWidth = 28f, spikeHeight = 38f)
        )
        const val SAVE_X = 608f
        const val SAVE_Y = 406f
        const val SAVE_RESPAWN_X = 562f
        const val SAVE_RESPAWN_Y = 420f
        val exitDoor = PlatformRect(1176f, 370f, 1240f, 470f)
    }

    // ==================== STAGE 15: Reversed Controls Troll Zone ====================
    object Stage15 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 340f, 650f),
            PlatformRect(390f, 496f, 580f, 650f), // Save island before Glitch Zone
            PlatformRect(615f, 500f, 825f, 650f), // Glitch Island 1
            PlatformRect(875f, 476f, 1060f, 650f), // Glitch Island 2
            PlatformRect(1105f, 496f, 1256f, 650f) // Safe EXIT island
        )
        val glitchZone = PlatformRect(605f, 110f, 1070f, 560f)
        val spikes = listOf(
            SpikeStrip(left = 175f, baseY = 520f, count = 2, spikeWidth = 26f, spikeHeight = 36f),
            SpikeStrip(left = 708f, baseY = 500f, count = 2, spikeWidth = 26f, spikeHeight = 36f),
            SpikeStrip(left = 955f, baseY = 476f, count = 2, spikeWidth = 26f, spikeHeight = 36f)
        )
        const val SAVE_X = 492f
        const val SAVE_Y = 442f
        const val SAVE_RESPAWN_X = 442f
        const val SAVE_RESPAWN_Y = 456f
        val exitDoor = PlatformRect(1176f, 396f, 1240f, 496f)
    }

    // ==================== STAGE 16: Crushing Piston Walls ====================
    object Stage16 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 230f, 650f),
            PlatformRect(255f, 500f, 520f, 650f),
            PlatformRect(805f, 496f, 945f, 650f), // Save island
            PlatformRect(965f, 500f, 1256f, 650f)
        )
        val tiltingFloor = PlatformRect(560f, 496f, 775f, 532f)
        const val TILT_COLLAPSE_DELAY = 0.60f
        const val TILT_RESPAWN_DELAY = 2.2f

        val pistons = listOf(
            PistonPairSpec(
                top = 370f, bottom = 500f,
                leftStartX = 270f, leftEndX = 370f,
                rightStartX = 495f, rightEndX = 395f,
                armHeight = 130f, phaseOffset = 0.0f
            ),
            PistonPairSpec(
                top = 370f, bottom = 500f,
                leftStartX = 975f, leftEndX = 1060f,
                rightStartX = 1165f, rightEndX = 1080f,
                armHeight = 130f, phaseOffset = 1.1f
            )
        )
        const val SAVE_X = 854f
        const val SAVE_Y = 442f
        const val SAVE_RESPAWN_X = 816f
        const val SAVE_RESPAWN_Y = 456f
        val exitDoor = PlatformRect(1180f, 400f, 1244f, 500f)
    }

    // ==================== STAGE 17: Zero-Gravity Space Drift ====================
    object Stage17 {
        const val START_X = 52f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 220f, 650f),
            PlatformRect(590f, 470f, 730f, 512f), // Asteroid Save island
            PlatformRect(1110f, 490f, 1256f, 650f)
        )
        val zeroGZone = PlatformRect(225f, 60f, 1105f, 620f)
        val mineHolders = listOf(
            MineHolderSpec(PlatformRect(340f, 340f, 396f, 396f), mineOffsetX = 28f, mineOffsetY = -46f, mineRadius = 22f),
            MineHolderSpec(PlatformRect(480f, 260f, 536f, 316f), mineOffsetX = 28f, mineOffsetY = 90f, mineRadius = 22f),
            MineHolderSpec(PlatformRect(850f, 310f, 906f, 366f), mineOffsetX = 28f, mineOffsetY = -48f, mineRadius = 24f)
        )
        // High ceiling electric mines encouraging players to shoot holders and drift lower
        val ceilingMines = listOf(
            PlatformRect(330f, 90f, 378f, 138f),
            PlatformRect(790f, 110f, 838f, 158f),
            PlatformRect(980f, 140f, 1028f, 188f)
        )
        const val SAVE_X = 640f
        const val SAVE_Y = 416f
        const val SAVE_RESPAWN_X = 602f
        const val SAVE_RESPAWN_Y = 430f
        val exitDoor = PlatformRect(1176f, 390f, 1240f, 490f)
    }

    // ==================== STAGE 18: Fake HUD & Floor Shift ====================
    object Stage18 {
        const val START_X = 52f
        const val START_Y = 476f
        val fixedSolids = listOf(
            PlatformRect(24f, 520f, 360f, 650f),
            PlatformRect(410f, 496f, 650f, 650f), // Save island
            PlatformRect(710f, 270f, 1080f, 326f) // Low ceiling block (safe before shift, tight 90px gap after +80px shift!)
        )
        val shiftableSolids = listOf(
            PlatformRect(700f, 496f, 1085f, 650f),
            PlatformRect(1125f, 496f, 1256f, 650f)
        )
        const val SHIFT_AMOUNT_Y = -80f
        val pitSpikes = listOf(
            SpikeStrip(left = 655f, baseY = 716f, count = 2, spikeWidth = 24f, spikeHeight = 38f),
            SpikeStrip(left = 1085f, baseY = 716f, count = 2, spikeWidth = 22f, spikeHeight = 38f)
        )
        const val SAVE_X = 550f
        const val SAVE_Y = 442f
        const val SAVE_RESPAWN_X = 476f
        const val SAVE_RESPAWN_Y = 456f
        val baseExitDoor = PlatformRect(1176f, 396f, 1240f, 496f)
    }

    // ==================== STAGE 19: Precision Saw & Portal Gauntlet ====================
    object Stage19 {
        const val START_X = 50f
        const val START_Y = 476f
        val solids = listOf(
            PlatformRect(24f, 520f, 195f, 650f),
            PlatformRect(225f, 500f, 415f, 650f),
            PlatformRect(640f, 480f, 835f, 650f), // Save island (2/3 through)
            PlatformRect(1080f, 460f, 1256f, 650f) // Narrow EXIT landing
        )
        val saws = listOf(
            SawSpec(240f, 500f, 235f, 335f, 500f, 500f, speedX = 240f, speedY = 0f, radius = 24f),
            SawSpec(940f, 320f, 940f, 940f, 250f, 495f, speedX = 0f, speedY = 235f, radius = 28f)
        )
        val spring = SpringSpec(PlatformRect(352f, 482f, 404f, 500f), launchVy = -840f)
        val portal = PortalPairSpec(
            entryRect = PlatformRect(475f, 230f, 520f, 324f),
            exitRect = PlatformRect(675f, 270f, 720f, 364f)
        )
        const val SAVE_X = 760f
        const val SAVE_Y = 426f
        const val SAVE_RESPAWN_X = 682f
        const val SAVE_RESPAWN_Y = 440f
        val exitDoor = PlatformRect(1178f, 360f, 1242f, 460f)
    }

    // ==================== STAGE 20: World 2 Boss — Rogue AI Cyber Core ====================
    object Stage20 {
        const val START_X = 70f
        const val START_Y = 496f
        val solids = listOf(
            PlatformRect(24f, 540f, 1256f, 650f), // Arena floor
            PlatformRect(24f, 56f, 1256f, 98f) // Arena ceiling for final 30% HP gravity-flip phase
        )
        const val CORE_X = 960f
        const val CORE_Y = 250f
        const val CORE_SIZE = 150f
        const val CORE_MAX_HP = 40
        val victoryExitDoor = PlatformRect(1152f, 440f, 1216f, 540f)
    }

    val stageNames = mapOf(
        11 to "SPINNING SAWBLADES",
        12 to "PORTAL WARP",
        13 to "SPRING BOUNCE",
        14 to "DARK SPOTLIGHT",
        15 to "GLITCH CONTROLS",
        16 to "CRUSHING PISTONS",
        17 to "SPACE DRIFT",
        18 to "FLOOR SHIFT TROLL",
        19 to "CYBER GAUNTLET",
        20 to "CYBER CORE BOSS"
    )
}
