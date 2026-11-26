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
                ColorGateSpec("s1_gate", PlatformRect(1062f, 510f, 1094f, 600f), PuzzleColor.YELLOW)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s1_bait", PlatformRect(230f, 306f, 270f, 340f), PuzzleColor.YELLOW, isBait = true),
                ColorSwitchSpec("s1_real", PlatformRect(90f, 306f, 130f, 340f), PuzzleColor.GREEN, unlocksGateId = "s1_gate", isBait = false)
            ),
            wallSigns = listOf(
                WallSignSpec(1095f, 432f, "HERE", ArrowDir.RIGHT)
            ),
            extendingSpikes = listOf(
                ExtendingSpikeSpec(
                    left = 1120f,
                    baseY = 476f,
                    count = 3,
                    spikeWidth = 26f,
                    baseHeight = 18f,
                    maxScale = 2.5f,
                    triggerZone = PlatformRect(1055f, 380f, 1256f, 478f)
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 360f, y = 298f)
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
            )
        )

        5 -> ChamberConfig(
            wallSigns = listOf(
                WallSignSpec(355f, 155f, "HERE", ArrowDir.LEFT)
            ),
            extendingSpikes = listOf(
                ExtendingSpikeSpec(
                    left = 230f,
                    baseY = 200f,
                    count = 3,
                    spikeWidth = 26f,
                    baseHeight = 18f,
                    maxScale = 2.5f,
                    triggerZone = PlatformRect(175f, 110f, 345f, 205f)
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 1135f, y = 568f)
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
            )
        )

        7 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s7_gate", PlatformRect(670f, 490f, 704f, 600f), PuzzleColor.MAGENTA)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s7_bait", PlatformRect(995f, 206f, 1035f, 240f), PuzzleColor.MAGENTA, isBait = true),
                ColorSwitchSpec("s7_real", PlatformRect(1070f, 206f, 1110f, 240f), PuzzleColor.CYAN, unlocksGateId = "s7_gate", triggersShiftId = "s7_shift", isBait = false)
            ),
            shiftingWalls = listOf(
                ShiftingWallSpec(
                    triggerId = "s7_shift",
                    restRect = PlatformRect(820f, 740f, 940f, 774f, PlatformKind.CEILING),
                    shiftedRect = PlatformRect(820f, 500f, 940f, 532f, PlatformKind.CEILING),
                    speed = 380f
                )
            ),
            fakeM9Saves = listOf(
                FakeM9SaveSpec(x = 1040f, y = 558f)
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
            )
        )

        else -> ChamberConfig()
    }
}
