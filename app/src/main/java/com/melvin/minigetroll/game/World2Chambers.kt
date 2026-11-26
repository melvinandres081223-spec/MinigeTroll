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
            )
        )

        14 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s14_gate", PlatformRect(260f, 490f, 294f, 600f), PuzzleColor.MAGENTA)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s14_bait", PlatformRect(905f, 186f, 945f, 220f), PuzzleColor.MAGENTA, isBait = true),
                ColorSwitchSpec("s14_real", PlatformRect(1015f, 186f, 1055f, 220f), PuzzleColor.GREEN, unlocksGateId = "s14_gate", isBait = false)
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 730f, y = 178f)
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
            )
        )

        17 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s17_gate", PlatformRect(1062f, 480f, 1094f, 590f), PuzzleColor.GREEN)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s17_bait", PlatformRect(920f, 176f, 960f, 210f), PuzzleColor.GREEN, isBait = true),
                ColorSwitchSpec("s17_real", PlatformRect(1050f, 176f, 1090f, 210f), PuzzleColor.YELLOW, unlocksGateId = "s17_gate", isBait = false)
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 295f, y = 418f)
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
            )
        )

        else -> ChamberConfig()
    }
}
