package com.melvin.minigetroll.game

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Runtime trap updates, collisions, and exits for Stages 1 through 8 (Level Devil blueprint).
 */
internal object Stage1To8Logic {

    fun resetStageState(engine: GameEngine) {
        engine.isControlsReversed = (engine.currentStage == 5)

        // Stage 1
        val s1a = Stage1To8Data.Stage1.slab1Init
        engine.s1Slab1 = ShiftingSlabState(
            left = s1a.left, top = s1a.top, right = s1a.right, bottom = s1a.bottom,
            targetLeft = s1a.left + Stage1To8Data.Stage1.SLAB1_SHIFT_X
        )
        val s1b = Stage1To8Data.Stage1.slab2Init
        engine.s1Slab2 = ShiftingSlabState(
            left = s1b.left, top = s1b.top, right = s1b.right, bottom = s1b.bottom,
            targetLeft = s1b.left + Stage1To8Data.Stage1.SLAB2_SHIFT_X
        )

        // Stage 2
        engine.s2Wave1 = SpikeWaveState(x = Stage1To8Data.Stage2.WAVE1_START_X, vx = Stage1To8Data.Stage2.WAVE1_VX)
        engine.s2Wave2 = SpikeWaveState(x = Stage1To8Data.Stage2.WAVE2_START_X, vx = Stage1To8Data.Stage2.WAVE2_VX)

        // Stage 3
        engine.s3ChasingWall = ChasingSpikeWallState()
        engine.s3DoorSpikes = DoorPopupSpikesState()

        // Stage 4
        engine.s4Coins.clear()
        Stage1To8Data.Stage4.staticCoins.forEach { (cx, cy) ->
            engine.s4Coins.add(TrollCoin(x = cx, y = cy))
        }
        engine.s4WallSpawned = false

        // Stage 5
        engine.s5CheckpointCrossed.fill(false)

        // Stage 6
        engine.s6Springs.clear()
        Stage1To8Data.Stage6.initialSpringXs.forEachIndexed { idx, x ->
            val delta = Stage1To8Data.Stage6.springShiftDeltas[idx]
            engine.s6Springs.add(
                ShiftingSpringState(
                    x = x,
                    top = Stage1To8Data.Stage6.SPRING_TOP,
                    width = Stage1To8Data.Stage6.SPRING_WIDTH,
                    height = Stage1To8Data.Stage6.SPRING_HEIGHT,
                    targetX = x + delta
                )
            )
        }
        engine.s6ShiftTriggered = false

        // Stage 7
        engine.s7Portals.clear()
        Stage1To8Data.Stage7.portals.forEach { spec ->
            engine.s7Portals.add(AnimatedPortalNodeState(spec = spec))
        }

        // Stage 8
        engine.s8Finale = Stage8FinaleState().apply {
            Stage1To8Data.Stage8.sawStartXs.forEach { sx ->
                saws.add(FinaleSawState(x = sx))
            }
        }
    }

    fun solidPlatforms(engine: GameEngine): List<Stage1Data.PlatformRect> {
        return when (engine.currentStage) {
            1 -> {
                val list = Stage1To8Data.Stage1.fixedSolids.toMutableList()
                if (!engine.s1Slab1.vanished) {
                    list.add(Stage1Data.PlatformRect(engine.s1Slab1.left, engine.s1Slab1.top, engine.s1Slab1.right, engine.s1Slab1.bottom))
                }
                if (!engine.s1Slab2.vanished) {
                    list.add(Stage1Data.PlatformRect(engine.s1Slab2.left, engine.s1Slab2.top, engine.s1Slab2.right, engine.s1Slab2.bottom))
                }
                list
            }
            2 -> Stage1To8Data.Stage2.solids
            3 -> Stage1To8Data.Stage3.solids
            4 -> Stage1To8Data.Stage4.solids
            5 -> Stage1To8Data.Stage5.solids
            6 -> Stage1To8Data.Stage6.solids
            7 -> Stage1To8Data.Stage7.solids
            8 -> {
                val f = Stage1To8Data.Stage8.leftSlidingFloor
                val slidFloor = Stage1Data.PlatformRect(
                    f.left + engine.s8Finale.leftFloorOffsetX,
                    f.top,
                    f.right + engine.s8Finale.leftFloorOffsetX,
                    f.bottom
                )
                Stage1To8Data.Stage8.mainSolids + slidFloor
            }
            else -> emptyList()
        }
    }

