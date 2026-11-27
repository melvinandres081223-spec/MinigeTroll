package com.melvin.minigetroll.game

/**
 * Runtime entity state classes for mechanical/cyber chambers (Stages 17 through 20).
 */

data class SawbladeState(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float,
    val radius: Float,
    var angle: Float = 0f
)

data class CeilingSawState(
    var x: Float = World2StagesData.Stage11.CEILING_SAW_X,
    var y: Float = World2StagesData.Stage11.CEILING_SAW_REST_Y,
    val radius: Float = World2StagesData.Stage11.CEILING_SAW_RADIUS,
    var triggered: Boolean = false,
    var vy: Float = 0f,
    var angle: Float = 0f
)

data class PistonPairState(
    val spec: World2StagesData.PistonPairSpec,
    var leftArmRight: Float = spec.leftStartX,
    var rightArmLeft: Float = spec.rightStartX,
    var isClosing: Boolean = false
)

data class TiltingFloorState(
    val rect: Stage1Data.PlatformRect = World2StagesData.Stage16.tiltingFloor,
    var steppedOn: Boolean = false,
    var timer: Float = 0f,
    var collapsed: Boolean = false,
    var respawnTimer: Float = 0f,
    var yOffset: Float = 0f,
    var tiltDegrees: Float = 0f
)

data class MineHolderState(
    val blockRect: Stage1Data.PlatformRect,
    var steppedOn: Boolean = false,
    var shatterTimer: Float = 0f,
    var blockDestroyed: Boolean = false,
    var mineX: Float,
    var mineY: Float,
    val mineRadius: Float,
    var mineDropping: Boolean = false,
    var mineVy: Float = 0f
)

data class ElectricOrbProjectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float = 15f,
    var life: Float = 6.5f
)

enum class CyberCoreAttackType {
    ROTATING_LASERS,
    HOMING_ORBS
}

data class CyberCoreBossState(
    var x: Float = World2StagesData.Stage20.CORE_X,
    var y: Float = World2StagesData.Stage20.CORE_Y,
    val size: Float = World2StagesData.Stage20.CORE_SIZE,
    var hp: Int = 8,
    val maxHp: Int = 8,
    var isDefeated: Boolean = false,
    var hitFlashTimer: Float = 0f,
    var attackTimer: Float = 1.0f,
    var attackIndex: Int = 0,
    var beamAngle: Float = 0f,
    var beamPhaseTimer: Float = 0f,
    var beamsWarning: Boolean = false,
    var beamsActive: Boolean = false,
    var gravityFlipTimer: Float = 0f,
    var gravityFlipped: Boolean = false,
    var overloadSwitchIdx: Int = 0,
    var overloadCooldown: Float = 0f
) {
    val centerX: Float get() = x + size * 0.5f
    val centerY: Float get() = y + size * 0.5f
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + size
    val bottom: Float get() = y + size
}
