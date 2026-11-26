package com.melvin.minigetroll.game

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Runtime update, collision, and hazard logic for IWBTG-style "environmental betrayal" traps:
 * - Killer background trees (upward launch, sideways topple, radial apple ring drop)
 * - Decoy explosive SAVE boxes that swell into giant red hazards when touched or shot
 * - Tilting (45-degree rotating) and sliding wall sections inside vertical drop shafts
 * - Rainbow apple shower & brief camera-tilt survival room with spiraling exit apple ring
 * - Bait portal pitfall whose raised center platform splits apart when approached
 */
internal object BetrayalTrapLogic {

    private val rainbowAppleColors = intArrayOf(
        0xFFFF1E3C.toInt(),
        0xFFF97316.toInt(),
        0xFFFACC15.toInt(),
        0xFF2EE66B.toInt(),
        0xFF22D3EE.toInt(),
        0xFFA855F7.toInt(),
        0xFFF472B6.toInt()
    )

    fun load(engine: GameEngine, cfg: ChamberConfig) {
        engine.killerTrees.clear()
        engine.apples.clear()
        engine.explosiveSaves.clear()
        engine.rotatingWalls.clear()
        engine.cameraTiltDegrees = 0f

        cfg.killerTrees.forEach { engine.killerTrees.add(KillerTreeState(it)) }
        cfg.explosiveSaves.forEach { engine.explosiveSaves.add(ExplosiveSaveState(it)) }
        cfg.rotatingWalls.forEach { engine.rotatingWalls.add(RotatingWallState(it)) }
        engine.rainbowAppleRoom = cfg.rainbowAppleRoom?.let { RainbowAppleRoomState(it) }
        engine.baitPortalPitfall = cfg.baitPortalPitfall?.let { BaitPortalPitfallState(it) }
    }

