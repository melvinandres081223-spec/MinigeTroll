package com.melvin.minigetroll.game

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Trap updates, touch Save Box activations, no-shoot Cyber Core boss AI,
 * and hazard/exit checks for Stages 11 through 20.
 */
internal object World2StageLogic {

    fun updateTraps(engine: GameEngine, dt: Float) {
        if (engine.portalCooldown > 0f) {
            engine.portalCooldown = max(0f, engine.portalCooldown - dt)
        }

        // Touch-activated real Save Box across Stages 11..19 (no shoot button)
        if (engine.currentStage in 11..19 && !engine.saveBox.isSaved) {
            val p = engine.player
            val sb = engine.saveBox
            if (SpikeHitbox.rectsOverlap(p.left, p.top, p.right, p.bottom, sb.left, sb.top, sb.right, sb.bottom)) {
                engine.activateSaveBox()
                if (engine.currentStage == 19 && !engine.stage18FloorShifted) {
                    engine.triggerStage18FloorShift()
                }
            }
        }

        when (engine.currentStage) {
            11 -> updateStage11(engine, dt)
            12 -> updateStage12(engine, dt)
            13 -> updateStage13(engine, dt)
            14 -> updateStage14(engine, dt)
            17 -> updateStage17(engine, dt)
            18 -> updateStage18(engine, dt)
            19 -> updateStage19(engine, dt)
            20 -> updateStage20(engine, dt)
        }
    }

    private fun updateStage11(engine: GameEngine, dt: Float) {
        val p = engine.player
        val fs = engine.fakeSaveBox
        if (!fs.triggered &&
            SpikeHitbox.rectsOverlap(p.left, p.top, p.right, p.bottom, fs.left, fs.top, fs.right, fs.bottom)
        ) {
            fs.triggered = true
            fs.flashTimer = 0.65f
            engine.ambushGallon.active = true
            engine.ambushGallon.x = Stage3Data.AMBUSH_GALLON_START_X
            engine.ambushGallon.y = Stage3Data.AMBUSH_GALLON_Y
            engine.playTrapSound()
        }
        if (engine.ambushGallon.active) {
            engine.ambushGallon.x += engine.ambushGallon.vx * dt
            if (engine.ambushGallon.right < -40f) {
                engine.ambushGallon.active = false
            }
        }
    }

    private fun updateStage12(engine: GameEngine, dt: Float) {
        val p = engine.player
        val ms = engine.movingSpikes
        ms.x += ms.vx * dt
        if (ms.x <= ms.minX) {
            ms.x = ms.minX
            ms.vx = Stage2Data.MOVING_SPIKES_SPEED
        } else if (ms.x >= ms.maxX) {
            ms.x = ms.maxX
            ms.vx = -Stage2Data.MOVING_SPIKES_SPEED
        }

        val sb = engine.slammingBlock
        when (sb.slamPhase) {
            SlamPhase.IDLE -> {
                if (p.right > Stage2Data.SLAM_BLOCK_TRIGGER_LEFT &&
                    p.left < Stage2Data.SLAM_BLOCK_TRIGGER_RIGHT &&
                    p.bottom in 270f..(Stage2Data.SLAM_BLOCK_FLOOR_Y + 8f)
                ) {
                    sb.slamPhase = SlamPhase.SLAMMING
                    sb.vy = 360f
                    engine.playTrapSound()
                }
            }
            SlamPhase.SLAMMING -> {
                sb.vy = min(1700f, sb.vy + 2800f * dt)
                sb.y += sb.vy * dt
                if (sb.y >= sb.maxY) {
                    sb.y = sb.maxY
                    sb.vy = 0f
                    sb.slamPhase = SlamPhase.PAUSED
                    sb.pauseTimer = 0.35f
                    engine.triggerLightShake(0.12f)
                    engine.emitImpactSparks(sb.left + sb.width * 0.5f, Stage2Data.SLAM_BLOCK_FLOOR_Y)
                }
            }
            SlamPhase.PAUSED -> {
                sb.pauseTimer -= dt
                if (sb.pauseTimer <= 0f) {
                    sb.slamPhase = SlamPhase.RISING
                    sb.vy = -120f
                }
            }
            SlamPhase.RISING -> {
                sb.y += sb.vy * dt
                if (sb.y <= sb.restY) {
                    sb.y = sb.restY
                    sb.vy = 0f
                    sb.slamPhase = SlamPhase.IDLE
                }
            }
        }

        val md = engine.movingDoor
        if (!md.triggered && p.right >= md.left - Stage2Data.DOOR_TRIGGER_DISTANCE) {
            md.triggered = true
            md.pitCoverVy = 180f
            engine.playTrapSound()
        }
        if (md.triggered) {
            if (md.left < Stage2Data.DOOR_TARGET_LEFT) {
                md.left = min(Stage2Data.DOOR_TARGET_LEFT, md.left + 740f * dt)
            }
            if (md.top > Stage2Data.DOOR_TARGET_TOP) {
                md.top = max(Stage2Data.DOOR_TARGET_TOP, md.top - 110f * dt)
            }
            if (md.pitCoverVisible) {
                md.pitCoverVy = min(1400f, md.pitCoverVy + 2400f * dt)
                md.pitCoverTop += md.pitCoverVy * dt
                md.pitCoverBottom += md.pitCoverVy * dt
            }
        }
    }

