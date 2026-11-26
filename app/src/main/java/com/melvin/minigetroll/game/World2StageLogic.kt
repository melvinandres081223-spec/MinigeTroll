package com.melvin.minigetroll.game

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Trap updates, Cyber Core boss AI, bullet collisions, and hazard/exit checks for World 2 (Stages 11-20).
 */
internal object World2StageLogic {

    fun updateBulletsForWorld2(
        engine: GameEngine,
        b: Bullet,
        solids: List<Stage1Data.PlatformRect>
    ): Boolean {
        // Real Save Box (Stages 11..19)
        if (engine.currentStage in 11..19 &&
            b.x + b.radius >= engine.saveBox.left && b.x - b.radius <= engine.saveBox.right &&
            b.y + b.radius >= engine.saveBox.top && b.y - b.radius <= engine.saveBox.bottom
        ) {
            engine.activateSaveBox()
            if (engine.currentStage == 18 && !engine.stage18FloorShifted) {
                engine.triggerStage18FloorShift()
            }
            return true
        }

        // Stage 17 fragile mine-holder blocks can be destroyed by bullets
        if (engine.currentStage == 17) {
            for (h in engine.stage17Holders) {
                if (!h.blockDestroyed) {
                    val r = h.blockRect
                    if (b.x + b.radius >= r.left && b.x - b.radius <= r.right &&
                        b.y + b.radius >= r.top && b.y - b.radius <= r.bottom
                    ) {
                        h.blockDestroyed = true
                        h.mineDropping = true
                        h.mineVy = 90f
                        engine.emitImpactSparks((r.left + r.right) * 0.5f, (r.top + r.bottom) * 0.5f)
                        engine.playTrapSound()
                        return true
                    }
                }
            }
        }

        // Stage 20: Homing electric orbs can be shot down, and Cyber Core Boss takes damage
        if (engine.currentStage == 20) {
            val orbIt = engine.electricOrbs.iterator()
            while (orbIt.hasNext()) {
                val orb = orbIt.next()
                if (hypot(b.x - orb.x, b.y - orb.y) <= b.radius + orb.radius) {
                    engine.emitImpactSparks(orb.x, orb.y)
                    orbIt.remove()
                    return true
                }
            }

            if (!engine.cyberBoss.isDefeated) {
                val boss = engine.cyberBoss
                if (b.x + b.radius >= boss.left + 8f && b.x - b.radius <= boss.right - 8f &&
                    b.y + b.radius >= boss.top + 8f && b.y - b.radius <= boss.bottom - 8f
                ) {
                    boss.hp = max(0, boss.hp - 1)
                    boss.hitFlashTimer = 0.08f
                    engine.emitImpactSparks(b.x, b.y)
                    if (boss.hp <= 0) {
                        engine.onCyberBossDefeated()
                    }
                    return true
                }
            }
        }

        // Solid platform collision
        for (plat in solids) {
            if (b.x + b.radius >= plat.left && b.x - b.radius <= plat.right &&
                b.y + b.radius >= plat.top && b.y - b.radius <= plat.bottom
            ) {
                engine.emitImpactSparks(b.x, b.y)
                return true
            }
        }

        // Stage 16 tilting floor
        if (engine.currentStage == 16 && !engine.stage16TiltingFloor.collapsed) {
            val r = engine.stage16TiltingFloor.rect
            if (b.x + b.radius >= r.left && b.x - b.radius <= r.right &&
                b.y + b.radius >= r.top + engine.stage16TiltingFloor.yOffset &&
                b.y - b.radius <= r.bottom + engine.stage16TiltingFloor.yOffset
            ) {
                engine.emitImpactSparks(b.x, b.y)
                return true
            }
        }

        return false
    }

    fun updateTraps(engine: GameEngine, dt: Float) {
        if (engine.portalCooldown > 0f) {
            engine.portalCooldown = max(0f, engine.portalCooldown - dt)
        }

        when (engine.currentStage) {
            11 -> updateStage11(engine, dt)
            12 -> updatePortals(engine, World2StagesData.Stage12.portalPairs)
            13 -> updateSprings(engine, World2StagesData.Stage13.springs)
            16 -> updateStage16(engine, dt)
            17 -> updateStage17(engine, dt)
            18 -> updateStage18(engine, dt)
            19 -> {
                updateSawList(engine.stage19Saws, dt)
                updateSprings(engine, listOf(World2StagesData.Stage19.spring))
                updatePortals(engine, listOf(World2StagesData.Stage19.portal))
            }
            20 -> updateStage20(engine, dt)
        }
    }

