package com.melvin.minigetroll.game

import com.melvin.minigetroll.game.Stage1Data.PlatformRect

/**
 * Shared puzzle mechanics and architectural chamber descriptors across all 20 stages.
 */
enum class PuzzleColor(val fillHex: Int, val glowHex: Int, val label: String) {
    YELLOW(0xFFFACC15.toInt(), 0xFFFEF08A.toInt(), "YLW"),
    GREEN(0xFF2EE66B.toInt(), 0xFF86EFAC.toInt(), "GRN"),
    CYAN(0xFF22D3EE.toInt(), 0xFFA5F3FC.toInt(), "CYN"),
    MAGENTA(0xFFE879F9.toInt(), 0xFFF5D0FE.toInt(), "MAG")
}

enum class SpikeDir {
    UP,
    DOWN,
    LEFT,
    RIGHT
}

enum class ArrowDir(val glyph: String) {
    LEFT("◄"),
    RIGHT("➔"),
    UP("▲"),
    DOWN("▼")
}

data class StaticSpikeSpec(
    val left: Float,
    val baseY: Float,
    val count: Int,
    val spikeWidth: Float = 28f,
    val spikeHeight: Float = 36f,
    val dir: SpikeDir = SpikeDir.UP
) {
    val right: Float get() = left + count * spikeWidth
}

data class ColorGateSpec(
    val id: String,
    val rect: PlatformRect,
    val color: PuzzleColor
)

data class ColorGateState(
    val spec: ColorGateSpec,
    var unlocked: Boolean = false
)

data class ColorSwitchSpec(
    val id: String,
    val rect: PlatformRect,
    val color: PuzzleColor,
    val unlocksGateId: String? = null,
    val triggersShiftId: String? = null,
    val isBait: Boolean = false,
    val spikeDir: SpikeDir = SpikeDir.UP
)

data class ColorSwitchState(
    val spec: ColorSwitchSpec,
    var activated: Boolean = false,
    var triggeredAsBait: Boolean = false,
    var flashTimer: Float = 0f
)

data class WrapShaftSpec(
    val minX: Float,
    val maxX: Float,
    val warpVy: Float = 560f
)

data class WallSignSpec(
    val x: Float,
    val y: Float,
    val text: String,
    val arrowDir: ArrowDir,
    val colorHex: Int = 0xFFFACC15.toInt()
)

data class ExtendingSpikeSpec(
    val left: Float,
    val baseY: Float,
    val count: Int,
    val spikeWidth: Float = 26f,
    val baseHeight: Float = 18f,
    val maxScale: Float = 2.5f,
    val dir: SpikeDir = SpikeDir.UP,
    val triggerZone: PlatformRect
) {
    val right: Float get() = left + count * spikeWidth
}

data class ExtendingSpikeState(
    val spec: ExtendingSpikeSpec,
    var triggered: Boolean = false,
    var currentScale: Float = 1.0f
)

data class FakeM9SaveSpec(
    val x: Float,
    val y: Float,
    val size: Float = 42f,
    val spikeDir: SpikeDir = SpikeDir.UP
)

data class FakeM9SaveState(
    val spec: FakeM9SaveSpec,
    var triggered: Boolean = false,
    var flashTimer: Float = 0f,
    var spikeHeight: Float = 0f
) {
    val left: Float get() = spec.x
    val top: Float get() = spec.y
    val right: Float get() = spec.x + spec.size
    val bottom: Float get() = spec.y + spec.size
}

data class ShiftingWallSpec(
    val triggerId: String,
    val restRect: PlatformRect,
    val shiftedRect: PlatformRect,
    val speed: Float = 340f
)

data class ShiftingWallState(
    val spec: ShiftingWallSpec,
    var currentLeft: Float = spec.restRect.left,
    var currentTop: Float = spec.restRect.top,
    var currentRight: Float = spec.restRect.right,
    var currentBottom: Float = spec.restRect.bottom,
    var active: Boolean = false
) {
    fun asPlatformRect(): PlatformRect = PlatformRect(
        left = currentLeft,
        top = currentTop,
        right = currentRight,
        bottom = currentBottom,
        kind = spec.restRect.kind
    )
}

data class ChamberConfig(
    val staticSpikes: List<StaticSpikeSpec> = emptyList(),
    val colorGates: List<ColorGateSpec> = emptyList(),
    val colorSwitches: List<ColorSwitchSpec> = emptyList(),
    val wrapShafts: List<WrapShaftSpec> = emptyList(),
    val wallSigns: List<WallSignSpec> = emptyList(),
    val extendingSpikes: List<ExtendingSpikeSpec> = emptyList(),
    val fakeM9Saves: List<FakeM9SaveSpec> = emptyList(),
    val shiftingWalls: List<ShiftingWallSpec> = emptyList()
)
