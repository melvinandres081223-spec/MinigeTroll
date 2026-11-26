package com.melvin.minigetroll.game

import kotlin.math.max
import kotlin.math.min

/**
 * Trap updates, boss AI, bullet interactions, and hazard/exit checks for World 1 Stages 4 through 10.
 */
internal object World1StageLogic {

    fun updateBulletsForStages4To10(
        engine: GameEngine,
        b: Bullet,
        solids: List<Stage1Data.PlatformRect>
    ): Boolean {
        // Real Save Box (Stages 4..9)
        if (engine.currentStage in 4..9 &&
            b.x + b.radius >= engine.saveBox.left && b.x - b.radius <= engine.saveBox.right &&
            b.y + b.radius >= engine.saveBox.top && b.y - b.radius <= engine.saveBox.bottom
        ) {
            engine.activateSaveBox()
            return true
        }

        // Stage 4 decoy "SAVE?" box explodes into spikes when shot
        if (engine.currentStage == 4 &&
            b.x + b.radius >= engine.fakeSaveBox.left && b.x - b.radius <= engine.fakeSaveBox.right &&
            b.y + b.radius >= engine.fakeSaveBox.top && b.y - b.radius <= engine.fakeSaveBox.bottom
        ) {
            engine.triggerStage4FakeSaveExplosion()
            engine.emitImpactSparks(b.x, b.y)
            return true
        }

        // Stage 10 Gallon King Boss hit
        if (engine.currentStage == 10 && !engine.boss.isDefeated) {
            val boss = engine.boss
            if (b.x + b.radius >= boss.left + 6f && b.x - b.radius <= boss.right - 6f &&
                b.y + b.radius >= boss.top + 8f && b.y - b.radius <= boss.bottom
            ) {
                boss.hp = max(0, boss.hp - 1)
                boss.hitFlashTimer = 0.09f
                engine.emitImpactSparks(b.x, b.y)
                if (boss.hp <= 0) {
                    engine.onBossDefeated()
                }
                return true
            }
        }

        // Check solid platforms
        for (plat in solids) {
            if (b.x + b.radius >= plat.left && b.x - b.radius <= plat.right &&
                b.y + b.radius >= plat.top && b.y - b.radius <= plat.bottom
            ) {
                engine.emitImpactSparks(b.x, b.y)
                return true
            }
        }

        // Check stage-specific extra solid/gallon collisions
        when (engine.currentStage) {
            4 -> {
                if (!engine.stage4Bridge.gone) {
                    val r = engine.stage4Bridge.rect
                    if (b.x + b.radius >= r.left && b.x - b.radius <= r.right &&
                        b.y + b.radius >= r.top && b.y - b.radius <= r.bottom
                    ) {
                        engine.emitImpactSparks(b.x, b.y)
                        return true
                    }
                }
            }
            8 -> {
                for (c in engine.stage8Crumbles) {
                    if (!c.gone) {
                        val r = c.rect
                        if (b.x + b.radius >= r.left && b.x - b.radius <= r.right &&
                            b.y + b.radius >= r.top && b.y - b.radius <= r.bottom
                        ) {
                            engine.emitImpactSparks(b.x, b.y)
                            return true
                        }
                    }
                }
            }
            10 -> {
                for (f in engine.stage10Floors) {
                    if (f.isSolid) {
                        if (b.x + b.radius >= f.rect.left && b.x - b.radius <= f.rect.right &&
                            b.y + b.radius >= f.currentTop && b.y - b.radius <= f.currentBottom
                        ) {
                            engine.emitImpactSparks(b.x, b.y)
                            return true
                        }
                    }
                }
            }
        }

        return false
    }

    fun updateTraps(engine: GameEngine, dt: Float) {
        when (engine.currentStage) {
            4 -> updateStage4(engine, dt)
            5 -> updateStage5(engine, dt)
            6 -> updateStage6(engine, dt)
            8 -> updateStage8(engine, dt)
            9 -> updateStage9(engine, dt)
            10 -> updateStage10(engine, dt)
        }
    }