    fun updateTraps(engine: GameEngine, dt: Float) {
        when (engine.currentStage) {
            1 -> updateStage1(engine, dt)
            2 -> updateStage2(engine, dt)
            3 -> updateStage3(engine, dt)
            4 -> updateStage4(engine, dt)
            5 -> updateStage5(engine)
            6 -> updateStage6(engine, dt)
            7 -> updateStage7(engine, dt)
            8 -> updateStage8(engine, dt)
        }
    }

    fun checkHazardsAndExit(engine: GameEngine) {
        val p = engine.player
        val pLeft = p.left + 4f
        val pRight = p.right - 4f
        val pTop = p.top + 3f
        val pBottom = p.bottom - 2f

        if (p.top > Stage1Data.WORLD_HEIGHT + 16f) {
            engine.triggerDeath()
            return
        }

        when (engine.currentStage) {
            1 -> {
                val door = Stage1To8Data.Stage1.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(2, "STAGE 1 CLEARED!  WELCOME TO STAGE 2")
                }
            }

            2 -> {
                val w1 = engine.s2Wave1
                if (w1.triggered && w1.popProgress > 0.2f) {
                    val h = 42f * w1.popProgress
                    if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, w1.x, Stage1To8Data.Stage2.FLOOR_Y, 4, 30f, h, SpikeDir.UP)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val w2 = engine.s2Wave2
                if (w2.triggered && w2.popProgress > 0.2f) {
                    val h = 42f * w2.popProgress
                    if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, w2.x, Stage1To8Data.Stage2.FLOOR_Y, 4, 30f, h, SpikeDir.UP)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val door = Stage1To8Data.Stage2.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(3, "STAGE 2 CLEARED!  WELCOME TO STAGE 3")
                }
            }

