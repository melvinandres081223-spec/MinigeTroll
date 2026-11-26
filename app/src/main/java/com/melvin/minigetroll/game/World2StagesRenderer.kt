package com.melvin.minigetroll.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

internal class World2StagesRenderer(private val r: GameRenderer) {

    private val sawSteelPaint = Paint().apply {
        color = Color.parseColor("#CBD5E1")
        isAntiAlias = true
    }
    private val sawRimPaint = Paint().apply {
        color = Color.parseColor("#64748B")
        style = Paint.Style.STROKE
        strokeWidth = 3f
        isAntiAlias = true
    }
    private val sawCenterPaint = Paint().apply {
        color = Color.parseColor("#FF1E3C")
        isAntiAlias = true
    }
    private val railPaint = Paint().apply {
        color = Color.parseColor("#475569")
        strokeWidth = 4f
    }

    private val cyanPortalOuter = Paint().apply { color = Color.argb(110, 6, 182, 212); isAntiAlias = true }
    private val cyanPortalStroke = Paint().apply { color = Color.parseColor("#22D3EE"); style = Paint.Style.STROKE; strokeWidth = 4f; isAntiAlias = true }
    private val orangePortalOuter = Paint().apply { color = Color.argb(110, 249, 115, 22); isAntiAlias = true }
    private val orangePortalStroke = Paint().apply { color = Color.parseColor("#FB923C"); style = Paint.Style.STROKE; strokeWidth = 4f; isAntiAlias = true }

    private val springCoilPaint = Paint().apply { color = Color.parseColor("#94A3B8"); strokeWidth = 3.5f }
    private val springPadPaint = Paint().apply { color = Color.parseColor("#FACC15") }
    private val springEdgePaint = Paint().apply { color = Color.parseColor("#CA8A04") }

    private val darknessPaint = Paint()
    private val faintSpikeOutlinePaint = Paint().apply {
        color = Color.argb(135, 255, 30, 60)
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }
    private val faintDoorBeaconPaint = Paint().apply {
        color = Color.argb(120, 46, 230, 107)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 15f
        textAlign = Paint.Align.CENTER
    }