    fun update(engine: GameEngine, dt: Float) {
        val p = engine.player

        // 1. Killer background trees
        for (tree in engine.killerTrees) {
            val spec = tree.spec
            if (!tree.triggered && rectsOverlap(
                    p.left, p.top, p.right, p.bottom,
                    spec.triggerZone.left, spec.triggerZone.top, spec.triggerZone.right, spec.triggerZone.bottom
                )
            ) {
                tree.triggered = true
                engine.playTrapSound()
                when (spec.behavior) {
                    TreeBetrayalType.LAUNCH_UPWARD -> {
                        tree.vy = -820f
                        engine.emitImpactSparks(spec.x, spec.baseY)
                    }
                    TreeBetrayalType.TOPPLE_SIDEWAYS -> {
                        engine.emitImpactSparks(spec.x, spec.baseY)
                    }
                    TreeBetrayalType.APPLE_RING_DROP -> {
                        tree.shakeTimer = 0.28f
                        spawnAppleRing(engine, tree)
                    }
                }
            }

            if (tree.triggered) {
                if (tree.shakeTimer > 0f) {
                    tree.shakeTimer = max(0f, tree.shakeTimer - dt)
                }
                when (spec.behavior) {
                    TreeBetrayalType.LAUNCH_UPWARD -> {
                        if (tree.currentYOffset > -850f) {
                            tree.currentYOffset += tree.vy * dt
                        }
                    }
                    TreeBetrayalType.TOPPLE_SIDEWAYS -> {
                        val target = 90f * spec.toppleDir
                        tree.toppleAngle = moveToward(tree.toppleAngle, target, 330f * dt)
                    }
                    TreeBetrayalType.APPLE_RING_DROP -> Unit
                }
            }
        }

        // 2. Decoy Explosive SAVE boxes
        for (es in engine.explosiveSaves) {
            if (es.flashTimer > 0f) {
                es.flashTimer = max(0f, es.flashTimer - dt)
            }
            if (es.triggered && es.scale < es.maxScale) {
                es.scale = min(es.maxScale, es.scale + 8.5f * dt)
            }
            if (!es.triggered && rectsOverlap(
                    p.left + 3f, p.top + 3f, p.right - 3f, p.bottom - 2f,
                    es.left, es.top, es.right, es.bottom
                )
            ) {
                triggerExplosiveSave(engine, es)
                engine.triggerDeath()
                return
            }
        }

        // 3. Tilting / Rotating & Sliding shaft wall sections
        for (rw in engine.rotatingWalls) {
            val z = rw.spec.triggerZone
            if (!rw.triggered && rectsOverlap(p.left, p.top, p.right, p.bottom, z.left, z.top, z.right, z.bottom)) {
                rw.triggered = true
                engine.playTrapSound()
                engine.emitImpactSparks(
                    (rw.spec.rect.left + rw.spec.rect.right) * 0.5f,
                    (rw.spec.rect.top + rw.spec.rect.bottom) * 0.5f
                )
            }
            if (rw.triggered) {
                when (rw.spec.behavior) {
                    ShaftWallBehavior.ROTATE_45 -> {
                        rw.currentAngle = moveToward(rw.currentAngle, rw.spec.targetAngle, 300f * dt)
                    }
                    ShaftWallBehavior.SLIDE_OPEN -> {
                        rw.currentOffsetX = moveToward(rw.currentOffsetX, rw.spec.slideOffsetX, 340f * dt)
                    }
                }
            }
        }

        // 4. Rainbow Apple Shower & Screen Tilt Room
        engine.rainbowAppleRoom?.let { room ->
            val spec = room.spec
            room.rainTimer -= dt
            if (room.rainTimer <= 0f) {
                room.rainTimer = 0.58f
                val span = max(80f, spec.showerMaxX - spec.showerMinX)
                val laneFraction = ((room.rainIdx * 37 + 13) % 100) / 100f
                val spawnX = spec.showerMinX + span * laneFraction
                val color = rainbowAppleColors[room.rainIdx % rainbowAppleColors.size]
                room.rainIdx += 1
                engine.apples.add(
                    AppleProjectile(
                        x = spawnX,
                        y = spec.treeY + 18f,
                        vx = ((room.rainIdx % 3) - 1) * 26f,
                        vy = 190f,
                        radius = 11f,
                        colorHex = color,
                        gravity = 55f
                    )
                )
            }

            val tz = spec.tiltTriggerZone
            if (!room.tiltTriggered && rectsOverlap(p.left, p.top, p.right, p.bottom, tz.left, tz.top, tz.right, tz.bottom)) {
                room.tiltTriggered = true
                room.tiltElapsed = 0f
                engine.playTrapSound()
                engine.showShortBanner("TILT HAZARD: RAINBOW APPLE STORM!")
            }
            if (room.tiltTriggered) {
                room.tiltElapsed += dt
                val tiltDuration = 3.2f
                engine.cameraTiltDegrees = if (room.tiltElapsed < tiltDuration) {
                    sin((room.tiltElapsed / tiltDuration) * Math.PI.toFloat()) * 7.5f
                } else {
                    0f
                }
            }

            val sz = spec.spiralTriggerZone
            if (!room.spiralTriggered && rectsOverlap(p.left, p.top, p.right, p.bottom, sz.left, sz.top, sz.right, sz.bottom)) {
                room.spiralTriggered = true
                room.spiralTimer = 0f
                room.spiralSpawned = 0
                engine.playTrapSound()
            }
            if (room.spiralTriggered && room.spiralSpawned < 8) {
                room.spiralTimer -= dt
                if (room.spiralTimer <= 0f) {
                    room.spiralTimer = 0.065f
                    val a = room.spiralAngle
                    engine.apples.add(
                        AppleProjectile(
                            x = spec.spiralCenterX,
                            y = spec.spiralCenterY,
                            vx = cos(a) * 185f,
                            vy = sin(a) * 185f,
                            radius = 11f,
                            colorHex = 0xFFFF1E3C.toInt(),
                            gravity = 0f
                        )
                    )
                    room.spiralAngle += 0.78f
                    room.spiralSpawned += 1
                }
            }
        }

        // 5. Bait Portal Pitfall
        engine.baitPortalPitfall?.let { bp ->
            val z = bp.spec.triggerZone
            if (!bp.triggered && rectsOverlap(p.left, p.top, p.right, p.bottom, z.left, z.top, z.right, z.bottom)) {
                bp.triggered = true
                engine.playTrapSound()
                val pr = bp.spec.portalRect
                engine.emitImpactSparks((pr.left + pr.right) * 0.5f, (pr.top + pr.bottom) * 0.5f)
            }
            if (bp.triggered && bp.currentSplit < bp.spec.splitDistance) {
                bp.currentSplit = min(bp.spec.splitDistance, bp.currentSplit + 420f * dt)
            }
        }

        // 6. Update active apple projectiles
        val it = engine.apples.iterator()
        while (it.hasNext()) {
            val a = it.next()
            if (a.gravity != 0f) {
                a.vy = min(560f, a.vy + a.gravity * dt)
            }
            a.x += a.vx * dt
            a.y += a.vy * dt
            if (a.x < -100f || a.x > Stage1Data.WORLD_WIDTH + 100f ||
                a.y < -100f || a.y > Stage1Data.WORLD_HEIGHT + 80f
            ) {
                it.remove()
            }
        }
    }

