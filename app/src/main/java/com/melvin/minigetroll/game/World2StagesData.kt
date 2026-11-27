package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformKind
import com.melvin.minigetroll.game.Stage1Data.PlatformRect
import com.melvin.minigetroll.game.Stage1Data.SpikeStrip

/**
 * Multi-tiered puzzle chamber layouts for World 2 Stages 11 through 20 (1280x720 virtual space).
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

    // ==================== STAGE 11: Sawblade Foundry ====================
    object Stage11 {
        const val START_X = 60f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 340f, 680f), // Bottom-left start
            PlatformRect(380f, 470f, 640f, 504f), // Mid-center Save balcony
            PlatformRect(690f, 330f, 1030f, 366f), // Upper-right climb balcony
            PlatformRect(80f, 210f, 600f, 246f), // Top-left switch balcony
            PlatformRect(690f, 600f, 1256f, 680f) // Lower-right gated EXIT floor
        )
        val saws = listOf(
            SawSpec(180f, 600f, 155f, 315f, 600f, 600f, speedX = 165f, speedY = 0f, radius = 24f),
            SawSpec(300f, 210f, 270f, 570f, 210f, 210f, speedX = 215f, speedY = 0f, radius = 26f),
            SawSpec(740f, 600f, 710f, 960f, 600f, 600f, speedX = 210f, speedY = 0f, radius = 26f)
        )
        const val CEILING_SAW_X = 1120f
        const val CEILING_SAW_REST_Y = 140f
        const val CEILING_SAW_TARGET_Y = 572f
        const val CEILING_SAW_RADIUS = 30f
        const val CEILING_SAW_TRIGGER_X = 1070f

        const val SAVE_X = 500f
        const val SAVE_Y = 416f
        const val SAVE_RESPAWN_X = 450f
        const val SAVE_RESPAWN_Y = 430f
        val exitDoor = PlatformRect(1176f, 500f, 1240f, 600f)
    }

    // ==================== STAGE 12: Portal Labyrinth ====================
    object Stage12 {
        const val START_X = 60f
        const val START_Y = 556f
        val solids = listOf(
            // Chamber 1: Bottom-left start + Portal 1 landing ledge (separated by Bait Portal Pitfall)
            PlatformRect(24f, 600f, 175f, 680f),
            PlatformRect(365f, 560f, 428f, 600f),
            // Chamber 2: Top-right walled Save room
            PlatformRect(760f, 240f, 1256f, 276f),
            PlatformRect(760f, 72f, 796f, 276f, PlatformKind.WALL),
            // Wall blocking direct jump from Portal 2 exit to Portal 3 alcove (must wrap from top!)
            PlatformRect(395f, 390f, 430f, 570f, PlatformKind.WALL),
            // Troll Spike ledge inside left half of wrap shaft
            PlatformRect(430f, 535f, 540f, 570f),
            // Chamber 3: Hidden Mid-left alcove reachable via wrap shaft
            PlatformRect(140f, 390f, 395f, 426f),
            // Chamber 4: Bottom-right walled EXIT sanctuary
            PlatformRect(760f, 600f, 1256f, 680f),
            PlatformRect(760f, 440f, 796f, 680f, PlatformKind.WALL),
            PlatformRect(760f, 440f, 1256f, 474f, PlatformKind.CEILING)
        )
        val portalPairs = listOf(
            PortalPairSpec(
                entryRect = PlatformRect(376f, 464f, 420f, 560f),
                exitRect = PlatformRect(820f, 144f, 864f, 240f)
            ),
            PortalPairSpec(
                entryRect = PlatformRect(1160f, 144f, 1204f, 240f),
                exitRect = PlatformRect(555f, 410f, 599f, 506f),
                isTrollDrop = true
            ),
            PortalPairSpec(
                entryRect = PlatformRect(170f, 294f, 214f, 390f),
                exitRect = PlatformRect(830f, 504f, 874f, 600f)
            )
        )
        val trollSpikes = SpikeStrip(left = 434f, baseY = 535f, count = 4, spikeWidth = 26f, spikeHeight = 36f)
        const val SAVE_X = 950f
        const val SAVE_Y = 186f
        const val SAVE_RESPAWN_X = 900f
        const val SAVE_RESPAWN_Y = 200f
        val exitDoor = PlatformRect(1165f, 500f, 1229f, 600f)
    }

    // ==================== STAGE 13: Spring Vault ====================
    object Stage13 {
        const val START_X = 60f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 240f, 680f), // Bottom-left launch
            PlatformRect(280f, 410f, 520f, 446f), // Mid-left spring deck
            PlatformRect(570f, 370f, 725f, 404f), // Bait "HERE" extending-spike ledge
            PlatformRect(540f, 72f, 740f, 108f, PlatformKind.CEILING), // Ceiling above spring 2
            PlatformRect(880f, 250f, 1256f, 286f), // Upper-right Save balcony
            PlatformRect(630f, 600f, 810f, 680f), // Lower-center pit spring pad
            PlatformRect(24f, 215f, 240f, 250f) // Top-left EXIT balcony
        )
        val springs = listOf(
            SpringSpec(PlatformRect(165f, 582f, 215f, 600f), launchVy = -760f),
            SpringSpec(PlatformRect(445f, 392f, 495f, 410f), launchVy = -800f),
            SpringSpec(PlatformRect(695f, 582f, 745f, 600f), launchVy = -960f)
        )
        val ceilingSpikes = SpikeStrip(left = 555f, baseY = 108f, count = 5, spikeWidth = 32f, spikeHeight = 38f)
        val pitSpikes = SpikeStrip(left = 250f, baseY = 716f, count = 11, spikeWidth = 34f, spikeHeight = 36f)
        const val SAVE_X = 1040f
        const val SAVE_Y = 196f
        const val SAVE_RESPAWN_X = 980f
        const val SAVE_RESPAWN_Y = 210f
        val exitDoor = PlatformRect(60f, 115f, 124f, 215f)
    }

    // ==================== STAGE 14: Darkness Catacombs ====================
    object Stage14 {
        const val START_X = 60f
        const val START_Y = 176f
        val solids = listOf(
            // Upper Story
            PlatformRect(24f, 220f, 250f, 256f),
            PlatformRect(295f, 220f, 590f, 256f),
            PlatformRect(640f, 220f, 1080f, 256f),
            // Mid divider ceiling over basement (191px floor-to-ceiling, 153px above spikes = 3.8x)
            PlatformRect(24f, 375f, 1080f, 409f, PlatformKind.WALL),
            // Lower Basement (full return corridor to bottom-left EXIT)
            PlatformRect(24f, 600f, 1256f, 680f)
        )
        val spikes = listOf(
            SpikeStrip(left = 415f, baseY = 220f, count = 2, spikeWidth = 26f, spikeHeight = 36f),
            SpikeStrip(left = 680f, baseY = 600f, count = 2, spikeWidth = 28f, spikeHeight = 38f),
            SpikeStrip(left = 440f, baseY = 600f, count = 2, spikeWidth = 26f, spikeHeight = 36f)
        )
        const val SAVE_X = 940f
        const val SAVE_Y = 546f
        const val SAVE_RESPAWN_X = 995f
        const val SAVE_RESPAWN_Y = 560f
        val exitDoor = PlatformRect(70f, 500f, 134f, 600f)
    }

    // ==================== STAGE 15: Glitch U-Turn ====================
    object Stage15 {
        const val START_X = 60f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 250f, 680f), // Start lower-left
            PlatformRect(250f, 470f, 400f, 504f), // Climb step (clear of lower EXIT door & zero overhang)
            PlatformRect(24f, 340f, 280f, 376f), // Upper-left safe Save balcony (120px open clearance on right)
            // Upper Glitch Catwalks
            PlatformRect(440f, 260f, 740f, 296f),
            PlatformRect(790f, 260f, 1180f, 296f),
            // Lower Glitch Return Floor + EXIT Sanctuary
            PlatformRect(950f, 600f, 1256f, 680f),
            PlatformRect(340f, 600f, 740f, 680f)
        )
        val glitchZone = PlatformRect(420f, 72f, 1240f, 680f)
        val spikes = listOf(
            SpikeStrip(left = 570f, baseY = 260f, count = 2, spikeWidth = 26f, spikeHeight = 36f),
            SpikeStrip(left = 835f, baseY = 600f, count = 2, spikeWidth = 26f, spikeHeight = 36f)
        )
        const val SAVE_X = 180f
        const val SAVE_Y = 286f
        const val SAVE_RESPAWN_X = 125f
        const val SAVE_RESPAWN_Y = 300f
        val exitDoor = PlatformRect(420f, 500f, 484f, 600f)
    }

    // ==================== STAGE 16: Piston Crusher Shaft ====================
    object Stage16 {
        const val START_X = 60f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 155f, 680f), // Bottom-left start (100px wrap chute on right)
            PlatformRect(255f, 600f, 540f, 680f), // Lower piston floor
            PlatformRect(820f, 580f, 1040f, 680f), // Bottom-right Save balcony
            PlatformRect(1070f, 455f, 1246f, 489f), // Right climb step (125px up)
            PlatformRect(740f, 320f, 1040f, 354f), // Upper-right balcony (shortened overhang: 216px open sky above climb step!)
            PlatformRect(455f, 320f, 700f, 354f), // Upper piston deck
            PlatformRect(245f, 220f, 425f, 256f), // Upper-left EXIT sanctuary (via wrap shaft)
            PlatformRect(425f, 64f, 455f, 256f, PlatformKind.WALL) // Dividing wall enforcing wrap route
        )
        val tiltingFloor = PlatformRect(570f, 595f, 780f, 630f)
        const val TILT_COLLAPSE_DELAY = 0.60f
        const val TILT_RESPAWN_DELAY = 2.2f

        val pistons = listOf(
            PistonPairSpec(
                top = 470f, bottom = 600f,
                leftStartX = 265f, leftEndX = 365f,
                rightStartX = 520f, rightEndX = 415f,
                armHeight = 130f, phaseOffset = 0.0f
            ),
            PistonPairSpec(
                top = 190f, bottom = 320f,
                leftStartX = 470f, leftEndX = 560f,
                rightStartX = 685f, rightEndX = 595f,
                armHeight = 130f, phaseOffset = 1.1f
            )
        )
        const val SAVE_X = 910f
        const val SAVE_Y = 526f
        const val SAVE_RESPAWN_X = 860f
        const val SAVE_RESPAWN_Y = 540f
        val exitDoor = PlatformRect(305f, 120f, 369f, 220f)
    }

    // ==================== STAGE 17: Zero-G Reactor ====================
    object Stage17 {
        const val START_X = 60f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 190f, 680f), // Bottom-left start
            PlatformRect(235f, 470f, 385f, 504f), // Mid-left M9 decoy ledge (130px up)
            PlatformRect(515f, 410f, 665f, 448f), // Center Asteroid Save island
            PlatformRect(840f, 265f, 1130f, 301f), // Top-right switch balcony (145px up in Zero-G, 126px right drop shaft)
            PlatformRect(1060f, 590f, 1256f, 680f) // Bottom-right gated EXIT ledge
        )
        val zeroGZone = PlatformRect(195f, 72f, 1140f, 640f)
        val mineHolders = listOf(
            MineHolderSpec(PlatformRect(410f, 350f, 466f, 406f), mineOffsetX = 28f, mineOffsetY = 82f, mineRadius = 22f),
            MineHolderSpec(PlatformRect(620f, 240f, 676f, 296f), mineOffsetX = 28f, mineOffsetY = 92f, mineRadius = 22f),
            MineHolderSpec(PlatformRect(865f, 410f, 921f, 466f), mineOffsetX = 28f, mineOffsetY = 82f, mineRadius = 24f)
        )
        val ceilingMines = listOf(
            PlatformRect(340f, 100f, 388f, 148f),
            PlatformRect(745f, 105f, 793f, 153f),
            PlatformRect(960f, 490f, 1008f, 538f)
        )
        const val SAVE_X = 560f
        const val SAVE_Y = 356f
        const val SAVE_RESPAWN_X = 530f
        const val SAVE_RESPAWN_Y = 370f
        val exitDoor = PlatformRect(1165f, 490f, 1229f, 590f)
    }

    // ==================== STAGE 18: Shifting Matrix ====================
    object Stage18 {
        const val START_X = 60f
        const val START_Y = 556f
        val fixedSolids = listOf(
            PlatformRect(24f, 600f, 300f, 680f), // Bottom-left start
            PlatformRect(335f, 480f, 490f, 514f), // Mid step
            PlatformRect(120f, 350f, 300f, 384f), // Upper-left step
            PlatformRect(350f, 240f, 740f, 276f), // Upper-center Save catwalk
            PlatformRect(790f, 240f, 1030f, 276f), // Upper-right "HERE" M9 + extending spike trap
            PlatformRect(490f, 580f, 650f, 680f), // Lower-center return catch
            PlatformRect(710f, 310f, 1070f, 360f, PlatformKind.CEILING) // Overhead ceiling with 140px (3.5x) corridor above shifted floor
        )
        val shiftableSolids = listOf(
            PlatformRect(700f, 580f, 1060f, 680f),
            PlatformRect(1100f, 580f, 1256f, 680f)
        )
        const val SHIFT_AMOUNT_Y = -80f
        val pitSpikes = listOf(
            SpikeStrip(left = 655f, baseY = 716f, count = 2, spikeWidth = 22f, spikeHeight = 38f),
            SpikeStrip(left = 1062f, baseY = 716f, count = 2, spikeWidth = 20f, spikeHeight = 38f)
        )
        const val SAVE_X = 520f
        const val SAVE_Y = 186f
        const val SAVE_RESPAWN_X = 465f
        const val SAVE_RESPAWN_Y = 200f
        val baseExitDoor = PlatformRect(1165f, 480f, 1229f, 580f)
    }

    // ==================== STAGE 19: Final Gauntlet ====================
    object Stage19 {
        const val START_X = 56f
        const val START_Y = 556f
        val solids = listOf(
            PlatformRect(24f, 600f, 210f, 680f), // Bottom-left start
            PlatformRect(245f, 580f, 445f, 680f), // Saw + Spring launch pad
            PlatformRect(690f, 230f, 1070f, 266f), // Upper-right Save + Switch gallery
            PlatformRect(995f, 590f, 1070f, 680f), // Lower-right wrap catch
            PlatformRect(520f, 590f, 740f, 680f) // Bottom-center gated EXIT sanctuary
        )
        val saws = listOf(
            SawSpec(270f, 580f, 255f, 365f, 580f, 580f, speedX = 230f, speedY = 0f, radius = 24f),
            SawSpec(1145f, 320f, 1145f, 1145f, 240f, 540f, speedX = 0f, speedY = 235f, radius = 28f)
        )
        val spring = SpringSpec(PlatformRect(380f, 562f, 430f, 580f), launchVy = -840f)
        val portal = PortalPairSpec(
            entryRect = PlatformRect(475f, 250f, 520f, 344f),
            exitRect = PlatformRect(705f, 134f, 750f, 230f)
        )
        const val SAVE_X = 765f
        const val SAVE_Y = 176f
        const val SAVE_RESPAWN_X = 705f
        const val SAVE_RESPAWN_Y = 190f
        val exitDoor = PlatformRect(570f, 490f, 634f, 590f)
    }

    // ==================== STAGE 20: World 2 Boss — Cyber Core Citadel ====================
    object Stage20 {
        const val START_X = 70f
        const val START_Y = 536f
        val solids = listOf(
            PlatformRect(24f, 580f, 1256f, 680f), // Arena floor
            PlatformRect(24f, 64f, 1256f, 104f, PlatformKind.CEILING), // Arena ceiling for 30% HP gravity-flip phase
            // Multi-tiered dodge platforms (>=3x player width horizontal overhang clearance)
            PlatformRect(45f, 450f, 310f, 482f), // Left mid balcony (130px up)
            PlatformRect(45f, 320f, 195f, 352f), // Left upper perch (130px up, 115px open right)
            PlatformRect(330f, 320f, 605f, 352f), // Center upper catwalk (135px up from lower)
            PlatformRect(460f, 455f, 735f, 487f) // Center lower catwalk (125px up, 130px open right)
        )
        const val CORE_X = 950f
        const val CORE_Y = 260f
        const val CORE_SIZE = 150f
        const val CORE_MAX_HP = 8
        val overloadSwitches = listOf(
            PlatformRect(92f, 290f, 148f, 320f),
            PlatformRect(445f, 290f, 501f, 320f)
        )
        val victoryExitDoor = PlatformRect(1145f, 480f, 1209f, 580f)
    }

    val stageNames = mapOf(
        11 to "GRAVITY WRAP",
        12 to "SLAM & BACKTRACK",
        13 to "CONVEYOR MAZE",
        14 to "INVISIBLE TOWER",
        15 to "DARK CATACOMBS",
        16 to "GLITCH U-TURN",
        17 to "CRUSHER SHAFT",
        18 to "ZERO-G REACTOR",
        19 to "SHIFTING MATRIX",
        20 to "CYBER CORE CITADEL"
    )
}
