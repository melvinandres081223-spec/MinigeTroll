package com.melvin.minigetroll.game

import kotlin.math.max
import kotlin.math.min

/**
 * Shared runtime logic for multi-tiered chamber mechanics across Stages 1-20:
 * color-coded bait switches & energy gates, vertical screen-wrap shafts,
 * extending 2.5x spikes, fake "M9" save boxes, and dynamically shifting walls.
 */
internal object ChamberLogic {

    fun loadChamber(engine: GameEngine, stage: Int, preserveCheckpointTriggers: Boolean) {
        val cfg = if (stage <= 10) World1Chambers.configFor(stage) else World2Chambers.configFor(stage)
        engine.chamberConfig = cfg
        engine.colorGates.clear()
        engine.colorSwitches.clear()
        engine.extendingSpikes.clear()
        engine.fakeM9Saves.clear()
        engine.shiftingWalls.clear()

        if (!preserveCheckpointTriggers) {
            engine.activatedTriggerIds.clear()
        } else {
            engine.activatedTriggerIds.clear()
            engine.activatedTriggerIds.addAll(engine.activatedTriggerIdsAtSave)
        }

        cfg.colorGates.forEach { spec ->
            val unlocked = spec.id in engine.activatedTriggerIds
            engine.colorGates.add(ColorGateState(spec, unlocked = unlocked))
        }
        cfg.colorSwitches.forEach { spec ->
            val activated = !spec.isBait && (
                (spec.unlocksGateId != null && spec.unlocksGateId in engine.activatedTriggerIds) ||
                    (spec.triggersShiftId != null && spec.triggersShiftId in engine.activatedTriggerIds)
                )
            engine.colorSwitches.add(ColorSwitchState(spec, activated = activated))
        }
        cfg.extendingSpikes.forEach { spec ->
            engine.extendingSpikes.add(ExtendingSpikeState(spec))
        }
        cfg.fakeM9Saves.forEach { spec ->
            engine.fakeM9Saves.add(FakeM9SaveState(spec))
        }
        cfg.shiftingWalls.forEach { spec ->
            val active = spec.triggerId in engine.activatedTriggerIds
            val target = if (active) spec.shiftedRect else spec.restRect
            engine.shiftingWalls.add(
                ShiftingWallState(
                    spec = spec,
                    currentLeft = target.left,
                    currentTop = target.top,
                    currentRight = target.right,
                    currentBottom = target.bottom,
                    active = active
                )
            )
        }
        BetrayalTrapLogic.load(engine, cfg)
    }

    fun updateChamber(engine: GameEngine, dt: Float) {
        val p = engine.player

        // Update color switch timers & player touch
        for (sw in engine.colorSwitches) {
            if (sw.flashTimer > 0f) {
                sw.flashTimer = max(0f, sw.flashTimer - dt)
            }
            val r = sw.spec.rect
            if (!sw.triggeredAsBait && rectsOverlap(p.left, p.top, p.right, p.bottom, r.left, r.top, r.right, r.bottom)) {
                activateSwitch(engine, sw, fromPlayerTouch = true)
            }
        }

        // Update Fake "M9" Save Boxes & pop-up spikes
        for (m9 in engine.fakeM9Saves) {
            if (m9.flashTimer > 0f) {
                m9.flashTimer = max(0f, m9.flashTimer - dt)
            }
            if (m9.triggered && m9.spikeHeight < 30f) {
                m9.spikeHeight = min(30f, m9.spikeHeight + 520f * dt)
            }
            if (!m9.triggered && rectsOverlap(p.left + 3f, p.top + 3f, p.right - 3f, p.bottom - 2f, m9.left, m9.top, m9.right, m9.bottom)) {
                m9.triggered = true
                m9.flashTimer = 0.5f
                m9.spikeHeight = 26f
                engine.playTrapSound()
                engine.emitImpactSparks((m9.left + m9.right) * 0.5f, m9.top)
                engine.triggerDeath()
                return
            }
        }

        // Update Extending 2.5x Spikes
        for (ext in engine.extendingSpikes) {
            val z = ext.spec.triggerZone
            if (!ext.triggered && rectsOverlap(p.left, p.top, p.right, p.bottom, z.left, z.top, z.right, z.bottom)) {
                ext.triggered = true
                engine.playTrapSound()
            }
            if (ext.triggered && ext.currentScale < ext.spec.maxScale) {
                ext.currentScale = min(ext.spec.maxScale, ext.currentScale + 10.5f * dt)
            }
        }

        // Update Shifting Walls & Floors smoothly toward target
        for (wall in engine.shiftingWalls) {
            if (wall.active) {
                val target = wall.spec.shiftedRect
                val step = wall.spec.speed * dt
                wall.currentLeft = moveToward(wall.currentLeft, target.left, step)
                wall.currentTop = moveToward(wall.currentTop, target.top, step)
                wall.currentRight = moveToward(wall.currentRight, target.right, step)
                wall.currentBottom = moveToward(wall.currentBottom, target.bottom, step)
            }
        }
        BetrayalTrapLogic.update(engine, dt)
    }