    fun handleBulletHits(engine: GameEngine, b: Bullet): Boolean {
        for (es in engine.explosiveSaves) {
            val radius = (es.spec.size * 0.5f) * es.scale
            if (circleOverlapsCircle(b.x, b.y, b.radius, es.centerX, es.centerY, radius)) {
                if (!es.triggered) {
                    triggerExplosiveSave(engine, es)
                }
                engine.emitImpactSparks(b.x, b.y)
                return true
            }
        }
        return false
    }

    fun resolveRotatingWallCollisions(engine: GameEngine) {
        val p = engine.player
        for (rw in engine.rotatingWalls) {
            if (rw.spec.behavior != ShaftWallBehavior.ROTATE_45) continue
            val r = rw.spec.rect
            val cx = (r.left + r.right) * 0.5f
            val cy = (r.top + r.bottom) * 0.5f
            val hw = r.width * 0.5f
            val hh = r.height * 0.5f
            val rad = Math.toRadians(rw.currentAngle.toDouble()).toFloat()
            val ux = cos(rad)
            val uy = sin(rad)
            val vx = -uy
            val vy = ux

            val phw = p.width * 0.5f
            val phh = p.height * 0.5f
            val dx = p.centerX - cx
            val dy = p.centerY - cy

            var minOverlap = Float.MAX_VALUE
            var minAx = 0f
            var minAy = 0f

            val axes = arrayOf(
                1f to 0f,
                0f to 1f,
                ux to uy,
                vx to vy
            )
            var separated = false
            for ((ax, ay) in axes) {
                val dist = abs(dx * ax + dy * ay)
                val rPlayer = phw * abs(ax) + phh * abs(ay)
                val rObb = hw * abs(ux * ax + uy * ay) + hh * abs(vx * ax + vy * ay)
                val overlap = rPlayer + rObb - dist
                if (overlap <= 0f) {
                    separated = true
                    break
                }
                if (overlap < minOverlap) {
                    minOverlap = overlap
                    minAx = ax
                    minAy = ay
                }
            }
            if (separated || minOverlap <= 0f) continue

            val sign = if (dx * minAx + dy * minAy >= 0f) 1f else -1f
            p.x += minAx * sign * minOverlap
            p.y += minAy * sign * minOverlap

            val pushY = minAy * sign
            if (pushY < -0.35f) {
                if (p.vy > 0f) p.vy = 0f
                p.isGrounded = true
                p.jumpsRemaining = 2
            } else if (pushY > 0.35f && p.vy < 0f) {
                p.vy = 0f
            }
        }
    }