    private fun updateStage4(engine: GameEngine, dt: Float) {
        // Periodic fast horizontal 5GAL water gallons at alternating jump heights
        engine.stage4GallonTimer -= dt
        if (engine.stage4GallonTimer <= 0f) {
            engine.stage4GallonTimer = 1.35f
            val yPos = if (engine.stage4GallonHighNext) {
                World1StagesData.Stage4.GALLON_HIGH_Y
            } else {
                World1StagesData.Stage4.GALLON_LOW_Y
            }
            engine.stage4GallonHighNext = !engine.stage4GallonHighNext
            engine.dynamicGallons.add(
                DynamicGallon(
                    x = Stage1Data.WORLD_WIDTH + 10f,
                    y = yPos,
                    vx = World1StagesData.Stage4.GALLON_SPEED_X,
                    vy = 0f
                )
            )
            engine.playTrapSound()
        }
        updateDynamicGallons(engine, dt, floorY = null)

        // Disappearing bridge countdown & respawn
        val bridge = engine.stage4Bridge
        if (bridge.steppedOn && !bridge.gone) {
            bridge.timer += dt
            if (bridge.timer >= 0.28f) {
                bridge.gone = true
                bridge.timer = 0f
                engine.playTrapSound()
            }
        } else if (bridge.gone) {
            bridge.timer += dt
            if (bridge.timer >= 2.5f) {
                bridge.gone = false
                bridge.steppedOn = false
                bridge.timer = 0f
            }
        }
    }

