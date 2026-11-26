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
 * Renders IWBTG-style "environmental betrayal" traps:
 * killer trees, red/rainbow pixel apples, decoy explosive SAVE boxes,
 * 45-degree rotating / sliding drop-shaft brick walls, and bait portal pitfalls.
 */
internal object BetrayalTrapRenderer {

    private val trunkDarkPaint = Paint().apply { color = Color.parseColor("#5C2D12") }
    private val trunkLightPaint = Paint().apply { color = Color.parseColor("#854D0E") }
    private val leafDarkPaint = Paint().apply { color = Color.parseColor("#14532D") }
    private val leafMidPaint = Paint().apply { color = Color.parseColor("#16A34A") }
    private val leafBrightPaint = Paint().apply { color = Color.parseColor("#4ADE80") }
    private val treeBetrayalOutlinePaint = Paint().apply {
        color = Color.parseColor("#FF1E3C")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }

    private val appleFillPaint = Paint().apply { isAntiAlias = true }
    private val appleOutlinePaint = Paint().apply {
        color = Color.parseColor("#1E1B2E")
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }
    private val appleShinePaint = Paint().apply {
        color = Color.argb(190, 255, 255, 255)
        isAntiAlias = true
    }
    private val appleLeafPaint = Paint().apply { color = Color.parseColor("#2EE66B") }