    fun checkHazards(engine: GameEngine): Boolean {
        val p = engine.player
        val pLeft = p.left + 4f
        val pRight = p.right - 4f
        val pTop = p.top + 3f
        val pBottom = p.bottom - 2f

        for (a in engine.apples) {
            if (circleRectOverlap(a.x, a.y, a.radius * 0.82f, pLeft, pTop, pRight, pBottom)) {
                engine.triggerDeath()
                return true
            }
        }

        for (es in engine.explosiveSaves) {
            if (es.triggered) {
                val r = (es.spec.size * 0.5f) * es.scale * 0.88f
                if (circleRectOverlap(es.centerX, es.centerY, r, pLeft, pTop, pRight, pBottom)) {
                    engine.triggerDeath()
                    return true
                }
            }
        }

        for (tree in engine.killerTrees) {
            if (!tree.triggered) continue
            val spec = tree.spec
            when (spec.behavior) {
                TreeBetrayalType.LAUNCH_UPWARD -> {
                    val baseY = spec.baseY + tree.currentYOffset
                    val canopyY = baseY - spec.trunkHeight - spec.canopyRadius * 0.3f
                    if (circleRectOverlap(spec.x, canopyY, spec.canopyRadius * 0.82f, pLeft, pTop, pRight, pBottom) ||
                        rectsOverlap(pLeft, pTop, pRight, pBottom, spec.x - 10f, baseY - spec.trunkHeight, spec.x + 10f, baseY)
                    ) {
                        engine.triggerDeath()
                        return true
                    }
                }
                TreeBetrayalType.TOPPLE_SIDEWAYS -> {
                    if (abs(tree.toppleAngle) >= 18f) {
                        val rad = Math.toRadians(tree.toppleAngle.toDouble()).toFloat()
                        val canopyDist = spec.trunkHeight + spec.canopyRadius * 0.3f
                        val cx = spec.x + sin(rad) * canopyDist
                        val cy = spec.baseY - cos(rad) * canopyDist
                        val mx = spec.x + sin(rad) * (spec.trunkHeight * 0.55f)
                        val my = spec.baseY - cos(rad) * (spec.trunkHeight * 0.55f)
                        if (circleRectOverlap(cx, cy, spec.canopyRadius * 0.80f, pLeft, pTop, pRight, pBottom) ||
                            circleRectOverlap(mx, my, 12f, pLeft, pTop, pRight, pBottom)
                        ) {
                            engine.triggerDeath()
                            return true
                        }
                    }
                }
                TreeBetrayalType.APPLE_RING_DROP -> Unit
            }
        }

        return false
    }

    private fun triggerExplosiveSave(engine: GameEngine, es: ExplosiveSaveState) {
        if (es.triggered) return
        es.triggered = true
        es.scale = 1.32f
        es.flashTimer = 0.55f
        engine.playTrapSound()
        engine.triggerLightShake(0.14f)
        for (i in 0 until 14) {
            val angle = (i / 14f) * (Math.PI.toFloat() * 2f)
            engine.sparks.add(
                SparkParticle(
                    x = es.centerX,
                    y = es.centerY,
                    vx = cos(angle) * 260f,
                    vy = sin(angle) * 260f,
                    size = 4.5f,
                    color = 0xFFFF1E3C.toInt(),
                    life = 0.35f,
                    maxLife = 0.35f
                )
            )
        }
    }

    private fun spawnAppleRing(engine: GameEngine, tree: KillerTreeState) {
        val spec = tree.spec
        val cx = spec.x
        val cy = spec.baseY - spec.trunkHeight - spec.canopyRadius * 0.35f
        val count = max(4, spec.appleCount)
        val speed = if (engine.currentStage == 1) 142f else 168f
        for (i in 0 until count) {
            val angle = (i / count.toFloat()) * (Math.PI.toFloat() * 2f)
            engine.apples.add(
                AppleProjectile(
                    x = cx + cos(angle) * 16f,
                    y = cy + sin(angle) * 16f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed + 24f,
                    radius = 11f,
                    colorHex = 0xFFFF1E3C.toInt(),
                    gravity = 95f
                )
            )
        }
    }

    private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
        return when {
            current < target -> min(target, current + maxDelta)
            current > target -> max(target, current - maxDelta)
            else -> target
        }
    }

    private fun circleOverlapsCircle(x1: Float, y1: Float, r1: Float, x2: Float, y2: Float, r2: Float): Boolean {
        val dx = x1 - x2
        val dy = y1 - y2
        val rr = r1 + r2
        return dx * dx + dy * dy <= rr * rr
    }

    private fun circleRectOverlap(cx: Float, cy: Float, radius: Float, l: Float, t: Float, r: Float, b: Float): Boolean {
        val nearestX = cx.coerceIn(l, r)
        val nearestY = cy.coerceIn(t, b)
        val dx = cx - nearestX
        val dy = cy - nearestY
        return dx * dx + dy * dy <= radius * radius
    }

    private fun rectsOverlap(
        l1: Float, t1: Float, r1: Float, b1: Float,
        l2: Float, t2: Float, r2: Float, b2: Float
    ): Boolean {
        return l1 < r2 && r1 > l2 && t1 < b2 && b1 > t2
    }
}
