package com.melvin.minigetroll.game

enum class GamePhase {
    PLAYING,
    GAME_OVER,
    STAGE_CLEARED
}

enum class SlamPhase {
    IDLE,
    SLAMMING,
    PAUSED,
    RISING
}

enum class FloorDropPhase {
    SOLID,
    WARNING,
    DROPPED
}

enum class BossAttackType {
    BOUNCING_GALLONS,
    FLOOR_SHOCKWAVE,
    DROP_FLOOR
}

data class PlayerState(
    var x: Float = Stage1Data.PLAYER_START_X,
    var y: Float = Stage1Data.PLAYER_START_Y,
    val width: Float = Stage1Data.PLAYER_WIDTH,
    val height: Float = Stage1Data.PLAYER_HEIGHT,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var isGrounded: Boolean = false,
    var jumpsRemaining: Int = 2,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var shootCooldown: Float = 0f,
    var muzzleFlashTimer: Float = 0f,
    var walkAnimTimer: Float = 0f,
    var isAlive: Boolean = true
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height
    val centerX: Float get() = x + width * 0.5f
    val centerY: Float get() = y + height * 0.5f
}

data class Bullet(
    var x: Float,
    var y: Float,
    val vx: Float,
    val radius: Float = 5.5f,
    var active: Boolean = true
)

data class BloodParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val size: Float,
    val color: Int,
    var life: Float,
    val maxLife: Float
)

data class BloodStain(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val color: Int
)

data class SparkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val size: Float,
    val color: Int,
    var life: Float,
    val maxLife: Float
)

data class SaveBoxState(
    var x: Float = Stage2Data.SAVE_BOX_X,
    var y: Float = Stage2Data.SAVE_BOX_Y,
    val size: Float = Stage2Data.SAVE_BOX_SIZE,
    var isSaved: Boolean = false,
    var flashTimer: Float = 0f,
    var respawnX: Float = Stage2Data.SAVE_RESPAWN_X,
    var respawnY: Float = Stage2Data.SAVE_RESPAWN_Y
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + size
    val bottom: Float get() = y + size
}

// Stage 1 traps
data class FakeFloorState(
    var left: Float = Stage1Data.fakeFloorInitial.left,
    var top: Float = Stage1Data.fakeFloorInitial.top,
    var right: Float = Stage1Data.fakeFloorInitial.right,
    var bottom: Float = Stage1Data.fakeFloorInitial.bottom,
    var triggered: Boolean = false,
    var vy: Float = 0f,
    var shakeOffset: Float = 0f,
    var triggerTimer: Float = 0f
)

data class FlyingGallonState(
    var x: Float = Stage1Data.GALLON_INIT_X,
    var y: Float = Stage1Data.GALLON_INIT_Y,
    val width: Float = Stage1Data.GALLON_WIDTH,
    val height: Float = Stage1Data.GALLON_HEIGHT,
    var triggered: Boolean = false,
    var landed: Boolean = false,
    var vy: Float = 0f,
    var wobbleTimer: Float = 0f
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height
}

data class PopupSpikesState(
    var triggered: Boolean = false,
    var currentHeight: Float = 0f
)

// Stage 2 traps
data class MovingSpikesState(
    var x: Float = Stage2Data.MOVING_SPIKES_MIN_X,
    var vx: Float = Stage2Data.MOVING_SPIKES_SPEED,
    val minX: Float = Stage2Data.MOVING_SPIKES_MIN_X,
    val maxX: Float = Stage2Data.MOVING_SPIKES_MAX_X,
    val baseY: Float = Stage2Data.MOVING_SPIKES_BASE_Y,
    val count: Int = Stage2Data.MOVING_SPIKES_COUNT,
    val spikeWidth: Float = Stage2Data.MOVING_SPIKES_WIDTH,
    val spikeHeight: Float = Stage2Data.MOVING_SPIKES_HEIGHT
) {
    val right: Float get() = x + count * spikeWidth
}

data class SlammingBlockState(
    var x: Float = Stage2Data.SLAM_BLOCK_X,
    var y: Float = Stage2Data.SLAM_BLOCK_REST_Y,
    val width: Float = Stage2Data.SLAM_BLOCK_WIDTH,
    val height: Float = Stage2Data.SLAM_BLOCK_HEIGHT,
    val restY: Float = Stage2Data.SLAM_BLOCK_REST_Y,
    val maxY: Float = Stage2Data.SLAM_BLOCK_FLOOR_Y - Stage2Data.SLAM_BLOCK_HEIGHT,
    var vy: Float = 0f,
    var slamPhase: SlamPhase = SlamPhase.IDLE,
    var pauseTimer: Float = 0f
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height
}