    private fun updateStage13(engine: GameEngine, dt: Float) {
        val s5 = World1StagesData.Stage5
        if (!engine.stage5CeilingSpikeTriggered &&
            engine.player.bottom > 480f &&
            engine.player.left <= s5.CEILING_SPIKES_TRIGGER_X
        ) {
            engine.stage5CeilingSpikeTriggered = true
            engine.playTrapSound()
        }
        if (engine.stage5CeilingSpikeTriggered && engine.stage5CeilingSpikeY < s5.CEILING_SPIKES_TARGET_Y) {
            engine.stage5CeilingSpikeY = min(
                s5.CEILING_SPIKES_TARGET_Y,
                engine.stage5CeilingSpikeY + 950f * dt
            )
        }
    }

    private fun updateStage14(engine: GameEngine, dt: Float) {
        if (engine.stage6FakeExitTriggered && engine.stage6FakeExitDropY < 260f) {
            engine.stage6FakeExitDropVy = min(1400f, engine.stage6FakeExitDropVy + 2400f * dt)
            engine.stage6FakeExitDropY += engine.stage6FakeExitDropVy * dt
        }
    }

    private fun updateStage17(engine: GameEngine, dt: Float) {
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

    private fun updateStage18(engine: GameEngine, dt: Float) {
        for (h in engine.stage17Holders) {
            if (h.steppedOn && !h.blockDestroyed) {
                h.shatterTimer += dt
                if (h.shatterTimer >= 0.25f) {
                    h.blockDestroyed = true
                    h.mineDropping = true
                    h.mineVy = 90f
                    val r = h.blockRect
                    engine.emitImpactSparks((r.left + r.right) * 0.5f, (r.top + r.bottom) * 0.5f)
                    engine.playTrapSound()
                }
            }
            if (h.mineDropping && h.mineY < Stage1Data.WORLD_HEIGHT + 80f) {
                h.mineVy = min(900f, h.mineVy + 1400f * dt)
                h.mineY += h.mineVy * dt
            }
        }
    }

    private fun updateStage19(engine: GameEngine, dt: Float) {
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
        if (boss.overloadCooldown > 0f) {
            boss.overloadCooldown = max(0f, boss.overloadCooldown - dt)
        }

        // Update homing electric orbs with 6.5s TTL
        val p = engine.player
        val orbIt = engine.electricOrbs.iterator()
        while (orbIt.hasNext()) {
            val orb = orbIt.next()
            orb.life -= dt
            if (orb.life <= 0f) {
                orbIt.remove()
                continue
            }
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

        // Alternating upper-catwalk Overload Switches
        val switches = World2StagesData.Stage20.overloadSwitches
        val activeSwitch = switches[boss.overloadSwitchIdx % switches.size]
        if (boss.overloadCooldown <= 0f &&
            SpikeHitbox.rectsOverlap(
                p.left, p.top, p.right, p.bottom,
                activeSwitch.left, activeSwitch.top, activeSwitch.right, activeSwitch.bottom
            )
        ) {
            boss.hp = max(0, boss.hp - 1)
            boss.hitFlashTimer = 0.14f
            boss.overloadSwitchIdx = (boss.overloadSwitchIdx + 1) % switches.size
            boss.overloadCooldown = 0.65f
            engine.emitImpactSparks((activeSwitch.left + activeSwitch.right) * 0.5f, activeSwitch.top)
            engine.emitImpactSparks(boss.centerX, boss.centerY)
            engine.playSwitchUnlockSound()
            engine.triggerLightShake(0.14f)
            if (boss.hp <= 0) {
                engine.onCyberBossDefeated()
                return
            }
        }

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
                val cs = Stage3Data.ceilingSpikes
                if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, cs.left, cs.baseY, cs.count, cs.spikeWidth, cs.spikeHeight, SpikeDir.DOWN)) {
                    engine.triggerDeath()
                    return
                }
                if (engine.ambushGallon.active &&
                    SpikeHitbox.rectsOverlap(
                        pLeft, pTop, pRight, pBottom,
                        engine.ambushGallon.left + 5f, engine.ambushGallon.top + 6f,
                        engine.ambushGallon.right - 5f, engine.ambushGallon.bottom - 4f
                    )
                ) {
                    engine.triggerDeath()
                    return
                }
                checkDoor(engine, Stage3Data.exitDoor, 12, "STAGE 11 CLEARED!  WELCOME TO STAGE 12")
            }

