package com.melvin.minigetroll

import com.melvin.minigetroll.controls.InputSnapshot
import com.melvin.minigetroll.game.BackgroundTheme
import com.melvin.minigetroll.game.FloorDropPhase
import com.melvin.minigetroll.game.GameEngine
import com.melvin.minigetroll.game.GamePhase
import com.melvin.minigetroll.game.PortalTransitionPhase
import com.melvin.minigetroll.game.PuzzleColor
import com.melvin.minigetroll.game.RespawnAnimPhase
import com.melvin.minigetroll.game.SlamPhase
import com.melvin.minigetroll.game.SpikeDir
import com.melvin.minigetroll.game.SpikeHitbox
import com.melvin.minigetroll.game.Stage1Data
import com.melvin.minigetroll.game.Stage1To8Data
import com.melvin.minigetroll.game.Stage2Data
import com.melvin.minigetroll.game.Stage3Data
import com.melvin.minigetroll.game.World1Chambers
import com.melvin.minigetroll.game.World1StagesData
import com.melvin.minigetroll.game.World2StagesData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    private val dt = 1f / 60f

    @Test
    fun `hub starts active enters unlocked stage and openHub returns cleanly`() {
        val engine = GameEngine(initialStage = 1, initialUnlockedStage = 1)
        assertEquals(GamePhase.HUB, engine.phase)
        assertFalse("Locked stage 2 door should not be enterable", engine.enterStageFromHub(2))
        assertTrue("Unlocked stage 1 door should enter stage 1", engine.enterStageFromHub(1))
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(1, engine.currentStage)

        engine.openHub()
        assertEquals(GamePhase.HUB, engine.phase)
        assertEquals(Stage1To8Data.Hub.START_X, engine.player.x, 0.1f)
    }

    @Test
    fun `player can jump and double jump with 3-button input`() {
        val engine = GameEngine(initialStage = 1, initialPhase = GamePhase.PLAYING)
        repeat(15) { engine.update(dt, InputSnapshot()) }
        assertTrue(engine.player.isGrounded)

        engine.update(dt, InputSnapshot(jumpHeld = true, jumpJustPressed = true))
        assertTrue(engine.player.vy < 0f)
        assertEquals(1, engine.player.jumpsRemaining)

        repeat(10) { engine.update(dt, InputSnapshot()) }
        assertFalse(engine.player.isGrounded)

        engine.update(dt, InputSnapshot(jumpHeld = true, jumpJustPressed = true))
        assertTrue(engine.player.vy < -400f)
        assertEquals(0, engine.player.jumpsRemaining)
    }

    @Test
    fun `forgiving spike hitbox ignores outer tip graze and kills on inner core`() {
        // Upward spike at x=100..130, baseY=540, height=42 (visual tip y=498, inset top ~510.6)
        assertFalse(
            "Grazing top 20% visual tip should be forgiven",
            SpikeHitbox.hitsDirectionalSpikes(
                pL = 104f, pT = 468f, pR = 126f, pB = 505f,
                left = 100f, baseY = 540f, count = 1, spikeWidth = 30f, spikeHeight = 42f, dir = SpikeDir.UP
            )
        )
        assertTrue(
            "Overlapping inner 70% core should register fatal hit",
            SpikeHitbox.hitsDirectionalSpikes(
                pL = 106f, pT = 480f, pR = 124f, pB = 528f,
                left = 100f, baseY = 540f, count = 1, spikeWidth = 30f, spikeHeight = 42f, dir = SpikeDir.UP
            )
        )
    }

    @Test
    fun `death triggers 0_25s vanishing animation and reset triggers 0_25s appearing animation`() {
        val engine = GameEngine(initialStage = 1, initialPhase = GamePhase.PLAYING)
        assertEquals(RespawnAnimPhase.APPEARING, engine.player.respawnPhase)
        repeat(16) { engine.update(dt, InputSnapshot()) }
        assertEquals(RespawnAnimPhase.NONE, engine.player.respawnPhase)

        engine.player.y = Stage1Data.WORLD_HEIGHT + 30f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.GAME_OVER, engine.phase)
        assertEquals(RespawnAnimPhase.VANISHING, engine.player.respawnPhase)
        assertEquals(GameEngine.RESPAWN_ANIM_DURATION, engine.player.respawnTimer, 0.01f)

        repeat(16) { engine.update(dt, InputSnapshot()) }
        assertEquals(0f, engine.player.respawnTimer, 0.01f)

        engine.resetStage()
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(RespawnAnimPhase.APPEARING, engine.player.respawnPhase)
        assertEquals(GameEngine.RESPAWN_ANIM_DURATION, engine.player.respawnTimer, 0.01f)
    }

    @Test
    fun `stage 1 shifting slabs shift and vanish and exit advances to stage 2`() {
        val engine = GameEngine(initialStage = 1, initialPhase = GamePhase.PLAYING)
        val slab1StartLeft = engine.s1Slab1.left
        engine.player.x = Stage1To8Data.Stage1.SLAB1_TRIGGER_X - 10f
        engine.player.y = 500f
        engine.player.isGrounded = true

        repeat(20) { engine.update(dt, InputSnapshot(moveRight = true)) }
        assertTrue("Slab 1 should trigger", engine.s1Slab1.triggered)
        assertTrue("Slab 1 should shift rightward", engine.s1Slab1.left > slab1StartLeft + 40f)

        val door = Stage1To8Data.Stage1.exitDoor
        engine.player.x = door.left + 12f
        engine.player.y = door.top + 20f
        engine.update(dt, InputSnapshot())
        assertEquals(2, engine.currentStage)
        assertEquals(2, engine.unlockedStage)
    }

    @Test
    fun `stage 2 rolling spike waves and stage 3 chasing wall with 1_0s door spikes`() {
        val s2 = GameEngine(initialStage = 2, initialPhase = GamePhase.PLAYING)
        s2.player.x = Stage1To8Data.Stage2.WAVE1_TRIGGER_X - 5f
        s2.player.y = 500f
        s2.update(dt, InputSnapshot())
        assertTrue("Wave 1 should trigger", s2.s2Wave1.triggered)
        val w1Start = s2.s2Wave1.x
        repeat(15) { s2.update(dt, InputSnapshot()) }
        assertTrue("Wave 1 should roll right", s2.s2Wave1.x > w1Start + 50f)

        val s3 = GameEngine(initialStage = 3, initialPhase = GamePhase.PLAYING)
        s3.player.x = Stage1To8Data.Stage3.WALL_TRIGGER_X - 10f
        s3.player.y = 500f
        s3.update(dt, InputSnapshot())
        assertTrue("Chasing spike wall should activate", s3.s3ChasingWall.active)

        s3.s3ChasingWall.active = false
        s3.player.x = Stage1To8Data.Stage3.DOOR_SPIKES_TRIGGER_X - 10f
        s3.update(dt, InputSnapshot())
        assertTrue("Door popup spikes should trigger", s3.s3DoorSpikes.triggered)

        // Hold player safely above door spikes for > 1.0s so they retract
        repeat(80) {
            s3.player.x = 400f
            s3.player.y = 320f
            s3.player.vy = 0f
            s3.update(dt, InputSnapshot())
        }
        assertTrue("Door popup spikes should retract after ~1.0s", s3.s3DoorSpikes.retracted)
    }

    @Test
    fun `stage 4 lethal coins spawn wall and stage 5 reverses controls`() {
        val s4 = GameEngine(initialStage = 4, initialPhase = GamePhase.PLAYING)
        assertTrue("Stage 4 should place static lethal coins", s4.s4Coins.size >= 9)
        s4.player.x = Stage1To8Data.Stage4.FINAL_STAIRS_TRIGGER_X + 10f
        s4.player.y = Stage1To8Data.Stage4.FINAL_STAIRS_TRIGGER_Y - s4.player.height - 4f
        s4.update(dt, InputSnapshot())
        assertTrue("9-coin vertical wall should spawn", s4.s4WallSpawned)
        assertTrue("Total coins should include 9-coin wall", s4.s4Coins.size >= 18)

        val s5 = GameEngine(initialStage = 5, initialPhase = GamePhase.PLAYING)
        assertTrue("Stage 5 should reverse horizontal controls", s5.isControlsReversed)
        val startX = s5.player.x
        repeat(8) { s5.update(dt, InputSnapshot(moveRight = true)) }
        assertTrue("Pressing Right on Stage 5 should move Left", s5.player.x < startX)
    }

    @Test
    fun `stage 6 shifting springs and stage 7 animated portal transition`() {
        val s6 = GameEngine(initialStage = 6, initialPhase = GamePhase.PLAYING)
        val sp0 = s6.s6Springs[0]
        val initX = sp0.x
        s6.player.x = sp0.x + 10f
        s6.player.y = sp0.top - s6.player.height - 1f
        s6.player.vy = 40f
        s6.update(dt, InputSnapshot())
        assertTrue("Spring should launch player upward", s6.player.vy < -600f)

        s6.player.x = Stage1To8Data.Stage6.SHIFT_TRIGGER_X + 15f
        repeat(20) {
            s6.player.vy = 0f
            s6.update(dt, InputSnapshot())
        }
        assertTrue("Springs should shift horizontally when triggered", s6.s6ShiftTriggered)
        assertTrue("Spring 0 should shift +64px", sp0.x > initX + 20f)

        val s7 = GameEngine(initialStage = 7, initialPhase = GamePhase.PLAYING)
        val p0 = s7.s7Portals[0]
        s7.player.x = p0.currentLeft + 6f
        s7.player.y = p0.top + 10f
        s7.update(dt, InputSnapshot())
        assertTrue("Portal should trigger animated transition", s7.portalTransition.isActive)
        assertEquals(PortalTransitionPhase.VANISHING, s7.portalTransition.phase)

        repeat(48) { s7.update(dt, InputSnapshot()) }
        assertFalse("Portal transition should complete", s7.portalTransition.isActive)
        assertEquals(p0.spec.destX, s7.player.x, 1f)
    }

    @Test
    fun `stage 8 finale left door exit advances to stage 9 iwbtg chambers`() {
        val s8 = GameEngine(initialStage = 8, initialUnlockedStage = 8, initialPhase = GamePhase.PLAYING)
        s8.s8Finale.doorOnLeftWall = true
        s8.s8Finale.doorLeft = Stage1To8Data.Stage8.LEFT_DOOR_X
        s8.s8Finale.doorTop = Stage1To8Data.Stage8.DOOR_TOP
        s8.player.x = Stage1To8Data.Stage8.LEFT_DOOR_X + 12f
        s8.player.y = Stage1To8Data.Stage8.DOOR_TOP + 20f
        s8.update(dt, InputSnapshot())

        assertEquals(9, s8.currentStage)
        assertEquals(9, s8.unlockedStage)
        assertEquals(GamePhase.PLAYING, s8.phase)
    }

    @Test
    fun `stage 9 u-turn chamber traps yellow switch and killer tree work without shooting`() {
        val engine = GameEngine(initialStage = 9, initialUnlockedStage = 9, initialPhase = GamePhase.PLAYING)
        assertTrue("Stage 9 should include HERE wall sign clue", World1Chambers.configFor(9).wallSigns.any { it.text == "HERE" })

        // Trap 1: fake floor falls when stepped on
        val initialTop = engine.fakeFloor.top
        repeat(65) { engine.update(dt, InputSnapshot(moveRight = true)) }
        assertTrue("Fake floor should trigger when stepped on", engine.fakeFloor.triggered)
        repeat(20) { engine.update(dt, InputSnapshot()) }
        assertTrue("Fake floor should fall downward", engine.fakeFloor.top > initialTop + 20f)

        // Reset and check Yellow switch unlocks gate + Fake M9 triggers on touch
        engine.resetStage()
        val gate = engine.colorGates.first()
        val realSwitch = engine.colorSwitches.first { !it.spec.isBait }
        assertEquals(PuzzleColor.YELLOW, gate.spec.color)
        assertFalse(gate.unlocked)

        engine.player.x = realSwitch.spec.rect.left + 8f
        engine.player.y = realSwitch.spec.rect.bottom - engine.player.height
        engine.update(dt, InputSnapshot())
        assertTrue("Yellow gate should unlock on switch touch", gate.unlocked)

        // Killer tree drops apple ring when player runs under
        val tree = engine.killerTrees.first()
        engine.player.x = tree.spec.triggerZone.left + 15f
        engine.player.y = 560f
        engine.update(dt, InputSnapshot())
        assertTrue(tree.triggered)
        assertTrue("Killer tree should drop apple ring", engine.apples.size >= 6)

        // Fake M9 triggers on player touch and kills player
        val m9 = engine.fakeM9Saves.first()
        engine.player.x = m9.left + 4f
        engine.player.y = m9.top + 4f
        engine.update(dt, InputSnapshot())
        assertTrue("Fake M9 should trigger on touch", m9.triggered)
        assertEquals(GamePhase.GAME_OVER, engine.phase)
    }

    @Test
    fun `stage 10 gallon king defeated via crown stomp and upper zap switches advances to stage 11`() {
        val engine = GameEngine(initialStage = 10, initialUnlockedStage = 10, initialPhase = GamePhase.PLAYING)
        assertEquals(World1StagesData.Stage10.BOSS_MAX_HP, engine.boss.hp)

        var sawBossAttack = false
        repeat(200) {
            engine.update(dt, InputSnapshot())
            if (engine.dynamicGallons.isNotEmpty() ||
                engine.shockwaves.isNotEmpty() ||
                engine.stage10Floors.any { it.phase != FloorDropPhase.SOLID }
            ) {
                sawBossAttack = true
            }
        }
        assertTrue("Gallon King Boss should execute attack phases", sawBossAttack)

        // Crown stomp deals 1 damage and bounces player upward
        engine.dynamicGallons.clear()
        engine.shockwaves.clear()
        val hpBeforeStomp = engine.boss.hp
        engine.player.x = engine.boss.left + 30f
        engine.player.y = engine.boss.top - engine.player.height + 4f
        engine.player.vy = 180f
        engine.update(dt, InputSnapshot())
        assertEquals(hpBeforeStomp - 1, engine.boss.hp)
        assertTrue("Stomping crown should bounce player up", engine.player.vy < -500f)

        // Upper-catwalk Zap Switches finish remaining HP
        while (!engine.boss.isDefeated) {
            engine.dynamicGallons.clear()
            engine.shockwaves.clear()
            engine.boss.zapCooldown = 0f
            val pad = World1StagesData.Stage10.zapSwitches[engine.boss.zapSwitchIdx]
            engine.player.x = pad.left + 6f
            engine.player.y = pad.top - engine.player.height + 8f
            engine.player.vy = 0f
            engine.update(dt, InputSnapshot())
        }
        assertTrue("Boss should be defeated via stomps + zap switches", engine.boss.isDefeated)

        val door = World1StagesData.Stage10.victoryExitDoor
        engine.player.x = door.left + 12f
        engine.player.y = door.top + 20f
        engine.update(dt, InputSnapshot())
        assertEquals(11, engine.currentStage)
        assertEquals(11, engine.unlockedStage)
    }

    @Test
    fun `stage 11 gravity wrap and stage 12 touch save box and moving door`() {
        val s11 = GameEngine(initialStage = 11, initialUnlockedStage = 11, initialPhase = GamePhase.PLAYING)
        s11.player.x = Stage3Data.GRAVITY_ZONE_LEFT + 40f
        s11.player.y = 400f
        s11.player.vy = 0f
        repeat(10) { s11.update(dt, InputSnapshot()) }
        assertTrue("Stage 11 should apply reverse gravity", s11.isInReverseGravity)
        assertTrue(s11.player.vy < -100f)

        val s12 = GameEngine(initialStage = 12, initialUnlockedStage = 12, initialPhase = GamePhase.PLAYING)
        s12.player.x = Stage2Data.SAVE_BOX_X + 4f
        s12.player.y = Stage2Data.SAVE_BOX_Y + 4f
        s12.update(dt, InputSnapshot())
        assertTrue("Touch should activate Save Box", s12.saveBox.isSaved)

        s12.player.y = Stage1Data.WORLD_HEIGHT + 30f
        s12.update(dt, InputSnapshot())
        assertEquals(GamePhase.GAME_OVER, s12.phase)

        s12.resetStage()
        assertEquals(Stage2Data.SAVE_RESPAWN_X, s12.player.x, 0.1f)
        assertEquals(Stage2Data.SAVE_RESPAWN_Y, s12.player.y, 0.1f)
    }

    @Test
    fun `stage 15 checkpoint preserves gate and stage 16 rainbow room tilts screen`() {
        val s15 = GameEngine(initialStage = 15, initialUnlockedStage = 15, initialPhase = GamePhase.PLAYING)
        val realSwitch = s15.colorSwitches.first { !it.spec.isBait }
        s15.player.x = realSwitch.spec.rect.left + 8f
        s15.player.y = realSwitch.spec.rect.bottom - s15.player.height
        s15.update(dt, InputSnapshot())
        assertTrue(s15.colorGates.first().unlocked)

        s15.player.x = World2StagesData.Stage14.SAVE_X + 4f
        s15.player.y = World2StagesData.Stage14.SAVE_Y + 4f
        s15.update(dt, InputSnapshot())
        assertTrue(s15.saveBox.isSaved)

        s15.player.y = Stage1Data.WORLD_HEIGHT + 30f
        s15.update(dt, InputSnapshot())
        s15.resetStage()
        assertTrue("Unlocked gate must stay unlocked on checkpoint respawn", s15.colorGates.first().unlocked)

        val s16 = GameEngine(initialStage = 16, initialUnlockedStage = 16, initialPhase = GamePhase.PLAYING)
        val room = s16.rainbowAppleRoom!!
        s16.player.x = 660f
        s16.player.y = 220f
        s16.update(dt, InputSnapshot())
        assertTrue(room.tiltTriggered)
        repeat(35) {
            s16.apples.clear()
            s16.update(dt, InputSnapshot())
        }
        assertTrue(kotlin.math.abs(s16.cameraTiltDegrees) > 1.0f)
    }

    @Test
    fun `stage 18 zero-g stepping shatters mine holders and stage 19 touch save shifts floors 80px`() {
        val s18 = GameEngine(initialStage = 18, initialUnlockedStage = 18, initialPhase = GamePhase.PLAYING)
        val h0 = s18.stage17Holders[0]
        s18.player.x = h0.blockRect.left + 6f
        s18.player.y = h0.blockRect.top - s18.player.height + 2f
        s18.player.vy = 20f
        s18.update(dt, InputSnapshot())
        assertTrue("Stepping on mine holder should start shatter timer", h0.steppedOn)
        assertTrue("Stage 18 should be in Zero-G zone", s18.isInZeroGravity)

        repeat(30) { s18.update(dt, InputSnapshot()) }
        assertTrue("Mine holder block should shatter ~0.35s after step", h0.blockDestroyed)
        assertTrue("Attached mine should drop once holder shatters", h0.mineDropping)

        val s19 = GameEngine(initialStage = 19, initialUnlockedStage = 19, initialPhase = GamePhase.PLAYING)
        val baseShiftTop = World2StagesData.Stage18.shiftableSolids[0].top
        s19.player.x = World2StagesData.Stage18.SAVE_X + 4f
        s19.player.y = World2StagesData.Stage18.SAVE_Y + 4f
        s19.update(dt, InputSnapshot())

        assertTrue("Save box should activate on touch", s19.saveBox.isSaved)
        assertTrue("Floor shift should trigger when SAVE is touched", s19.stage18FloorShifted)
        assertEquals(World2StagesData.Stage18.SHIFT_AMOUNT_Y, s19.stage18ShiftOffset, 0.5f)
        repeat(20) { s19.update(dt, InputSnapshot()) }
        assertTrue(
            "Shifted floors should be 80px higher",
            s19.currentSolidPlatforms().any { kotlin.math.abs(it.top - (baseShiftTop - 80f)) < 1f }
        )
        assertTrue("Shifting wall should activate on save", s19.shiftingWalls.first().active)
    }

    @Test
    fun `stage 20 cyber core defeated via stomp and overload switches clears game`() {
        val engine = GameEngine(initialStage = 20, initialUnlockedStage = 20, initialPhase = GamePhase.PLAYING)
        assertEquals(World2StagesData.Stage20.CORE_MAX_HP, engine.cyberBoss.hp)

        // Core stomp deals 1 damage and bounces player upward
        engine.player.x = engine.cyberBoss.centerX - 10f
        engine.player.y = engine.cyberBoss.top - engine.player.height + 6f
        engine.player.vy = 160f
        engine.update(dt, InputSnapshot())
        assertEquals(World2StagesData.Stage20.CORE_MAX_HP - 1, engine.cyberBoss.hp)
        assertTrue(engine.player.vy < -500f)

        // Upper-catwalk Overload Switches defeat remaining HP
        while (!engine.cyberBoss.isDefeated) {
            engine.electricOrbs.clear()
            engine.cyberBoss.beamsActive = false
            engine.cyberBoss.overloadCooldown = 0f
            val pad = World2StagesData.Stage20.overloadSwitches[engine.cyberBoss.overloadSwitchIdx]
            engine.player.x = pad.left + 6f
            engine.player.y = pad.top - engine.player.height + 8f
            engine.player.vy = 0f
            engine.update(dt, InputSnapshot())
        }
        assertTrue("Cyber Core Boss should be defeated", engine.cyberBoss.isDefeated)

        val door = World2StagesData.Stage20.victoryExitDoor
        engine.player.x = door.left + 12f
        engine.player.y = door.top + 20f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.STAGE_CLEARED, engine.phase)
    }

    @Test
    fun `theme cycles through all 6 2-tone palettes and randomizes every 3 deaths`() {
        val engine = GameEngine(initialStage = 1, initialPhase = GamePhase.PLAYING)
        val seen = mutableSetOf(engine.currentTheme)
        repeat(5) {
            seen.add(engine.cycleTheme())
        }
        assertEquals(6, seen.size)
        assertEquals(BackgroundTheme.WARM_TAN, engine.cycleTheme())

        val themeBeforeThirdDeath = engine.currentTheme
        repeat(3) {
            engine.player.y = Stage1Data.WORLD_HEIGHT + 30f
            engine.update(dt, InputSnapshot())
            engine.resetStage()
        }
        assertEquals(3, engine.deathCount)
        assertNotEquals("Theme should randomize on every 3rd death", themeBeforeThirdDeath, engine.currentTheme)
    }

    @Test
    fun `jump upgrade air control speed and 120ms coyote time work accurately`() {
        assertEquals(-680f, GameEngine.JUMP_VELOCITY, 0.01f)
        assertEquals(310f, GameEngine.MOVE_SPEED, 0.01f)
        assertEquals(341f, GameEngine.AIR_MOVE_SPEED, 0.01f)
        assertEquals(0.120f, GameEngine.COYOTE_TIME, 0.001f)

        val engine = GameEngine(initialStage = 10, initialPhase = GamePhase.PLAYING)
        // Place player right at the right edge of Stage 10 upperPlatforms[0] (x=45..225, top=455) into open air
        engine.player.x = 222f
        engine.player.y = 455f - engine.player.height
        engine.player.isGrounded = true

        // Walk off ledge for 6 frames (100ms < 120ms coyote window)
        repeat(6) {
            engine.update(dt, InputSnapshot(moveRight = true))
        }
        assertFalse("Player should be airborne after walking off edge", engine.player.isGrounded)
        assertTrue("Coyote timer should remain positive within 120ms", engine.player.coyoteTimer > 0f)

        // Pressing jump inside 120ms coyote window must still trigger a full single jump
        val xBeforeJump = engine.player.x
        engine.update(dt, InputSnapshot(moveRight = true, jumpHeld = true, jumpJustPressed = true))
        assertEquals(1, engine.player.jumpsRemaining)
        assertTrue("Coyote jump must impart full JUMP_VELOCITY", engine.player.vy < -620f)
        assertEquals(
            "Airborne movement must use +10% AIR_MOVE_SPEED",
            GameEngine.AIR_MOVE_SPEED * dt,
            engine.player.x - xBeforeJump,
            0.25f
        )
    }

    @Test
    fun `corner forgiveness snaps player onto platform when feet clip top 6px while jumping upward`() {
        val engine = GameEngine(initialStage = 1, initialPhase = GamePhase.PLAYING)
        // Stage 1 middle fixed slab starts at left=540f, top=540f
        engine.player.x = 540f - engine.player.width - 1f
        engine.player.y = 540f - engine.player.height + 5f // 5px clip into top edge (<= 6px)
        engine.player.vy = -220f
        engine.player.isGrounded = false

        engine.update(dt, InputSnapshot(moveRight = true))

        assertTrue("Corner forgiveness should snap player onto platform surface", engine.player.isGrounded)
        assertEquals(540f - engine.player.height, engine.player.y, 0.5f)
        assertEquals(2, engine.player.jumpsRemaining)
        assertTrue("Player should advance onto the ledge instead of being blocked", engine.player.right > 540f)
    }

    @Test
    fun `all updated stages maintain reachable gaps and at least 96px overhang clearance`() {
        val minClearance = Stage1Data.PLAYER_WIDTH * 3f // 96px

        // Hub tiers: 165px vertical step (<= 75% of 235px double jump), side clearance >= 96px
        val hubLower = Stage1To8Data.Hub.solids[3]
        val hubMid = Stage1To8Data.Hub.solids[4]
        val hubTop = Stage1To8Data.Hub.solids[5]
        assertTrue(hubLower.top - hubMid.top <= 176f)
        assertTrue(hubMid.top - hubTop.top <= 176f)
        assertTrue(hubMid.left - hubLower.left >= minClearance)
        assertTrue(hubTop.left - hubMid.left >= minClearance)

        // Stage 1 gap sizes even if shifting slabs vanish stay <= 279px (75% of double jump distance)
        val s1Fixed = Stage1To8Data.Stage1.fixedSolids
        assertTrue(s1Fixed[4].left - s1Fixed[3].right <= 279f)
        assertTrue(s1Fixed[5].left - s1Fixed[4].right <= 279f)

        // Stage 9 (Stage1Data): stepping ledges clear upper balcony overhang by >= 96px
        val s9Step1 = Stage1Data.solidPlatforms[3]
        val s9Upper = Stage1Data.solidPlatforms[6]
        assertTrue(s9Step1.right - s9Upper.right >= minClearance)

        // Stage 10 (Gallon King): left dodge balcony leaves >= 96px open right of leftSafeFloor
        val s10Safe = World1StagesData.Stage10.leftSafeFloor
        val s10LeftBalcony = World1StagesData.Stage10.upperPlatforms[0]
        assertTrue(s10Safe.right - s10LeftBalcony.right >= minClearance)

        // Stage 16 (Stage15 Glitch U-Turn): climb step clears upper-left balcony by >= 96px
        val s16Climb = World2StagesData.Stage15.solids[1]
        val s16Upper = World2StagesData.Stage15.solids[2]
        assertTrue(s16Climb.right - s16Upper.right >= minClearance)

        // Stage 17 (Stage16 Crusher Shaft): lower-right climb step has open sky above (zero overhang)
        val s17Climb = World2StagesData.Stage16.solids[3]
        val s17UpperRight = World2StagesData.Stage16.solids[4]
        assertTrue(
            "Stage 17 upper-right balcony must clear climb step with >= 96px open sky",
            s17Climb.left >= s17UpperRight.right && (s17Climb.top - s17UpperRight.top) <= 140f
        )

        // Stage 18 (Stage17 Zero-G): right drop shaft >= 96px
        val s18Top = World2StagesData.Stage17.solids[3]
        assertTrue(Stage1Data.WORLD_WIDTH - 24f - s18Top.right >= minClearance)

        // Stage 20 (Cyber Core): both dodge tiers leave >= 96px open overhang clearance
        val s20LeftMid = World2StagesData.Stage20.solids[2]
        val s20LeftTop = World2StagesData.Stage20.solids[3]
        val s20CenterTop = World2StagesData.Stage20.solids[4]
        val s20CenterMid = World2StagesData.Stage20.solids[5]
        assertTrue(s20LeftMid.right - s20LeftTop.right >= minClearance)
        assertTrue(s20CenterMid.right - s20CenterTop.right >= minClearance)
    }
}