data class MovingDoorState(
    var left: Float = Stage2Data.DOOR_INIT_LEFT,
    var top: Float = Stage2Data.DOOR_INIT_TOP,
    val width: Float = Stage2Data.DOOR_WIDTH,
    val height: Float = Stage2Data.DOOR_HEIGHT,
    var triggered: Boolean = false,
    var pitCoverTop: Float = Stage2Data.hiddenPitCover.top,
    var pitCoverBottom: Float = Stage2Data.hiddenPitCover.bottom,
    var pitCoverVy: Float = 0f
) {
    val right: Float get() = left + width
    val bottom: Float get() = top + height
    val pitCoverVisible: Boolean get() = pitCoverTop < Stage1Data.WORLD_HEIGHT + 40f
}

// Stage 3 & Stage 6 shared entities
data class InvisibleBlockState(
    val rect: Stage1Data.PlatformRect,
    var revealTimer: Float = 0f
)

data class FakeSaveBoxState(
    var x: Float = Stage3Data.FAKE_SAVE_X,
    var y: Float = Stage3Data.FAKE_SAVE_Y,
    val size: Float = Stage3Data.FAKE_SAVE_SIZE,
    var triggered: Boolean = false,
    var flashTimer: Float = 0f
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + size
    val bottom: Float get() = y + size
}

data class AmbushGallonState(
    var x: Float = Stage3Data.AMBUSH_GALLON_START_X,
    var y: Float = Stage3Data.AMBUSH_GALLON_Y,
    val width: Float = Stage1Data.GALLON_WIDTH,
    val height: Float = Stage1Data.GALLON_HEIGHT,
    var active: Boolean = false,
    var vx: Float = Stage3Data.AMBUSH_GALLON_SPEED_X
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height
}

// Stage 4..10 dynamic entities
data class DynamicGallon(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val width: Float = Stage1Data.GALLON_WIDTH,
    val height: Float = Stage1Data.GALLON_HEIGHT,
    val bouncesOnFloor: Boolean = false,
    val gravity: Float = 0f
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height
}

data class DisappearingBridgeState(
    val rect: Stage1Data.PlatformRect,
    var steppedOn: Boolean = false,
    var timer: Float = 0f,
    var gone: Boolean = false
)

data class CrumblePlatformState(
    val rect: Stage1Data.PlatformRect,
    var steppedOn: Boolean = false,
    var timer: Float = 0f,
    var gone: Boolean = false,
    var respawnTimer: Float = 0f
)

data class DroppableFloorState(
    val rect: Stage1Data.PlatformRect,
    var phase: FloorDropPhase = FloorDropPhase.SOLID,
    var timer: Float = 0f,
    var yOffset: Float = 0f
) {
    val isSolid: Boolean get() = phase != FloorDropPhase.DROPPED
    val currentTop: Float get() = rect.top + yOffset
    val currentBottom: Float get() = rect.bottom + yOffset
}

data class LaserBeamState(
    val spec: World1StagesData.LaserSpec,
    var cycleTimer: Float = 0f,
    var isActive: Boolean = false,
    var isWarning: Boolean = false
)

data class ShockwaveProjectile(
    var x: Float,
    val y: Float,
    val vx: Float,
    val width: Float = 38f,
    val height: Float = 32f
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + width
    val bottom: Float get() = y + height
}

data class BossState(
    var x: Float = World1StagesData.Stage10.BOSS_X,
    var y: Float = World1StagesData.Stage10.BOSS_Y,
    val width: Float = World1StagesData.Stage10.BOSS_WIDTH,
    val height: Float = World1StagesData.Stage10.BOSS_HEIGHT,
    var hp: Int = World1StagesData.Stage10.BOSS_MAX_HP,
    val maxHp: Int = World1StagesData.Stage10.BOSS_MAX_HP,
    var isDefeated: Boolean = false,
    var hitFlashTimer: Float = 0f,
    var attackTimer: Float = 1.2f,
    var attackIndex: Int = 0,
    var slamOffsetY: Float = 0f
) {
    val left: Float get() = x
    val top: Float get() = y + slamOffsetY
    val right: Float get() = x + width
    val bottom: Float get() = y + height + slamOffsetY
}
