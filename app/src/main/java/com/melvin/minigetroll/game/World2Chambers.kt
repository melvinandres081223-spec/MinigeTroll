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
            colorGates = listOf(
                ColorGateSpec("s11_gate", PlatformRect(1070f, 490f, 1104f, 600f), PuzzleColor.YELLOW)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s11_bait", PlatformRect(185f, 176f, 225f, 210f), PuzzleColor.YELLOW, isBait = true),
                ColorSwitchSpec("s11_real", PlatformRect(95f, 176f, 135f, 210f), PuzzleColor.GREEN, unlocksGateId = "s11_gate", isBait = false)
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 840f, y = 558f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 945f,
                    baseY = 330f,
                    behavior = TreeBetrayalType.TOPPLE_SIDEWAYS,
                    triggerZone = PlatformRect(870f, 230f, 1005f, 335f),
                    toppleDir = -1f
                )
            )
        )

        12 -> ChamberConfig(
            wrapShafts = listOf(
                WrapShaftSpec(minX = 430f, maxX = 655f, warpVy = 540f)
            ),
            wallSigns = listOf(
                WallSignSpec(585f, 375f, "HERE", ArrowDir.DOWN)
            ),
            staticSpikes = listOf(
                StaticSpikeSpec(left = 590f, baseY = 270f, count = 2, spikeWidth = 24f, spikeHeight = 32f)
            ),
            baitPortalPitfall = BaitPortalPitfallSpec(
                platformRect = PlatformRect(200f, 555f, 350f, 590f),
                portalRect = PlatformRect(253f, 459f, 297f, 555f),
                triggerZone = PlatformRect(180f, 420f, 360f, 600f),
                splitDistance = 50f
            ),
            rotatingWalls = listOf(
                RotatingWallSpec(
                    rect = PlatformRect(515f, 265f, 600f, 299f, PlatformKind.WALL),
                    behavior = ShaftWallBehavior.ROTATE_45,
                    triggerZone = PlatformRect(430f, 160f, 655f, 260f),
                    targetAngle = 45f
                )
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 1065f, y = 186f)
            )
        )

        13 -> ChamberConfig(
            wallSigns = listOf(
                WallSignSpec(530f, 350f, "HERE", ArrowDir.RIGHT)
            ),
            extendingSpikes = listOf(
                ExtendingSpikeSpec(
                    left = 595f,
                    baseY = 370f,
                    count = 3,
                    spikeWidth = 26f,
                    baseHeight = 18f,
                    maxScale = 2.5f,
                    triggerZone = PlatformRect(540f, 260f, 735f, 375f)
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 1150f, y = 208f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 1190f,
                    baseY = 250f,
                    behavior = TreeBetrayalType.APPLE_RING_DROP,
                    triggerZone = PlatformRect(1125f, 150f, 1245f, 255f),
                    appleCount = 6
                )
            )
        )

        14 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s14_gate", PlatformRect(260f, 470f, 294f, 600f), PuzzleColor.MAGENTA)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s14_bait", PlatformRect(905f, 186f, 945f, 220f), PuzzleColor.MAGENTA, isBait = true),
                ColorSwitchSpec("s14_real", PlatformRect(1015f, 186f, 1055f, 220f), PuzzleColor.GREEN, unlocksGateId = "s14_gate", isBait = false)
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

        15 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s15_gate", PlatformRect(590f, 490f, 624f, 600f), PuzzleColor.CYAN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s15_bait", PlatformRect(995f, 226f, 1035f, 260f), PuzzleColor.CYAN, isBait = true),
                ColorSwitchSpec("s15_real", PlatformRect(1100f, 226f, 1140f, 260f), PuzzleColor.YELLOW, unlocksGateId = "s15_gate", triggersShiftId = "s15_bridge", isBait = false)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s15_bridge",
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

        16 -> ChamberConfig(
            wrapShafts = listOf(
                WrapShaftSpec(minX = 24f, maxX = 235f, warpVy = 550f)
            ),
            wallSigns = listOf(
                WallSignSpec(175f, 250f, "HERE", ArrowDir.DOWN)
            ),
            staticSpikes = listOf(
                StaticSpikeSpec(left = 40f, baseY = 430f, count = 2, spikeWidth = 24f, spikeHeight = 32f),
                StaticSpikeSpec(left = 168f, baseY = 270f, count = 2, spikeWidth = 24f, spikeHeight = 32f)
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

        17 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s17_gate", PlatformRect(1062f, 480f, 1094f, 590f), PuzzleColor.GREEN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s17_bait", PlatformRect(920f, 211f, 960f, 245f), PuzzleColor.GREEN, isBait = true),
                ColorSwitchSpec("s17_real", PlatformRect(1050f, 211f, 1090f, 245f), PuzzleColor.YELLOW, unlocksGateId = "s17_gate", isBait = false)
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 295f, y = 418f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 1125f,
                    baseY = 245f,
                    behavior = TreeBetrayalType.APPLE_RING_DROP,
                    triggerZone = PlatformRect(1070f, 145f, 1170f, 250f),
                    appleCount = 6,
                    isFloating = true
                )
            )
        )

        18 -> ChamberConfig(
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
                    triggerId = "s18_shift",
                    restRect = PlatformRect(755f, 95f, 788f, 165f, PlatformKind.WALL),
                    shiftedRect = PlatformRect(755f, 140f, 788f, 240f, PlatformKind.WALL),
                    speed = 340f
                )
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 580f, y = 526f)
            )
        )

        19 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s19_gate", PlatformRect(745f, 480f, 779f, 590f), PuzzleColor.GREEN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s19_bait", PlatformRect(870f, 196f, 910f, 230f), PuzzleColor.GREEN, isBait = true),
                ColorSwitchSpec("s19_real", PlatformRect(980f, 196f, 1020f, 230f), PuzzleColor.YELLOW, unlocksGateId = "s19_gate", triggersShiftId = "s19_bridge", isBait = false)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s19_bridge",
                    restRect = PlatformRect(785f, 740f, 985f, 776f),
                    shiftedRect = PlatformRect(785f, 590f, 985f, 624f),
                    speed = 380f
                )
            ),
            wrapShafts = listOf(
                WrapShaftSpec(minX = 1075f, maxX = 1256f, warpVy = 550f)
            ),
            wallSigns = listOf(
                WallSignSpec(1090f, 195f, "HERE", ArrowDir.DOWN)
            ),
            rotatingWalls = listOf(
                RotatingWallSpec(
                    rect = PlatformRect(1135f, 395f, 1220f, 429f, PlatformKind.WALL),
                    behavior = ShaftWallBehavior.SLIDE_OPEN,
                    triggerZone = PlatformRect(1075f, 260f, 1256f, 390f),
                    slideOffsetX = -70f
                )
            ),
            explosiveSaves = listOf(
                ExplosiveSaveSpec(x = 1020f, y = 536f)
            ),
            killerTrees = listOf(
                KillerTreeSpec(
                    x = 695f,
                    baseY = 590f,
                    behavior = TreeBetrayalType.TOPPLE_SIDEWAYS,
                    triggerZone = PlatformRect(640f, 490f, 735f, 595f),
                    toppleDir = -1f
                )
            )
        )

        else -> ChamberConfig()
    }
}
