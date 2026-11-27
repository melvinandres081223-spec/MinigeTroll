package com.melvin.minigetroll.audio

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.HandlerThread

/**
 * Synthesized 8-bit retro sound effects using Android's [ToneGenerator].
 * All tone playback runs on a dedicated background thread so the 60fps game loop never stalls.
 */
class SoundEffects(initialMuted: Boolean = false) {

    @Volatile
    var isMuted: Boolean = initialMuted

    private var toneGenerator: ToneGenerator? = null
    private val audioThread = HandlerThread("MinigeAudioThread").apply { start() }
    private val audioHandler = Handler(audioThread.looper)

    init {
        audioHandler.post {
            toneGenerator = try {
                ToneGenerator(AudioManager.STREAM_MUSIC, 85)
            } catch (_: Throwable) {
                null
            }
        }
    }

    fun playJump() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_DTMF_8, 55)
    }

    fun playDoubleJump() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_DTMF_D, 65)
    }

    fun playTrapTrigger() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_PROP_BEEP, 45)
    }

    fun playPortalWarp() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_DTMF_0, 75)
    }

    fun playSave() {
        if (isMuted) return
        audioHandler.post {
            val tg = toneGenerator ?: return@post
            try {
                tg.startTone(ToneGenerator.TONE_DTMF_5, 55)
            } catch (_: Throwable) {
            }
        }
        audioHandler.postDelayed({
            if (isMuted) return@postDelayed
            val tg = toneGenerator ?: return@postDelayed
            try {
                tg.startTone(ToneGenerator.TONE_DTMF_9, 85)
            } catch (_: Throwable) {
            }
        }, 60L)
    }

    fun playDeath() {
        if (isMuted) return
        audioHandler.removeCallbacksAndMessages(null)
        audioHandler.post {
            val tg = toneGenerator ?: return@post
            try {
                tg.startTone(ToneGenerator.TONE_SUP_ERROR, 90)
            } catch (_: Throwable) {
            }
        }
        audioHandler.postDelayed({
            if (isMuted) return@postDelayed
            val tg = toneGenerator ?: return@postDelayed
            try {
                tg.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 160)
            } catch (_: Throwable) {
            }
        }, 85L)
    }

    fun playStageClear() {
        if (isMuted) return
        audioHandler.removeCallbacksAndMessages(null)
        val notes = listOf(
            ToneGenerator.TONE_DTMF_1 to 0L,
            ToneGenerator.TONE_DTMF_5 to 85L,
            ToneGenerator.TONE_DTMF_9 to 170L,
            ToneGenerator.TONE_PROP_BEEP2 to 260L
        )
        for ((tone, delay) in notes) {
            audioHandler.postDelayed({
                if (isMuted) return@postDelayed
                val tg = toneGenerator ?: return@postDelayed
                try {
                    tg.startTone(tone, 80)
                } catch (_: Throwable) {
                }
            }, delay)
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        audioHandler.post {
            if (isMuted) return@post
            val tg = toneGenerator ?: return@post
            try {
                tg.startTone(toneType, durationMs)
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        audioHandler.removeCallbacksAndMessages(null)
        audioHandler.post {
            try {
                toneGenerator?.release()
            } catch (_: Throwable) {
            } finally {
                toneGenerator = null
                audioThread.quitSafely()
            }
        }
    }
}
