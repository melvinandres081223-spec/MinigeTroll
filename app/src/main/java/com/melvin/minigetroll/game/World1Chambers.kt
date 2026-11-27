package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformKind
import com.melvin.minigetroll.game.Stage1Data.PlatformRect

/**
 * Multi-tiered puzzle mechanics (color switches, gates, screen-wrap shafts, wall clues,
 * extending 2.5x spikes, fake M9 save boxes, and shifting walls) for World 1 (Stages 1-10).
 */
internal object World1Chambers {

    fun configFor(stage: Int): ChamberConfig = when (stage) {
        9 -> ChamberConfig(
            colorGates = listOf(
                ColorGateSpec("s9_gate", PlatformRect(1062f, 500f, 1094f, 600f), PuzzleColor.YELLOW)
            ),
            colorSwitches = listOf(
                ColorSwitchSpec("s9_real", PlatformRect(220f, 316f, 260f, 350f), PuzzleColor.YELLOW, unlocksGateId = "s9_gate", isBait = false),
                ColorSwitchSpec("s9_bait", PlatformRect(90f, 316f, 130f, 350f), PuzzleColor.GREEN, isBait = true)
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

        else -> ChamberConfig()
    }
}
