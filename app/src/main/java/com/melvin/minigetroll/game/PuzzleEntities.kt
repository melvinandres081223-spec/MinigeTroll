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

enum class TreeBetrayalType {
    LAUNCH_UPWARD,
    TOPPLE_SIDEWAYS,
    APPLE_RING_DROP
}

data class KillerTreeSpec(
    val x: Float,
    val baseY: Float,
    val trunkHeight: Float = 54f,
    val canopyRadius: Float = 34f,
    val behavior: TreeBetrayalType,
    val triggerZone: PlatformRect,
    val toppleDir: Float = -1f,
    val appleCount: Int = 7,
    val isFloating: Boolean = false
)

data class KillerTreeState(
    val spec: KillerTreeSpec,
    var triggered: Boolean = false,
    var currentYOffset: Float = 0f,
    var vy: Float = 0f,
    var toppleAngle: Float = 0f,
    var shakeTimer: Float = 0f,
    var applesSpawned: Boolean = false
)

data class AppleProjectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float = 11f,
    val colorHex: Int = 0xFFFF1E3C.toInt(),
    val gravity: Float = 0f
)

data class ExplosiveSaveSpec(
    val x: Float,
    val y: Float,
    val size: Float = 42f,
    val label: String = "SAVE"
)

data class ExplosiveSaveState(
    val spec: ExplosiveSaveSpec,
    var triggered: Boolean = false,
    var scale: Float = 1.0f,
    val maxScale: Float = 2.65f,
    var flashTimer: Float = 0f
) {
    val left: Float get() = spec.x
    val top: Float get() = spec.y
    val right: Float get() = spec.x + spec.size
    val bottom: Float get() = spec.y + spec.size
    val centerX: Float get() = spec.x + spec.size * 0.5f
    val centerY: Float get() = spec.y + spec.size * 0.5f
}

enum class ShaftWallBehavior {
    ROTATE_45,
    SLIDE_OPEN
}

data class RotatingWallSpec(
    val rect: PlatformRect,
    val behavior: ShaftWallBehavior,
    val triggerZone: PlatformRect,
    val targetAngle: Float = 45f,
    val slideOffsetX: Float = 75f
)

data class RotatingWallState(
    val spec: RotatingWallSpec,
    var triggered: Boolean = false,
    var currentAngle: Float = 0f,
    var currentOffsetX: Float = 0f
)

data class RainbowAppleRoomSpec(
    val treeX: Float,
    val treeY: Float,
    val showerMinX: Float,
    val showerMaxX: Float,
    val tiltTriggerZone: PlatformRect,
    val spiralCenterX: Float,
    val spiralCenterY: Float,
    val spiralTriggerZone: PlatformRect
)

data class RainbowAppleRoomState(
    val spec: RainbowAppleRoomSpec,
    var rainTimer: Float = 0.55f,
    var rainIdx: Int = 0,
    var tiltTriggered: Boolean = false,
    var tiltElapsed: Float = 0f,
    var spiralTriggered: Boolean = false,
    var spiralAngle: Float = 0f,
    var spiralSpawned: Int = 0,
    var spiralTimer: Float = 0f
)

data class BaitPortalPitfallSpec(
    val platformRect: PlatformRect,
    val portalRect: PlatformRect,
    val triggerZone: PlatformRect,
    val splitDistance: Float = 52f
)

data class BaitPortalPitfallState(
    val spec: BaitPortalPitfallSpec,
    var triggered: Boolean = false,
    var currentSplit: Float = 0f
) {
    fun splitHalves(): List<PlatformRect> {
        val r = spec.platformRect
        val mid = (r.left + r.right) * 0.5f
        return if (!triggered && currentSplit <= 0.5f) {
            listOf(r)
        } else {
            listOf(
                PlatformRect(r.left - currentSplit, r.top, mid - currentSplit, r.bottom, r.kind),
                PlatformRect(mid + currentSplit, r.top, r.right + currentSplit, r.bottom, r.kind)
            )
        }
    }
}

data class ChamberConfig(
    val staticSpikes: List<StaticSpikeSpec> = emptyList(),
    val colorGates: List<ColorGateSpec> = emptyList(),
    val colorSwitches: List<ColorSwitchSpec> = emptyList(),
    val wrapShafts: List<WrapShaftSpec> = emptyList(),
    val wallSigns: List<WallSignSpec> = emptyList(),
    val extendingSpikes: List<ExtendingSpikeSpec> = emptyList(),
    val fakeM9Saves: List<FakeM9SaveSpec> = emptyList(),
    val shiftingWalls: List<ShiftingWallSpec> = emptyList(),
    val killerTrees: List<KillerTreeSpec> = emptyList(),
    val explosiveSaves: List<ExplosiveSaveSpec> = emptyList(),
    val rotatingWalls: List<RotatingWallSpec> = emptyList(),
    val rainbowAppleRoom: RainbowAppleRoomSpec? = null,
    val baitPortalPitfall: BaitPortalPitfallSpec? = null
)
