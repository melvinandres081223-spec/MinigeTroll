package com.melvin.minigetroll.game

import kotlin.math.max
import kotlin.math.min

/**
 * Trap updates, no-shoot boss AI, and hazard/exit checks for Stages 9 and 10:
 * - Stage 9: U-Turn Chamber (Stage1Data fake green bridge, falling 5GAL gallon, popup/pit spikes, color switches)
 * - Stage 10: Gallon King Citadel (Boss defeated via Crown Stomp or rotating upper-catwalk Zap Switches)
 */
internal object World1StageLogic {

    fun updateTraps(engine: GameEngine, dt: Float) {
        when (engine.currentStage) {
            9 -> updateStage9(engine, dt)
            10 -> updateStage10(engine, dt)
        }
    }

    private fun updateStage9(engine: GameEngine, dt: Float) {
        val fakeFloor = engine.fakeFloor
        if (fakeFloor.triggered) {
            fakeFloor.triggerTimer += dt
            fakeFloor.vy = min(1300f, fakeFloor.vy + 2200f * dt)
            fakeFloor.top += fakeFloor.vy * dt
            fakeFloor.bottom += fakeFloor.vy * dt
            fakeFloor.shakeOffset = if (fakeFloor.triggerTimer < 0.15f) {
                (kotlin.math.sin(engine.worldTime * 90f)) * 3.5f
            } else 0f
        }

        val gallon = engine.flyingGallon
        if (!gallon.triggered) {
            if (engine.player.right > Stage1Data.GALLON_TRIGGER_LEFT &&
                engine.player.left < Stage1Data.GALLON_TRIGGER_RIGHT &&
                engine.player.bottom <= Stage1Data.GALLON_LAND_Y + 14f
            ) {
                gallon.triggered = true
                gallon.vy = 290f
                engine.playTrapSound()
            }
        } else if (!gallon.landed) {
            gallon.vy = min(1600f, gallon.vy + 2650f * dt)
            gallon.y += gallon.vy * dt
            val landY = Stage1Data.GALLON_LAND_Y
            if (gallon.bottom >= landY) {
                gallon.y = landY - gallon.height
                gallon.vy = 0f
                gallon.landed = true
                engine.triggerLightShake(0.10f)
                engine.emitImpactSparks(gallon.left + gallon.width * 0.5f, landY)
            }
        }
        if (gallon.wobbleTimer > 0f) {
            gallon.wobbleTimer = max(0f, gallon.wobbleTimer - dt)
        }

        val pop = engine.popupSpikes
        if (!pop.triggered &&
            engine.player.bottom > 520f &&
            engine.player.right >= Stage1Data.POPUP_SPIKES_TRIGGER_X
        ) {
            pop.triggered = true
            engine.playTrapSound()
        }
        if (pop.triggered && pop.currentHeight < Stage1Data.popupSpikesSpec.spikeHeight) {
            pop.currentHeight = min(
                Stage1Data.popupSpikesSpec.spikeHeight,
                pop.currentHeight + 650f * dt
            )
        }
    }

    private fun updateStage10(engine: GameEngine, dt: Float) {
        val boss = engine.boss
        if (boss.hitFlashTimer > 0f) {
            boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        }
        if (boss.zapCooldown > 0f) {
            boss.zapCooldown = max(0f, boss.zapCooldown - dt)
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

        // Upper-catwalk Zap Switch interaction
        val p = engine.player
        val switches = World1StagesData.Stage10.zapSwitches
        val activeSwitch = switches[boss.zapSwitchIdx % switches.size]
        if (boss.zapCooldown <= 0f &&
            SpikeHitbox.rectsOverlap(
                p.left, p.top, p.right, p.bottom,
                activeSwitch.left, activeSwitch.top, activeSwitch.right, activeSwitch.bottom
            )
        ) {
            boss.hp = max(0, boss.hp - 1)
            boss.hitFlashTimer = 0.14f
            boss.zapSwitchIdx = (boss.zapSwitchIdx + 1) % switches.size
            boss.zapCooldown = 0.70f
            engine.emitImpactSparks((activeSwitch.left + activeSwitch.right) * 0.5f, activeSwitch.top)
            engine.emitImpactSparks(boss.left + boss.width * 0.5f, boss.top + boss.height * 0.35f)
            engine.playSwitchUnlockSound()
            engine.triggerLightShake(0.12f)
            if (boss.hp <= 0) {
                engine.onBossDefeated()
                return
            }
        }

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
                val overSolid = isOverSolidStage10Floor(engine, (g.left + g.right) * 0.5f)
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
            9 -> {
                val fg = engine.flyingGallon
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, fg.left + 5f, fg.top + 6f, fg.right - 5f, fg.bottom - 4f)) {
                    engine.triggerDeath()
                    return
                }
                if (engine.popupSpikes.currentHeight >= 8f) {
                    val spec = Stage1Data.popupSpikesSpec
                    if (SpikeHitbox.hitsDirectionalSpikes(
                            pLeft, pTop, pRight, pBottom,
                            spec.left, spec.baseY, spec.count, spec.spikeWidth, engine.popupSpikes.currentHeight, SpikeDir.UP
                        )
                    ) {
                        engine.triggerDeath()
                        return
                    }
                }
                for (strip in Stage1Data.pitSpikes) {
                    if (SpikeHitbox.hitsDirectionalSpikes(
                            pLeft, pTop, pRight, pBottom,
                            strip.left, strip.baseY, strip.count, strip.spikeWidth, strip.spikeHeight, SpikeDir.UP
                        )
                    ) {
                        engine.triggerDeath()
                        return
                    }
                }
                val door = Stage1Data.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(10, "STAGE 9 CLEARED!  BOSS: GALLON KING")
                }
            }

            10 -> {
                for (g in engine.dynamicGallons) {
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, g.left + 4f, g.top + 5f, g.right - 4f, g.bottom - 3f)) {
                        engine.triggerDeath()
                        return
                    }
                }
                for (sw in engine.shockwaves) {
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, sw.left + 4f, sw.top + 4f, sw.right - 4f, sw.bottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val boss = engine.boss
                if (!boss.isDefeated) {
                    // Crown stomp check (no-shoot damage option)
                    val crownStompHit = p.stompGraceTimer <= 0f && p.vy >= 0f &&
                        SpikeHitbox.rectsOverlap(
                            p.left, p.top, p.right, p.bottom,
                            boss.left + 8f, boss.top - 22f, boss.right - 8f, boss.top + 50f
                        )
                    if (crownStompHit) {
                        boss.hp = max(0, boss.hp - 1)
                        boss.hitFlashTimer = 0.14f
                        p.y = boss.top - p.height - 6f
                        p.vy = -660f
                        p.isGrounded = false
                        p.jumpsRemaining = 2
                        p.stompGraceTimer = 0.45f
                        engine.emitImpactSparks(p.centerX, boss.top)
                        engine.playSpringSound()
                        engine.triggerLightShake(0.10f)
                        if (boss.hp <= 0) {
                            engine.onBossDefeated()
                        }
                        return
                    }

                    if (p.stompGraceTimer <= 0f &&
                        SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, boss.left + 12f, boss.top + 18f, boss.right - 8f, boss.bottom)
                    ) {
                        engine.triggerDeath()
                        return
                    }
                } else {
                    val door = World1StagesData.Stage10.victoryExitDoor
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                        engine.advanceToNextStage(11, "WORLD 1 CLEARED!  WELCOME TO STAGE 11")
                    }
                }
            }
        }
    }
}
