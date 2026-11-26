package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformKind
import com.melvin.minigetroll.game.Stage1Data.PlatformRect

/**
 * Multi-tiered puzzle mechanics (color switches, gates, screen-wrap shafts, wall clues,
 * extending 2.5x spikes, fake M9 save boxes, and shifting walls) for World 1 (Stages 1-10).
 */
internal object World1Chambers {

    fun configFor(stage: Int): ChamberConfig = when (stage) {
        1 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s1_gate", PlatformRect(1062f, 500f, 1094f, 600f), PuzzleColor.YELLOW)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s1_real", PlatformRect(220f, 316f, 260f, 350f), PuzzleColor.YELLOW, unlocksGateId = "s1_gate", isBait = false),
                ColorSwitchSpec("s1_bait", PlatformRect(90f, 316f, 130f, 350f), PuzzleColor.GREEN, isBait = true)
            ),
            wallSigns = listOf(
                WallSignSpec(980f, 368f, "HERE", ArrowDir.RIGHT)
            ),
            extendingSpikes = listOf(
                ExtendingSpikeSpec(
                    left = 1085f,
                    baseY = 415f,
                    count = 3,
                    spikeWidth = 26f,
                    baseHeight = 18f,
                    maxScale = 2.5f,
                    triggerZone = PlatformRect(1015f, 320f, 1230f, 418f)
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 360f, y = 308f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 555f,
                    baseY = 600f,
                    behavior = TreeBetrayalType.APPLE_RING_DROP,
                    triggerZone = PlatformRect(515f, 500f, 615f, 605f),
                    appleCount = 6
                )
            )
        )

        2 -> ChamberConfig(
            staticSpikes = listOf(
                StaticSpikeSpec(left = 1185f, baseY = 420f, count = 2, spikeWidth = 26f, spikeHeight = 36f)
            ),
            wallSigns = listOf(
                WallSignSpec(1110f, 195f, "HERE", ArrowDir.DOWN)
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 940f, y = 178f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 1090f,
                    baseY = 420f,
                    behavior = TreeBetrayalType.LAUNCH_UPWARD,
                    triggerZone = PlatformRect(1020f, 320f, 1150f, 425f)
                )
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 1165f, y = 366f)
            ),
            rotatingWalls = listOf(
                RotatingWallSpec(
                    rect = PlatformRect(240f, 470f, 320f, 504f, PlatformKind.WALL),
                    behavior = ShaftWallBehavior.ROTATE_45,
                    triggerZone = PlatformRect(24f, 405f, 325f, 480f),
                    targetAngle = 45f
                )
            )
        )

        3 -> ChamberConfig(
            wrapShafts = listOf(
                WrapShaftSpec(minX = 805f, maxX = 995f, warpVy = 560f)
            ),
            wallSigns = listOf(
                WallSignSpec(880f, 245f, "HERE", ArrowDir.DOWN)
            ),
            staticSpikes = listOf(
                StaticSpikeSpec(left = 810f, baseY = 450f, count = 2, spikeWidth = 26f, spikeHeight = 34f),
                StaticSpikeSpec(left = 932f, baseY = 300f, count = 2, spikeWidth = 26f, spikeHeight = 34f)
            ),
            rotatingWalls = listOf(
                RotatingWallSpec(
                    rect = PlatformRect(855f, 390f, 940f, 424f, PlatformKind.WALL),
                    behavior = ShaftWallBehavior.ROTATE_45,
                    triggerZone = PlatformRect(805f, 250f, 995f, 370f),
                    targetAngle = -45f
                )
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 1200f,
                    baseY = 580f,
                    behavior = TreeBetrayalType.TOPPLE_SIDEWAYS,
                    triggerZone = PlatformRect(1135f, 480f, 1250f, 585f),
                    toppleDir = -1f
                )
            )
        )

        4 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s4_gate", PlatformRect(1062f, 490f, 1094f, 600f), PuzzleColor.MAGENTA)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s4_bait", PlatformRect(900f, 226f, 940f, 260f), PuzzleColor.MAGENTA, isBait = true),
                ColorSwitchSpec("s4_real", PlatformRect(1080f, 226f, 1120f, 260f), PuzzleColor.CYAN, unlocksGateId = "s4_gate", triggersShiftId = "s4_shift", isBait = false)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s4_shift",
                    restRect = PlatformRect(645f, 740f, 815f, 774f),
                    shiftedRect = PlatformRect(645f, 600f, 815f, 634f),
                    speed = 380f
                ),
                ShiftingWallSpec(
                    triggerId = "s4_shift",
                    restRect = PlatformRect(745f, 360f, 780f, 430f, PlatformKind.WALL),
                    shiftedRect = PlatformRect(745f, 460f, 780f, 540f, PlatformKind.WALL),
                    speed = 320f
                )
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 760f,
                    baseY = 260f,
                    behavior = TreeBetrayalType.APPLE_RING_DROP,
                    triggerZone = PlatformRect(700f, 160f, 820f, 265f),
                    appleCount = 6
                )
            )
        )

        5 -> ChamberConfig(
            wallSigns = listOf(
                WallSignSpec(355f, 135f, "HERE", ArrowDir.LEFT)
            ),
            extendingSpikes = listOf(
                ExtendingSpikeSpec(
                    left = 230f,
                    baseY = 180f,
                    count = 3,
                    spikeWidth = 26f,
                    baseHeight = 18f,
                    maxScale = 2.5f,
                    triggerZone = PlatformRect(175f, 90f, 345f, 185f)
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 1135f, y = 568f)
            ),
            rotatingWalls = listOf(
                RotatingWallSpec(
                    rect = PlatformRect(1045f, 470f, 1130f, 504f, PlatformKind.WALL),
                    behavior = ShaftWallBehavior.ROTATE_45,
                    triggerZone = PlatformRect(950f, 330f, 1250f, 455f),
                    targetAngle = 45f
                )
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 1160f,
                    baseY = 610f,
                    behavior = TreeBetrayalType.LAUNCH_UPWARD,
                    triggerZone = PlatformRect(1080f, 510f, 1230f, 615f)
                )
            )
        )

        6 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s6_gate", PlatformRect(1082f, 140f, 1114f, 240f), PuzzleColor.GREEN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s6_bait", PlatformRect(390f, 186f, 430f, 220f), PuzzleColor.GREEN, isBait = true),
                ColorSwitchSpec("s6_real", PlatformRect(180f, 186f, 220f, 220f), PuzzleColor.YELLOW, unlocksGateId = "s6_gate", isBait = false)
            ),
            wallSigns = listOf(
                WallSignSpec(1015f, 445f, "HERE", ArrowDir.RIGHT)
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 290f, y = 166f)
            )
        )

        7 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s7_gate", PlatformRect(670f, 490f, 704f, 600f), PuzzleColor.MAGENTA)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s7_bait", PlatformRect(1045f, 206f, 1085f, 240f), PuzzleColor.MAGENTA, isBait = true),
                ColorSwitchSpec("s7_real", PlatformRect(1125f, 206f, 1165f, 240f), PuzzleColor.CYAN, unlocksGateId = "s7_gate", triggersShiftId = "s7_shift", isBait = false)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s7_shift",
                    restRect = PlatformRect(820f, 740f, 940f, 774f, PlatformKind.CEILING),
                    shiftedRect = PlatformRect(820f, 410f, 940f, 442f, PlatformKind.CEILING),
                    speed = 380f
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 1040f, y = 558f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 1150f,
                    baseY = 600f,
                    behavior = TreeBetrayalType.TOPPLE_SIDEWAYS,
                    triggerZone = PlatformRect(1090f, 500f, 1220f, 605f),
                    toppleDir = -1f
                )
            )
        )

        8 -> ChamberConfig(
            wrapShafts = listOf(
                WrapShaftSpec(minX = 1075f, maxX = 1256f, warpVy = 550f)
            ),
            wallSigns = listOf(
                WallSignSpec(1145f, 155f, "HERE", ArrowDir.DOWN)
            ),
            staticSpikes = listOf(
                StaticSpikeSpec(left = 1082f, baseY = 440f, count = 2, spikeWidth = 24f, spikeHeight = 32f),
                StaticSpikeSpec(left = 1192f, baseY = 270f, count = 2, spikeWidth = 24f, spikeHeight = 32f),
                StaticSpikeSpec(left = 875f, baseY = 380f, count = 4, spikeWidth = 30f, spikeHeight = 34f)
            ),
            rotatingWalls = listOf(
                RotatingWallSpec(
                    rect = PlatformRect(1125f, 345f, 1215f, 379f, PlatformKind.WALL),
                    behavior = ShaftWallBehavior.SLIDE_OPEN,
                    triggerZone = PlatformRect(1075f, 220f, 1256f, 340f),
                    slideOffsetX = 72f
                )
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 895f, y = 506f)
            )
        )

        9 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s9_gate", PlatformRect(1075f, 500f, 1109f, 600f), PuzzleColor.YELLOW)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s9_bait", PlatformRect(940f, 176f, 980f, 210f), PuzzleColor.YELLOW, isBait = true),
                ColorSwitchSpec("s9_real", PlatformRect(1060f, 176f, 1100f, 210f), PuzzleColor.GREEN, unlocksGateId = "s9_gate", triggersShiftId = "s9_shaft", isBait = false)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s9_shaft",
                    restRect = PlatformRect(24f, 360f, 165f, 396f, PlatformKind.WALL),
                    shiftedRect = PlatformRect(-160f, 360f, -20f, 396f, PlatformKind.WALL),
                    speed = 360f
                )
            ),
            extendingSpikes = listOf(
                ExtendingSpikeSpec(
                    left = 445f,
                    baseY = 600f,
                    count = 2,
                    spikeWidth = 26f,
                    baseHeight = 18f,
                    maxScale = 2.5f,
                    triggerZone = PlatformRect(390f, 500f, 510f, 605f)
                )
            ),
            wallSigns = listOf(
                WallSignSpec(95f, 325f, "HERE", ArrowDir.DOWN)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 710f,
                    baseY = 600f,
                    behavior = TreeBetrayalType.LAUNCH_UPWARD,
                    triggerZone = PlatformRect(660f, 500f, 755f, 605f)
                )
            )
        )

        else -> ChamberConfig()
    }
}
