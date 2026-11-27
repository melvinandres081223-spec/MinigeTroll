package com.melvin.minigetroll.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.sin

/**
 * Renders Stages 9 and 10 (U-Turn Chamber + Gallon King Citadel with Zap Switches).
 */
internal class World1StagesRenderer(private val r: GameRenderer) {

    private val dropWarnOverlayPaint = Paint().apply {
        color = Color.argb(110, 239, 68, 68)
    }
    private val dropWarnBorderPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val zapActivePaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        isAntiAlias = true
    }
    private val zapInactivePaint = Paint().apply {
        color = Color.argb(90, 148, 163, 184)
        isAntiAlias = true
    }
    private val zapBorderPaint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val zapTextPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 13f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val bossBluePaint = Paint().apply {
        color = Color.parseColor("#0284C7")
        isAntiAlias = true
    }
    private val bossDarkPaint = Paint().apply {
        color = Color.parseColor("#0369A1")
        isAntiAlias = true
    }
    private val bossHighlightPaint = Paint().apply {
        color = Color.parseColor("#7DD3FC")
        isAntiAlias = true
    }
    private val bossCrownPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        isAntiAlias = true
    }
    private val bossFlashPaint = Paint().apply {
        color = Color.argb(185, 255, 255, 255)
        isAntiAlias = true
    }
    private val bossAngryRedPaint = Paint().apply {
        color = Color.parseColor("#FF1E3C")
        isAntiAlias = true
    }
    private val bossTextPaint = Paint().apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 24f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    private val hpBgPaint = Paint().apply { color = Color.parseColor("#CC0F172A") }
    private val hpFillPaint = Paint().apply { color = Color.parseColor("#FF1E3C") }
    private val hpBorderPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val hpLabelPaint = Paint().apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 13f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val shockwaveOuterPaint = Paint().apply {
        color = Color.parseColor("#F97316")
        isAntiAlias = true
    }
    private val shockwaveInnerPaint = Paint().apply {
        color = Color.parseColor("#FEF08A")
        isAntiAlias = true
    }

    private val tempRect = RectF()
    private val tempPath = Path()

    fun renderStage(canvas: Canvas, engine: GameEngine) {
        when (engine.currentStage) {
            9 -> renderStage9(canvas, engine)
            10 -> renderStage10(canvas, engine)
        }
    }

    private fun renderStage9(canvas: Canvas, engine: GameEngine) {
        val door = Stage1Data.exitDoor
        r.drawExitDoor(canvas, door.left, door.top, door.right, door.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, Stage1Data.solidPlatforms)
        r.drawFakeBridge(canvas, engine.fakeFloor)
        r.drawPopupSpikes(canvas, engine.popupSpikes)
        r.drawPitSpikes(canvas)
        r.drawGallon(
            canvas,
            engine.flyingGallon.left,
            engine.flyingGallon.top,
            engine.flyingGallon.right,
            engine.flyingGallon.bottom,
            engine.flyingGallon.wobbleTimer
        )
    }

    private fun renderStage10(canvas: Canvas, engine: GameEngine) {
        val s10 = World1StagesData.Stage10
        r.drawSolidPlatforms(canvas, listOf(s10.leftSafeFloor, s10.bossPedestal) + s10.upperPlatforms)

        // Droppable middle floors
        for (floor in engine.stage10Floors) {
            if (floor.yOffset >= 200f) continue
            val rect = floor.rect
            val shakeX = if (floor.phase == FloorDropPhase.WARNING) sin(engine.worldTime * 65f) * 3f else 0f
            canvas.save()
            canvas.translate(shakeX, floor.yOffset)
            r.drawSolidPlatforms(canvas, listOf(rect))
            if (floor.phase == FloorDropPhase.WARNING) {
                canvas.drawRect(rect.left, rect.top, rect.right, rect.bottom, dropWarnOverlayPaint)
                canvas.drawRect(rect.left, rect.top, rect.right, rect.bottom, dropWarnBorderPaint)
            }
            canvas.restore()
        }

        if (engine.boss.isDefeated) {
            val d = s10.victoryExitDoor
            r.drawExitDoor(canvas, d.left, d.top, d.right, d.bottom, engine.worldTime)
        } else {
            // Rotating Zap Switch pads on upper catwalks (stomp crown OR hit active ZAP pad)
            val activeIdx = engine.boss.zapSwitchIdx % s10.zapSwitches.size
            s10.zapSwitches.forEachIndexed { idx, sw ->
                val isActive = idx == activeIdx
                tempRect.set(sw.left, sw.top, sw.right, sw.bottom)
                if (isActive) {
                    val pulse = 0.7f + 0.3f * sin(engine.worldTime * 8f)
                    zapActivePaint.alpha = (185 + pulse * 70).toInt().coerceIn(180, 255)
                    canvas.drawRoundRect(tempRect, 4f, 4f, zapActivePaint)
                    canvas.drawRoundRect(tempRect, 4f, 4f, zapBorderPaint)
                    canvas.drawText("ZAP!", (sw.left + sw.right) * 0.5f, sw.top - 6f, zapTextPaint)
                } else {
                    canvas.drawRoundRect(tempRect, 4f, 4f, zapInactivePaint)
                }
            }
            zapActivePaint.alpha = 255

            drawGallonKingBoss(canvas, engine.boss, engine.worldTime)
            drawBossHpBar(canvas, engine.boss)
        }

        for (g in engine.dynamicGallons) {
            r.drawGallon(canvas, g.left, g.top, g.right, g.bottom, 0f)
        }

        for (sw in engine.shockwaves) {
            tempPath.reset()
            tempPath.moveTo(sw.left, sw.bottom)
            tempPath.lineTo(sw.left + sw.width * 0.35f, sw.top)
            tempPath.lineTo(sw.right, sw.bottom)
            tempPath.close()
            canvas.drawPath(tempPath, shockwaveOuterPaint)

            tempPath.reset()
            tempPath.moveTo(sw.left + 8f, sw.bottom)
            tempPath.lineTo(sw.left + sw.width * 0.38f, sw.top + 10f)
            tempPath.lineTo(sw.right - 8f, sw.bottom)
            tempPath.close()
            canvas.drawPath(tempPath, shockwaveInnerPaint)
        }
    }

    private fun drawGallonKingBoss(canvas: Canvas, boss: BossState, worldTime: Float) {
        val bob = sin(worldTime * 3f) * 4f
        val l = boss.left
        val t = boss.top + bob
        val right = boss.right
        val b = boss.bottom + bob
        val cx = (l + right) * 0.5f

        // Royal golden crown (stomp target)
        tempPath.reset()
        tempPath.moveTo(cx - 46f, t + 14f)
        tempPath.lineTo(cx - 52f, t - 26f)
        tempPath.lineTo(cx - 22f, t - 4f)
        tempPath.lineTo(cx, t - 36f)
        tempPath.lineTo(cx + 22f, t - 4f)
        tempPath.lineTo(cx + 52f, t - 26f)
        tempPath.lineTo(cx + 46f, t + 14f)
        tempPath.close()
        canvas.drawPath(tempPath, bossCrownPaint)

        // Cap & handle
        tempRect.set(cx - 32f, t + 10f, cx + 32f, t + 36f)
        canvas.drawRoundRect(tempRect, 6f, 6f, bossDarkPaint)

        tempRect.set(right - 26f, t + 56f, right + 10f, t + 150f)
        canvas.drawRoundRect(tempRect, 12f, 12f, bossDarkPaint)

        // Giant jug body
        tempRect.set(l, t + 32f, right, b)
        canvas.drawRoundRect(tempRect, 22f, 22f, bossBluePaint)

        // Shine & ridges
        tempRect.set(l + 14f, t + 52f, l + 32f, b - 24f)
        canvas.drawRoundRect(tempRect, 8f, 8f, bossHighlightPaint)
        canvas.drawRect(l + 6f, t + 188f, right - 6f, t + 196f, bossDarkPaint)
        canvas.drawRect(l + 6f, b - 40f, right - 6f, b - 32f, bossDarkPaint)

        // Angry eyes + scowling eyebrows
        canvas.drawCircle(cx - 34f, t + 105f, 16f, bossAngryRedPaint)
        canvas.drawCircle(cx + 26f, t + 105f, 16f, bossAngryRedPaint)
        canvas.drawCircle(cx - 36f, t + 105f, 7f, bossTextPaint)
        canvas.drawCircle(cx + 24f, t + 105f, 7f, bossTextPaint)

        tempPath.reset()
        tempPath.moveTo(cx - 58f, t + 78f)
        tempPath.lineTo(cx - 12f, t + 94f)
        tempPath.lineTo(cx - 16f, t + 102f)
        tempPath.lineTo(cx - 60f, t + 88f)
        tempPath.close()
        canvas.drawPath(tempPath, bossCrownPaint)

        tempPath.reset()
        tempPath.moveTo(cx + 52f, t + 78f)
        tempPath.lineTo(cx + 6f, t + 94f)
        tempPath.lineTo(cx + 10f, t + 102f)
        tempPath.lineTo(cx + 54f, t + 88f)
        tempPath.close()
        canvas.drawPath(tempPath, bossCrownPaint)

        // Label
        tempRect.set(l + 24f, t + 210f, right - 24f, t + 252f)
        canvas.drawRoundRect(tempRect, 8f, 8f, bossDarkPaint)
        canvas.drawText("5GAL KING", cx, t + 240f, bossTextPaint)

        if (boss.hitFlashTimer > 0f) {
            tempRect.set(l, t + 32f, right, b)
            canvas.drawRoundRect(tempRect, 22f, 22f, bossFlashPaint)
        }
    }

    private fun drawBossHpBar(canvas: Canvas, boss: BossState) {
        val barLeft = 410f
        val barTop = 76f
        val barRight = 870f
        val barBottom = 102f
        val ratio = (boss.hp.toFloat() / boss.maxHp.toFloat()).coerceIn(0f, 1f)

        tempRect.set(barLeft, barTop, barRight, barBottom)
        canvas.drawRoundRect(tempRect, 6f, 6f, hpBgPaint)

        if (ratio > 0f) {
            val fillRight = barLeft + 4f + (barRight - barLeft - 8f) * ratio
            tempRect.set(barLeft + 4f, barTop + 4f, fillRight, barBottom - 4f)
            canvas.drawRoundRect(tempRect, 4f, 4f, hpFillPaint)
        }

        tempRect.set(barLeft, barTop, barRight, barBottom)
        canvas.drawRoundRect(tempRect, 6f, 6f, hpBorderPaint)

        canvas.drawText("GALLON KING  (${boss.hp}/${boss.maxHp}) — STOMP OR ZAP!", (barLeft + barRight) * 0.5f, barTop + 18f, hpLabelPaint)
    }
}
