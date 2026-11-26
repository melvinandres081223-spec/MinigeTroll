package com.melvin.minigetroll

import android.content.SharedPreferences
import com.melvin.minigetroll.controls.ControlButtonId
import com.melvin.minigetroll.controls.ControlConfig
import com.melvin.minigetroll.controls.ControlPreferences
import com.melvin.minigetroll.controls.NormalizedPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlPreferencesTest {

    @Test
    fun `save and load persists custom button coordinates size opacity and mute`() {
        val prefs = ControlPreferences(InMemorySharedPreferences())

        val custom = ControlConfig(
            positions = mapOf(
                ControlButtonId.LEFT to NormalizedPoint(0.15f, 0.72f),
                ControlButtonId.RIGHT to NormalizedPoint(0.28f, 0.72f),
                ControlButtonId.JUMP to NormalizedPoint(0.84f, 0.65f),
                ControlButtonId.SHOOT to NormalizedPoint(0.72f, 0.78f)
            ),
            sizePercent = 135,
            opacityPercent = 45,
            isMuted = true
        )
        prefs.save(custom)

        val loaded = prefs.load()
        assertEquals(135, loaded.sizePercent)
        assertEquals(45, loaded.opacityPercent)
        assertTrue(loaded.isMuted)
        assertEquals(0.15f, loaded.positions.getValue(ControlButtonId.LEFT).x, 0.001f)
        assertEquals(0.65f, loaded.positions.getValue(ControlButtonId.JUMP).y, 0.001f)
    }

    @Test
    fun `swap hands mirrors clusters horizontally`() {
        val base = ControlConfig()
        val swapped = base.swappedHands()
        assertTrue(swapped.positions.getValue(ControlButtonId.LEFT).x > 0.5f)
        assertTrue(swapped.positions.getValue(ControlButtonId.RIGHT).x > 0.5f)
        assertTrue(swapped.positions.getValue(ControlButtonId.JUMP).x < 0.5f)
        assertTrue(swapped.positions.getValue(ControlButtonId.SHOOT).x < 0.5f)
        assertTrue(
            "LEFT should remain left of RIGHT for thumb ergonomics",
            swapped.positions.getValue(ControlButtonId.LEFT).x < swapped.positions.getValue(ControlButtonId.RIGHT).x
        )
    }

    @Test
    fun `stage progress preferences save and load unlocked and current stage`() {
        val prefs = com.melvin.minigetroll.controls.StageProgressPreferences(InMemorySharedPreferences())
        val initial = prefs.load()
        assertEquals(1, initial.unlockedStage)
        assertEquals(1, initial.currentStage)

        prefs.save(unlockedStage = 20, currentStage = 20)
        val saved = prefs.load()
        assertEquals(20, saved.unlockedStage)
        assertEquals(20, saved.currentStage)
    }

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data.toMutableMap()
        override fun getString(key: String?, defValue: String?): String? = (data[key] as? String) ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = defValues
        override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = (data[key] as? Boolean) ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private var clearAll = false

            override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) pending[key] = values }
            override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
            override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
            override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
            override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
            override fun remove(key: String?) = apply { if (key != null) pending[key] = null }
            override fun clear() = apply { clearAll = true }

            override fun commit(): Boolean {
                apply()
                return true
            }

            override fun apply() {
                if (clearAll) data.clear()
                for ((k, v) in pending) {
                    if (v == null) data.remove(k) else data[k] = v
                }
            }
        }

        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    }
}
