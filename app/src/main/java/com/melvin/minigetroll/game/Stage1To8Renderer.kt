package com.melvin.minigetroll.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the minimalist 2-tone pixel-art Level Select Door Hub and Stages 1 through 8.
 */
internal class Stage1To8Renderer(private val r: GameRenderer) {

    private val fgPaint = Paint()
    private val subtlePaint = Paint()
    private val darkDoorPaint = Paint()
    private val lockedDoorPaint = Paint().apply {
        color = Color.argb(120, 17, 17, 17)
    }
    private val coinGoldPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        isAntiAlias = false
    }
    private val coinShinePaint = Paint().apply {
        color = Color.parseColor("#FEF9C3")
        isAntiAlias = false
    }
    private val coinBorderPaint = Paint().apply {
        color = Color.parseColor("#854D0E")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val labelPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    private val portalPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }
    private val portalFillPaint = Paint().apply { isAntiAlias = true }
    private val checkpointLinePaint = Paint().apply {
        strokeWidth = 3f
    }

    private val tempRect = RectF()
    private val tempPath = Path()

    fun renderHub(canvas: Canvas, engine: GameEngine) {
        val theme = engine.currentTheme
        r.drawSolidPlatforms(canvas, Stage1To8Data.Hub.solids)

        labelPaint.textSize = 22f
        labelPaint.color = theme.fgColor
        canvas.drawText("SELECT STAGE DOOR (TAP OR JUMP)", Stage1Data.WORLD_WIDTH * 0.5f, 114f, labelPaint)

        for (stage in 1..GameEngine.MAX_STAGE) {
            val door = Stage1To8Data.Hub.doorRectForStage(stage)
            val unlocked = stage <= engine.unlockedStage
            val cleared = stage < engine.unlockedStage
            val cx = (door.left + door.right) * 0.5f

            if (unlocked) {
                drawHubDoor(canvas, door, stage, cleared, engine.worldTime, theme)
            } else {
                fgPaint.color = theme.fgColor
                fgPaint.alpha = 110
                canvas.drawRect(door.left, door.top, door.right, door.bottom, fgPaint)
                fgPaint.alpha = 255
                canvas.drawRect(door.left + 6f, door.top + 8f, door.right - 6f, door.bottom, lockedDoorPaint)
                labelPaint.textSize = 13f
                labelPaint.color = theme.baseColor
                canvas.drawText("$stage", cx, door.top + 38f, labelPaint)
                labelPaint.textSize = 10f
                canvas.drawText("LOCK", cx, door.top + 56f, labelPaint)
            }
        }
    }

    private fun drawHubDoor(
        canvas: Canvas,
        door: Stage1Data.PlatformRect,
        stage: Int,
        cleared: Boolean,
        worldTime: Float,
        theme: BackgroundTheme
    ) {
        val cx = (door.left + door.right) * 0.5f
        fgPaint.color = theme.fgColor
        canvas.drawRect(door.left, door.top, door.right, door.bottom, fgPaint)

        darkDoorPaint.color = theme.doorColor
        canvas.drawRect(door.left + 6f, door.top + 6f, door.right - 6f, door.bottom, darkDoorPaint)

        val pulse = 0.7f + 0.3f * sin(worldTime * 4f + stage * 0.4f)
        subtlePaint.color = if (cleared) Color.parseColor("#2EE66B") else theme.baseColor
        subtlePaint.alpha = (pulse * 220).toInt().coerceIn(110, 240)
        canvas.drawRect(door.left + 12f, door.top + 14f, door.right - 12f, door.bottom - 6f, subtlePaint)
        subtlePaint.alpha = 255

        // Pixel number above door
        labelPaint.textSize = 15f
        labelPaint.color = theme.fgColor
        canvas.drawText("$stage", cx, door.top - 8f, labelPaint)
    }

    fun renderStage(canvas: Canvas, engine: GameEngine) {
        val theme = engine.currentTheme
        when (engine.currentStage) {
            1 -> renderStage1(canvas, engine, theme)
            2 -> renderStage2(canvas, engine, theme)
            3 -> renderStage3(canvas, engine, theme)
            4 -> renderStage4(canvas, engine, theme)
            5 -> renderStage5(canvas, engine, theme)
            6 -> renderStage6(canvas, engine, theme)
            7 -> renderStage7(canvas, engine, theme)
            8 -> renderStage8(canvas, engine, theme)
        }
    }

    private fun renderStage1(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val door = Stage1To8Data.Stage1.exitDoor
        r.drawExitDoor(canvas, door.left, door.top, door.right, door.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, Stage1To8Data.Stage1.fixedSolids)
        if (!engine.s1Slab1.vanished) {
            r.drawSolidPlatforms(canvas, listOf(Stage1Data.PlatformRect(engine.s1Slab1.left, engine.s1Slab1.top, engine.s1Slab1.right, engine.s1Slab1.bottom)))
        }
        if (!engine.s1Slab2.vanished) {
            r.drawSolidPlatforms(canvas, listOf(Stage1Data.PlatformRect(engine.s1Slab2.left, engine.s1Slab2.top, engine.s1Slab2.right, engine.s1Slab2.bottom)))
        }
    }

    private fun renderStage2(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val door = Stage1To8Data.Stage2.exitDoor
        r.drawExitDoor(canvas, door.left, door.top, door.right, door.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, Stage1To8Data.Stage2.solids)

        val w1 = engine.s2Wave1
        if (w1.triggered && w1.popProgress > 0.05f) {
            r.drawSpikeRow(canvas, w1.x, Stage1To8Data.Stage2.FLOOR_Y, 4, 30f, 42f * w1.popProgress)
        }
        val w2 = engine.s2Wave2
        if (w2.triggered && w2.popProgress > 0.05f) {
            r.drawSpikeRow(canvas, w2.x, Stage1To8Data.Stage2.FLOOR_Y, 4, 30f, 42f * w2.popProgress)
        }
    }

    private fun renderStage3(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val s3 = Stage1To8Data.Stage3
        r.drawExitDoor(canvas, s3.exitDoor.left, s3.exitDoor.top, s3.exitDoor.right, s3.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s3.solids)

        val ds = engine.s3DoorSpikes
        if (ds.currentHeight > 1f) {
            r.drawSpikeRow(canvas, s3.DOOR_SPIKES_LEFT, s3.FLOOR_Y, s3.DOOR_SPIKES_COUNT, s3.DOOR_SPIKES_WIDTH, ds.currentHeight)
        }

        val wall = engine.s3ChasingWall
        fgPaint.color = theme.fgColor
        canvas.drawRect(wall.x, 160f, wall.x + s3.WALL_WIDTH, s3.FLOOR_Y, fgPaint)
        // Leftward spikes lining the chasing wall
        var sy = 174f
        while (sy < s3.FLOOR_Y - 24f) {
            tempPath.reset()
            tempPath.moveTo(wall.x, sy)
            tempPath.lineTo(wall.x - 22f, sy + 14f)
            tempPath.lineTo(wall.x, sy + 28f)
            tempPath.close()
            canvas.drawPath(tempPath, fgPaint)
            sy += 30f
        }
    }

    private fun renderStage4(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val s4 = Stage1To8Data.Stage4
        r.drawExitDoor(canvas, s4.exitDoor.left, s4.exitDoor.top, s4.exitDoor.right, s4.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s4.solids)

        for (c in engine.s4Coins) {
            drawPixelCoin(canvas, c.x, c.y, c.radius, engine.worldTime)
        }
    }

    private fun drawPixelCoin(canvas: Canvas, cx: Float, cy: Float, radius: Float, worldTime: Float) {
        val glint = 0.85f + 0.15f * sin(worldTime * 7f + cx * 0.05f)
        val rx = radius * glint
        tempRect.set(cx - rx, cy - radius, cx + rx, cy + radius)
        canvas.drawOval(tempRect, coinGoldPaint)
        canvas.drawOval(tempRect, coinBorderPaint)
        canvas.drawRect(cx - rx * 0.28f, cy - radius * 0.45f, cx + rx * 0.1f, cy + radius * 0.35f, coinShinePaint)
    }

    private fun renderStage5(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val s5 = Stage1To8Data.Stage5
        r.drawExitDoor(canvas, s5.exitDoor.left, s5.exitDoor.top, s5.exitDoor.right, s5.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s5.solids)

        s5.checkpointXs.forEachIndexed { idx, cx ->
            val crossed = engine.s5CheckpointCrossed[idx]
            checkpointLinePaint.color = if (crossed) Color.argb(90, 17, 17, 17) else theme.fgColor
            canvas.drawLine(cx, 110f, cx, 560f, checkpointLinePaint)
            labelPaint.textSize = 14f
            labelPaint.color = if (crossed) Color.argb(120, 17, 17, 17) else theme.fgColor
            canvas.drawText(if (crossed) "FLIPPED" else "FLIP", cx, 140f, labelPaint)
        }

        labelPaint.textSize = 18f
        labelPaint.color = theme.fgColor
        canvas.drawText(
            if (engine.isControlsReversed) "CONTROLS: REVERSED" else "CONTROLS: NORMAL",
            Stage1Data.WORLD_WIDTH * 0.5f,
            135f,
            labelPaint
        )
    }

    private fun renderStage6(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val s6 = Stage1To8Data.Stage6
        r.drawExitDoor(canvas, s6.exitDoor.left, s6.exitDoor.top, s6.exitDoor.right, s6.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s6.solids)

        for (sp in engine.s6Springs) {
            drawDuotoneSpring(canvas, sp.x, sp.top, sp.width, sp.height, theme)
        }
    }

    private fun drawDuotoneSpring(canvas: Canvas, x: Float, top: Float, w: Float, h: Float, theme: BackgroundTheme) {
        fgPaint.color = theme.fgColor
        canvas.drawRect(x + 8f, top + 8f, x + w - 8f, top + h, fgPaint)
        darkDoorPaint.color = theme.doorColor
        canvas.drawRect(x, top, x + w, top + 8f, darkDoorPaint)
    }

    private fun renderStage7(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val s7 = Stage1To8Data.Stage7
        r.drawExitDoor(canvas, s7.exitDoor.left, s7.exitDoor.top, s7.exitDoor.right, s7.exitDoor.bottom, engine.worldTime)
        r.drawSolidPlatforms(canvas, s7.solids)

        for (node in engine.s7Portals) {
            val alpha = if (node.used) 65 else 235
            val cx = node.currentLeft + node.spec.rect.width * 0.5f
            val cy = (node.top + node.bottom) * 0.5f
            val pulse = if (node.used) 0.9f else 1f + sin(engine.worldTime * 6f + node.spec.id) * 0.06f
            val hw = node.spec.rect.width * 0.5f * pulse
            val hh = node.spec.rect.height * 0.5f * pulse

            tempRect.set(cx - hw, cy - hh, cx + hw, cy + hh)
            portalFillPaint.color = if (node.spec.isShifting) Color.parseColor("#E879F9") else Color.parseColor("#22D3EE")
            portalFillPaint.alpha = if (node.used) 35 else 110
            canvas.drawOval(tempRect, portalFillPaint)

            portalPaint.color = if (node.spec.isShifting) Color.parseColor("#A21CAF") else theme.fgColor
            portalPaint.alpha = alpha
            canvas.drawOval(tempRect, portalPaint)
        }
        portalFillPaint.alpha = 255
        portalPaint.alpha = 255
    }

    private fun renderStage8(canvas: Canvas, engine: GameEngine, theme: BackgroundTheme) {
        val s8 = Stage1To8Data.Stage8
        val f = engine.s8Finale

        if (f.doorLeft <= Stage1Data.WORLD_WIDTH + 70f) {
            r.drawExitDoor(canvas, f.doorLeft, f.doorTop, f.doorLeft + s8.DOOR_WIDTH, f.doorTop + s8.DOOR_HEIGHT, engine.worldTime)
        }

        val sl = Stage1To8Data.Stage8.leftSlidingFloor
        val slidRect = Stage1Data.PlatformRect(sl.left + f.leftFloorOffsetX, sl.top, sl.right + f.leftFloorOffsetX, sl.bottom)
        r.drawSolidPlatforms(canvas, s8.mainSolids + slidRect)

        // Bait rising warp portal
        if (f.baitPortalActive) {
            val px = s8.BAIT_PORTAL_X
            val pt = f.baitPortalTop
            val pulse = 1f + sin(engine.worldTime * 6f) * 0.06f
            val cx = px + s8.BAIT_PORTAL_W * 0.5f
            val cy = pt + s8.BAIT_PORTAL_H * 0.5f
            tempRect.set(cx - s8.BAIT_PORTAL_W * 0.5f * pulse, cy - s8.BAIT_PORTAL_H * 0.5f * pulse, cx + s8.BAIT_PORTAL_W * 0.5f * pulse, cy + s8.BAIT_PORTAL_H * 0.5f * pulse)
            portalFillPaint.color = Color.argb(120, 232, 121, 249)
            canvas.drawOval(tempRect, portalFillPaint)
            portalPaint.color = theme.fgColor
            canvas.drawOval(tempRect, portalPaint)
        }

        // 19 sequential erupting floor spikes
        for (i in f.spikeHeights.indices) {
            val h = f.spikeHeights[i]
            if (h > 1f) {
                r.drawSpikeRow(canvas, s8.SPIKE_WAVE_LEFT + i * s8.SPIKE_WAVE_WIDTH, s8.FLOOR_Y, 1, s8.SPIKE_WAVE_WIDTH, h)
            }
        }

        // 3 horizontal dashing sawblades
        for (saw in f.saws) {
            if (saw.triggered) {
                drawDuotoneSaw(canvas, saw.x, saw.y, s8.SAW_RADIUS, saw.angle, theme)
            }
        }
    }

    private fun drawDuotoneSaw(canvas: Canvas, cx: Float, cy: Float, radius: Float, angle: Float, theme: BackgroundTheme) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angle)
        fgPaint.color = theme.fgColor
        val teeth = 8
        tempPath.reset()
        for (i in 0 until teeth) {
            val a1 = (i / teeth.toFloat()) * (Math.PI.toFloat() * 2f)
            val a2 = ((i + 0.5f) / teeth.toFloat()) * (Math.PI.toFloat() * 2f)
            val rIn = radius * 0.68f
            val rOut = radius
            if (i == 0) tempPath.moveTo(cos(a1) * rIn, sin(a1) * rIn)
            else tempPath.lineTo(cos(a1) * rIn, sin(a1) * rIn)
            tempPath.lineTo(cos(a2) * rOut, sin(a2) * rOut)
        }
        tempPath.close()
        canvas.drawPath(tempPath, fgPaint)
        darkDoorPaint.color = theme.baseColor
        canvas.drawCircle(0f, 0f, radius * 0.25f, darkDoorPaint)
        canvas.restore()
    }
}
