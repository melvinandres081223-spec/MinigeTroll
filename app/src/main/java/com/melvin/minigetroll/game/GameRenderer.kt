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

    private val stage1To8Renderer by lazy { Stage1To8Renderer(this) }
    private val world1Renderer by lazy { World1StagesRenderer(this) }
    private val world2Renderer by lazy { World2StagesRenderer(this) }

    internal var activeTheme: BackgroundTheme = BackgroundTheme.WARM_TAN
        private set

    private val bgPaint = Paint()
    private val themeFillPaint = Paint().apply { isAntiAlias = false }
    private val themeLinePaint = Paint().apply { strokeWidth = 1.5f }

    private val blockFillPaint = Paint()
    private val blockTrimPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val blockInnerDetailPaint = Paint()

    private val fakeBridgePaint = Paint()
    private val fakeBridgeDetailPaint = Paint().apply { strokeWidth = 2f }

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
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val spikeHighlightPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        isAntiAlias = true
    }

    private val doorFramePaint = Paint()
    private val doorInnerPaint = Paint()
    private val doorGlowPaint = Paint()
    private val doorSignPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 16f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // Minimalist #111111 pixel silhouette player
    private val silhouettePaint = Paint().apply {
        color = Color.parseColor("#111111")
        isAntiAlias = false
    }
    private val silhouetteEyePaint = Paint().apply {
        color = Color.WHITE
        isAntiAlias = false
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
        activeTheme = engine.currentTheme
        bgPaint.color = activeTheme.baseColor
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

        drawThemedBackground(canvas, activeTheme, engine.worldTime)

        if (engine.phase == GamePhase.HUB) {
            stage1To8Renderer.renderHub(canvas, engine)
        } else {
            if (engine.currentStage >= 9) {
                ChamberRenderer.renderPrePlatformElements(canvas, engine)
                BetrayalTrapRenderer.renderPrePlatformTraps(canvas, engine, this)
            }

            when (engine.currentStage) {
                in 1..8 -> stage1To8Renderer.renderStage(canvas, engine)
                in 9..10 -> world1Renderer.renderStage(canvas, engine)
                else -> world2Renderer.renderStage(canvas, engine)
            }

            if (engine.currentStage >= 9) {
                ChamberRenderer.renderPostPlatformElements(canvas, engine, this)
                BetrayalTrapRenderer.renderPostPlatformTraps(canvas, engine, this)
            }
        }

        drawBloodStains(canvas, engine.bloodStains)

        val showVanishingPlayer = !engine.player.isAlive &&
            engine.player.respawnPhase == RespawnAnimPhase.VANISHING &&
            engine.player.respawnTimer > 0f
        if (engine.player.isAlive || showVanishingPlayer) {
            val scaleFactor = if (engine.portalTransition.isActive) {
                engine.portalTransition.visualScale
            } else {
                engine.player.visualScale
            }
            drawPlayer(canvas, engine.player, scaleFactor)
        }

        drawParticles(canvas, engine)
        if (engine.phase != GamePhase.HUB) {
            world2Renderer.renderPostPlayerOverlay(canvas, engine)
        }

        canvas.restore()

        val geometries = computeButtonGeometries(screenWidth, screenHeight, controlConfig)
        drawTouchControls(canvas, geometries, controlConfig, inputTracker, isEditMode, draggingButton)

        if (!isEditMode && engine.stageBannerTimer > 0f && engine.phase == GamePhase.PLAYING) {
            drawStageBanner(canvas, screenWidth, engine)
        }

        if (!isEditMode && (engine.phase == GamePhase.GAME_OVER || engine.phase == GamePhase.STAGE_CLEARED)) {
            drawPhaseOverlay(canvas, screenWidth, screenHeight, engine)
        }
    }

    private fun drawThemedBackground(canvas: Canvas, theme: BackgroundTheme, time: Float) {
        val minX = -360f
        val maxX = Stage1Data.WORLD_WIDTH + 360f
        val minY = -120f
        val maxY = Stage1Data.WORLD_HEIGHT + 120f

        // Crisp flat 2-tone pixel pattern matching minimalist aesthetic
        themeLinePaint.color = theme.subtleColor
        val cell = 80f
        var gx = minX
        while (gx <= maxX) {
            canvas.drawLine(gx, minY, gx, maxY, themeLinePaint)
            gx += cell
        }
        var gy = minY
        while (gy <= maxY) {
            canvas.drawLine(minX, gy, maxX, gy, themeLinePaint)
            gy += cell
        }

        themeFillPaint.color = theme.fgColor
        themeFillPaint.alpha = 22
        for (i in 0 until 14) {
            val px = ((i * 211 + 40) % 1680) - 200f + sin(time * 0.4f + i) * 6f
            val py = ((i * 127 + 60) % 580) + 40f
            val sz = 10f + (i % 3) * 6f
            canvas.drawRect(px, py, px + sz, py + sz, themeFillPaint)
        }
        themeFillPaint.alpha = 255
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
        blockFillPaint.color = activeTheme.fgColor
        blockTrimPaint.color = activeTheme.doorColor
        blockInnerDetailPaint.color = activeTheme.doorColor
        blockInnerDetailPaint.alpha = 55

        for (plat in platforms) {
            canvas.drawRect(plat.left, plat.top, plat.right, plat.bottom, blockFillPaint)
            if (plat.width >= 16f && plat.height >= 16f) {
                canvas.drawRect(plat.left + 2f, plat.top + 2f, plat.right - 2f, plat.top + 6f, blockInnerDetailPaint)
            }
            canvas.drawRect(plat.left + 0.5f, plat.top + 0.5f, plat.right - 0.5f, plat.bottom - 0.5f, blockTrimPaint)
        }
        blockInnerDetailPaint.alpha = 255
    }

    internal fun drawFakeBridgeRect(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        fakeBridgePaint.color = activeTheme.fgColor
        fakeBridgeDetailPaint.color = activeTheme.doorColor
        canvas.drawRect(l, t, r, b, fakeBridgePaint)
        var sx = l + 16f
        while (sx < r - 12f) {
            canvas.drawLine(sx, t + 6f, sx + 12f, b - 4f, fakeBridgeDetailPaint)
            sx += 28f
        }
        canvas.drawRect(l, t, r, t + 6f, fakeBridgeDetailPaint)
    }

    internal fun drawFakeBridge(canvas: Canvas, fakeFloor: FakeFloorState) {
        if (fakeFloor.top > Stage1Data.WORLD_HEIGHT + 40f) return
        canvas.save()
        canvas.translate(fakeFloor.shakeOffset, 0f)
        drawFakeBridgeRect(canvas, fakeFloor.left, fakeFloor.top, fakeFloor.right, fakeFloor.bottom)
        canvas.restore()
    }

    internal fun drawHiddenPitCover(canvas: Canvas, door: MovingDoorState) {
        if (!door.pitCoverVisible) return
        val cover = Stage2Data.hiddenPitCover
        drawSolidPlatforms(canvas, listOf(Stage1Data.PlatformRect(cover.left, door.pitCoverTop, cover.right, door.pitCoverBottom)))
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

    internal fun drawMovingSpikes(canvas: Canvas, spikes: MovingSpikesState) {
        canvas.drawLine(
            spikes.minX,
            spikes.baseY - 2f,
            spikes.maxX + spikes.count * spikes.spikeWidth,
            spikes.baseY - 2f,
            patrolRailPaint
        )
        drawSpikeRow(canvas, spikes.x, spikes.baseY, spikes.count, spikes.spikeWidth, spikes.spikeHeight)
    }

    internal fun drawSlammingBlock(canvas: Canvas, block: SlammingBlockState) {
        val cx = (block.left + block.right) * 0.5f
        canvas.drawLine(cx - 22f, 0f, cx - 22f, block.top, chainPaint)
        canvas.drawLine(cx + 22f, 0f, cx + 22f, block.top, chainPaint)

        slamBlockFillPaint.color = activeTheme.fgColor
        slamBlockBorderPaint.color = activeTheme.doorColor
        canvas.drawRect(block.left, block.top, block.right, block.bottom, slamBlockFillPaint)
        canvas.drawRect(block.left, block.top, block.right, block.bottom, slamBlockBorderPaint)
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

    internal fun drawPopupSpikes(canvas: Canvas, state: PopupSpikesState) {
        if (state.currentHeight <= 0.5f) return
        val spec = Stage1Data.popupSpikesSpec
        canvas.save()
        canvas.clipRect(spec.left - 2f, spec.baseY - spec.spikeHeight - 4f, spec.right + 2f, spec.baseY)
        val yOffset = spec.spikeHeight - state.currentHeight
        drawSpikeRow(canvas, spec.left, spec.baseY + yOffset, spec.count, spec.spikeWidth, spec.spikeHeight)
        canvas.restore()
    }

    internal fun drawPitSpikes(canvas: Canvas) {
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
        spikeFillPaint.color = activeTheme.fgColor
        spikeHighlightPaint.color = activeTheme.doorColor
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
            canvas.drawLine(sl + 1.5f, baseY - 1f, tipX, tipY + 2f, spikeHighlightPaint)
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
        spikeFillPaint.color = activeTheme.fgColor
        spikeHighlightPaint.color = activeTheme.doorColor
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
            canvas.drawLine(sl + 1.5f, baseY + 1f, tipX, tipY - 2f, spikeHighlightPaint)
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
        doorFramePaint.color = activeTheme.fgColor
        doorInnerPaint.color = activeTheme.doorColor
        doorSignPaint.color = activeTheme.fgColor

        canvas.drawText("EXIT", cx, top - 10f, doorSignPaint)

        canvas.drawRect(left, top, right, bottom, doorFramePaint)
        canvas.drawRect(left + 6f, top + 6f, right - 6f, bottom, doorInnerPaint)

        val pulse = 0.55f + 0.35f * sin(worldTime * 4.5f)
        doorGlowPaint.color = activeTheme.baseColor
        doorGlowPaint.alpha = (pulse * 200).toInt().coerceIn(70, 220)
        canvas.drawRect(left + 12f, top + 14f, right - 12f, bottom - 6f, doorGlowPaint)
        doorGlowPaint.alpha = 255
    }

    private fun drawPlayer(canvas: Canvas, p: PlayerState, scaleFactor: Float) {
        if (scaleFactor <= 0.02f) return
        val bob = if (p.isGrounded && p.vx != 0f) absSin(p.walkAnimTimer) * 2.5f else 0f

        // Subtle jump stretch / landing squash
        val stretchY = when {
            !p.isGrounded && p.vy < -180f -> 1.07f
            !p.isGrounded && p.vy > 220f -> 0.94f
            else -> 1f
        }
        val stretchX = 1f / stretchY

        canvas.save()
        canvas.translate(p.centerX, p.centerY - bob)
        canvas.scale(scaleFactor * stretchX, scaleFactor * stretchY)
        canvas.translate(-p.width * 0.5f, -p.height * 0.5f)

        val w = p.width
        val h = p.height

        // Animated pixel legs
        val stride = if (p.isGrounded && p.vx != 0f) sin(p.walkAnimTimer) * 4f else 0f
        canvas.drawRect(5f + stride, h - 11f, 12f + stride, h, silhouettePaint)
        canvas.drawRect(w - 12f - stride, h - 11f, w - 5f - stride, h, silhouettePaint)

        // Solid #111111 pixel body & head silhouette
        canvas.drawRect(4f, 14f, w - 4f, h - 9f, silhouettePaint)
        canvas.drawRect(2f, 0f, w - 2f, 17f, silhouettePaint)

        // Minimalist pixel eyes facing look direction
        val eyeX = if (p.facingRight) w - 11f else 6f
        canvas.drawRect(eyeX, 7f, eyeX + 5f, 11f, silhouetteEyePaint)

        canvas.restore()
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
            }

            val accentColor = when (id) {
                ControlButtonId.LEFT, ControlButtonId.RIGHT -> Color.parseColor("#38BDF8")
                ControlButtonId.JUMP -> Color.parseColor("#2EE66B")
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
        overlayTitlePaint.textSize = 28f * density
        val title = when {
            isWin && engine.currentStage == GameEngine.MAX_STAGE -> "ALL 20 STAGES CLEARED!"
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
        val prompt = if (isWin) "TAP ANYWHERE FOR STAGE HUB" else "TAP ANYWHERE TO RETRY"
        canvas.drawText(prompt, cx, top + cardH * 0.80f, overlaySubPaint)
        overlaySubPaint.alpha = 255
    }

    private fun absSin(v: Float): Float {
        val s = sin(v)
        return if (s < 0f) -s else s
    }
}
