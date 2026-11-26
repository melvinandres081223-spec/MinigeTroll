package com.melvin.minigetroll.controls

import android.content.Context
import android.content.SharedPreferences

data class StageProgress(
    val unlockedStage: Int = 1,
    val currentStage: Int = 1
)

class StageProgressPreferences internal constructor(
    private val prefs: SharedPreferences
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun load(): StageProgress {
        val unlocked = prefs.getInt(KEY_UNLOCKED_STAGE, 1).coerceIn(1, MAX_STAGE)
        val current = prefs.getInt(KEY_CURRENT_STAGE, 1).coerceIn(1, MAX_STAGE)
        return StageProgress(unlockedStage = unlocked, currentStage = current)
    }

    fun save(unlockedStage: Int, currentStage: Int) {
        prefs.edit()
            .putInt(KEY_UNLOCKED_STAGE, unlockedStage.coerceIn(1, MAX_STAGE))
            .putInt(KEY_CURRENT_STAGE, currentStage.coerceIn(1, MAX_STAGE))
            .apply()
    }

    companion object {
        const val MAX_STAGE = 20
        private const val PREFS_NAME = "minige_troll_prefs"
        private const val KEY_UNLOCKED_STAGE = "unlocked_stage"
        private const val KEY_CURRENT_STAGE = "current_stage"
    }
}