    fun activateSwitch(engine: GameEngine, sw: ColorSwitchState, fromPlayerTouch: Boolean) {
        if (sw.spec.isBait) {
            if (!sw.triggeredAsBait) {
                sw.triggeredAsBait = true
                sw.flashTimer = 0.5f
                engine.playTrapSound()
                val r = sw.spec.rect
                engine.emitImpactSparks((r.left + r.right) * 0.5f, (r.top + r.bottom) * 0.5f)
            }
            if (fromPlayerTouch) {
                engine.triggerDeath()
            }
            return
        }

        if (!sw.activated) {
            sw.activated = true
            sw.flashTimer = 0.45f
            engine.playSwitchUnlockSound()
            val r = sw.spec.rect
            engine.emitImpactSparks((r.left + r.right) * 0.5f, (r.top + r.bottom) * 0.5f)

            sw.spec.unlocksGateId?.let { gateId ->
                activateTriggerId(engine, gateId)
            }
            sw.spec.triggersShiftId?.let { shiftId ->
                activateTriggerId(engine, shiftId)
            }
            engine.showShortBanner("${sw.spec.color.label} SWITCH: GATE UNLOCKED!")
        }
    }

    fun activateTriggerId(engine: GameEngine, triggerId: String) {
        engine.activatedTriggerIds.add(triggerId)
        for (gate in engine.colorGates) {
            if (gate.spec.id == triggerId) {
                gate.unlocked = true
            }
        }
        for (wall in engine.shiftingWalls) {
            if (wall.spec.triggerId == triggerId) {
                wall.active = true
            }
        }
    }

    fun handleBulletHitsChamber(engine: GameEngine, b: Bullet): Boolean {
        for (sw in engine.colorSwitches) {
            val r = sw.spec.rect
            if (b.x + b.radius >= r.left && b.x - b.radius <= r.right &&
                b.y + b.radius >= r.top && b.y - b.radius <= r.bottom
            ) {
                activateSwitch(engine, sw, fromPlayerTouch = false)
                return true
            }
        }

        for (m9 in engine.fakeM9Saves) {
            if (b.x + b.radius >= m9.left && b.x - b.radius <= m9.right &&
                b.y + b.radius >= m9.top && b.y - b.radius <= m9.bottom
            ) {
                if (!m9.triggered) {
                    m9.triggered = true
                    m9.flashTimer = 0.5f
                    engine.playTrapSound()
                }
                engine.emitImpactSparks(b.x, b.y)
                return true
            }
        }

        for (gate in engine.colorGates) {
            if (!gate.unlocked) {
                val r = gate.spec.rect
                if (b.x + b.radius >= r.left && b.x - b.radius <= r.right &&
                    b.y + b.radius >= r.top && b.y - b.radius <= r.bottom
                ) {
                    engine.emitImpactSparks(b.x, b.y)
                    return true
                }
            }
        }

        if (BetrayalTrapLogic.handleBulletHits(engine, b)) {
            return true
        }

        return false
    }