    private fun updateStage11(engine: GameEngine, dt: Float) {
        updateSawList(engine.stage11Saws, dt)
        val cs = engine.stage11CeilingSaw
        cs.angle += 420f * dt
        if (!cs.triggered &&
            engine.player.bottom > 440f &&
            engine.player.right >= World2StagesData.Stage11.CEILING_SAW_TRIGGER_X
        ) {
            cs.triggered = true
            cs.vy = 260f
            engine.playTrapSound()
        }
        if (cs.triggered && cs.y < World2StagesData.Stage11.CEILING_SAW_TARGET_Y) {
            cs.vy = min(1550f, cs.vy + 2650f * dt)
            cs.y = min(World2StagesData.Stage11.CEILING_SAW_TARGET_Y, cs.y + cs.vy * dt)
        }
    }

    private fun updateSawList(saws: List<SawbladeState>, dt: Float) {
        for (saw in saws) {
            saw.angle += 420f * dt
            saw.x += saw.vx * dt
            saw.y += saw.vy * dt
            if (saw.vx != 0f) {
                if (saw.x <= saw.minX) {
                    saw.x = saw.minX
                    saw.vx = kotlin.math.abs(saw.vx)
                } else if (saw.x >= saw.maxX) {
                    saw.x = saw.maxX
                    saw.vx = -kotlin.math.abs(saw.vx)
                }
            }
            if (saw.vy != 0f) {
                if (saw.y <= saw.minY) {
                    saw.y = saw.minY
                    saw.vy = kotlin.math.abs(saw.vy)
                } else if (saw.y >= saw.maxY) {
                    saw.y = saw.maxY
                    saw.vy = -kotlin.math.abs(saw.vy)
                }
            }
        }
    }

    private fun updatePortals(engine: GameEngine, pairs: List<World2StagesData.PortalPairSpec>) {
        if (engine.portalCooldown > 0f) return
        val p = engine.player
        for (pair in pairs) {
            val entry = pair.entryRect
            if (rectsOverlap(p.left, p.top, p.right, p.bottom, entry.left, entry.top, entry.right, entry.bottom)) {
                val exit = pair.exitRect
                p.x = exit.left + (exit.width - p.width) * 0.5f
                p.y = exit.top + (exit.height - p.height) * 0.5f
                p.vy = if (pair.isTrollDrop) 40f else -80f
                p.isGrounded = false
                p.jumpsRemaining = 2
                engine.portalCooldown = 0.45f
                engine.emitImpactSparks(p.centerX, p.centerY)
                engine.playTrapSound()
                break
            }
        }
    }

    private fun updateSprings(engine: GameEngine, springs: List<World2StagesData.SpringSpec>) {
        val p = engine.player
        for (spring in springs) {
            val r = spring.rect
            if (p.vy >= -40f &&
                rectsOverlap(p.left, p.top, p.right, p.bottom + 4f, r.left, r.top - 4f, r.right, r.bottom)
            ) {
                p.y = r.top - p.height - 2f
                p.vy = spring.launchVy
                p.isGrounded = false
                p.jumpsRemaining = 1
                engine.emitImpactSparks(p.centerX, r.top)
                engine.playSpringSound()
                break
            }
        }
    }

