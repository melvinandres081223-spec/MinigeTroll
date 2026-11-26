package com.melvin.minigetroll.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.sin

/**
 * Renders unified multi-tiered chamber puzzle mechanics across all 20 stages:
 * vertical screen-wrap shafts, "HERE" wall clues, shifting walls, static & extending 2.5x spikes,
 * color-coded bait/unlock switches, locked energy gates, and fake "M9" save boxes.
 */
internal object ChamberRenderer {

    private val wrapBeamPaint = Paint()
    private val wrapEdgePaint = Paint().apply {
        color = Color.argb(110, 34, 211, 238)
        strokeWidth = 2.5f
        pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    }
    private val wrapTextPaint = Paint().apply {
        color = Color.parseColor("#67E8F9")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 14f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val signBgPaint = Paint().apply {
        color = Color.parseColor("#CC0F172A")
        isAntiAlias = true
    }
    private val signBorderPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }
    private val signTextPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 15f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    private val signArrowPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 22f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val shiftTrackPaint = Paint().apply {
        color = Color.argb(95, 250, 204, 21)
        style = Paint.Style.STROKE
        strokeWidth = 2f
        pathEffect = DashPathEffect(floatArrayOf(6f, 6f), 0f)
    }
    private val shiftTrimPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }

    private val switchBasePaint = Paint().apply { color = Color.parseColor("#334155") }
    private val switchBaseStrokePaint = Paint().apply {
        color = Color.parseColor("#64748B")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val switchPadPaint = Paint().apply { isAntiAlias = true }
    private val switchGlowPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        isAntiAlias = true
    }
    private val switchLabelPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 11f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val gateEmitterPaint = Paint().apply { color = Color.parseColor("#334155") }
    private val gateBeamPaint = Paint()
    private val gateCorePaint = Paint()
    private val gateOpenOutlinePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        pathEffect = DashPathEffect(floatArrayOf(6f, 6f), 0f)
    }
    private val gateBadgePaint = Paint().apply {
        color = Color.parseColor("#DD0F172A")
        isAntiAlias = true
    }

    private val extWarnGlowPaint = Paint().apply {
        color = Color.argb(180, 250, 204, 21)
        strokeWidth = 3f
    }

    private val m9FillPaint = Paint().apply { isAntiAlias = true }
    private val m9BorderPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        isAntiAlias = true
    }
    private val m9TextPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 15f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val spikeFillPaint = Paint().apply {
        color = Color.parseColor("#FF1E3C")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val spikeHighlightPaint = Paint().apply {
        color = Color.parseColor("#FF8FA3")
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }

    private val tempRect = RectF()
    private val spikePath = Path()

    fun renderPrePlatformElements(canvas: Canvas, engine: GameEngine) {
        val cfg = engine.chamberConfig

        // 1. Vertical screen-wrap shafts
        for (shaft in cfg.wrapShafts) {
            val pulse = 0.5f + 0.5f * sin(engine.worldTime * 4f)
            val cx = (shaft.minX + shaft.maxX) * 0.5f

            wrapBeamPaint.color = Color.argb(24 + (pulse * 18).toInt(), 34, 211, 238)
            canvas.drawRect(shaft.minX, 0f, shaft.maxX, Stage1Data.WORLD_HEIGHT, wrapBeamPaint)
            canvas.drawLine(shaft.minX, 0f, shaft.minX, Stage1Data.WORLD_HEIGHT, wrapEdgePaint)
            canvas.drawLine(shaft.maxX, 0f, shaft.maxX, Stage1Data.WORLD_HEIGHT, wrapEdgePaint)

            wrapTextPaint.alpha = (150 + (pulse * 95).toInt()).coerceIn(110, 255)
            canvas.drawText("▼ WRAP ▼", cx, Stage1Data.WORLD_HEIGHT - 14f, wrapTextPaint)
            canvas.drawText("▼ WRAP ▼", cx, 26f, wrapTextPaint)
        }
        wrapTextPaint.alpha = 255

        // 2. Bait "HERE" wall signs
        for (sign in cfg.wallSigns) {
            tempRect.set(sign.x - 42f, sign.y - 24f, sign.x + 42f, sign.y + 24f)
            canvas.drawRoundRect(tempRect, 6f, 6f, signBgPaint)
            signBorderPaint.color = sign.colorHex
            signBorderPaint.alpha = 185
            canvas.drawRoundRect(tempRect, 6f, 6f, signBorderPaint)

            signTextPaint.color = sign.colorHex
            canvas.drawText(sign.text, sign.x, sign.y - 4f, signTextPaint)
            signArrowPaint.color = sign.colorHex
            canvas.drawText(sign.arrowDir.glyph, sign.x, sign.y + 18f, signArrowPaint)
        }
    }

    fun renderPostPlatformElements(canvas: Canvas, engine: GameEngine, r: GameRenderer) {
        val cfg = engine.chamberConfig

        // 1. Dynamically shifting walls/bridges
        for (wall in engine.shiftingWalls) {
            val rect = wall.asPlatformRect()
            if (!wall.active) {
                val target = wall.spec.shiftedRect
                if (target.top < Stage1Data.WORLD_HEIGHT && target.right > 0f) {
                    canvas.drawRect(target.left, target.top, target.right, target.bottom, shiftTrackPaint)
                }
            }
            if (rect.top < Stage1Data.WORLD_HEIGHT + 10f && rect.right > -10f && rect.left < Stage1Data.WORLD_WIDTH + 10f) {
                r.drawSolidPlatforms(canvas, listOf(rect))
                shiftTrimPaint.color = if (wall.active) Color.parseColor("#22D3EE") else Color.parseColor("#F59E0B")
                canvas.drawRect(rect.left + 1f, rect.top + 1f, rect.right - 1f, rect.bottom - 1f, shiftTrimPaint)
            }
        }

        // 2. Static directional spikes
        for (s in cfg.staticSpikes) {
            drawDirectionalSpikes(canvas, r, s.left, s.baseY, s.count, s.spikeWidth, s.spikeHeight, s.dir)
        }

        // 3. Extending 2.5x trap spikes
        for (ext in engine.extendingSpikes) {
            val sp = ext.spec
            val h = sp.baseHeight * ext.currentScale
            if (ext.triggered) {
                when (sp.dir) {
                    SpikeDir.UP, SpikeDir.DOWN -> canvas.drawLine(sp.left, sp.baseY, sp.right, sp.baseY, extWarnGlowPaint)
                    SpikeDir.LEFT, SpikeDir.RIGHT -> canvas.drawLine(sp.left, sp.baseY, sp.left, sp.baseY + sp.count * sp.spikeWidth, extWarnGlowPaint)
                }
            }
            drawDirectionalSpikes(canvas, r, sp.left, sp.baseY, sp.count, sp.spikeWidth, h, sp.dir)
        }

        // 4. Color-coded switches (bait switches turn into lethal spikes!)
        for (sw in engine.colorSwitches) {
            drawColorSwitch(canvas, r, sw, engine.worldTime)
        }

        // 5. Color-coded energy gates
        for (gate in engine.colorGates) {
            drawColorGate(canvas, gate, engine.worldTime)
        }

        // 6. Fake "M9" decoy save boxes + pop-up spikes
        for (m9 in engine.fakeM9Saves) {
            drawFakeM9Save(canvas, r, m9, engine.worldTime)
        }
    }

    private fun drawColorSwitch(canvas: Canvas, r: GameRenderer, sw: ColorSwitchState, worldTime: Float) {
        val rect = sw.spec.rect
        val cx = (rect.left + rect.right) * 0.5f

        // Base pedestal
        canvas.drawRect(rect.left - 3f, rect.bottom - 10f, rect.right + 3f, rect.bottom, switchBasePaint)
        canvas.drawRect(rect.left - 3f, rect.bottom - 10f, rect.right + 3f, rect.bottom, switchBaseStrokePaint)

        if (sw.triggeredAsBait) {
            // Turned into lethal spikes!
            val count = 2
            val w = rect.width / count
            r.drawSpikeRow(canvas, rect.left, rect.bottom - 10f, count, w, rect.height - 6f)
            switchLabelPaint.color = Color.parseColor("#FECACA")
            canvas.drawText("TRAP!", cx, rect.top - 5f, switchLabelPaint)
            return
        }

        val pulse = 0.7f + 0.3f * sin(worldTime * 5f)
        val padTop = if (sw.activated) rect.bottom - 17f else rect.top + 8f
        tempRect.set(rect.left + 3f, padTop, rect.right - 3f, rect.bottom - 10f)

        switchPadPaint.color = sw.spec.color.fillHex
        switchPadPaint.alpha = if (sw.activated) 150 else (200 + (pulse * 55).toInt()).coerceIn(180, 255)
        canvas.drawRoundRect(tempRect, 4f, 4f, switchPadPaint)

        switchGlowPaint.color = if (sw.flashTimer > 0f) Color.WHITE else sw.spec.color.glowHex
        canvas.drawRoundRect(tempRect, 4f, 4f, switchGlowPaint)

        switchLabelPaint.color = if (sw.activated) Color.parseColor("#86EFAC") else sw.spec.color.glowHex
        canvas.drawText(if (sw.activated) "ON" else sw.spec.color.label, cx, padTop - 4f, switchLabelPaint)
    }

    private fun drawColorGate(canvas: Canvas, gate: ColorGateState, worldTime: Float) {
        val rect = gate.spec.rect
        val cx = (rect.left + rect.right) * 0.5f
        val cy = (rect.top + rect.bottom) * 0.5f

        // Emitter caps at top and bottom
        canvas.drawRect(rect.left - 4f, rect.top, rect.right + 4f, rect.top + 10f, gateEmitterPaint)
        canvas.drawRect(rect.left - 4f, rect.bottom - 10f, rect.right + 4f, rect.bottom, gateEmitterPaint)

        if (gate.unlocked) {
            gateOpenOutlinePaint.color = gate.spec.color.fillHex
            gateOpenOutlinePaint.alpha = 55
            canvas.drawRect(rect.left + 4f, rect.top + 10f, rect.right - 4f, rect.bottom - 10f, gateOpenOutlinePaint)
            return
        }

        val pulse = 0.6f + 0.4f * sin(worldTime * 7.5f)
        gateBeamPaint.color = gate.spec.color.fillHex
        gateBeamPaint.alpha = (135 + (pulse * 90).toInt()).coerceIn(110, 240)
        canvas.drawRect(rect.left + 2f, rect.top + 10f, rect.right - 2f, rect.bottom - 10f, gateBeamPaint)

        gateCorePaint.color = gate.spec.color.glowHex
        gateCorePaint.alpha = (180 + (pulse * 75).toInt()).coerceIn(150, 255)
        canvas.drawRect(cx - 4f, rect.top + 10f, cx + 4f, rect.bottom - 10f, gateCorePaint)

        // Small badge
        tempRect.set(cx - 22f, cy - 10f, cx + 22f, cy + 10f)
        canvas.drawRoundRect(tempRect, 4f, 4f, gateBadgePaint)
        switchLabelPaint.color = gate.spec.color.glowHex
        canvas.drawText("LOCK", cx, cy + 4f, switchLabelPaint)
    }

    private fun drawFakeM9Save(canvas: Canvas, r: GameRenderer, m9: FakeM9SaveState, worldTime: Float) {
        val bob = if (m9.triggered) 0f else sin(worldTime * 3.5f + 0.9f) * 2.5f
        tempRect.set(m9.left, m9.top + bob, m9.right, m9.bottom + bob)

        if (m9.triggered) {
            m9FillPaint.color = Color.parseColor("#7F1D1D")
            m9BorderPaint.color = if (m9.flashTimer > 0f) Color.WHITE else Color.parseColor("#FF1E3C")
            m9TextPaint.color = Color.parseColor("#FECACA")
        } else {
            m9FillPaint.color = Color.parseColor("#422006")
            m9BorderPaint.color = Color.parseColor("#FACC15")
            m9TextPaint.color = Color.parseColor("#FEF08A")
        }

        canvas.drawRoundRect(tempRect, 6f, 6f, m9FillPaint)
        canvas.drawRoundRect(tempRect, 6f, 6f, m9BorderPaint)

        val textOffset = (m9TextPaint.descent() + m9TextPaint.ascent()) * 0.5f
        canvas.drawText(
            if (m9.triggered) "M9!" else "M9",
            (m9.left + m9.right) * 0.5f,
            (m9.top + m9.bottom) * 0.5f + bob - textOffset,
            m9TextPaint
        )

        if (m9.triggered && m9.spikeHeight > 1f) {
            r.drawSpikeRow(canvas, m9.left - 6f, m9.top + 2f, 3, (m9.spec.size + 12f) / 3f, m9.spikeHeight)
        }
    }

    private fun drawDirectionalSpikes(
        canvas: Canvas,
        r: GameRenderer,
        left: Float,
        baseY: Float,
        count: Int,
        spikeWidth: Float,
        spikeHeight: Float,
        dir: SpikeDir
    ) {
        when (dir) {
            SpikeDir.UP -> r.drawSpikeRow(canvas, left, baseY, count, spikeWidth, spikeHeight)
            SpikeDir.DOWN -> r.drawDownwardSpikeRow(canvas, left, baseY, count, spikeWidth, spikeHeight)
            SpikeDir.LEFT -> {
                for (i in 0 until count) {
                    val st = baseY + i * spikeWidth
                    val sb = st + spikeWidth
                    val tipY = (st + sb) * 0.5f
                    val tipX = left - spikeHeight
                    spikePath.reset()
                    spikePath.moveTo(left, st)
                    spikePath.lineTo(tipX, tipY)
                    spikePath.lineTo(left, sb)
                    spikePath.close()
                    canvas.drawPath(spikePath, spikeFillPaint)
                    canvas.drawLine(left - 1f, st + 2f, tipX + 2f, tipY, spikeHighlightPaint)
                }
            }
            SpikeDir.RIGHT -> {
                for (i in 0 until count) {
                    val st = baseY + i * spikeWidth
                    val sb = st + spikeWidth
                    val tipY = (st + sb) * 0.5f
                    val tipX = left + spikeHeight
                    spikePath.reset()
                    spikePath.moveTo(left, st)
                    spikePath.lineTo(tipX, tipY)
                    spikePath.lineTo(left, sb)
                    spikePath.close()
                    canvas.drawPath(spikePath, spikeFillPaint)
                    canvas.drawLine(left + 1f, st + 2f, tipX - 2f, tipY, spikeHighlightPaint)
                }
            }
        }
    }
}
