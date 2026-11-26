package com.melvin.minigetroll.controls

import android.content.Context
import android.content.SharedPreferences

enum class ControlButtonId(val label: String) {
    LEFT("◀"),
    RIGHT("▶"),
    JUMP("JUMP"),
    SHOOT("SHOOT")
}

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

data class ControlConfig(
    val positions: Map<ControlButtonId, NormalizedPoint> = defaultPositions(),
    val sizePercent: Int = DEFAULT_SIZE_PERCENT,
    val opacityPercent: Int = DEFAULT_OPACITY_PERCENT,
    val isMuted: Boolean = false
) {
    companion object {
        const val MIN_SIZE_PERCENT = 70
        const val MAX_SIZE_PERCENT = 150
        const val DEFAULT_SIZE_PERCENT = 100

        const val MIN_OPACITY_PERCENT = 20
        const val MAX_OPACITY_PERCENT = 100
        const val DEFAULT_OPACITY_PERCENT = 75

        fun defaultPositions(): Map<ControlButtonId, NormalizedPoint> = mapOf(
            ControlButtonId.LEFT to NormalizedPoint(0.085f, 0.80f),
            ControlButtonId.RIGHT to NormalizedPoint(0.205f, 0.80f),
            ControlButtonId.SHOOT to NormalizedPoint(0.785f, 0.82f),
            ControlButtonId.JUMP to NormalizedPoint(0.905f, 0.77f)
        )
    }

    fun swappedHands(): ControlConfig {
        val currentLeft = positions[ControlButtonId.LEFT] ?: NormalizedPoint(0.085f, 0.80f)
        val currentRight = positions[ControlButtonId.RIGHT] ?: NormalizedPoint(0.205f, 0.80f)
        val currentShoot = positions[ControlButtonId.SHOOT] ?: NormalizedPoint(0.785f, 0.82f)
        val currentJump = positions[ControlButtonId.JUMP] ?: NormalizedPoint(0.905f, 0.77f)

        // Mirror horizontally while keeping LEFT to the left of RIGHT for natural thumb ergonomics.
        val mirroredLeftX = 1f - currentRight.x
        val mirroredRightX = 1f - currentLeft.x

        return copy(
            positions = mapOf(
                ControlButtonId.LEFT to NormalizedPoint(mirroredLeftX.coerceIn(0.05f, 0.95f), currentLeft.y),
                ControlButtonId.RIGHT to NormalizedPoint(mirroredRightX.coerceIn(0.05f, 0.95f), currentRight.y),
                ControlButtonId.SHOOT to NormalizedPoint((1f - currentShoot.x).coerceIn(0.05f, 0.95f), currentShoot.y),
                ControlButtonId.JUMP to NormalizedPoint((1f - currentJump.x).coerceIn(0.05f, 0.95f), currentJump.y)
            )
        )
    }

    fun resetLayoutToDefault(): ControlConfig {
        return copy(
            positions = defaultPositions(),
            sizePercent = DEFAULT_SIZE_PERCENT,
            opacityPercent = DEFAULT_OPACITY_PERCENT
        )
    }
}

class ControlPreferences internal constructor(
    private val prefs: SharedPreferences
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun load(): ControlConfig {
        val defaults = ControlConfig.defaultPositions()
        val positions = ControlButtonId.entries.associateWith { id ->
            val def = defaults.getValue(id)
            val x = prefs.getFloat(keyX(id), def.x).coerceIn(0.04f, 0.96f)
            val y = prefs.getFloat(keyY(id), def.y).coerceIn(0.12f, 0.94f)
            NormalizedPoint(x, y)
        }
        val size = prefs.getInt(KEY_SIZE_PERCENT, ControlConfig.DEFAULT_SIZE_PERCENT)
            .coerceIn(ControlConfig.MIN_SIZE_PERCENT, ControlConfig.MAX_SIZE_PERCENT)
        val opacity = prefs.getInt(KEY_OPACITY_PERCENT, ControlConfig.DEFAULT_OPACITY_PERCENT)
            .coerceIn(ControlConfig.MIN_OPACITY_PERCENT, ControlConfig.MAX_OPACITY_PERCENT)
        val muted = prefs.getBoolean(KEY_MUTED, false)
        return ControlConfig(
            positions = positions,
            sizePercent = size,
            opacityPercent = opacity,
            isMuted = muted
        )
    }

    fun save(config: ControlConfig) {
        prefs.edit().apply {
            for ((id, point) in config.positions) {
                putFloat(keyX(id), point.x)
                putFloat(keyY(id), point.y)
            }
            putInt(KEY_SIZE_PERCENT, config.sizePercent)
            putInt(KEY_OPACITY_PERCENT, config.opacityPercent)
            putBoolean(KEY_MUTED, config.isMuted)
            apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "minige_troll_prefs"
        private const val KEY_SIZE_PERCENT = "btn_size_percent"
        private const val KEY_OPACITY_PERCENT = "btn_opacity_percent"
        private const val KEY_MUTED = "audio_muted"

        private fun keyX(id: ControlButtonId) = "btn_${id.name.lowercase()}_x"
        private fun keyY(id: ControlButtonId) = "btn_${id.name.lowercase()}_y"
    }
}