    private fun updateStage16(engine: GameEngine, dt: Float) {
        val period = 2.4f
        for (piston in engine.stage16Pistons) {
            val spec = piston.spec
            val t = (engine.worldTime + spec.phaseOffset) % period
            when {
                t < 1.35f -> {
                    piston.leftArmRight = spec.leftStartX
                    piston.rightArmLeft = spec.rightStartX
                    piston.isClosing = false
                }
                t < 1.65f -> {
                    val f = (t - 1.35f) / 0.30f
                    piston.leftArmRight = spec.leftStartX + (spec.leftEndX - spec.leftStartX) * f
                    piston.rightArmLeft = spec.rightStartX + (spec.rightEndX - spec.rightStartX) * f
                    piston.isClosing = true
                }
                t < 2.05f -> {
                    piston.leftArmRight = spec.leftEndX
                    piston.rightArmLeft = spec.rightEndX
                    piston.isClosing = true
                }
                else -> {
                    val f = (t - 2.05f) / 0.35f
                    piston.leftArmRight = spec.leftEndX + (spec.leftStartX - spec.leftEndX) * f
                    piston.rightArmLeft = spec.rightEndX + (spec.rightStartX - spec.rightEndX) * f
                    piston.isClosing = false
                }
            }
        }

        val floor = engine.stage16TiltingFloor
        if (floor.steppedOn && !floor.collapsed) {
            floor.timer += dt
            floor.tiltDegrees = (floor.timer / World2StagesData.Stage16.TILT_COLLAPSE_DELAY) * 18f
            if (floor.timer >= World2StagesData.Stage16.TILT_COLLAPSE_DELAY) {
                floor.collapsed = true
                floor.respawnTimer = World2StagesData.Stage16.TILT_RESPAWN_DELAY
                engine.playTrapSound()
            }
        } else if (floor.collapsed) {
            floor.yOffset = min(240f, floor.yOffset + 900f * dt)
            floor.respawnTimer -= dt
            if (floor.respawnTimer <= 0f) {
                floor.collapsed = false
                floor.steppedOn = false
                floor.timer = 0f
                floor.yOffset = 0f
                floor.tiltDegrees = 0f
            }
        }
    }

    private fun updateStage17(engine: GameEngine, dt: Float) {
        for (h in engine.stage17Holders) {
            if (h.mineDropping && h.mineY < Stage1Data.WORLD_HEIGHT + 80f) {
                h.mineVy = min(900f, h.mineVy + 1400f * dt)
                h.mineY += h.mineVy * dt
            }
        }
    }

    private fun updateStage18(engine: GameEngine, dt: Float) {
        val target = if (engine.stage18FloorShifted) World2StagesData.Stage18.SHIFT_AMOUNT_Y else 0f
        if (engine.stage18ShiftOffset > target) {
            engine.stage18ShiftOffset = max(target, engine.stage18ShiftOffset - 480f * dt)
        }
    }

    private fun updateStage20(engine: GameEngine, dt: Float) {
        val boss = engine.cyberBoss
        if (boss.hitFlashTimer > 0f) {
            boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        }

        // Update homing electric orbs
        val p = engine.player
        val orbIt = engine.electricOrbs.iterator()
        while (orbIt.hasNext()) {
            val orb = orbIt.next()
            val dx = p.centerX - orb.x
            val dy = p.centerY - orb.y
            val dist = max(1f, hypot(dx, dy))
            val desiredVx = (dx / dist) * 185f
            val desiredVy = (dy / dist) * 185f
            orb.vx += (desiredVx - orb.vx) * min(1f, 2.2f * dt)
            orb.vy += (desiredVy - orb.vy) * min(1f, 2.2f * dt)
            orb.x += orb.vx * dt
            orb.y += orb.vy * dt
            if (orb.x < -50f || orb.x > Stage1Data.WORLD_WIDTH + 50f ||
                orb.y < -50f || orb.y > Stage1Data.WORLD_HEIGHT + 50f
            ) {
                orbIt.remove()
            }
        }

        if (boss.isDefeated) return

        // Bobbing motion
        boss.y = World2StagesData.Stage20.CORE_Y + sin(engine.worldTime * 2.1f) * 52f

        val isRage = boss.hp <= (boss.maxHp * 0.30f).toInt()

        // Rotating laser beams
        boss.beamAngle += (if (isRage) 1.35f else 0.90f) * dt
        boss.beamPhaseTimer = (boss.beamPhaseTimer + dt) % 3.4f
        boss.beamsWarning = boss.beamPhaseTimer in 1.25f..1.85f
        boss.beamsActive = boss.beamPhaseTimer >= 1.85f

        // Periodic homing electric orb spawns
        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            boss.attackTimer = if (isRage) 2.1f else 2.7f
            if (engine.electricOrbs.size < 4) {
                engine.electricOrbs.add(
                    ElectricOrbProjectile(
                        x = boss.centerX - 60f,
                        y = boss.centerY,
                        vx = -180f,
                        vy = if (boss.attackIndex % 2 == 0) -90f else 90f
                    )
                )
                boss.attackIndex += 1
                engine.playTrapSound()
            }
        }

