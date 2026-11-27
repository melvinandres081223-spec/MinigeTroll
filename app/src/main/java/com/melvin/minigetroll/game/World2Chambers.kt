package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformKind
import com.melvin.minigetroll.game.Stage1Data.PlatformRect

/**
 * Multi-tiered puzzle mechanics (color switches, gates, screen-wrap shafts, wall clues,
 * extending 2.5x spikes, fake M9 save boxes, and shifting walls) for World 2 (Stages 11-20).
 */
internal object World2Chambers {

    fun configFor(stage: Int): ChamberConfig = when (stage) {
        11 -> ChamberConfig(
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

        12 -> ChamberConfig(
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

        13 -> ChamberConfig(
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

        14 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s14_gate", PlatformRect(1082f, 140f, 1114f, 240f), PuzzleColor.GREEN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s14_bait", PlatformRect(390f, 186f, 430f, 220f), PuzzleColor.GREEN, isBait = true),
                ColorSwitchSpec("s14_real", PlatformRect(180f, 186f, 220f, 220f), PuzzleColor.YELLOW, unlocksGateId = "s14_gate", isBait = false)
            ),
            wallSigns = listOf(
                WallSignSpec(1015f, 445f, "HERE", ArrowDir.RIGHT)
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 290f, y = 166f)
            )
        )

        15 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s15_gate", PlatformRect(260f, 470f, 294f, 600f), PuzzleColor.MAGENTA)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s15_bait", PlatformRect(905f, 186f, 945f, 220f), PuzzleColor.MAGENTA, isBait = true),
                ColorSwitchSpec("s15_real", PlatformRect(1015f, 186f, 1055f, 220f), PuzzleColor.GREEN, unlocksGateId = "s15_gate", isBait = false)
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 730f, y = 178f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 520f,
                    baseY = 220f,
                    behavior = TreeBetrayalType.LAUNCH_UPWARD,
                    triggerZone = PlatformRect(475f, 120f, 575f, 225f)
                )
            )
        )

        16 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s16_gate", PlatformRect(590f, 490f, 624f, 600f), PuzzleColor.CYAN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s16_bait", PlatformRect(995f, 226f, 1035f, 260f), PuzzleColor.CYAN, isBait = true),
                ColorSwitchSpec("s16_real", PlatformRect(1100f, 226f, 1140f, 260f), PuzzleColor.YELLOW, unlocksGateId = "s16_gate", triggersShiftId = "s16_bridge", isBait = false)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s16_bridge",
                    restRect = PlatformRect(755f, 740f, 945f, 776f),
                    shiftedRect = PlatformRect(755f, 600f, 945f, 636f),
                    speed = 380f
                )
            ),
            rainbowAppleRoom = RainbowAppleRoomSpec(
                treeX = 805f,
                treeY = 128f,
                showerMinX = 610f,
                showerMaxX = 1160f,
                tiltTriggerZone = PlatformRect(560f, 120f, 920f, 300f),
                spiralCenterX = 590f,
                spiralCenterY = 470f,
                spiralTriggerZone = PlatformRect(480f, 440f, 730f, 605f)
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 1090f, y = 546f)
            )
        )

        17 -> ChamberConfig(
            wrapShafts = listOf(
                WrapShaftSpec(minX = 24f, maxX = 250f, warpVy = 550f)
            ),
            wallSigns = listOf(
                WallSignSpec(175f, 250f, "HERE", ArrowDir.DOWN)
            ),
            staticSpikes = listOf(
                StaticSpikeSpec(left = 40f, baseY = 430f, count = 2, spikeWidth = 24f, spikeHeight = 32f),
                StaticSpikeSpec(left = 145f, baseY = 270f, count = 2, spikeWidth = 24f, spikeHeight = 32f)
            ),
            rotatingWalls = listOf(
                RotatingWallSpec(
                    rect = PlatformRect(95f, 355f, 175f, 389f, PlatformKind.WALL),
                    behavior = ShaftWallBehavior.ROTATE_45,
                    triggerZone = PlatformRect(24f, 240f, 235f, 350f),
                    targetAngle = -45f
                )
            )
        )

        18 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s18_gate", PlatformRect(1062f, 480f, 1094f, 590f), PuzzleColor.GREEN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s18_bait", PlatformRect(920f, 231f, 960f, 265f), PuzzleColor.GREEN, isBait = true),
                ColorSwitchSpec("s18_real", PlatformRect(1040f, 231f, 1080f, 265f), PuzzleColor.YELLOW, unlocksGateId = "s18_gate", isBait = false)
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 325f, y = 428f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 1105f,
                    baseY = 265f,
                    behavior = TreeBetrayalType.APPLE_RING_DROP,
                    triggerZone = PlatformRect(1055f, 165f, 1130f, 270f),
                    appleCount = 6,
                    isFloating = true
                )
            )
        )

        19 -> ChamberConfig(
            wallSigns = listOf(
                WallSignSpec(750f, 200f, "HERE", ArrowDir.RIGHT)
            ),
            extendingSpikes = listOf(
                ExtendingSpikeSpec(
                    left = 835f,
                    baseY = 240f,
                    count = 3,
                    spikeWidth = 26f,
                    baseHeight = 18f,
                    maxScale = 2.5f,
                    triggerZone = PlatformRect(785f, 140f, 940f, 245f)
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 955f, y = 198f)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s19_shift",
                    restRect = PlatformRect(755f, 95f, 788f, 165f, PlatformKind.WALL),
                    shiftedRect = PlatformRect(755f, 140f, 788f, 240f, PlatformKind.WALL),
                    speed = 340f
                )
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 580f, y = 526f)
            )
        )

        else -> ChamberConfig()
    }
}