    private val saveFillPaint = Paint().apply { isAntiAlias = true }
    private val saveBorderPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        isAntiAlias = true
    }
    private val saveTextPaint = Paint().apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 13f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    private val boomSpikePaint = Paint().apply {
        color = Color.parseColor("#FF1E3C")
        isAntiAlias = true
    }

    private val shaftWarnTrimPaint = Paint().apply {
        color = Color.argb(140, 245, 158, 11)
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private val baitPortalFillPaint = Paint().apply {
        color = Color.argb(120, 232, 121, 249)
        isAntiAlias = true
    }
    private val baitPortalStrokePaint = Paint().apply {
        color = Color.parseColor("#F472B6")
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }

    private val tempRect = RectF()
    private val tempPath = Path()

    fun renderPrePlatformTraps(canvas: Canvas, engine: GameEngine, r: GameRenderer) {
        // Killer trees behind/around platforms so trunk sits cleanly on platform top
        for (tree in engine.killerTrees) {
            drawKillerTree(canvas, tree, engine.worldTime)
        }

        // Rainbow Apple Room floating tree
        engine.rainbowAppleRoom?.let { room ->
            drawFloatingRainbowTree(canvas, room.spec.treeX, room.spec.treeY, engine.worldTime)
        }

        // Bait Portal Pitfall (glowing portal before trigger + split slabs)
        engine.baitPortalPitfall?.let { bp ->
            val halves = bp.splitHalves()
            r.drawSolidPlatforms(canvas, halves)
            if (!bp.triggered) {
                val pr = bp.spec.portalRect
                val pulse = 1f + sin(engine.worldTime * 6.5f) * 0.06f
                val cx = (pr.left + pr.right) * 0.5f
                val cy = (pr.top + pr.bottom) * 0.5f
                tempRect.set(
                    cx - pr.width * 0.5f * pulse,
                    cy - pr.height * 0.5f * pulse,
                    cx + pr.width * 0.5f * pulse,
                    cy + pr.height * 0.5f * pulse
                )
                canvas.drawOval(tempRect, baitPortalFillPaint)
                canvas.drawOval(tempRect, baitPortalStrokePaint)
            }
        }
    }

    fun renderPostPlatformTraps(canvas: Canvas, engine: GameEngine, r: GameRenderer) {
        // 1. Tilting / Rotating & Sliding shaft brick blocks
        for (rw in engine.rotatingWalls) {
            val rect = rw.spec.rect
            if (rw.spec.behavior == ShaftWallBehavior.SLIDE_OPEN) {
                val moved = Stage1Data.PlatformRect(
                    rect.left + rw.currentOffsetX,
                    rect.top,
                    rect.right + rw.currentOffsetX,
                    rect.bottom,
                    rect.kind
                )
                r.drawSolidPlatforms(canvas, listOf(moved))
                canvas.drawRect(moved.left + 1f, moved.top + 1f, moved.right - 1f, moved.bottom - 1f, shaftWarnTrimPaint)
            } else {
                val cx = (rect.left + rect.right) * 0.5f
                val cy = (rect.top + rect.bottom) * 0.5f
                canvas.save()
                canvas.rotate(rw.currentAngle, cx, cy)
                r.drawSolidPlatforms(canvas, listOf(rect))
                canvas.drawRect(rect.left + 1f, rect.top + 1f, rect.right - 1f, rect.bottom - 1f, shaftWarnTrimPaint)
                canvas.restore()
            }
        }

        // 2. Decoy Explosive SAVE boxes
        for (es in engine.explosiveSaves) {
            drawExplosiveSave(canvas, es, engine.worldTime)
        }

        // 3. Active red & rainbow apples
        for (apple in engine.apples) {
            drawApple(canvas, apple)
        }
    }

    private fun drawKillerTree(canvas: Canvas, tree: KillerTreeState, worldTime: Float) {
        val spec = tree.spec
        val shakeX = if (tree.shakeTimer > 0f) sin(worldTime * 85f) * 3.5f else 0f

        canvas.save()
        canvas.translate(spec.x + shakeX, spec.baseY + tree.currentYOffset)
        if (tree.toppleAngle != 0f) {
            canvas.rotate(tree.toppleAngle, 0f, 0f)
        }

        val th = spec.trunkHeight
        val cr = spec.canopyRadius

        if (spec.isFloating) {
            canvas.drawRect(-cr * 0.55f, 0f, cr * 0.55f, 10f, trunkDarkPaint)
        }

        // Pixel trunk
        canvas.drawRect(-9f, -th, 9f, 0f, trunkDarkPaint)
        canvas.drawRect(-5f, -th + 2f, 2f, -2f, trunkLightPaint)

        // Blocky retro canopy layers
        val cy = -th - cr * 0.25f
        canvas.drawRect(-cr, cy - cr * 0.55f, cr, cy + cr * 0.55f, leafDarkPaint)
        canvas.drawRect(-cr * 0.78f, cy - cr * 0.9f, cr * 0.78f, cy + cr * 0.35f, leafMidPaint)
        canvas.drawRect(-cr * 0.52f, cy - cr * 0.72f, cr * 0.45f, cy - cr * 0.1f, leafBrightPaint)

        // Decorative apples hanging in foliage (disappear once dropped!)
        if (!(spec.behavior == TreeBetrayalType.APPLE_RING_DROP && tree.triggered)) {
            appleFillPaint.color = Color.parseColor("#FF1E3C")
            canvas.drawCircle(-cr * 0.48f, cy + 4f, 4.5f, appleFillPaint)
            canvas.drawCircle(cr * 0.42f, cy - 8f, 4.5f, appleFillPaint)
            canvas.drawCircle(0f, cy + cr * 0.25f, 4.5f, appleFillPaint)
        }

        if (tree.triggered && spec.behavior != TreeBetrayalType.APPLE_RING_DROP) {
            canvas.drawRect(-cr, cy - cr * 0.9f, cr, 0f, treeBetrayalOutlinePaint)
        }

        canvas.restore()
    }

    private fun drawFloatingRainbowTree(canvas: Canvas, x: Float, y: Float, worldTime: Float) {
        val bob = sin(worldTime * 3.2f) * 4f
        canvas.save()
        canvas.translate(x, y + bob)

        // Floating island base
        canvas.drawRect(-38f, 0f, 38f, 12f, trunkDarkPaint)
        canvas.drawRect(-38f, -4f, 38f, 2f, leafMidPaint)

        // Trunk
        canvas.drawRect(-10f, -44f, 10f, -2f, trunkDarkPaint)
        canvas.drawRect(-6f, -42f, 2f, -4f, trunkLightPaint)

        // Canopy
        val cr = 40f
        val cy = -54f
        canvas.drawRect(-cr, cy - 22f, cr, cy + 20f, leafDarkPaint)
        canvas.drawRect(-cr * 0.8f, cy - 34f, cr * 0.8f, cy + 12f, leafMidPaint)
        canvas.drawRect(-cr * 0.5f, cy - 26f, cr * 0.45f, cy - 4f, leafBrightPaint)

        // Colorful rainbow apples nestled in canopy
        val colors = intArrayOf(
            Color.parseColor("#FF1E3C"),
            Color.parseColor("#FACC15"),
            Color.parseColor("#22D3EE"),
            Color.parseColor("#E879F9")
        )
        val offsets = arrayOf(-22f to -6f, -6f to -20f, 12f to -14f, 24f to 2f)
        for (i in offsets.indices) {
            appleFillPaint.color = colors[i]
            canvas.drawCircle(offsets[i].first, cy + offsets[i].second, 5f, appleFillPaint)
        }

        canvas.restore()
    }

    private fun drawApple(canvas: Canvas, apple: AppleProjectile) {
        val r = apple.radius
        appleFillPaint.color = apple.colorHex
        canvas.drawCircle(apple.x, apple.y, r, appleFillPaint)
        canvas.drawCircle(apple.x, apple.y, r, appleOutlinePaint)
        canvas.drawCircle(apple.x - r * 0.32f, apple.y - r * 0.32f, r * 0.24f, appleShinePaint)
        // Tiny stem & leaf
        canvas.drawRect(apple.x - 1.5f, apple.y - r - 4f, apple.x + 1.5f, apple.y - r + 1f, trunkDarkPaint)
        canvas.drawRect(apple.x + 1f, apple.y - r - 4f, apple.x + 7f, apple.y - r, appleLeafPaint)
    }

    private fun drawExplosiveSave(canvas: Canvas, es: ExplosiveSaveState, worldTime: Float) {
        val bob = if (es.triggered) 0f else sin(worldTime * 3.5f + 0.5f) * 2.5f
        val half = es.spec.size * 0.5f * es.scale
        val cx = es.centerX
        val cy = es.centerY + bob

        if (es.triggered) {
            // Giant swelling red hazard with spike ring
            val spikeCount = 8
            val outerR = half + 11f
            for (i in 0 until spikeCount) {
                val a = (i / spikeCount.toFloat()) * (Math.PI.toFloat() * 2f) + worldTime * 3.5f
                val da = 0.24f
                tempPath.reset()
                tempPath.moveTo(cx + cos(a - da) * half * 0.85f, cy + sin(a - da) * half * 0.85f)
                tempPath.lineTo(cx + cos(a) * outerR, cy + sin(a) * outerR)
                tempPath.lineTo(cx + cos(a + da) * half * 0.85f, cy + sin(a + da) * half * 0.85f)
                tempPath.close()
                canvas.drawPath(tempPath, boomSpikePaint)
            }

            saveFillPaint.color = Color.parseColor("#991B1B")
            saveBorderPaint.color = if (es.flashTimer > 0f) Color.WHITE else Color.parseColor("#FF1E3C")
            saveTextPaint.color = Color.parseColor("#FECACA")
            saveTextPaint.textSize = 14f * (es.scale * 0.68f).coerceAtLeast(1f)
            canvas.drawCircle(cx, cy, half, saveFillPaint)
            canvas.drawCircle(cx, cy, half, saveBorderPaint)
            val textOffset = (saveTextPaint.descent() + saveTextPaint.ascent()) * 0.5f
            canvas.drawText("BOOM!", cx, cy - textOffset, saveTextPaint)
            saveTextPaint.textSize = 13f
            return
        }

        tempRect.set(cx - half, cy - half, cx + half, cy + half)
        saveFillPaint.color = Color.parseColor("#3B1926")
        saveBorderPaint.color = Color.parseColor("#FB7185")
        saveTextPaint.color = Color.parseColor("#FDE047")

        canvas.drawRoundRect(tempRect, 6f, 6f, saveFillPaint)
        canvas.drawRoundRect(tempRect, 6f, 6f, saveBorderPaint)
        val textOffset = (saveTextPaint.descent() + saveTextPaint.ascent()) * 0.5f
        canvas.drawText(es.spec.label, cx, cy - textOffset, saveTextPaint)
    }
}