    private fun updateStage5(engine: GameEngine, dt: Float) {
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

    private fun updateStage6(engine: GameEngine, dt: Float) {
        if (engine.stage6FakeExitTriggered && engine.stage6FakeExitDropY < 260f) {
            engine.stage6FakeExitDropVy = min(1400f, engine.stage6FakeExitDropVy + 2400f * dt)
            engine.stage6FakeExitDropY += engine.stage6FakeExitDropVy * dt
        }
    }

    private fun updateStage8(engine: GameEngine, dt: Float) {
        // Crumbling tower platforms
        for (c in engine.stage8Crumbles) {
            if (c.steppedOn && !c.gone) {
                c.timer += dt
                if (c.timer >= World1StagesData.Stage8.CRUMBLE_DELAY) {
                    c.gone = true
                    c.respawnTimer = World1StagesData.Stage8.CRUMBLE_RESPAWN
                    engine.emitImpactSparks((c.rect.left + c.rect.right) * 0.5f, c.rect.top)
                    engine.playTrapSound()
                }
            } else if (c.gone) {
                c.respawnTimer -= dt
                if (c.respawnTimer <= 0f) {
                    c.gone = false
                    c.steppedOn = false
                    c.timer = 0f
                    c.respawnTimer = 0f
                }
            }
        }

        // Raining 5GAL water gallons from top
        engine.stage8RainTimer -= dt
        if (engine.stage8RainTimer <= 0f) {
            engine.stage8RainTimer = 0.92f
            val lanes = World1StagesData.Stage8.rainLanesX
            val laneX = lanes[engine.stage8RainLaneIdx % lanes.size]
            engine.stage8RainLaneIdx = (engine.stage8RainLaneIdx + 1) % lanes.size
            engine.dynamicGallons.add(
                DynamicGallon(
                    x = laneX - Stage1Data.GALLON_WIDTH * 0.5f,
                    y = -Stage1Data.GALLON_HEIGHT - 6f,
                    vx = 0f,
                    vy = 230f,
                    gravity = 150f
                )
            )
        }
        updateDynamicGallons(engine, dt, floorY = null)
    }

    private fun updateStage9(engine: GameEngine, dt: Float) {
        val period = 2.0f
        for (laser in engine.stage9Lasers) {
            laser.cycleTimer = (engine.worldTime + laser.spec.phaseOffset) % period
            laser.isWarning = laser.cycleTimer in 0.85f..1.20f
            laser.isActive = laser.cycleTimer >= 1.20f
        }

        val s9 = World1StagesData.Stage9
        if (!engine.stage9WallActive &&
            engine.player.bottom > 450f &&
            engine.player.right >= s9.WALL_TRIGGER_X
        ) {
            engine.stage9WallActive = true
            engine.stage9WallX = s9.WALL_START_X
            engine.playTrapSound()
        }
        if (engine.stage9WallActive) {
            engine.stage9WallX += s9.WALL_SPEED * dt
        }
    }

    private fun updateStage10(engine: GameEngine, dt: Float) {
        val boss = engine.boss
        if (boss.hitFlashTimer > 0f) {
            boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        }
        if (boss.slamOffsetY > 0f) {
            boss.slamOffsetY = max(0f, boss.slamOffsetY - 65f * dt)
        }

        // Update droppable floors
        for (floor in engine.stage10Floors) {
            when (floor.phase) {
                FloorDropPhase.SOLID -> Unit
                FloorDropPhase.WARNING -> {
                    floor.timer -= dt
                    if (floor.timer <= 0f) {
                        floor.phase = FloorDropPhase.DROPPED
                        floor.timer = 2.2f
                        engine.playTrapSound()
                    }
                }
                FloorDropPhase.DROPPED -> {
                    floor.yOffset = min(220f, floor.yOffset + 850f * dt)
                    floor.timer -= dt
                    if (floor.timer <= 0f) {
                        floor.phase = FloorDropPhase.SOLID
                        floor.timer = 0f
                        floor.yOffset = 0f
                    }
                }
            }
        }

        // Update projectiles
        updateDynamicGallons(engine, dt, floorY = World1StagesData.Stage10.leftSafeFloor.top)
        val swIt = engine.shockwaves.iterator()
        while (swIt.hasNext()) {
            val sw = swIt.next()
            sw.x += sw.vx * dt
            if (sw.right < -40f) {
                swIt.remove()
            }
        }

        if (boss.isDefeated) return

        // Boss AI attack cycle
        boss.attackTimer -= dt
        if (boss.attackTimer <= 0f) {
            val enraged = boss.hp <= boss.maxHp / 2
            boss.attackTimer = if (enraged) 1.85f else 2.30f
            val attacks = BossAttackType.entries
            val attack = attacks[boss.attackIndex % attacks.size]
            boss.attackIndex += 1
            executeBossAttack(engine, attack)
        }
    }

    private fun executeBossAttack(engine: GameEngine, attack: BossAttackType) {
        val boss = engine.boss
        when (attack) {
            BossAttackType.BOUNCING_GALLONS -> {
                engine.dynamicGallons.add(
                    DynamicGallon(
                        x = boss.left - 34f,
                        y = boss.top + 80f,
                        vx = -310f,
                        vy = -240f,
                        width = 34f,
                        height = 46f,
                        bouncesOnFloor = true,
                        gravity = 1100f
                    )
                )
                engine.dynamicGallons.add(
                    DynamicGallon(
                        x = boss.left - 10f,
                        y = boss.top + 40f,
                        vx = -220f,
                        vy = -360f,
                        width = 34f,
                        height = 46f,
                        bouncesOnFloor = true,
                        gravity = 1100f
                    )
                )
                engine.playTrapSound()
            }
            BossAttackType.FLOOR_SHOCKWAVE -> {
                boss.slamOffsetY = 14f
                engine.shockwaves.add(
                    ShockwaveProjectile(
                        x = boss.left - 36f,
                        y = World1StagesData.Stage10.bossPedestal.top - 32f,
                        vx = -420f
                    )
                )
                engine.triggerLightShake(0.10f)
                engine.playTrapSound()
            }
            BossAttackType.DROP_FLOOR -> {
                val floors = engine.stage10Floors
                val idx = engine.bossDropFloorIdx % floors.size
                engine.bossDropFloorIdx = (engine.bossDropFloorIdx + 1) % floors.size
                val target = floors[idx]
                if (target.phase == FloorDropPhase.SOLID) {
                    target.phase = FloorDropPhase.WARNING
                    target.timer = 0.85f
                    target.yOffset = 0f
                    engine.playTrapSound()
                }
            }
        }
    }

    private fun updateDynamicGallons(engine: GameEngine, dt: Float, floorY: Float?) {
        val it = engine.dynamicGallons.iterator()
        while (it.hasNext()) {
            val g = it.next()
            if (g.gravity != 0f) {
                g.vy = min(1100f, g.vy + g.gravity * dt)
            }
            g.x += g.vx * dt
            g.y += g.vy * dt

            if (g.bouncesOnFloor && floorY != null && g.bottom >= floorY) {
                // Only bounce if over solid floor or boss pedestal/safe floor; Stage 10 droppable floors can let it pass if dropped!
                val overSolid = engine.currentStage != 10 || isOverSolidStage10Floor(engine, (g.left + g.right) * 0.5f)
                if (overSolid && g.top < floorY) {
                    g.y = floorY - g.height
                    g.vy = -445f
                }
            }

            if (g.right < -80f || g.left > Stage1Data.WORLD_WIDTH + 100f || g.top > Stage1Data.WORLD_HEIGHT + 80f) {
                it.remove()
            }
        }
    }

    private fun isOverSolidStage10Floor(engine: GameEngine, cx: Float): Boolean {
        val s10 = World1StagesData.Stage10
        if (cx in s10.leftSafeFloor.left..s10.leftSafeFloor.right) return true
        if (cx in s10.bossPedestal.left..s10.bossPedestal.right) return true
        return engine.stage10Floors.any { it.isSolid && cx in it.rect.left..it.rect.right }
    }

    fun checkHazardsAndExit(engine: GameEngine) {
        val p = engine.player
        val pLeft = p.left + 4f
        val pRight = p.right - 4f
        val pTop = p.top + 3f
        val pBottom = p.bottom - 2f

        if (!ChamberLogic.checkVerticalScreenWrap(engine) && p.top > Stage1Data.WORLD_HEIGHT + 16f) {
            engine.triggerDeath()
            return
        }

        if (ChamberLogic.checkChamberHazards(engine)) return

        when (engine.currentStage) {
            4 -> {
                for (g in engine.dynamicGallons) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, g.left + 5f, g.top + 6f, g.right - 5f, g.bottom - 4f)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val fs = engine.fakeSaveBox
                if (!fs.triggered) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, fs.left + 3f, fs.top + 3f, fs.right - 3f, fs.bottom - 2f)) {
                        engine.triggerStage4FakeSaveExplosion()
                        engine.triggerDeath()
                        return
                    }
                } else {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, fs.left - 12f, fs.top - 10f, fs.right + 12f, fs.bottom + 4f)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val door = World1StagesData.Stage4.exitDoor
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(5, "STAGE 4 CLEARED!  WELCOME TO STAGE 5")
                }
            }

            5 -> {
                val cs = World1StagesData.Stage5.conveyorSpikes
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, cs.left + 5f, cs.baseY - cs.spikeHeight + 6f, cs.right - 5f, cs.baseY)) {
                    engine.triggerDeath()
                    return
                }
                val dropSpec = World1StagesData.Stage5.droppingCeilingSpikes
                val dropBaseY = engine.stage5CeilingSpikeY
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, dropSpec.left + 5f, dropBaseY, dropSpec.right - 5f, dropBaseY + dropSpec.spikeHeight - 6f)) {
                    engine.triggerDeath()
                    return
                }
                val door = World1StagesData.Stage5.exitDoor
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(6, "STAGE 5 CLEARED!  WELCOME TO STAGE 6")
                }
            }

            6 -> {
                val s6 = World1StagesData.Stage6
                for (strip in s6.pitSpikes) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY - strip.spikeHeight + 6f, strip.right - 5f, strip.baseY)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val fPit = s6.fakeExitPitSpikes
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, fPit.left + 5f, fPit.baseY - fPit.spikeHeight + 6f, fPit.right - 5f, fPit.baseY)) {
                    engine.triggerDeath()
                    return
                }
                if (!engine.stage6FakeExitTriggered) {
                    val fd = s6.fakeExitDoor
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, fd.left + 6f, fd.top + 6f, fd.right - 6f, fd.bottom)) {
                        engine.stage6FakeExitTriggered = true
                        engine.stage6FakeExitDropVy = 160f
                        engine.playTrapSound()
                    }
                }
                val realDoor = s6.realExitDoor
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, realDoor.left + 8f, realDoor.top + 8f, realDoor.right - 8f, realDoor.bottom)) {
                    engine.advanceToNextStage(7, "STAGE 6 CLEARED!  WELCOME TO STAGE 7")
                }
            }

            7 -> {
                val s7 = World1StagesData.Stage7
                for (strip in s7.floorSpikes) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY - strip.spikeHeight + 6f, strip.right - 5f, strip.baseY)) {
                        engine.triggerDeath()
                        return
                    }
                }
                for (strip in s7.ceilingSpikes) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY, strip.right - 5f, strip.baseY + strip.spikeHeight - 6f)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val door = s7.exitDoor
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(8, "STAGE 7 CLEARED!  WELCOME TO STAGE 8")
                }
            }

            8 -> {
                for (g in engine.dynamicGallons) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, g.left + 5f, g.top + 6f, g.right - 5f, g.bottom - 4f)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val door = World1StagesData.Stage8.exitDoor
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(9, "STAGE 8 CLEARED!  WELCOME TO STAGE 9")
                }
            }

            9 -> {
                val s9 = World1StagesData.Stage9
                for (laser in engine.stage9Lasers) {
                    if (laser.isActive && rectsOverlap(pLeft, pTop, pRight, pBottom, laser.spec.x - 9f, laser.spec.top, laser.spec.x + 9f, laser.spec.bottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                for (strip in s9.sprintSpikes) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY - strip.spikeHeight + 6f, strip.right - 5f, strip.baseY)) {
                        engine.triggerDeath()
                        return
                    }
                }
                if (engine.stage9WallActive && pLeft < engine.stage9WallX + s9.WALL_WIDTH - 4f) {
                    engine.triggerDeath()
                    return
                }
                val door = s9.exitDoor
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(10, "STAGE 9 CLEARED!  BOSS: GALLON KING")
                }
            }

            10 -> {
                for (g in engine.dynamicGallons) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, g.left + 4f, g.top + 5f, g.right - 4f, g.bottom - 3f)) {
                        engine.triggerDeath()
                        return
                    }
                }
                for (sw in engine.shockwaves) {
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, sw.left + 4f, sw.top + 4f, sw.right - 4f, sw.bottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                if (!engine.boss.isDefeated) {
                    val b = engine.boss
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, b.left + 12f, b.top + 14f, b.right - 8f, b.bottom)) {
                        engine.triggerDeath()
                        return
                    }
                } else {
                    val door = World1StagesData.Stage10.victoryExitDoor
                    if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                        engine.advanceToNextStage(11, "WORLD 1 CLEARED!  WELCOME TO STAGE 11")
                    }
                }
            }
        }
    }

    private fun rectsOverlap(
        l1: Float, t1: Float, r1: Float, b1: Float,
        l2: Float, t2: Float, r2: Float, b2: Float
    ): Boolean {
        return l1 < r2 && r1 > l2 && t1 < b2 && b1 > t2
    }
}
