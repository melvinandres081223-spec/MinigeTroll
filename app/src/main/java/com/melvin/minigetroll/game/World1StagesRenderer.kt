package com.melvin.minigetroll.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.sin

internal class World1StagesRenderer(private val r: GameRenderer) {

    private val conveyorBodyPaint = Paint().apply { color = Color.parseColor("#334155") }
    private val conveyorBorderPaint = Paint().apply {
        color = Color.parseColor("#64748B")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val conveyorArrowPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 18f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val crumblePaint = Paint().apply { color = Color.parseColor("#78350F") }
    private val crumbleTopPaint = Paint().apply { color = Color.parseColor("#D97706") }
    private val crumbleWarnPaint = Paint().apply {
        color = Color.parseColor("#FF4D6D")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val crumbleGhostPaint = Paint().apply {
        color = Color.argb(110, 250, 204, 21)
        style = Paint.Style.STROKE
        strokeWidth = 2f
        pathEffect = DashPathEffect(floatArrayOf(6f, 6f), 0f)
    }

    private val laserEmitterPaint = Paint().apply { color = Color.parseColor("#475569") }
    private val laserWarnPaint = Paint().apply {
        color = Color.argb(170, 250, 204, 21)
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val laserGlowPaint = Paint().apply {
        color = Color.argb(120, 255, 30, 60)
        strokeWidth = 22f
    }
    private val laserCorePaint = Paint().apply {
        color = Color.parseColor("#FFE4E6")
        strokeWidth = 6f
    }

    private val wallFillPaint = Paint().apply { color = Color.parseColor("#450A0A") }
    private val wallEdgePaint = Paint().apply { color = Color.parseColor("#FF1E3C") }

    private val dropWarnOverlayPaint = Paint().apply {
        color = Color.argb(110, 239, 68, 68)
    }
    private val dropWarnBorderPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        style = Paint.Style.STROKE
        strokeWidth = 3f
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
            4 -> renderStage4(canvas, engine)
            5 -> renderStage5(canvas, engine)
            6 -> renderStage6(canvas, engine)
            7 -> renderStage7(canvas, engine)
            8 -> renderStage8(canvas, engine)
            9 -> renderStage9(canvas, engine)
            10 -> renderStage10(canvas, engine)
        }
    }

    private fun renderStage4(canvas: Canvas, engine: GameEngine) {
        val s4 = World1StagesData.Stage4
        r.drawExitDoor(canvas, s4.exitDoor.left, s4.exitDoor.top, s4.exitDoor.right, s4.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s4.solids)

        // Disappearing bridge
        val bridge = engine.stage4Bridge
        if (!bridge.gone) {
            val br = bridge.rect
            val shakeX = if (bridge.steppedOn) sin(engine.worldTime * 75f) * 3f else 0f
            canvas.save()
            canvas.translate(shakeX, 0f)
            r.drawFakeBridgeRect(canvas, br.left, br.top, br.right, br.bottom)
            canvas.restore()
        }

        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
        r.drawFakeSaveBox(canvas, engine.fakeSaveBox, engine.worldTime)

        if (engine.fakeSaveBox.triggered) {
            val fs = engine.fakeSaveBox
            r.drawSpikeRow(canvas, fs.left - 12f, fs.top + 4f, 3, 22f, 22f)
            r.drawDownwardSpikeRow(canvas, fs.left - 12f, fs.bottom - 2f, 3, 22f, 18f)
        }

        for (g in engine.dynamicGallons) {
            r.drawGallon(canvas, g.left, g.top, g.right, g.bottom, 0f)
        }
    }

    private fun renderStage5(canvas: Canvas, engine: GameEngine) {
        val s5 = World1StagesData.Stage5
        r.drawExitDoor(canvas, s5.exitDoor.left, s5.exitDoor.top, s5.exitDoor.right, s5.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s5.solids)

        // Animated conveyor belt floors
        for (conv in s5.conveyors) {
            val rect = conv.rect
            canvas.drawRect(rect.left, rect.top, rect.right, rect.bottom, conveyorBodyPaint)
            canvas.drawRect(rect.left, rect.top, rect.right, rect.bottom, conveyorBorderPaint)

            canvas.save()
            canvas.clipRect(rect.left + 3f, rect.top, rect.right - 3f, rect.bottom)
            val dir = if (conv.pushSpeed >= 0f) 1f else -1f
            val glyph = if (dir > 0f) ">" else "<"
            val scroll = ((engine.worldTime * conv.pushSpeed * 0.45f) % 36f + 36f) % 36f
            var x = rect.left - 36f + scroll
            while (x < rect.right + 36f) {
                canvas.drawText(glyph, x, rect.top + 25f, conveyorArrowPaint)
                x += 36f
            }
            canvas.restore()
        }

        val cs = s5.conveyorSpikes
        r.drawSpikeRow(canvas, cs.left, cs.baseY, cs.count, cs.spikeWidth, cs.spikeHeight)

        // Dropping ceiling spikes
        val drop = s5.droppingCeilingSpikes
        canvas.drawRect(drop.left - 4f, 0f, drop.right + 4f, engine.stage5CeilingSpikeY, laserEmitterPaint)
        r.drawDownwardSpikeRow(canvas, drop.left, engine.stage5CeilingSpikeY, drop.count, drop.spikeWidth, drop.spikeHeight)

        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage6(canvas: Canvas, engine: GameEngine) {
        val s6 = World1StagesData.Stage6
        r.drawExitDoor(canvas, s6.realExitDoor.left, s6.realExitDoor.top, s6.realExitDoor.right, s6.realExitDoor.bottom, engine.worldTime)

        // Decoy EXIT door + floor that drop when touched
        if (engine.stage6FakeExitDropY < 240f) {
            val fd = s6.fakeExitDoor
            val ff = s6.fakeExitFloor
            val dy = engine.stage6FakeExitDropY
            r.drawExitDoor(canvas, fd.left, fd.top + dy, fd.right, fd.bottom + dy, engine.worldTime)
            r.drawSolidPlatforms(
                canvas,
                listOf(Stage1Data.PlatformRect(ff.left, ff.top + dy, ff.right, ff.bottom + dy))
            )
        }

        for (strip in s6.pitSpikes) {
            r.drawSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }
        val fp = s6.fakeExitPitSpikes
        r.drawSpikeRow(canvas, fp.left, fp.baseY, fp.count, fp.spikeWidth, fp.spikeHeight)

        r.drawSolidPlatforms(canvas, s6.solids)
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
        r.drawInvisibleBlocks(canvas, engine.stage6MazeBlocks)
    }

    private fun renderStage7(canvas: Canvas, engine: GameEngine) {
        val s7 = World1StagesData.Stage7
        for (zone in s7.gravityZones) {
            val inside = engine.player.centerX in zone.left..zone.right &&
                engine.player.bottom > zone.top &&
                engine.player.top < zone.bottom
            r.drawReverseGravityZoneRect(canvas, zone.left, zone.top, zone.right, zone.bottom, engine.worldTime, inside)
        }

        r.drawExitDoor(canvas, s7.exitDoor.left, s7.exitDoor.top, s7.exitDoor.right, s7.exitDoor.bottom, engine.worldTime)

        for (strip in s7.floorSpikes) {
            r.drawSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }
        for (strip in s7.ceilingSpikes) {
            r.drawDownwardSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }

        r.drawSolidPlatforms(canvas, s7.solids)
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage8(canvas: Canvas, engine: GameEngine) {
        val s8 = World1StagesData.Stage8
        r.drawExitDoor(canvas, s8.exitDoor.left, s8.exitDoor.top, s8.exitDoor.right, s8.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s8.solids)

        for (c in engine.stage8Crumbles) {
            val rect = c.rect
            if (!c.gone) {
                val shakeX = if (c.steppedOn) sin(engine.worldTime * 80f) * 3f else 0f
                canvas.save()
                canvas.translate(shakeX, 0f)
                canvas.drawRect(rect.left, rect.top, rect.right, rect.bottom, crumblePaint)
                canvas.drawRect(rect.left, rect.top, rect.right, rect.top + 8f, crumbleTopPaint)
                if (c.steppedOn) {
                    canvas.drawRect(rect.left, rect.top, rect.right, rect.bottom, crumbleWarnPaint)
                }
                canvas.restore()
            } else if (c.respawnTimer <= 0.6f) {
                canvas.drawRect(rect.left, rect.top, rect.right, rect.bottom, crumbleGhostPaint)
            }
        }

        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)

        for (g in engine.dynamicGallons) {
            r.drawGallon(canvas, g.left, g.top, g.right, g.bottom, 0f)
        }
    }

    private fun renderStage9(canvas: Canvas, engine: GameEngine) {
        val s9 = World1StagesData.Stage9
        r.drawExitDoor(canvas, s9.exitDoor.left, s9.exitDoor.top, s9.exitDoor.right, s9.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s9.solids)

        for (strip in s9.sprintSpikes) {
            r.drawSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }

        // Timed pulsing lasers
        for (laser in engine.stage9Lasers) {
            val spec = laser.spec
            canvas.drawRect(spec.x - 14f, spec.top - 12f, spec.x + 14f, spec.top, laserEmitterPaint)
            if (laser.isActive) {
                canvas.drawLine(spec.x, spec.top, spec.x, spec.bottom, laserGlowPaint)
                canvas.drawLine(spec.x, spec.top, spec.x, spec.bottom, laserCorePaint)
            } else if (laser.isWarning) {
                canvas.drawLine(spec.x, spec.top, spec.x, spec.bottom, laserWarnPaint)
            }
        }

        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)

        // Chasing spike wall from the left
        if (engine.stage9WallActive) {
            val wl = engine.stage9WallX
            val wr = wl + s9.WALL_WIDTH
            canvas.drawRect(wl, 40f, wr, 650f, wallFillPaint)
            canvas.drawRect(wr - 6f, 40f, wr, 650f, wallEdgePaint)
            var sy = 56f
            while (sy < 630f) {
                tempPath.reset()
                tempPath.moveTo(wr, sy)
                tempPath.lineTo(wr + 18f, sy + 13f)
                tempPath.lineTo(wr, sy + 26f)
                tempPath.close()
                canvas.drawPath(tempPath, wallEdgePaint)
                sy += 28f
            }
        }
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

        // Royal golden crown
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

        // Angry brow slashes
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

        canvas.drawText("GALLON KING  (${boss.hp}/${boss.maxHp})", (barLeft + barRight) * 0.5f, barTop + 18f, hpLabelPaint)
    }
}