    fun checkVerticalScreenWrap(engine: GameEngine): Boolean {
        val p = engine.player
        if (p.top <= Stage1Data.WORLD_HEIGHT + 4f) return false
        val cx = p.centerX
        for (shaft in engine.chamberConfig.wrapShafts) {
            if (cx in shaft.minX..shaft.maxX) {
                p.y = -p.height + 6f
                p.vy = max(p.vy, shaft.warpVy)
                if (p.jumpsRemaining < 1) {
                    p.jumpsRemaining = 1
                }
                engine.emitImpactSparks(cx, 12f)
                return true
            }
        }
        return false
    }

    fun checkChamberHazards(engine: GameEngine): Boolean {
        val p = engine.player
        val pLeft = p.left + 4f
        val pRight = p.right - 4f
        val pTop = p.top + 3f
        val pBottom = p.bottom - 2f

        for (s in engine.chamberConfig.staticSpikes) {
            if (hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, s.left, s.baseY, s.count, s.spikeWidth, s.spikeHeight, s.dir)) {
                engine.triggerDeath()
                return true
            }
        }

        for (ext in engine.extendingSpikes) {
            val sp = ext.spec
            val h = sp.baseHeight * ext.currentScale
            if (hitsDirectionalSpikes(pLeft, pTop, pRight, pBottom, sp.left, sp.baseY, sp.count, sp.spikeWidth, h, sp.dir)) {
                engine.triggerDeath()
                return true
            }
        }

        for (sw in engine.colorSwitches) {
            if (sw.triggeredAsBait) {
                val r = sw.spec.rect
                if (rectsOverlap(pLeft, pTop, pRight, pBottom, r.left + 4f, r.top + 4f, r.right - 4f, r.bottom)) {
                    engine.triggerDeath()
                    return true
                }
            }
        }

        for (m9 in engine.fakeM9Saves) {
            if (m9.triggered && m9.spikeHeight >= 6f) {
                if (rectsOverlap(
                        pLeft, pTop, pRight, pBottom,
                        m9.left - 8f, m9.top - m9.spikeHeight + 4f,
                        m9.right + 8f, m9.bottom
                    )
                ) {
                    engine.triggerDeath()
                    return true
                }
            }
        }

        if (BetrayalTrapLogic.checkHazards(engine)) {
            return true
        }

        return false
    }

    private fun hitsDirectionalSpikes(
        pL: Float, pT: Float, pR: Float, pB: Float,
        left: Float, baseY: Float, count: Int, spikeWidth: Float, spikeHeight: Float, dir: SpikeDir
    ): Boolean {
        return when (dir) {
            SpikeDir.UP -> rectsOverlap(pL, pT, pR, pB, left + 5f, baseY - spikeHeight + 6f, left + count * spikeWidth - 5f, baseY)
            SpikeDir.DOWN -> rectsOverlap(pL, pT, pR, pB, left + 5f, baseY, left + count * spikeWidth - 5f, baseY + spikeHeight - 6f)
            SpikeDir.LEFT -> rectsOverlap(pL, pT, pR, pB, left - spikeHeight + 6f, baseY + 4f, left, baseY + count * spikeWidth - 4f)
            SpikeDir.RIGHT -> rectsOverlap(pL, pT, pR, pB, left, baseY + 4f, left + spikeHeight - 6f, baseY + count * spikeWidth - 4f)
        }
    }

    private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
        return when {
            current < target -> min(target, current + maxDelta)
            current > target -> max(target, current - maxDelta)
            else -> target
        }
    }

    private fun rectsOverlap(
        l1: Float, t1: Float, r1: Float, b1: Float,
        l2: Float, t2: Float, r2: Float, b2: Float
    ): Boolean {
        return l1 < r2 && r1 > l2 && t1 < b2 && b1 > t2
    }
}