            3 -> {
                val wall = engine.s3ChasingWall
                if (wall.active && pRight >= wall.x - 12f) {
                    engine.triggerDeath()
                    return
                }
                val ds = engine.s3DoorSpikes
                if (ds.currentHeight > 4f) {
                    val s3 = Stage1To8Data.Stage3
                    if (SpikeHitbox.hitsDirectionalSpikes(
                            pLeft, pTop, pRight, pBottom,
                            s3.DOOR_SPIKES_LEFT, s3.FLOOR_Y, s3.DOOR_SPIKES_COUNT, s3.DOOR_SPIKES_WIDTH, ds.currentHeight, SpikeDir.UP
                        )
                    ) {
                        engine.triggerDeath()
                        return
                    }
                }
                val door = Stage1To8Data.Stage3.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(4, "STAGE 3 CLEARED!  WELCOME TO STAGE 4")
                }
            }

            4 -> {
                for (c in engine.s4Coins) {
                    if (SpikeHitbox.circleRectOverlap(c.x, c.y, c.radius * 0.78f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val door = Stage1To8Data.Stage4.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(5, "STAGE 4 CLEARED!  WELCOME TO STAGE 5")
                }
            }

            5 -> {
                val door = Stage1To8Data.Stage5.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(6, "STAGE 5 CLEARED!  WELCOME TO STAGE 6")
                }
            }

            6 -> {
                val door = Stage1To8Data.Stage6.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(7, "STAGE 6 CLEARED!  WELCOME TO STAGE 7")
                }
            }

            7 -> {
                val door = Stage1To8Data.Stage7.exitDoor
                if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    engine.advanceToNextStage(8, "STAGE 7 CLEARED!  FINALE AWAITS!")
                }
            }

            8 -> {
                val f = engine.s8Finale
                for (saw in f.saws) {
                    if (saw.triggered && SpikeHitbox.circleRectOverlap(saw.x, saw.y, Stage1To8Data.Stage8.SAW_RADIUS - 5f, pLeft, pTop, pRight, pBottom)) {
                        engine.triggerDeath()
                        return
                    }
                }
                val s8 = Stage1To8Data.Stage8
                for (i in f.spikeHeights.indices) {
                    val h = f.spikeHeights[i]
                    if (h > 6f) {
                        val sl = s8.SPIKE_WAVE_LEFT + i * s8.SPIKE_WAVE_WIDTH
                        if (SpikeHitbox.hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, sl, s8.FLOOR_Y, 1, s8.SPIKE_WAVE_WIDTH, h, SpikeDir.UP)) {
                            engine.triggerDeath()
                            return
                        }
                    }
                }
                if (f.baitPortalActive && !engine.portalTransition.isActive) {
                    val pl = s8.BAIT_PORTAL_X
                    val pt = f.baitPortalTop
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, pl, pt, pl + s8.BAIT_PORTAL_W, pt + s8.BAIT_PORTAL_H)) {
                        engine.startPortalTransition(s8.START_X, s8.START_Y, exitVy = 0f)
                        return
                    }
                }
                if (f.doorOnLeftWall) {
                    if (SpikeHitbox.rectsOverlap(pLeft, pTop, pRight, pBottom, f.doorLeft + 8f, f.doorTop + 8f, f.doorLeft + s8.DOOR_WIDTH - 8f, f.doorTop + s8.DOOR_HEIGHT)) {
                        engine.advanceToNextStage(9, "WORLD 1 CLEARED!  ENTERING IWBTG CHAMBERS")
                    }
                }
            }
        }
    }

    private fun updateStage1(engine: GameEngine, dt: Float) {
        val p = engine.player
        val slab1 = engine.s1Slab1
        if (!slab1.triggered && p.right > Stage1To8Data.Stage1.SLAB1_TRIGGER_X) {
            slab1.triggered = true
            engine.playTrapSound()
        }
        if (slab1.triggered && !slab1.vanished) {
            slab1.timer += dt
            val step = 540f * dt
            val dx = min(step, max(0f, slab1.targetLeft - slab1.left))
            slab1.left += dx
            slab1.right += dx
            if (slab1.timer >= 0.34f) {
                slab1.vanished = true
                engine.emitImpactSparks((slab1.left + slab1.right) * 0.5f, slab1.top)
                engine.playTrapSound()
            }
        }

        val slab2 = engine.s1Slab2
        if (!slab2.triggered && (slab1.vanished || p.right > Stage1To8Data.Stage1.SLAB2_TRIGGER_X)) {
            slab2.triggered = true
            engine.playTrapSound()
        }
        if (slab2.triggered && !slab2.vanished) {
            val step = 560f * dt
            val dx = min(step, max(0f, slab2.left - slab2.targetLeft))
            slab2.left -= dx
            slab2.right -= dx
        }
    }

    private fun updateStage2(engine: GameEngine, dt: Float) {
        val p = engine.player
        val s2 = Stage1To8Data.Stage2
        val w1 = engine.s2Wave1
        if (!w1.triggered && p.left < s2.WAVE1_TRIGGER_X) {
            w1.triggered = true
            engine.playTrapSound()
        }
        if (w1.triggered) {
            w1.popProgress = min(1f, w1.popProgress + 7.5f * dt)
            w1.x = min(1140f, w1.x + w1.vx * dt)
        }

        val w2 = engine.s2Wave2
        if (!w2.triggered && p.left < s2.WAVE2_TRIGGER_X) {
            w2.triggered = true
            engine.playTrapSound()
        }
        if (w2.triggered) {
            w2.popProgress = min(1f, w2.popProgress + 9f * dt)
            w2.x = max(-140f, w2.x + w2.vx * dt)
        }
    }

    private fun updateStage3(engine: GameEngine, dt: Float) {
        val p = engine.player
        val s3 = Stage1To8Data.Stage3

        val wall = engine.s3ChasingWall
        if (!wall.active && p.left < s3.WALL_TRIGGER_X) {
            wall.active = true
            wall.vx = 115f
            engine.playTrapSound()
        }
        if (wall.active) {
            wall.vx = min(385f, wall.vx + 225f * dt)
            wall.x = max(140f, wall.x - wall.vx * dt)
        }

        val ds = engine.s3DoorSpikes
        if (!ds.triggered && p.left < s3.DOOR_SPIKES_TRIGGER_X) {
            ds.triggered = true
            ds.timer = s3.DOOR_SPIKES_HOLD_SECONDS
            engine.playTrapSound()
        }
        if (ds.triggered && !ds.retracted) {
            if (ds.timer > 0f) {
                ds.currentHeight = min(s3.DOOR_SPIKES_HEIGHT, ds.currentHeight + 650f * dt)
                ds.timer -= dt
                if (ds.timer <= 0f) {
                    ds.retracted = true
                }
            }
        } else if (ds.retracted && ds.currentHeight > 0f) {
            ds.currentHeight = max(0f, ds.currentHeight - 420f * dt)
        }
    }

    private fun updateStage4(engine: GameEngine, dt: Float) {
        val p = engine.player
        val s4 = Stage1To8Data.Stage4
        if (!engine.s4WallSpawned && p.right > s4.FINAL_STAIRS_TRIGGER_X && p.bottom <= s4.FINAL_STAIRS_TRIGGER_Y) {
            engine.s4WallSpawned = true
            engine.playTrapSound()
            for (i in 0 until 9) {
                engine.s4Coins.add(
                    TrollCoin(
                        x = s4.COIN_WALL_START_X,
                        y = 125f + i * 38f,
                        vx = s4.COIN_WALL_VX
                    )
                )
            }
            engine.showShortBanner("COIN AVALANCHE!")
        }
        val it = engine.s4Coins.iterator()
        while (it.hasNext()) {
            val c = it.next()
            if (c.vx != 0f) {
                c.x += c.vx * dt
                if (c.x > Stage1Data.WORLD_WIDTH + 60f) {
                    it.remove()
                }
            }
        }
    }

    private fun updateStage5(engine: GameEngine) {
        val p = engine.player
        Stage1To8Data.Stage5.checkpointXs.forEachIndexed { idx, cx ->
            if (!engine.s5CheckpointCrossed[idx] && abs(p.centerX - cx) <= 22f) {
                engine.s5CheckpointCrossed[idx] = true
                engine.isControlsReversed = !engine.isControlsReversed
                engine.playTrapSound()
                engine.emitImpactSparks(cx, p.centerY)
                engine.showShortBanner(if (engine.isControlsReversed) "CONTROLS: INVERTED!" else "CONTROLS: NORMAL!")
            }
        }
    }

    private fun updateStage6(engine: GameEngine, dt: Float) {
        val p = engine.player
        val s6 = Stage1To8Data.Stage6

        if (!engine.s6ShiftTriggered && p.right > s6.SHIFT_TRIGGER_X) {
            engine.s6ShiftTriggered = true
            engine.playTrapSound()
        }

        for (sp in engine.s6Springs) {
            if (engine.s6ShiftTriggered && !sp.shifted) {
                val diff = sp.targetX - sp.x
                val step = 520f * dt
                if (abs(diff) <= step) {
                    sp.x = sp.targetX
                    sp.shifted = true
                } else {
                    sp.x += if (diff > 0f) step else -step
                }
            }

            if (p.vy >= -40f &&
                SpikeHitbox.rectsOverlap(
                    p.left, p.top, p.right, p.bottom + 4f,
                    sp.x, sp.top - 4f, sp.x + sp.width, sp.top + sp.height
                )
            ) {
                p.y = sp.top - p.height - 2f
                p.vy = s6.SPRING_LAUNCH_VY
                p.isGrounded = false
                p.jumpsRemaining = 1
                engine.emitImpactSparks(sp.x + sp.width * 0.5f, sp.top)
                engine.playSpringSound()
            }
        }
    }

    private fun updateStage7(engine: GameEngine, dt: Float) {
        if (engine.portalTransition.isActive) return
        val p = engine.player

        for (node in engine.s7Portals) {
            val spec = node.spec
            if (spec.isShifting && !node.shifted && !node.used) {
                val dist = abs(p.centerX - (node.currentLeft + spec.rect.width * 0.5f))
                if (dist < 130f && abs(p.centerY - (node.top + spec.rect.height * 0.5f)) < 120f) {
                    node.shifted = true
                    engine.playTrapSound()
                }
            }
            if (node.shifted) {
                val targetLeft = spec.rect.left + spec.shiftOffsetX
                val diff = targetLeft - node.currentLeft
                val step = 460f * dt
                if (abs(diff) <= step) {
                    node.currentLeft = targetLeft
                } else {
                    node.currentLeft += if (diff > 0f) step else -step
                }
            }

            if (!node.used && SpikeHitbox.rectsOverlap(p.left, p.top, p.right, p.bottom, node.currentLeft, node.top, node.currentRight, node.bottom)) {
                if (spec.isSingleUse) {
                    node.used = true
                }
                engine.startPortalTransition(spec.destX, spec.destY, exitVy = -60f)
                return
            }
        }
    }

    private fun updateStage8(engine: GameEngine, dt: Float) {
        val p = engine.player
        val s8 = Stage1To8Data.Stage8
        val f = engine.s8Finale

        // Phases 1-3: 3 floor-popping sawblades
        f.saws.forEachIndexed { idx, saw ->
            if (!saw.triggered && p.right > s8.sawTriggersX[idx]) {
                saw.triggered = true
                engine.playTrapSound()
            }
            if (saw.triggered) {
                saw.angle += 460f * dt
                val targetY = s8.FLOOR_Y - s8.SAW_RADIUS
                if (saw.y > targetY) {
                    saw.y = max(targetY, saw.y - 340f * dt)
                } else {
                    saw.x += saw.vx * dt
                    if (saw.x <= 60f) {
                        saw.x = 60f
                        saw.vx = abs(saw.vx)
                    } else if (saw.x >= 1200f) {
                        saw.x = 1200f
                        saw.vx = -abs(saw.vx)
                    }
                }
            }
        }

        // Phases 4-7: 19 sequential erupting floor spikes + rising bait warp portal
        if (!f.spikeWaveTriggered && p.right > s8.SPIKE_WAVE_TRIGGER_X) {
            f.spikeWaveTriggered = true
            f.baitPortalActive = true
            engine.playTrapSound()
        }
        if (f.spikeWaveTriggered) {
            f.spikeWaveElapsed += dt
            for (i in f.spikeHeights.indices) {
                val localT = f.spikeWaveElapsed - i * 0.06f
                f.spikeHeights[i] = when {
                    localT <= 0f -> 0f
                    localT < 0.14f -> s8.SPIKE_WAVE_HEIGHT * (localT / 0.14f)
                    localT < 0.72f -> s8.SPIKE_WAVE_HEIGHT
                    localT < 0.90f -> s8.SPIKE_WAVE_HEIGHT * (1f - (localT - 0.72f) / 0.18f)
                    else -> 0f
                }
            }
        }
        if (f.baitPortalActive) {
            val targetTop = s8.FLOOR_Y - s8.BAIT_PORTAL_H
            if (f.baitPortalTop > targetTop) {
                f.baitPortalTop = max(targetTop, f.baitPortalTop - 360f * dt)
            }
        }

        // Phases 8-9: Right exit door dashes off-screen right, then reappears on far-left wall
        if (!f.doorDashedRight && p.right > s8.RIGHT_DOOR_TRIGGER_X) {
            f.doorDashedRight = true
            engine.playTrapSound()
            engine.showShortBanner("NICE TRY!")
        }
        if (f.doorDashedRight && !f.doorOnLeftWall) {
            f.doorLeft += 960f * dt
            if (f.doorLeft > Stage1Data.WORLD_WIDTH + 90f) {
                f.doorOnLeftWall = true
                f.doorLeft = s8.LEFT_DOOR_X
                engine.emitImpactSparks(f.doorLeft + s8.DOOR_WIDTH * 0.5f, f.doorTop + s8.DOOR_HEIGHT * 0.5f)
            }
        }

        // Phase 10: Left floor slides open beneath far-left door
        if (f.doorOnLeftWall && !f.leftFloorSlideTriggered && p.left < s8.LEFT_FLOOR_SLIDE_TRIGGER_X) {
            f.leftFloorSlideTriggered = true
            engine.playTrapSound()
        }
        if (f.leftFloorSlideTriggered && f.leftFloorOffsetX < 185f) {
            f.leftFloorOffsetX = min(185f, f.leftFloorOffsetX + 480f * dt)
        }
    }
}
