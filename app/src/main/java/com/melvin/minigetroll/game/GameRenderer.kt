package com.melvin.minigetroll.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.melvin.minigetroll.controls.ControlButtonId
import com.melvin.minigetroll.controls.ControlConfig
import com.melvin.minigetroll.controls.InputTracker
import kotlin.math.min
import kotlin.math.sin

data class ButtonScreenGeometry(
    val id: ControlButtonId,
    val cx: Float,
    val cy: Float,
    val radius: Float
)

class GameRenderer(private val density: Float) {

    private val world1Renderer by lazy { World1StagesRenderer(this) }
    private val world2Renderer by lazy { World2StagesRenderer(this) }

    private val bgPaint = Paint()
    private val themeLinePaint = Paint().apply { strokeWidth = 1.5f }
    private val themeFillPaint = Paint().apply { isAntiAlias = false }
    private val themeCirclePaint = Paint().apply { isAntiAlias = true }
    private val themeStrokePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }

    private val stoneFillPaint = Paint().apply { color = Color.parseColor("#252A36") }
    private val stoneBrickPaint = Paint().apply {
        color = Color.parseColor("#1D212B")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val grassTopPaint = Paint().apply { color = Color.parseColor("#2EE66B") }
    private val grassEdgePaint = Paint().apply { color = Color.parseColor("#189A45") }
    private val archFillPaint = Paint().apply { color = Color.parseColor("#1E2432") }
    private val archTrimPaint = Paint().apply {
        color = Color.parseColor("#475569")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val archRivetPaint = Paint().apply { color = Color.parseColor("#334155") }

    private val fakeBridgePaint = Paint().apply { color = Color.parseColor("#204E37") }
    private val fakeBridgeDetailPaint = Paint().apply {
        color = Color.parseColor("#153826")
        strokeWidth = 2f
    }

    private val gallonBodyPaint = Paint().apply {
        color = Color.parseColor("#1DA1F2")
        isAntiAlias = true
    }
    private val gallonDarkPaint = Paint().apply {
        color = Color.parseColor("#0D6EBD")
        isAntiAlias = true
    }
    private val gallonShinePaint = Paint().apply {
        color = Color.parseColor("#7DD3FC")
        isAntiAlias = true
    }
    private val gallonTextPaint = Paint().apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 14f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val saveBoxFillPaint = Paint().apply { isAntiAlias = true }
    private val saveBoxBorderPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        isAntiAlias = true
    }
    private val saveBoxTextPaint = Paint().apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 13f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val invisibleRevealPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
    }

    private val gravityZoneFillPaint = Paint()
    private val gravityZoneBorderPaint = Paint().apply {
        color = Color.parseColor("#A855F7")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val gravityArrowPaint = Paint().apply {
        color = Color.parseColor("#C084FC")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 18f
        textAlign = Paint.Align.CENTER
    }

    private val slamBlockFillPaint = Paint().apply { color = Color.parseColor("#3B4252") }
    private val slamBlockBorderPaint = Paint().apply {
        color = Color.parseColor("#64748B")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val slamDangerTrimPaint = Paint().apply { color = Color.parseColor("#F59E0B") }
    private val chainPaint = Paint().apply {
        color = Color.parseColor("#475569")
        strokeWidth = 4f
    }

    private val patrolRailPaint = Paint().apply {
        color = Color.parseColor("#475569")
        strokeWidth = 3f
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

    private val doorFramePaint = Paint().apply { color = Color.parseColor("#F59E0B") }
    private val doorInnerPaint = Paint().apply { color = Color.parseColor("#0F172A") }
    private val doorGlowPaint = Paint().apply { color = Color.parseColor("#38BDF8") }
    private val doorSignPaint = Paint().apply {
        color = Color.parseColor("#2EE66B")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 16f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val capePaint = Paint().apply { color = Color.parseColor("#E11D48") }
    private val tunicPaint = Paint().apply { color = Color.parseColor("#2563EB") }
    private val skinPaint = Paint().apply { color = Color.parseColor("#FDE68A") }
    private val eyePaint = Paint().apply { color = Color.WHITE }
    private val pupilPaint = Paint().apply { color = Color.parseColor("#111827") }
    private val gunPaint = Paint().apply { color = Color.parseColor("#94A3B8") }
    private val muzzlePaint = Paint().apply { color = Color.parseColor("#FACC15") }

    private val bulletPaint = Paint().apply {
        color = Color.parseColor("#38BDF8")
        isAntiAlias = true
    }
    private val bulletCorePaint = Paint().apply {
        color = Color.WHITE
        isAntiAlias = true
    }
    private val particlePaint = Paint()

    private val controlFillPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val controlStrokePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        isAntiAlias = true
    }
    private val controlLabelPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    private val editRingPaint = Paint().apply {
        color = Color.parseColor("#FACC15")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        pathEffect = DashPathEffect(floatArrayOf(8f * density, 6f * density), 0f)
        isAntiAlias = true
    }

    private val overlayDimPaint = Paint().apply {
        color = Color.argb(150, 12, 14, 18)
    }
    private val overlayCardPaint = Paint().apply {
        color = Color.parseColor("#EE1E222D")
        isAntiAlias = true
    }
    private val overlayBorderPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f * density
        isAntiAlias = true
    }
    private val overlayTitlePaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    private val overlaySubPaint = Paint().apply {
        color = Color.parseColor("#E2E8F0")
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val tempRect = RectF()
    private val spikePath = Path()

    fun computeButtonGeometries(
        screenWidth: Int,
        screenHeight: Int,
        config: ControlConfig
    ): Map<ControlButtonId, ButtonScreenGeometry> {
        val scaleFactor = config.sizePercent / 100f
        val baseRadius = min(screenWidth, screenHeight) * 0.088f * scaleFactor
        val pad = baseRadius + 10f * density

        return ControlButtonId.entries.associateWith { id ->
            val norm = config.positions.getValue(id)
            val mult = if (id == ControlButtonId.JUMP) 1.22f else 1.0f
            val r = baseRadius * mult
            val cx = (norm.x * screenWidth).coerceIn(r + 8f * density, screenWidth - r - 8f * density)
            val cy = (norm.y * screenHeight).coerceIn(pad.coerceAtLeast(64f * density), screenHeight - r - 8f * density)
            ButtonScreenGeometry(id = id, cx = cx, cy = cy, radius = r)
        }
    }

    fun render(
        canvas: Canvas,
        screenWidth: Int,
        screenHeight: Int,
        engine: GameEngine,
        controlConfig: ControlConfig,
        inputTracker: InputTracker,
        isEditMode: Boolean,
        draggingButton: ControlButtonId?
    ) {
        bgPaint.color = engine.currentTheme.baseColor
        canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), bgPaint)

        val scale = min(
            screenWidth / Stage1Data.WORLD_WIDTH,
            screenHeight / Stage1Data.WORLD_HEIGHT
        )
        val worldPixelW = Stage1Data.WORLD_WIDTH * scale
        val worldPixelH = Stage1Data.WORLD_HEIGHT * scale
        val offsetX = (screenWidth - worldPixelW) * 0.5f
        val offsetY = (screenHeight - worldPixelH) * 0.5f

        canvas.save()
        canvas.translate(
            offsetX + engine.screenShakeOffsetX * scale,
            offsetY + engine.screenShakeOffsetY * scale
        )
        canvas.scale(scale, scale)
        if (engine.cameraTiltDegrees != 0f) {
            canvas.rotate(engine.cameraTiltDegrees, Stage1Data.WORLD_WIDTH * 0.5f, Stage1Data.WORLD_HEIGHT * 0.5f)
        }

        drawThemedBackground(canvas, engine.currentTheme, engine.worldTime)
        ChamberRenderer.renderPrePlatformElements(canvas, engine)
        BetrayalTrapRenderer.renderPrePlatformTraps(canvas, engine, this)

        when (engine.currentStage) {
            1 -> renderStage1World(canvas, engine)
            2 -> renderStage2World(canvas, engine)
            3 -> renderStage3World(canvas, engine)
            in 4..10 -> world1Renderer.renderStage(canvas, engine)
            else -> world2Renderer.renderStage(canvas, engine)
        }

        ChamberRenderer.renderPostPlatformElements(canvas, engine, this)
        BetrayalTrapRenderer.renderPostPlatformTraps(canvas, engine, this)
        drawBloodStains(canvas, engine.bloodStains)
        drawBullets(canvas, engine.bullets)

        if (engine.player.isAlive) {
            drawPlayer(canvas, engine.player)
        }

        drawParticles(canvas, engine)
        world2Renderer.renderPostPlayerOverlay(canvas, engine)

        canvas.restore()

        val geometries = computeButtonGeometries(screenWidth, screenHeight, controlConfig)
        drawTouchControls(canvas, geometries, controlConfig, inputTracker, isEditMode, draggingButton)

        if (!isEditMode && engine.stageBannerTimer > 0f && engine.phase == GamePhase.PLAYING) {
            drawStageBanner(canvas, screenWidth, engine)
        }

        if (!isEditMode && engine.phase != GamePhase.PLAYING) {
            drawPhaseOverlay(canvas, screenWidth, screenHeight, engine)
        }
    }

    private fun drawThemedBackground(canvas: Canvas, theme: BackgroundTheme, time: Float) {
        val minX = -360f
        val maxX = Stage1Data.WORLD_WIDTH + 360f
        val minY = -120f
        val maxY = Stage1Data.WORLD_HEIGHT + 120f

        when (theme) {
            BackgroundTheme.MIDNIGHT_CYBER -> {
                themeLinePaint.color = Color.argb(32, 56, 189, 248)
                val scroll = (time * 18f) % 64f
                var gx = minX - scroll
                while (gx <= maxX) {
                    canvas.drawLine(gx, minY, gx, maxY, themeLinePaint)
                    gx += 64f
                }
                var gy = minY
                while (gy <= maxY) {
                    canvas.drawLine(minX, gy, maxX, gy, themeLinePaint)
                    gy += 64f
                }
                for (i in 0 until 34) {
                    val sx = ((i * 173 + 41) % 1840).toFloat() - 280f
                    val sy = ((i * 97 + 23) % 360).toFloat() + 10f
                    val alpha = (70 + 75 * sin(time * 2.2f + i)).toInt().coerceIn(25, 160)
                    themeFillPaint.color = Color.argb(alpha, 148, 226, 255)
                    canvas.drawRect(sx, sy, sx + 3f, sy + 3f, themeFillPaint)
                }
            }

            BackgroundTheme.WATER_STATION_LAB -> {
                // Faint blueprint pipes in background
                themeStrokePaint.color = Color.argb(38, 103, 232, 249)
                themeStrokePaint.strokeWidth = 3f
                canvas.drawLine(minX, 160f, 520f, 160f, themeStrokePaint)
                canvas.drawLine(520f, 160f, 520f, 400f, themeStrokePaint)
                canvas.drawLine(780f, minY, 780f, 240f, themeStrokePaint)
                canvas.drawLine(780f, 240f, maxX, 240f, themeStrokePaint)
                canvas.drawCircle(520f, 160f, 10f, themeStrokePaint)
                canvas.drawCircle(780f, 240f, 10f, themeStrokePaint)

                // Slowly rising translucent water bubbles
                themeStrokePaint.strokeWidth = 2f
                for (i in 0 until 26) {
                    val bx = ((i * 139 + 60) % 1800) - 260f + sin(time * 1.4f + i) * 10f
                    val rawY = 760f - ((time * (28f + (i % 4) * 9f) + i * 53f) % 820f)
                    val radius = 6f + (i % 4) * 4f
                    themeStrokePaint.color = Color.argb(54, 125, 211, 252)
                    canvas.drawCircle(bx, rawY, radius, themeStrokePaint)
                }
            }

            BackgroundTheme.SUNSET_LAVA -> {
                // Distant pixel mountain silhouettes
                themeFillPaint.color = Color.argb(85, 18, 6, 12)
                spikePath.reset()
                spikePath.moveTo(minX, maxY)
                spikePath.lineTo(minX, 430f)
                spikePath.lineTo(-100f, 300f)
                spikePath.lineTo(60f, 430f)
                spikePath.lineTo(180f, 280f)
                spikePath.lineTo(360f, 430f)
                spikePath.lineTo(590f, 230f)
                spikePath.lineTo(820f, 420f)
                spikePath.lineTo(1060f, 260f)
                spikePath.lineTo(1280f, 410f)
                spikePath.lineTo(1460f, 290f)
                spikePath.lineTo(maxX, 420f)
                spikePath.lineTo(maxX, maxY)
                spikePath.close()
                canvas.drawPath(spikePath, themeFillPaint)

                // Glowing floating embers
                for (i in 0 until 30) {
                    val ex = ((i * 157 + 30) % 1800) - 260f + sin(time * 2f + i) * 14f
                    val ey = 760f - ((time * (36f + (i % 5) * 10f) + i * 47f) % 800f)
                    val alpha = (60 + 55 * sin(time * 3f + i)).toInt().coerceIn(30, 125)
                    themeFillPaint.color = if (i % 2 == 0) {
                        Color.argb(alpha, 251, 146, 60)
                    } else {
                        Color.argb(alpha, 250, 204, 21)
                    }
                    val size = 3f + (i % 3) * 1.5f
                    canvas.drawRect(ex, ey, ex + size, ey + size, themeFillPaint)
                }
            }

            BackgroundTheme.TOXIC_SEWER -> {
                // Dripping slime silhouettes along top edge
                themeFillPaint.color = Color.argb(65, 34, 197, 94)
                for (i in -4 until 20) {
                    val sx = i * 84f
                    val dripLen = 28f + (((i + 4) * 19) % 46) + sin(time * 1.6f + i) * 6f
                    canvas.drawRect(sx, minY, sx + 84f, 18f, themeFillPaint)
                    tempRect.set(sx + 22f, 14f, sx + 44f, 14f + dripLen)
                    canvas.drawRoundRect(tempRect, 10f, 10f, themeFillPaint)
                }

                // Floating toxic spores
                for (i in 0 until 26) {
                    val px = ((i * 191 + 40) % 1800) - 260f + sin(time * 1.2f + i) * 16f
                    val py = ((i * 113 + 70) % 560) + 60f + sin(time * 1.8f + i * 2) * 10f
                    val alpha = (48 + 42 * sin(time * 2.5f + i)).toInt().coerceIn(22, 105)
                    themeCirclePaint.color = Color.argb(alpha, 74, 222, 128)
                    canvas.drawCircle(px, py, 3f + (i % 3) * 1.5f, themeCirclePaint)
                }
            }

            BackgroundTheme.SYNTHWAVE_GRID -> {
                // Retro striped sunset circle
                val sunCx = Stage1Data.WORLD_WIDTH * 0.5f
                val sunCy = 265f
                val sunR = 135f
                canvas.save()
                spikePath.reset()
                spikePath.addCircle(sunCx, sunCy, sunR, Path.Direction.CW)
                canvas.clipPath(spikePath)
                themeCirclePaint.color = Color.argb(72, 244, 114, 182)
                canvas.drawCircle(sunCx, sunCy, sunR, themeCirclePaint)
                themeFillPaint.color = theme.baseColor
                for (s in 0 until 6) {
                    val stripeY = sunCy + 10f + s * 22f
                    canvas.drawRect(sunCx - sunR, stripeY, sunCx + sunR, stripeY + 7f + s, themeFillPaint)
                }
                canvas.restore()

                // Perspective floor grid lines
                themeLinePaint.color = Color.argb(44, 232, 121, 249)
                val horizonY = 440f
                for (i in -9..9) {
                    canvas.drawLine(sunCx + i * 55f, horizonY, sunCx + i * 210f, maxY, themeLinePaint)
                }
                val hScroll = (time * 36f) % 45f
                var hy = horizonY + hScroll
                while (hy <= maxY) {
                    canvas.drawLine(minX, hy, maxX, hy, themeLinePaint)
                    hy += 45f
                }
            }

            BackgroundTheme.RETRO_GAMEBOY -> {
                // Drifting blocky pixel cloud shapes
                themeFillPaint.color = Color.argb(46, 163, 190, 120)
                for (i in 0 until 7) {
                    val cx = ((i * 290f - time * (16f + i * 3f)) % 2000f + 2000f) % 2000f - 340f
                    val cy = 95f + (i % 3) * 72f
                    canvas.drawRect(cx, cy, cx + 88f, cy + 24f, themeFillPaint)
                    canvas.drawRect(cx + 16f, cy - 16f, cx + 68f, cy, themeFillPaint)
                }

                // Subtle CRT scanlines
                themeLinePaint.color = Color.argb(28, 10, 14, 8)
                var sy = minY
                while (sy <= maxY) {
                    canvas.drawLine(minX, sy, maxX, sy, themeLinePaint)
                    sy += 8f
                }
            }
        }
    }

    private fun renderStage1World(canvas: Canvas, engine: GameEngine) {
        val door = Stage1Data.exitDoor
        drawExitDoor(canvas, door.left, door.top, door.right, door.bottom, engine.worldTime)
        drawSolidPlatforms(canvas, Stage1Data.solidPlatforms)
        drawFakeBridge(canvas, engine.fakeFloor)
        drawPopupSpikes(canvas, engine.popupSpikes)
        drawPitSpikes(canvas)
        drawGallon(canvas, engine.flyingGallon.left, engine.flyingGallon.top, engine.flyingGallon.right, engine.flyingGallon.bottom, engine.flyingGallon.wobbleTimer)
    }

    private fun renderStage2World(canvas: Canvas, engine: GameEngine) {
        val door = engine.movingDoor
        drawExitDoor(canvas, door.left, door.top, door.right, door.bottom, engine.worldTime)

        val pit = Stage2Data.hiddenPitSpikes
        drawSpikeRow(canvas, pit.left, pit.baseY, pit.count, pit.spikeWidth, pit.spikeHeight)

        drawSolidPlatforms(canvas, Stage2Data.solidPlatforms)
        drawHiddenPitCover(canvas, engine.movingDoor)
        drawSaveBox(canvas, engine.saveBox, engine.worldTime)
        drawMovingSpikes(canvas, engine.movingSpikes)
        drawSlammingBlock(canvas, engine.slammingBlock)
    }

    private fun renderStage3World(canvas: Canvas, engine: GameEngine) {
        // Trap 2: Glowing Purple Reverse-Gravity Zone
        drawReverseGravityZone(canvas, engine.worldTime, engine.isInReverseGravity)

        val door = Stage3Data.exitDoor
        drawExitDoor(canvas, door.left, door.top, door.right, door.bottom, engine.worldTime)

        // Downward-pointing ceiling spikes above Reverse-Gravity Zone
        val cs = Stage3Data.ceilingSpikes
        drawDownwardSpikeRow(canvas, cs.left, cs.baseY, cs.count, cs.spikeWidth, cs.spikeHeight)

        drawSolidPlatforms(canvas, Stage3Data.solidPlatforms)
        drawSaveBox(canvas, engine.saveBox, engine.worldTime)
        drawFakeSaveBox(canvas, engine.fakeSaveBox, engine.worldTime)
        drawInvisibleBlocks(canvas, engine.invisibleBlocks)

        if (engine.ambushGallon.active) {
            val g = engine.ambushGallon
            drawGallon(canvas, g.left, g.top, g.right, g.bottom, 0f)
        }
    }

    private fun drawReverseGravityZone(canvas: Canvas, worldTime: Float, playerInside: Boolean) {
        drawReverseGravityZoneRect(
            canvas,
            Stage3Data.GRAVITY_ZONE_LEFT,
            Stage3Data.GRAVITY_ZONE_TOP,
            Stage3Data.GRAVITY_ZONE_RIGHT,
            Stage3Data.GRAVITY_ZONE_BOTTOM,
            worldTime,
            playerInside
        )
    }

    internal fun drawReverseGravityZoneRect(
        canvas: Canvas,
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        worldTime: Float,
        playerInside: Boolean
    ) {
        val pulse = 0.5f + 0.5f * sin(worldTime * 4f)
        val alpha = if (playerInside) 85 else (38 + (pulse * 24).toInt())
        gravityZoneFillPaint.color = Color.argb(alpha, 168, 85, 247)
        canvas.drawRect(l, t, r, b, gravityZoneFillPaint)
        canvas.drawRect(l, t, r, b, gravityZoneBorderPaint)

        // Upward floating chevrons indicating reversed upward gravity
        val cx = (l + r) * 0.5f
        gravityArrowPaint.alpha = 150
        for (i in 0 until 4) {
            val yPos = b - ((worldTime * 80f + i * 95f) % (b - t - 40f)) - 20f
            canvas.drawText("▲  ▲", cx, yPos, gravityArrowPaint)
        }
        gravityArrowPaint.alpha = 255
    }

    internal fun drawInvisibleBlocks(canvas: Canvas, blocks: List<InvisibleBlockState>) {
        for (inv in blocks) {
            if (inv.revealTimer <= 0f) continue
            val alpha = ((inv.revealTimer / 0.85f).coerceIn(0f, 1f) * 230).toInt()
            invisibleRevealPaint.alpha = alpha
            val r = inv.rect
            canvas.drawRect(r.left, r.top, r.right, r.bottom, invisibleRevealPaint)
            saveBoxTextPaint.color = Color.argb(alpha, 250, 204, 21)
            val textOffset = (saveBoxTextPaint.descent() + saveBoxTextPaint.ascent()) * 0.5f
            canvas.drawText("!", (r.left + r.right) * 0.5f, (r.top + r.bottom) * 0.5f - textOffset, saveBoxTextPaint)
        }
        invisibleRevealPaint.alpha = 255
    }

    internal fun drawSolidPlatforms(canvas: Canvas, platforms: List<Stage1Data.PlatformRect>) {
        for (plat in platforms) {
            if (plat.kind == Stage1Data.PlatformKind.WALL || plat.kind == Stage1Data.PlatformKind.CEILING) {
                canvas.drawRect(plat.left, plat.top, plat.right, plat.bottom, archFillPaint)
                var by = plat.top
                while (by < plat.bottom - 6f) {
                    val nextY = min(by + 36f, plat.bottom)
                    var bx = plat.left
                    while (bx < plat.right - 6f) {
                        val nextX = min(bx + 42f, plat.right)
                        canvas.drawRect(bx, by, nextX, nextY, stoneBrickPaint)
                        bx += 42f
                    }
                    by += 36f
                }
                canvas.drawRect(plat.left + 1f, plat.top + 1f, plat.right - 1f, plat.bottom - 1f, archTrimPaint)
                if (plat.width >= 20f && plat.height >= 20f) {
                    canvas.drawCircle(plat.left + 8f, plat.top + 8f, 2.5f, archRivetPaint)
                    canvas.drawCircle(plat.right - 8f, plat.top + 8f, 2.5f, archRivetPaint)
                }
            } else {
                canvas.drawRect(plat.left, plat.top, plat.right, plat.bottom, stoneFillPaint)
                var bx = plat.left
                while (bx < plat.right - 8f) {
                    val nextX = min(bx + 44f, plat.right)
                    canvas.drawRect(bx, plat.top + 14f, nextX, plat.bottom, stoneBrickPaint)
                    bx += 44f
                }
                canvas.drawRect(plat.left, plat.top, plat.right, plat.top + 10f, grassTopPaint)
                canvas.drawRect(plat.left, plat.top + 10f, plat.right, plat.top + 15f, grassEdgePaint)
            }
        }
    }

    internal fun drawFakeBridgeRect(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        canvas.drawRect(l, t, r, b, fakeBridgePaint)
        var sx = l + 16f
        while (sx < r - 12f) {
            canvas.drawLine(sx, t + 12f, sx + 14f, b, fakeBridgeDetailPaint)
            sx += 28f
        }
        canvas.drawRect(l, t, r, t + 10f, grassTopPaint)
        canvas.drawRect(l, t + 10f, r, t + 14f, grassEdgePaint)
    }

    private fun drawFakeBridge(canvas: Canvas, fakeFloor: FakeFloorState) {
        if (fakeFloor.top > Stage1Data.WORLD_HEIGHT + 40f) return
        canvas.save()
        canvas.translate(fakeFloor.shakeOffset, 0f)
        drawFakeBridgeRect(canvas, fakeFloor.left, fakeFloor.top, fakeFloor.right, fakeFloor.bottom)
        canvas.restore()
    }

    private fun drawHiddenPitCover(canvas: Canvas, door: MovingDoorState) {
        if (!door.pitCoverVisible) return
        val cover = Stage2Data.hiddenPitCover
        canvas.drawRect(cover.left, door.pitCoverTop, cover.right, door.pitCoverBottom, stoneFillPaint)
        canvas.drawRect(cover.left, door.pitCoverTop, cover.right, door.pitCoverTop + 10f, grassTopPaint)
        canvas.drawRect(cover.left, door.pitCoverTop + 10f, cover.right, door.pitCoverTop + 15f, grassEdgePaint)
    }

    internal fun drawSaveBox(canvas: Canvas, box: SaveBoxState, worldTime: Float) {
        val bob = sin(worldTime * 3.5f) * 2.5f
        tempRect.set(box.left, box.top + bob, box.right, box.bottom + bob)

        if (box.isSaved) {
            saveBoxFillPaint.color = Color.parseColor("#14532D")
            saveBoxBorderPaint.color = if (box.flashTimer > 0f) Color.WHITE else Color.parseColor("#2EE66B")
            saveBoxTextPaint.color = Color.parseColor("#86EFAC")
        } else {
            saveBoxFillPaint.color = Color.parseColor("#331C28")
            saveBoxBorderPaint.color = Color.parseColor("#F59E0B")
            saveBoxTextPaint.color = Color.parseColor("#FACC15")
        }

        canvas.drawRoundRect(tempRect, 6f, 6f, saveBoxFillPaint)
        canvas.drawRoundRect(tempRect, 6f, 6f, saveBoxBorderPaint)

        val textOffset = (saveBoxTextPaint.descent() + saveBoxTextPaint.ascent()) * 0.5f
        canvas.drawText(
            "SAVE",
            (box.left + box.right) * 0.5f,
            (box.top + box.bottom) * 0.5f + bob - textOffset,
            saveBoxTextPaint
        )
    }

    internal fun drawFakeSaveBox(canvas: Canvas, box: FakeSaveBoxState, worldTime: Float) {
        val bob = sin(worldTime * 3.5f + 1.2f) * 2.5f
        tempRect.set(box.left, box.top + bob, box.right, box.bottom + bob)

        if (box.triggered) {
            saveBoxFillPaint.color = Color.parseColor("#7F1D1D")
            saveBoxBorderPaint.color = if (box.flashTimer > 0f) Color.WHITE else Color.parseColor("#FF1E3C")
            saveBoxTextPaint.color = Color.parseColor("#FECACA")
        } else {
            saveBoxFillPaint.color = Color.parseColor("#4C1D24")
            saveBoxBorderPaint.color = Color.parseColor("#FF4D6D")
            saveBoxTextPaint.color = Color.parseColor("#FCA5A5")
        }

        canvas.drawRoundRect(tempRect, 6f, 6f, saveBoxFillPaint)
        canvas.drawRoundRect(tempRect, 6f, 6f, saveBoxBorderPaint)

        val textOffset = (saveBoxTextPaint.descent() + saveBoxTextPaint.ascent()) * 0.5f
        canvas.drawText(
            if (box.triggered) "NOPE!" else "SAVE?",
            (box.left + box.right) * 0.5f,
            (box.top + box.bottom) * 0.5f + bob - textOffset,
            saveBoxTextPaint
        )
    }

    private fun drawMovingSpikes(canvas: Canvas, spikes: MovingSpikesState) {
        canvas.drawLine(
            spikes.minX,
            spikes.baseY - 2f,
            spikes.maxX + spikes.count * spikes.spikeWidth,
            spikes.baseY - 2f,
            patrolRailPaint
        )
        drawSpikeRow(canvas, spikes.x, spikes.baseY, spikes.count, spikes.spikeWidth, spikes.spikeHeight)
    }

    private fun drawSlammingBlock(canvas: Canvas, block: SlammingBlockState) {
        val cx = (block.left + block.right) * 0.5f
        canvas.drawLine(cx - 22f, 0f, cx - 22f, block.top, chainPaint)
        canvas.drawLine(cx + 22f, 0f, cx + 22f, block.top, chainPaint)

        canvas.drawRect(block.left, block.top, block.right, block.bottom, slamBlockFillPaint)
        canvas.drawRect(block.left, block.top, block.right, block.bottom, slamBlockBorderPaint)
        canvas.drawLine(block.left + 8f, block.top + 8f, block.right - 8f, block.bottom - 14f, stoneBrickPaint)
        canvas.drawLine(block.right - 8f, block.top + 8f, block.left + 8f, block.bottom - 14f, stoneBrickPaint)
        canvas.drawRect(block.left + 2f, block.bottom - 8f, block.right - 2f, block.bottom - 2f, slamDangerTrimPaint)
    }

    internal fun drawGallon(
        canvas: Canvas,
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        wobbleTimer: Float
    ) {
        val wobbleX = if (wobbleTimer > 0f) sin(wobbleTimer * 90f) * 3f else 0f
        val scaleX = (r - l) / Stage1Data.GALLON_WIDTH
        val scaleY = (b - t) / Stage1Data.GALLON_HEIGHT
        canvas.save()
        canvas.translate(l + wobbleX, t)
        canvas.scale(scaleX, scaleY)

        val w = Stage1Data.GALLON_WIDTH
        val h = Stage1Data.GALLON_HEIGHT
        val cx = w * 0.5f

        tempRect.set(cx - 10f, 0f, cx + 10f, 10f)
        canvas.drawRoundRect(tempRect, 3f, 3f, gallonDarkPaint)

        tempRect.set(w - 12f, 14f, w - 2f, 32f)
        canvas.drawRoundRect(tempRect, 4f, 4f, gallonDarkPaint)

        tempRect.set(0f, 10f, w, h)
        canvas.drawRoundRect(tempRect, 10f, 10f, gallonBodyPaint)

        tempRect.set(6f, 16f, 13f, h - 8f)
        canvas.drawRoundRect(tempRect, 3f, 3f, gallonShinePaint)

        canvas.drawRect(2f, 26f, w - 2f, 29f, gallonDarkPaint)
        canvas.drawRect(2f, h - 14f, w - 2f, h - 11f, gallonDarkPaint)

        tempRect.set(5f, 33f, w - 5f, 54f)
        canvas.drawRoundRect(tempRect, 4f, 4f, gallonDarkPaint)
        canvas.drawText("5GAL", cx, 49f, gallonTextPaint)

        canvas.restore()
    }

    private fun drawPopupSpikes(canvas: Canvas, state: PopupSpikesState) {
        if (state.currentHeight <= 0.5f) return
        val spec = Stage1Data.popupSpikesSpec
        canvas.save()
        canvas.clipRect(spec.left - 2f, spec.baseY - spec.spikeHeight - 4f, spec.right + 2f, spec.baseY)
        val yOffset = spec.spikeHeight - state.currentHeight
        drawSpikeRow(canvas, spec.left, spec.baseY + yOffset, spec.count, spec.spikeWidth, spec.spikeHeight)
        canvas.restore()
    }

    private fun drawPitSpikes(canvas: Canvas) {
        for (strip in Stage1Data.pitSpikes) {
            drawSpikeRow(canvas, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight)
        }
    }

    internal fun drawSpikeRow(
        canvas: Canvas,
        startX: Float,
        baseY: Float,
        count: Int,
        spikeWidth: Float,
        spikeHeight: Float
    ) {
        for (i in 0 until count) {
            val sl = startX + i * spikeWidth
            val sr = sl + spikeWidth
            val tipX = (sl + sr) * 0.5f
            val tipY = baseY - spikeHeight

            spikePath.reset()
            spikePath.moveTo(sl, baseY)
            spikePath.lineTo(tipX, tipY)
            spikePath.lineTo(sr, baseY)
            spikePath.close()

            canvas.drawPath(spikePath, spikeFillPaint)
            canvas.drawLine(sl + 2f, baseY - 1f, tipX, tipY + 2f, spikeHighlightPaint)
        }
    }

    internal fun drawDownwardSpikeRow(
        canvas: Canvas,
        startX: Float,
        baseY: Float,
        count: Int,
        spikeWidth: Float,
        spikeHeight: Float
    ) {
        for (i in 0 until count) {
            val sl = startX + i * spikeWidth
            val sr = sl + spikeWidth
            val tipX = (sl + sr) * 0.5f
            val tipY = baseY + spikeHeight

            spikePath.reset()
            spikePath.moveTo(sl, baseY)
            spikePath.lineTo(tipX, tipY)
            spikePath.lineTo(sr, baseY)
            spikePath.close()

            canvas.drawPath(spikePath, spikeFillPaint)
            canvas.drawLine(sl + 2f, baseY + 1f, tipX, tipY - 2f, spikeHighlightPaint)
        }
    }

    internal fun drawExitDoor(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        worldTime: Float
    ) {
        val cx = (left + right) * 0.5f

        tempRect.set(left + 4f, top - 28f, right - 4f, top - 6f)
        canvas.drawRoundRect(tempRect, 4f, 4f, doorInnerPaint)
        canvas.drawText("EXIT", cx, top - 11f, doorSignPaint)

        tempRect.set(left, top, right, bottom)
        canvas.drawRoundRect(tempRect, 6f, 6f, doorFramePaint)

        tempRect.set(left + 6f, top + 6f, right - 6f, bottom)
        canvas.drawRect(tempRect, doorInnerPaint)

        val pulse = 0.55f + 0.35f * sin(worldTime * 4.5f)
        doorGlowPaint.alpha = (pulse * 210).toInt().coerceIn(70, 230)
        tempRect.set(left + 12f, top + 14f, right - 12f, bottom - 6f)
        canvas.drawRect(tempRect, doorGlowPaint)
        doorGlowPaint.alpha = 255
    }

    private fun drawPlayer(canvas: Canvas, p: PlayerState) {
        val dir = if (p.facingRight) 1f else -1f
        val bob = if (p.isGrounded && p.vx != 0f) absSin(p.walkAnimTimer) * 2.5f else 0f

        canvas.save()
        canvas.translate(0f, -bob)

        val capeBackX = if (p.facingRight) p.left - 5f else p.right + 5f
        val capeInnerX = if (p.facingRight) p.left + 6f else p.right - 6f
        spikePath.reset()
        spikePath.moveTo(capeInnerX, p.top + 10f)
        spikePath.lineTo(capeBackX - dir * (if (p.vx != 0f) 5f else 1f), p.bottom - 6f)
        spikePath.lineTo(capeInnerX, p.bottom - 6f)
        spikePath.close()
        canvas.drawPath(spikePath, capePaint)

        val stride = if (p.isGrounded && p.vx != 0f) sin(p.walkAnimTimer) * 4f else 0f
        canvas.drawRect(p.left + 6f + stride, p.bottom - 10f, p.left + 13f + stride, p.bottom, tunicPaint)
        canvas.drawRect(p.right - 13f - stride, p.bottom - 10f, p.right - 6f - stride, p.bottom, tunicPaint)

        canvas.drawRect(p.left + 4f, p.top + 16f, p.right - 4f, p.bottom - 9f, tunicPaint)

        canvas.drawRect(p.left + 3f, p.top + 2f, p.right - 3f, p.top + 18f, skinPaint)
        canvas.drawRect(p.left + 2f, p.top, p.right - 2f, p.top + 7f, capePaint)
        if (p.facingRight) {
            canvas.drawRect(p.left + 2f, p.top, p.left + 9f, p.top + 18f, capePaint)
        } else {
            canvas.drawRect(p.right - 9f, p.top, p.right - 2f, p.top + 18f, capePaint)
        }

        val eyeX = if (p.facingRight) p.right - 11f else p.left + 6f
        canvas.drawRect(eyeX, p.top + 9f, eyeX + 5f, p.top + 14f, eyePaint)
        val pupilX = if (p.facingRight) eyeX + 2.5f else eyeX + 0.5f
        canvas.drawRect(pupilX, p.top + 10.5f, pupilX + 2f, p.top + 13f, pupilPaint)

        val gunStartX = if (p.facingRight) p.right - 4f else p.left - 8f
        canvas.drawRect(gunStartX, p.top + 20f, gunStartX + 12f, p.top + 25f, gunPaint)

        if (p.muzzleFlashTimer > 0f) {
            val flashX = if (p.facingRight) gunStartX + 14f else gunStartX - 4f
            canvas.drawCircle(flashX, p.top + 22.5f, 5.5f, muzzlePaint)
        }

        canvas.restore()
    }

    private fun drawBullets(canvas: Canvas, bullets: List<Bullet>) {
        for (b in bullets) {
            canvas.drawCircle(b.x, b.y, b.radius + 1.5f, bulletPaint)
            canvas.drawCircle(b.x, b.y, b.radius * 0.55f, bulletCorePaint)
        }
    }

    private fun drawBloodStains(canvas: Canvas, stains: List<BloodStain>) {
        for (s in stains) {
            particlePaint.color = s.color
            particlePaint.alpha = 235
            canvas.drawRect(s.x, s.y, s.x + s.width, s.y + s.height, particlePaint)
        }
        particlePaint.alpha = 255
    }

    private fun drawParticles(canvas: Canvas, engine: GameEngine) {
        for (p in engine.bloodParticles) {
            particlePaint.color = p.color
            particlePaint.alpha = ((p.life / p.maxLife).coerceIn(0f, 1f) * 255).toInt()
            canvas.drawRect(p.x - p.size * 0.5f, p.y - p.size * 0.5f, p.x + p.size * 0.5f, p.y + p.size * 0.5f, particlePaint)
        }
        for (s in engine.sparks) {
            particlePaint.color = s.color
            particlePaint.alpha = ((s.life / s.maxLife).coerceIn(0f, 1f) * 255).toInt()
            canvas.drawRect(s.x - s.size * 0.5f, s.y - s.size * 0.5f, s.x + s.size * 0.5f, s.y + s.size * 0.5f, particlePaint)
        }
        particlePaint.alpha = 255
    }

    private fun drawTouchControls(
        canvas: Canvas,
        geometries: Map<ControlButtonId, ButtonScreenGeometry>,
        config: ControlConfig,
        inputTracker: InputTracker,
        isEditMode: Boolean,
        draggingButton: ControlButtonId?
    ) {
        val alphaMultiplier = if (isEditMode) 0.92f else (config.opacityPercent / 100f)

        for ((id, geo) in geometries) {
            val isPressed = !isEditMode && when (id) {
                ControlButtonId.LEFT -> inputTracker.touchLeft
                ControlButtonId.RIGHT -> inputTracker.touchRight
                ControlButtonId.JUMP -> inputTracker.touchJump
                ControlButtonId.SHOOT -> inputTracker.touchShoot
            }

            val accentColor = when (id) {
                ControlButtonId.LEFT, ControlButtonId.RIGHT -> Color.parseColor("#38BDF8")
                ControlButtonId.JUMP -> Color.parseColor("#2EE66B")
                ControlButtonId.SHOOT -> Color.parseColor("#FF4D6D")
            }

            val fillBase = if (isPressed) accentColor else Color.parseColor("#1E2430")
            val fillAlpha = ((if (isPressed) 0.48f else 0.78f) * alphaMultiplier * 255).toInt().coerceIn(25, 255)
            val strokeAlpha = (alphaMultiplier * 255).toInt().coerceIn(45, 255)

            controlFillPaint.color = fillBase
            controlFillPaint.alpha = fillAlpha
            canvas.drawCircle(geo.cx, geo.cy, geo.radius, controlFillPaint)

            controlStrokePaint.color = accentColor
            controlStrokePaint.alpha = strokeAlpha
            canvas.drawCircle(geo.cx, geo.cy, geo.radius, controlStrokePaint)

            controlLabelPaint.color = Color.WHITE
            controlLabelPaint.alpha = strokeAlpha
            controlLabelPaint.textSize = when (id) {
                ControlButtonId.LEFT, ControlButtonId.RIGHT -> geo.radius * 0.72f
                ControlButtonId.JUMP -> geo.radius * 0.36f
                ControlButtonId.SHOOT -> geo.radius * 0.36f
            }
            val textOffset = (controlLabelPaint.descent() + controlLabelPaint.ascent()) * 0.5f
            canvas.drawText(id.label, geo.cx, geo.cy - textOffset, controlLabelPaint)

            if (isEditMode) {
                editRingPaint.color = if (draggingButton == id) Color.parseColor("#38BDF8") else Color.parseColor("#FACC15")
                canvas.drawCircle(geo.cx, geo.cy, geo.radius + 7f * density, editRingPaint)
            }
        }
    }

    private fun drawStageBanner(canvas: Canvas, screenWidth: Int, engine: GameEngine) {
        val alpha = ((engine.stageBannerTimer / 0.4f).coerceIn(0f, 1f) * 255).toInt()
        val cardW = min(screenWidth * 0.60f, 430f * density)
        val cardH = 44f * density
        val left = (screenWidth - cardW) * 0.5f
        val top = 64f * density
        tempRect.set(left, top, left + cardW, top + cardH)

        overlayCardPaint.alpha = (alpha * 0.9f).toInt()
        canvas.drawRoundRect(tempRect, 10f * density, 10f * density, overlayCardPaint)
        overlayCardPaint.alpha = 238

        overlayBorderPaint.color = Color.parseColor("#2EE66B")
        overlayBorderPaint.alpha = alpha
        canvas.drawRoundRect(tempRect, 10f * density, 10f * density, overlayBorderPaint)
        overlayBorderPaint.alpha = 255

        overlayTitlePaint.color = Color.parseColor("#2EE66B")
        overlayTitlePaint.alpha = alpha
        overlayTitlePaint.textSize = 14f * density
        val textOffset = (overlayTitlePaint.descent() + overlayTitlePaint.ascent()) * 0.5f
        canvas.drawText(engine.stageBannerText, screenWidth * 0.5f, top + cardH * 0.5f - textOffset, overlayTitlePaint)
        overlayTitlePaint.alpha = 255
    }

    private fun drawPhaseOverlay(
        canvas: Canvas,
        screenWidth: Int,
        screenHeight: Int,
        engine: GameEngine
    ) {
        canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), overlayDimPaint)

        val cardW = min(screenWidth * 0.62f, 440f * density)
        val cardH = min(screenHeight * 0.42f, 185f * density)
        val left = (screenWidth - cardW) * 0.5f
        val top = (screenHeight - cardH) * 0.5f
        tempRect.set(left, top, left + cardW, top + cardH)

        val isWin = engine.phase == GamePhase.STAGE_CLEARED
        val accent = if (isWin) Color.parseColor("#2EE66B") else Color.parseColor("#FF1E3C")

        canvas.drawRoundRect(tempRect, 14f * density, 14f * density, overlayCardPaint)
        overlayBorderPaint.color = accent
        canvas.drawRoundRect(tempRect, 14f * density, 14f * density, overlayBorderPaint)

        val cx = screenWidth * 0.5f
        overlayTitlePaint.color = accent
        overlayTitlePaint.textSize = 30f * density
        val title = when {
            isWin && engine.currentStage == GameEngine.MAX_STAGE -> "WORLD 2 CLEARED!"
            isWin -> "STAGE ${engine.currentStage} CLEARED!"
            else -> "GAME OVER"
        }
        canvas.drawText(title, cx, top + cardH * 0.36f, overlayTitlePaint)

        overlaySubPaint.textSize = 15f * density
        val sub = if (isWin) {
            "TOTAL DEATHS: ${engine.deathCount}"
        } else {
            "YOU GOT TROLLED!  (DEATHS: ${engine.deathCount})"
        }
        canvas.drawText(sub, cx, top + cardH * 0.58f, overlaySubPaint)

        val pulse = (160 + 95 * sin(engine.worldTime * 6f)).toInt().coerceIn(90, 255)
        overlaySubPaint.alpha = pulse
        overlaySubPaint.textSize = 13f * density
        val prompt = if (isWin) "TAP ANYWHERE TO PLAY AGAIN" else "TAP ANYWHERE TO RETRY"
        canvas.drawText(prompt, cx, top + cardH * 0.80f, overlaySubPaint)
        overlaySubPaint.alpha = 255
    }

    private fun absSin(v: Float): Float {
        val s = sin(v)
        return if (s < 0f) -s else s
    }
}