    private val glitchFillPaint = Paint()
    private val glitchBorderPaint = Paint().apply {
        color = Color.parseColor("#E879F9")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val glitchTextPaint = Paint().apply {
        color = Color.parseColor("#F0ABFC")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 16f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val pistonBodyPaint = Paint().apply { color = Color.parseColor("#334155") }
    private val pistonArmPaint = Paint().apply { color = Color.parseColor("#64748B") }
    private val pistonHeadPaint = Paint().apply { color = Color.parseColor("#F59E0B") }

    private val tiltFloorPaint = Paint().apply { color = Color.parseColor("#475569") }
    private val tiltTopPaint = Paint().apply { color = Color.parseColor("#F59E0B") }
    private val tiltGhostPaint = Paint().apply {
        color = Color.argb(110, 245, 158, 11)
        style = Paint.Style.STROKE
        strokeWidth = 2f
        pathEffect = DashPathEffect(floatArrayOf(6f, 6f), 0f)
    }

    private val zeroGFillPaint = Paint().apply { color = Color.argb(45, 56, 189, 248) }
    private val zeroGBorderPaint = Paint().apply {
        color = Color.argb(130, 56, 189, 248)
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val holderFillPaint = Paint().apply { color = Color.parseColor("#0284C7") }
    private val holderBorderPaint = Paint().apply {
        color = Color.parseColor("#7DD3FC")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val mineBodyPaint = Paint().apply { color = Color.parseColor("#1E293B"); isAntiAlias = true }
    private val mineGlowPaint = Paint().apply { color = Color.parseColor("#FACC15"); style = Paint.Style.STROKE; strokeWidth = 3f; isAntiAlias = true }
    private val mineCorePaint = Paint().apply { color = Color.parseColor("#FF1E3C"); isAntiAlias = true }

    private val coreOuterPaint = Paint().apply { color = Color.parseColor("#0F172A"); isAntiAlias = true }
    private val coreNeonPaint = Paint().apply { color = Color.parseColor("#22D3EE"); style = Paint.Style.STROKE; strokeWidth = 4f; isAntiAlias = true }
    private val coreMagentaPaint = Paint().apply { color = Color.parseColor("#E879F9"); style = Paint.Style.STROKE; strokeWidth = 3f; isAntiAlias = true }
    private val coreEyePaint = Paint().apply { color = Color.parseColor("#FF1E3C"); isAntiAlias = true }
    private val coreFlashPaint = Paint().apply { color = Color.argb(180, 255, 255, 255); isAntiAlias = true }
    private val laserWarnPaint = Paint().apply {
        color = Color.argb(160, 250, 204, 21)
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val laserGlowPaint = Paint().apply { color = Color.argb(120, 255, 30, 60); strokeWidth = 20f }
    private val laserCorePaint = Paint().apply { color = Color.parseColor("#FFE4E6"); strokeWidth = 6f }
    private val orbOuterPaint = Paint().apply { color = Color.parseColor("#38BDF8"); isAntiAlias = true }
    private val orbInnerPaint = Paint().apply { color = Color.parseColor("#FEF08A"); isAntiAlias = true }
    private val hpBgPaint = Paint().apply { color = Color.parseColor("#CC0F172A") }
    private val hpFillPaint = Paint().apply { color = Color.parseColor("#22D3EE") }
    private val hpRageFillPaint = Paint().apply { color = Color.parseColor("#FF1E3C") }
    private val hpBorderPaint = Paint().apply { color = Color.parseColor("#E879F9"); style = Paint.Style.STROKE; strokeWidth = 2.5f }
    private val hpLabelPaint = Paint().apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 13f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val tempRect = RectF()
    private val tempPath = Path()

    fun renderStage(canvas: Canvas, engine: GameEngine) {
        when (engine.currentStage) {
            11 -> renderStage11(canvas, engine)
            12 -> renderStage12(canvas, engine)
            13 -> renderStage13(canvas, engine)
            14 -> renderStage14World(canvas, engine)
            15 -> renderStage15(canvas, engine)
            16 -> renderStage16(canvas, engine)
            17 -> renderStage17(canvas, engine)
            18 -> renderStage18(canvas, engine)
            19 -> renderStage19(canvas, engine)
            20 -> renderStage20(canvas, engine)
        }
    }

    fun renderPostPlayerOverlay(canvas: Canvas, engine: GameEngine) {
        if (engine.currentStage != 14) return
        val px = engine.player.centerX
        val py = engine.player.centerY
        darknessPaint.shader = RadialGradient(
            px, py, 205f,
            intArrayOf(Color.TRANSPARENT, Color.argb(120, 6, 8, 14), Color.argb(242, 6, 8, 14)),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(-360f, -120f, Stage1Data.WORLD_WIDTH + 360f, Stage1Data.WORLD_HEIGHT + 120f, darknessPaint)
        darknessPaint.shader = null

        // Faint glowing red outlines on spikes in darkness
        for (strip in World2StagesData.Stage14.spikes) {
            for (i in 0 until strip.count) {
                val sl = strip.left + i * strip.spikeWidth
                val sr = sl + strip.spikeWidth
                tempPath.reset()
                tempPath.moveTo(sl, strip.baseY)
                tempPath.lineTo((sl + sr) * 0.5f, strip.baseY - strip.spikeHeight)
                tempPath.lineTo(sr, strip.baseY)
                tempPath.close()
                canvas.drawPath(tempPath, faintSpikeOutlinePaint)
            }
        }
        for (gate in engine.colorGates) {
            if (!gate.unlocked) {
                val gr = gate.spec.rect
                faintDoorBeaconPaint.color = Color.argb(140, Color.red(gate.spec.color.fillHex), Color.green(gate.spec.color.fillHex), Color.blue(gate.spec.color.fillHex))
                canvas.drawRect(gr.left, gr.top, gr.right, gr.bottom, faintSpikeOutlinePaint)
                canvas.drawText("LOCK", (gr.left + gr.right) * 0.5f, (gr.top + gr.bottom) * 0.5f, faintDoorBeaconPaint)
            }
        }
        for (sw in engine.colorSwitches) {
            if (!sw.triggeredAsBait) {
                val sr = sw.spec.rect
                faintDoorBeaconPaint.color = Color.argb(135, Color.red(sw.spec.color.fillHex), Color.green(sw.spec.color.fillHex), Color.blue(sw.spec.color.fillHex))
                canvas.drawRect(sr.left, sr.top, sr.right, sr.bottom, faintDoorBeaconPaint)
                canvas.drawText(sw.spec.color.label, (sr.left + sr.right) * 0.5f, sr.top - 4f, faintDoorBeaconPaint)
            }
        }
        for (m9 in engine.fakeM9Saves) {
            faintDoorBeaconPaint.color = Color.argb(120, 250, 204, 21)
            canvas.drawText("M9", (m9.left + m9.right) * 0.5f, m9.top + 26f, faintDoorBeaconPaint)
        }
        faintDoorBeaconPaint.color = Color.argb(120, 46, 230, 107)
        val d = World2StagesData.Stage14.exitDoor
        canvas.drawText("EXIT", (d.left + d.right) * 0.5f, d.top - 11f, faintDoorBeaconPaint)
    }

    private fun renderStage11(canvas: Canvas, engine: GameEngine) {
        val s11 = World2StagesData.Stage11
        r.drawExitDoor(canvas, s11.exitDoor.left, s11.exitDoor.top, s11.exitDoor.right, s11.exitDoor.bottom, engine.worldTime)
        for (saw in engine.stage11Saws) {
            canvas.drawLine(saw.minX, saw.y, saw.maxX, saw.y, railPaint)
            drawSawblade(canvas, saw.x, saw.y, saw.radius, saw.angle)
        }
        val cs = engine.stage11CeilingSaw
        canvas.drawLine(cs.x, 0f, cs.x, cs.y, railPaint)
        drawSawblade(canvas, cs.x, cs.y, cs.radius, cs.angle)

        r.drawSolidPlatforms(canvas, s11.solids)
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage12(canvas: Canvas, engine: GameEngine) {
        val s12 = World2StagesData.Stage12
        r.drawExitDoor(canvas, s12.exitDoor.left, s12.exitDoor.top, s12.exitDoor.right, s12.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s12.solids)
        val ts = s12.trollSpikes
        r.drawSpikeRow(canvas, ts.left, ts.baseY, ts.count, ts.spikeWidth, ts.spikeHeight)

        for (pair in s12.portalPairs) {
            drawPortal(canvas, pair.entryRect, isCyan = true, engine.worldTime)
            drawPortal(canvas, pair.exitRect, isCyan = false, engine.worldTime)
        }
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage13(canvas: Canvas, engine: GameEngine) {
        val s13 = World2StagesData.Stage13
        r.drawExitDoor(canvas, s13.exitDoor.left, s13.exitDoor.top, s13.exitDoor.right, s13.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s13.solids)
        val cs = s13.ceilingSpikes
        r.drawDownwardSpikeRow(canvas, cs.left, cs.baseY, cs.count, cs.spikeWidth, cs.spikeHeight)
        val ps = s13.pitSpikes
        r.drawSpikeRow(canvas, ps.left, ps.baseY, ps.count, ps.spikeWidth, ps.spikeHeight)

        for (spring in s13.springs) {
            drawSpringPad(canvas, spring.rect)
        }
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage14World(canvas: Canvas, engine: GameEngine) {
        val s14 = World2StagesData.Stage14
        r.drawExitDoor(canvas, s14.exitDoor.left, s14.exitDoor.top, s14.exitDoor.right, s14.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s14.solids)
        for (strip in s14.spikes) {
            r.drawSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage15(canvas: Canvas, engine: GameEngine) {
        val s15 = World2StagesData.Stage15
        val gz = s15.glitchZone
        val alpha = if (engine.isControlsReversed) 75 else 38
        glitchFillPaint.color = Color.argb(alpha, 168, 85, 247)
        canvas.drawRect(gz.left, gz.top, gz.right, gz.bottom, glitchFillPaint)
        canvas.drawRect(gz.left, gz.top, gz.right, gz.bottom, glitchBorderPaint)
        // Glitch scanlines
        glitchFillPaint.color = Color.argb(70, 240, 171, 252)
        for (i in 0 until 5) {
            val gy = gz.top + ((engine.worldTime * 90f + i * 85f) % (gz.height - 20f))
            canvas.drawRect(gz.left + 8f, gy, gz.right - 8f, gy + 4f, glitchFillPaint)
        }
        canvas.drawText("GLITCH: L <-> R SWAPPED", (gz.left + gz.right) * 0.5f, gz.top + 32f, glitchTextPaint)

        r.drawExitDoor(canvas, s15.exitDoor.left, s15.exitDoor.top, s15.exitDoor.right, s15.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s15.solids)
        for (strip in s15.spikes) {
            r.drawSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage16(canvas: Canvas, engine: GameEngine) {
        val s16 = World2StagesData.Stage16
        r.drawExitDoor(canvas, s16.exitDoor.left, s16.exitDoor.top, s16.exitDoor.right, s16.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s16.solids)

        // Tilting collapsing floor
        val tf = engine.stage16TiltingFloor
        val fr = tf.rect
        if (!tf.collapsed || tf.yOffset < 200f) {
            canvas.save()
            canvas.translate(0f, tf.yOffset)
            canvas.rotate(tf.tiltDegrees, fr.left, fr.top)
            canvas.drawRect(fr.left, fr.top, fr.right, fr.bottom, tiltFloorPaint)
            canvas.drawRect(fr.left, fr.top, fr.right, fr.top + 8f, tiltTopPaint)
            canvas.restore()
        } else if (tf.respawnTimer < 0.6f) {
            canvas.drawRect(fr.left, fr.top, fr.right, fr.bottom, tiltGhostPaint)
        }

        // Mechanical horizontal pistons
        for (piston in engine.stage16Pistons) {
            val spec = piston.spec
            // Left housing & arm
            canvas.drawRect(spec.leftStartX - 36f, spec.top - 8f, spec.leftStartX, spec.bottom + 8f, pistonBodyPaint)
            canvas.drawRect(spec.leftStartX, spec.top + 14f, piston.leftArmRight - 14f, spec.bottom - 14f, pistonArmPaint)
            canvas.drawRect(piston.leftArmRight - 16f, spec.top, piston.leftArmRight, spec.bottom, pistonHeadPaint)
            // Right housing & arm
            canvas.drawRect(spec.rightStartX, spec.top - 8f, spec.rightStartX + 36f, spec.bottom + 8f, pistonBodyPaint)
            canvas.drawRect(piston.rightArmLeft + 14f, spec.top + 14f, spec.rightStartX, spec.bottom - 14f, pistonArmPaint)
            canvas.drawRect(piston.rightArmLeft, spec.top, piston.rightArmLeft + 16f, spec.bottom, pistonHeadPaint)
        }

        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage17(canvas: Canvas, engine: GameEngine) {
        val s17 = World2StagesData.Stage17
        val zg = s17.zeroGZone
        canvas.drawRect(zg.left, zg.top, zg.right, zg.bottom, zeroGFillPaint)
        canvas.drawRect(zg.left, zg.top, zg.right, zg.bottom, zeroGBorderPaint)
        glitchTextPaint.color = Color.parseColor("#7DD3FC")
        canvas.drawText("ZERO-G DRIFT — SHOOT BLUE BLOCKS!", (zg.left + zg.right) * 0.5f, zg.top + 28f, glitchTextPaint)
        glitchTextPaint.color = Color.parseColor("#F0ABFC")

        r.drawExitDoor(canvas, s17.exitDoor.left, s17.exitDoor.top, s17.exitDoor.right, s17.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s17.solids)

        for (h in engine.stage17Holders) {
            if (!h.blockDestroyed) {
                val br = h.blockRect
                canvas.drawRect(br.left, br.top, br.right, br.bottom, holderFillPaint)
                canvas.drawRect(br.left, br.top, br.right, br.bottom, holderBorderPaint)
                // Tether line to mine
                canvas.drawLine((br.left + br.right) * 0.5f, (br.top + br.bottom) * 0.5f, h.mineX, h.mineY, railPaint)
            }
            if (h.mineY < Stage1Data.WORLD_HEIGHT + 60f) {
                drawElectricMine(canvas, h.mineX, h.mineY, h.mineRadius, engine.worldTime)
            }
        }
        for (m in s17.ceilingMines) {
            drawElectricMine(canvas, (m.left + m.right) * 0.5f, (m.top + m.bottom) * 0.5f, m.width * 0.48f, engine.worldTime)
        }

        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage18(canvas: Canvas, engine: GameEngine) {
        val s18 = World2StagesData.Stage18
        val baseDoor = s18.baseExitDoor
        val dy = engine.stage18ShiftOffset
        r.drawExitDoor(canvas, baseDoor.left, baseDoor.top + dy, baseDoor.right, baseDoor.bottom + dy, engine.worldTime)
        val stage18BaseSolids = s18.fixedSolids + s18.shiftableSolids.map {
            Stage1Data.PlatformRect(it.left, it.top + dy, it.right, it.bottom + dy)
        }
        r.drawSolidPlatforms(canvas, stage18BaseSolids)
        for (strip in s18.pitSpikes) {
            r.drawSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage19(canvas: Canvas, engine: GameEngine) {
        val s19 = World2StagesData.Stage19
        r.drawExitDoor(canvas, s19.exitDoor.left, s19.exitDoor.top, s19.exitDoor.right, s19.exitDoor.bottom, engine.worldTime)
        for (saw in engine.stage19Saws) {
            if (saw.vx != 0f || saw.vy != 0f) {
                canvas.drawLine(saw.minX, saw.minY, saw.maxX, saw.maxY, railPaint)
            }
            drawSawblade(canvas, saw.x, saw.y, saw.radius, saw.angle)
        }
        r.drawSolidPlatforms(canvas, s19.solids)
        drawSpringPad(canvas, s19.spring.rect)
        drawPortal(canvas, s19.portal.entryRect, isCyan = true, engine.worldTime)
        drawPortal(canvas, s19.portal.exitRect, isCyan = false, engine.worldTime)
        r.drawSaveBox(canvas, engine.saveBox, engine.worldTime)
    }

    private fun renderStage20(canvas: Canvas, engine: GameEngine) {
        val s20 = World2StagesData.Stage20
        val boss = engine.cyberBoss

        if (boss.gravityFlipped && !boss.isDefeated) {
            glitchFillPaint.color = Color.argb(42, 168, 85, 247)
            canvas.drawRect(0f, 0f, Stage1Data.WORLD_WIDTH, Stage1Data.WORLD_HEIGHT, glitchFillPaint)
            canvas.drawText("RAGE PHASE: GRAVITY FLIPPED!", Stage1Data.WORLD_WIDTH * 0.5f, 134f, glitchTextPaint)
        }

        r.drawSolidPlatforms(canvas, s20.solids)

        if (boss.isDefeated) {
            val d = s20.victoryExitDoor
            r.drawExitDoor(canvas, d.left, d.top, d.right, d.bottom, engine.worldTime)
        } else {
            // Rotating laser beams
            if (boss.beamsActive || boss.beamsWarning) {
                val len = 760f
                val dx = cos(boss.beamAngle) * len
                val dy = sin(boss.beamAngle) * len
                val x1 = boss.centerX - dx
                val y1 = boss.centerY - dy
                val x2 = boss.centerX + dx
                val y2 = boss.centerY + dy
                if (boss.beamsActive) {
                    canvas.drawLine(x1, y1, x2, y2, laserGlowPaint)
                    canvas.drawLine(x1, y1, x2, y2, laserCorePaint)
                } else {
                    canvas.drawLine(x1, y1, x2, y2, laserWarnPaint)
                }
            }

            drawCyberCoreBoss(canvas, boss, engine.worldTime)
            drawCyberHpBar(canvas, boss)
        }

        for (orb in engine.electricOrbs) {
            canvas.drawCircle(orb.x, orb.y, orb.radius, orbOuterPaint)
            canvas.drawCircle(orb.x, orb.y, orb.radius * 0.55f, orbInnerPaint)
            canvas.drawCircle(orb.x, orb.y, orb.radius + 3f, mineGlowPaint)
        }
    }

    private fun drawSawblade(canvas: Canvas, cx: Float, cy: Float, radius: Float, angle: Float) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angle)
        val teeth = 10
        tempPath.reset()
        for (i in 0 until teeth) {
            val a1 = (i / teeth.toFloat()) * (Math.PI.toFloat() * 2f)
            val a2 = ((i + 0.5f) / teeth.toFloat()) * (Math.PI.toFloat() * 2f)
            val rIn = radius * 0.72f
            val rOut = radius
            if (i == 0) tempPath.moveTo(cos(a1) * rIn, sin(a1) * rIn)
            else tempPath.lineTo(cos(a1) * rIn, sin(a1) * rIn)
            tempPath.lineTo(cos(a2) * rOut, sin(a2) * rOut)
        }
        tempPath.close()
        canvas.drawPath(tempPath, sawSteelPaint)
        canvas.drawCircle(0f, 0f, radius * 0.65f, sawRimPaint)
        canvas.drawCircle(0f, 0f, radius * 0.25f, sawCenterPaint)
        canvas.restore()
    }

    private fun drawPortal(canvas: Canvas, rect: Stage1Data.PlatformRect, isCyan: Boolean, worldTime: Float) {
        val pulse = 1f + sin(worldTime * 6f) * 0.06f
        val cx = (rect.left + rect.right) * 0.5f
        val cy = (rect.top + rect.bottom) * 0.5f
        val hw = rect.width * 0.5f * pulse
        val hh = rect.height * 0.5f * pulse
        tempRect.set(cx - hw, cy - hh, cx + hw, cy + hh)
        canvas.drawOval(tempRect, if (isCyan) cyanPortalOuter else orangePortalOuter)
        canvas.drawOval(tempRect, if (isCyan) cyanPortalStroke else orangePortalStroke)
    }

    private fun drawSpringPad(canvas: Canvas, rect: Stage1Data.PlatformRect) {
        val cx = (rect.left + rect.right) * 0.5f
        canvas.drawLine(cx - 12f, rect.bottom, cx + 10f, rect.top + 8f, springCoilPaint)
        canvas.drawLine(cx + 12f, rect.bottom, cx - 10f, rect.top + 8f, springCoilPaint)
        canvas.drawRect(rect.left, rect.top, rect.right, rect.top + 8f, springPadPaint)
        canvas.drawRect(rect.left, rect.top + 8f, rect.right, rect.top + 11f, springEdgePaint)
    }

    private fun drawElectricMine(canvas: Canvas, cx: Float, cy: Float, radius: Float, worldTime: Float) {
        canvas.drawCircle(cx, cy, radius, mineBodyPaint)
        canvas.drawCircle(cx, cy, radius, mineGlowPaint)
        val pulse = 0.55f + 0.45f * sin(worldTime * 8f)
        mineCorePaint.alpha = (pulse * 255).toInt().coerceIn(90, 255)
        canvas.drawCircle(cx, cy, radius * 0.42f, mineCorePaint)
        mineCorePaint.alpha = 255
    }

    private fun drawCyberCoreBoss(canvas: Canvas, boss: CyberCoreBossState, worldTime: Float) {
        val cx = boss.centerX
        val cy = boss.centerY
        val half = boss.size * 0.5f

        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(worldTime * 38f)
        canvas.drawRect(-half * 0.78f, -half * 0.78f, half * 0.78f, half * 0.78f, coreOuterPaint)
        canvas.drawRect(-half * 0.78f, -half * 0.78f, half * 0.78f, half * 0.78f, coreNeonPaint)
        canvas.rotate(45f)
        canvas.drawRect(-half * 0.72f, -half * 0.72f, half * 0.72f, half * 0.72f, coreMagentaPaint)
        canvas.restore()

        val isRage = boss.hp <= (boss.maxHp * 0.30f).toInt()
        coreEyePaint.color = if (isRage) Color.parseColor("#FF1E3C") else Color.parseColor("#22D3EE")
        canvas.drawCircle(cx, cy, 28f, coreEyePaint)
        canvas.drawCircle(cx, cy, 12f, orbInnerPaint)

        if (boss.hitFlashTimer > 0f) {
            canvas.drawCircle(cx, cy, half * 0.72f, coreFlashPaint)
        }
    }

    private fun drawCyberHpBar(canvas: Canvas, boss: CyberCoreBossState) {
        val barLeft = 400f
        val barTop = 76f
        val barRight = 880f
        val barBottom = 102f
        val ratio = (boss.hp.toFloat() / boss.maxHp.toFloat()).coerceIn(0f, 1f)
        val isRage = boss.hp <= (boss.maxHp * 0.30f).toInt()

        tempRect.set(barLeft, barTop, barRight, barBottom)
        canvas.drawRoundRect(tempRect, 6f, 6f, hpBgPaint)

        if (ratio > 0f) {
            val fillRight = barLeft + 4f + (barRight - barLeft - 8f) * ratio
            tempRect.set(barLeft + 4f, barTop + 4f, fillRight, barBottom - 4f)
            canvas.drawRoundRect(tempRect, 4f, 4f, if (isRage) hpRageFillPaint else hpFillPaint)
        }

        tempRect.set(barLeft, barTop, barRight, barBottom)
        canvas.drawRoundRect(tempRect, 6f, 6f, hpBorderPaint)

        val label = if (isRage) "CYBER CORE [RAGE]  (${boss.hp}/${boss.maxHp})" else "CYBER CORE  (${boss.hp}/${boss.maxHp})"
        canvas.drawText(label, (barLeft + barRight) * 0.5f, barTop + 18f, hpLabelPaint)
    }
}