            12 -> {
                val ms = engine.movingSpikes
                if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, ms.x, ms.baseY, ms.count, ms.spikeWidth, ms.spikeHeight, SpikeDir.UP)) {
                    engine.triggerDeath()
                    return
                }
                val sb = engine.slammingBlock
                if (sb.slamPhase == SlamPhase.SLAMMING &&
                    SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, sb.left + 4f, sb.top + 4f, sb.right - 4f, sb.bottom - 2f)
                ) {
                    engine.triggerDeath()
                    return
                }
                if (engine.movingDoor.triggered) {
                    val pit = Stage2Data.hiddenPitSpikes
                    if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, pit.left, pit.baseY, pit.count, pit.spikeWidth, pit.spikeHeight, SpikeDir.UP)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val md = engine.movingDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, md.left + 8f, md.top + 8f, md.right - 8f, md.bottom)) {
                    engine.advanceToNextStage(13, "STAGE 12 CLEARED!  WELCOME TO STAGE 13")
                }
            }

            13 -> {
                val s5 = World1StagesData.Stage5
                val cs = s5.conveyorSpikes
                if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, cs.left, cs.baseY, cs.count, cs.spikeWidth, cs.spikeHeight, SpikeDir.UP)) {
                    engine.triggerDeath()
                    return
                }
                val drop = s5.droppingCeilingSpikes
                if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, drop.left, engine.stage5CeilingSpikeY, drop.count, drop.spikeWidth, drop.spikeHeight, SpikeDir.DOWN)) {
                    engine.triggerDeath()
                    return
                }
                checkDoor(engine, s5.exitDoor, 14, "STAGE 13 CLEARED!  WELCOME TO STAGE 14")
            }

            14 -> {
                val s6 = World1StagesData.Stage6
                for (strip in s6.pitSpikes) {
                    if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight, SpikeDir.UP)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val fPit = s6.fakeExitPitSpikes
                if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, fPit.left, fPit.baseY, fPit.count, fPit.spikeWidth, fPit.spikeHeight, SpikeDir.UP)) {
                    engine.triggerDeath()
                    return
                }
                if (!engine.stage6FakeExitTriggered) {
                    val fd = s6.fakeExitDoor
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, fd.left + 6f, fd.top + 6f, fd.right - 6f, fd.bottom)) {
                        engine.stage6FakeExitTriggered = true
                        engine.stage6FakeExitDropVy = 160f
                        engine.playTrapSound()
                    }
                }
                checkDoor(engine, s6.realExitDoor, 15, "STAGE 14 CLEARED!  WELCOME TO STAGE 15")
            }

            15 -> {
                for (strip in World2StagesData.Stage14.spikes) {
                    if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight, SpikeDir.UP)) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage14.exitDoor, 16, "STAGE 15 CLEARED!  WELCOME TO STAGE 16")
            }

            16 -> {
                for (strip in World2StagesData.Stage15.spikes) {
                    if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight, SpikeDir.UP)) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage15.exitDoor, 17, "STAGE 16 CLEARED!  WELCOME TO STAGE 17")
            }

            17 -> {
                for (piston in engine.stage16Pistons) {
                    val spec = piston.spec
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, spec.leftStartX - 30f, spec.top + 4f, piston.leftArmRight, spec.bottom - 4f) ||
                        SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, piston.rightArmLeft, spec.top + 4f, spec.rightStartX + 30f, spec.bottom - 4f)
                    ) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage16.exitDoor, 18, "STAGE 17 CLEARED!  WELCOME TO STAGE 18")
            }

            18 -> {
                for (h in engine.stage17Holders) {
                    if (SpikeHitbox.circleRectOverlap(h.mineX, h.mineY, h.mineRadius - 4f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                for (m in World2StagesData.Stage17.ceilingMines) {
                    val cx = (m.left + m.right) * 0.5f
                    val cy = (m.top + m.bottom) * 0.5f
                    if (SpikeHitbox.circleRectOverlap(cx, cy, m.width * 0.45f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                checkDoor(engine, World2StagesData.Stage17.exitDoor, 19, "STAGE 18 CLEARED!  WELCOME TO STAGE 19")
            }

            19 -> {
                for (strip in World2StagesData.Stage18.pitSpikes) {
                    if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight, SpikeDir.UP)) {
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
                checkDoor(engine, shiftedDoor, 20, "STAGE 19 CLEARED!  BOSS: CYBER CORE")
            }

            20 -> {
                for (orb in engine.electricOrbs) {
                    if (SpikeHitbox.circleRectOverlap(orb.x, orb.y, orb.radius - 2f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }

                val boss = engine.cyberBoss
                if (!boss.isDefeated) {
                    // Core stomp check (no-shoot damage option)
                    val coreStompHit = p.stompGraceTimer <= 0f && p.vy >= 0f &&
                        SpikeHitbox.rectsOverlap(
                            p.left, p.top, p.right, p.bottom,
                            boss.centerX - 65f, boss.top - 12f, boss.centerX + 65f, boss.top + 52f
                        )
                    if (coreStompHit) {
                        boss.hp = max(0, boss.hp - 1)
                        boss.hitFlashTimer = 0.14f
                        p.y = boss.top - p.height - 8f
                        p.vy = -640f
                        p.isGrounded = false
                        p.jumpsRemaining = 2
                        p.stompGraceTimer = 0.50f
                        engine.emitImpactSparks(p.centerX, boss.top)
                        engine.playSpringSound()
                        engine.triggerLightShake(0.12f)
                        if (boss.hp <= 0) {
                            engine.onCyberBossDefeated()
                        }
                        return
                    }

                    if (p.stompGraceTimer <= 0f &&
                        SpikeHitbox.circleRectOverlap(boss.centerX, boss.centerY, boss.size * 0.44f, pLeft, pTop, pRight, pBottom)
                    ) {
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
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                        engine.triggerStageClear()
                    }
                }
            }
        }
    }

    private fun checkDoor(engine: GameEngine, door: Stage1Data.PlatformRect, nextStage: Int, banner: String) {
        val p = engine.player
        if (SpikeHitbox.rectsOverlap(p.left + 4f, p.top + 3f, p.right - 4f, p.bottom - 2f, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
            engine.advanceToNextStage(nextStage, banner)
        }
    }

    private fun lineHitsRect(
        x1: Float, y1: Float, x2: Float, y2: Float,
        l: Float, t: Float, r: Float, b: Float,
        halfThickness: Float
    ): Boolean {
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
}