        // Final 30% HP Rage Phase: periodically flip gravity!
        if (isRage) {
            boss.gravityFlipTimer += dt
            if (!boss.gravityFlipped && boss.gravityFlipTimer >= 3.2f) {
                boss.gravityFlipped = true
                boss.gravityFlipTimer = 0f
                engine.playTrapSound()
            } else if (boss.gravityFlipped && boss.gravityFlipTimer >= 3.0f) {
                boss.gravityFlipped = false
                boss.gravityFlipTimer = 0f
            }
        } else {
            boss.gravityFlipped = false
        }
    }

    fun checkHazardsAndExit(engine: GameEngine) {
        val p = engine.player
        val pLeft = p.left + 4f
        val pRight = p.right - 4f
        val pTop = p.top + 3f
        val pBottom = p.bottom - 2f

        if ((!ChamberLogic.checkVerticalScreenWrap(engine) && p.top > Stage1Data.WORLD_HEIGHT + 16f) || p.bottom < -60f) {
            engine.triggerDeath()
            return
        }

        if (ChamberLogic.checkChamberHazards(engine)) return

        when (engine.currentStage) {
            11 -> {
                for (saw in engine.stage11Saws) {
                    if (circleRectOverlap(saw.x, saw.y, saw.radius - 4f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val cs = engine.stage11CeilingSaw
                if (circleRectOverlap(cs.x, cs.y, cs.radius - 4f, pLeft, pTop, pRight, pBottom)) {
                    engine.triggerDeath()
                    return
                }
                checkDoor(engine, World2StagesData.Stage11.exitDoor, 12, "STAGE 11 CLEARED!  WELCOME TO STAGE 12")
            }

            12 -> {
                val ts = World2StagesData.Stage12.trollSpikes
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, ts.left + 5f, ts.baseY - ts.spikeHeight + 6f, ts.right - 5f, ts.baseY)) {
                    engine.triggerDeath()
                    return
                }
                checkDoor(engine, World2StagesData.Stage12.exitDoor, 13, "STAGE 12 CLEARED!  WELCOME TO STAGE 13")
            }

            13 -> {
                val cs = World2StagesData.Stage13.ceilingSpikes
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, cs.left + 5f, cs.baseY, cs.right - 5f, cs.baseY + cs.spikeHeight - 6f)) {
                    engine.triggerDeath()
                    return
                }
                val ps = World2StagesData.Stage13.pitSpikes
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, ps.left + 5f, ps.baseY - ps.spikeHeight + 6f, ps.right - 5f, ps.baseY)) {
                    engine.triggerDeath()
                    return
                }
                checkDoor(engine, World2StagesData.Stage13.exitDoor, 14, "STAGE 13 CLEARED!  WELCOME TO STAGE 14")
            }

            14 -> {
                for (strip in World2StagesData.Stage14.spikes) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY - strip.spikeHeight + 6f, strip.right - 5f, strip.baseY)) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage14.exitDoor, 15, "STAGE 14 CLEARED!  WELCOME TO STAGE 15")
            }

            15 -> {
                for (strip in World2StagesData.Stage15.spikes) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY - strip.spikeHeight + 6f, strip.right - 5f, strip.baseY)) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage15.exitDoor, 16, "STAGE 15 CLEARED!  WELCOME TO STAGE 16")
            }

            16 -> {
                for (piston in engine.stage16Pistons) {
                    val spec = piston.spec
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, spec.leftStartX - 30f, spec.top + 4f, piston.leftArmRight, spec.bottom - 4f) ||
                        rectsOverlap(pLeft, pTop, pRight, pBottom, piston.rightArmLeft, spec.top + 4f, spec.rightStartX + 30f, spec.bottom - 4f)
                    ) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage16.exitDoor, 17, "STAGE 16 CLEARED!  WELCOME TO STAGE 17")
            }

            17 -> {
                for (h in engine.stage17Holders) {
                    if (circleRectOverlap(h.mineX, h.mineY, h.mineRadius - 4f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                for (m in World2StagesData.Stage17.ceilingMines) {
                    val cx = (m.left + m.right) * 0.5f
                    val cy = (m.top + m.bottom) * 0.5f
                    if (circleRectOverlap(cx, cy, m.width * 0.45f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage17.exitDoor, 18, "STAGE 17 CLEARED!  WELCOME TO STAGE 18")
            }

            18 -> {
                for (strip in World2StagesData.Stage18.pitSpikes) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY - strip.spikeHeight + 6f, strip.right - 5f, strip.baseY)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val baseDoor = World2StagesData.Stage18.baseExitDoor
                val shiftedDoor = Stage1Data.PlatformRect(
                    baseDoor.left,
                    baseDoor.top + engine.stage18ShiftOffset,
                    baseDoor.right,
                    baseDoor.bottom + engine.stage18ShiftOffset
                )
                checkDoor(engine, shiftedDoor, 19, "STAGE 18 CLEARED!  WELCOME TO STAGE 19")
            }

            19 -> {
                for (saw in engine.stage19Saws) {
                    if (circleRectOverlap(saw.x, saw.y, saw.radius - 4f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage19.exitDoor, 20, "STAGE 19 CLEARED!  BOSS: CYBER CORE")
            }

            20 -> {
                for (orb in engine.electricOrbs) {
                    if (circleRectOverlap(orb.x, orb.y, orb.radius - 2f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }

                val boss = engine.cyberBoss
                if (!boss.isDefeated) {
                    if (circleRectOverlap(boss.centerX, boss.centerY, boss.size * 0.44f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                    if (boss.beamsActive) {
                        val len = 760f
                        val dx = cos(boss.beamAngle) * len
                        val dy = sin(boss.beamAngle) * len
                        if (lineHitsRect(boss.centerX - dx, boss.centerY - dy, boss.centerX + dx, boss.centerY + dy, pLeft, pTop, pRight, pBottom, 7f)) {
                            engine.triggerDeath()
                            return
                        }
                    }
                } else {
                    val door = World2StagesData.Stage20.victoryExitDoor
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                        engine.triggerStageClear()
                    }
                }
            }
        }
    }

    private fun checkDoor(engine: GameEngine, door: Stage1Data.PlatformRect, nextStage: Int, banner: String) {
        val p = engine.player
        if (rectsOverlap(p.left + 4f, p.top + 3f, p.right - 4f, p.bottom - 2f, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
            engine.advanceToNextStage(nextStage, banner)
        }
    }

    private fun circleRectOverlap(cx: Float, cy: Float, radius: Float, l: Float, t: Float, r: Float, b: Float): Boolean {
        val nearestX = cx.coerceIn(l, r)
        val nearestY = cy.coerceIn(t, b)
        val dx = cx - nearestX
        val dy = cy - nearestY
        return dx * dx + dy * dy <= radius * radius
    }

    private fun lineHitsRect(
        x1: Float, y1: Float, x2: Float, y2: Float,
        l: Float, t: Float, r: Float, b: Float,
        halfThickness: Float
    ): Boolean {
        // Sample points along the rotating laser beam segment for fast, deterministic AABB check
        val steps = 36
        for (i in 0..steps) {
            val f = i / steps.toFloat()
            val px = x1 + (x2 - x1) * f
            val py = y1 + (y2 - y1) * f
            if (px + halfThickness >= l && px - halfThickness <= r &&
                py + halfThickness >= t && py - halfThickness <= b
            ) {
                return true
            }
        }
        return false
    }

    private fun rectsOverlap(
        l1: Float, t1: Float, r1: Float, b1: Float,
        l2: Float, t2: Float, r2: Float, b2: Float
    ): Boolean {
        return l1 < r2 && r1 > l2 && t1 < b2 && b1 > t2
    }
}
