package com.melvin.minigetroll

import com.melvin.minigetroll.controls.InputSnapshot
import com.melvin.minigetroll.game.BackgroundTheme
import com.melvin.minigetroll.game.FloorDropPhase
import com.melvin.minigetroll.game.GameEngine
import com.melvin.minigetroll.game.GamePhase
import com.melvin.minigetroll.game.PuzzleColor
import com.melvin.minigetroll.game.SlamPhase
import com.melvin.minigetroll.game.Stage1Data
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
    fun `player can jump and double jump`() {
        val engine = GameEngine()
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
    fun `trap 1 fake floor falls when stepped on`() {
        val engine = GameEngine()
        repeat(10) { engine.update(dt, InputSnapshot()) }
        val initialTop = engine.fakeFloor.top

        repeat(65) {
            engine.update(dt, InputSnapshot(moveRight = true))
        }

        assertTrue("Fake floor should trigger when stepped on", engine.fakeFloor.triggered)
        repeat(20) { engine.update(dt, InputSnapshot()) }
        assertTrue("Fake floor should fall downward", engine.fakeFloor.top > initialTop + 20f)
    }

    @Test
    fun `trap 2 flying gallon drops when player walks on stage 1 upper story`() {
        val engine = GameEngine()
        val initialY = engine.flyingGallon.y
        engine.player.x = 550f
        engine.player.y = 310f
        engine.player.isGrounded = true

        engine.update(dt, InputSnapshot(moveRight = true))
        assertTrue("Flying gallon should trigger on upper story", engine.flyingGallon.triggered)

        repeat(15) { engine.update(dt, InputSnapshot()) }
        assertTrue("Flying gallon should fall rapidly", engine.flyingGallon.y > initialY + 80f)
    }

    @Test
    fun `trap 3 popup spikes emerge before exit door and kill on contact`() {
        val engine = GameEngine()
        engine.player.x = Stage1Data.POPUP_SPIKES_TRIGGER_X - 10f
        engine.player.y = 560f
        engine.player.isGrounded = true

        var ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 25) {
            engine.update(dt, InputSnapshot(moveRight = true))
            ticks++
        }
        assertTrue("Popup spikes should trigger on lower exit floor", engine.popupSpikes.triggered)
        assertEquals(GamePhase.GAME_OVER, engine.phase)
        assertEquals(1, engine.deathCount)
        assertTrue("Blood explosion should spawn particles", engine.bloodParticles.isNotEmpty())
        assertTrue("Screen shake should activate on death", engine.screenShakeTimer > 0f)
    }

    @Test
    fun `stage 1 yellow switch unlocks gate cleanly and stepping ledges reach upper balcony`() {
        val engine = GameEngine(initialStage = 1, initialUnlockedStage = 1)
        val gate = engine.colorGates.first()
        val baitSwitch = engine.colorSwitches.first { it.spec.isBait }
        val realSwitch = engine.colorSwitches.first { !it.spec.isBait }

        assertEquals(PuzzleColor.YELLOW, gate.spec.color)
        assertEquals(PuzzleColor.YELLOW, realSwitch.spec.color)
        assertEquals(PuzzleColor.GREEN, baitSwitch.spec.color)
        assertFalse("Yellow gate should start locked", gate.unlocked)

        // Shooting the Green bait switch converts it into spikes without unlocking the Yellow gate
        engine.player.x = baitSwitch.spec.rect.left - 50f
        engine.player.y = baitSwitch.spec.rect.bottom - engine.player.height
        engine.player.facingRight = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(12) { engine.update(dt, InputSnapshot()) }

        assertTrue("Bait switch should transform into spikes", baitSwitch.triggeredAsBait)
        assertFalse("Gate should remain locked after hitting bait", gate.unlocked)

        // Walking onto triggered bait switch spikes kills player
        engine.player.x = baitSwitch.spec.rect.left + 8f
        engine.player.y = baitSwitch.spec.rect.bottom - engine.player.height
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.GAME_OVER, engine.phase)

        // Reset and activate the YLW switch -> unlocks Yellow gate and clears passage to EXIT
        engine.resetStage()
        engine.player.x = realSwitch.spec.rect.left + 8f
        engine.player.y = realSwitch.spec.rect.bottom - engine.player.height
        engine.update(dt, InputSnapshot())
        assertTrue("YLW switch should activate", engine.colorSwitches.first { !it.spec.isBait }.activated)
        assertTrue("Yellow energy gate should unlock", engine.colorGates.first().unlocked)

        // Verify Stage 1 stepping ledges are within comfortable single/double jump steps (<= 110px)
        val step1 = Stage1Data.solidPlatforms[3]
        val step2 = Stage1Data.solidPlatforms[4]
        val upper = Stage1Data.solidPlatforms[6]
        assertTrue(600f - step1.top <= 110f)
        assertTrue(step1.top - step2.top <= 110f)
        assertTrue(step2.top - upper.top <= 110f)

        // Verify lower exit corridor ceiling clearance is at least 3.5x player height (140px)
        val roof = Stage1Data.solidPlatforms[5]
        assertTrue("Stage 1 lower corridor clearance should be >= 3.5x player height", 600f - roof.bottom >= 140f)
    }

    @Test
    fun `stage 4 color coded bait switch turns to spikes and opposite switch unlocks gate`() {
        val engine = GameEngine(initialStage = 4, initialUnlockedStage = 4)
        val gate = engine.colorGates.first()
        val baitSwitch = engine.colorSwitches.first { it.spec.isBait }
        val realSwitch = engine.colorSwitches.first { !it.spec.isBait }

        assertEquals(PuzzleColor.MAGENTA, gate.spec.color)
        assertEquals(PuzzleColor.MAGENTA, baitSwitch.spec.color)
        assertEquals(PuzzleColor.CYAN, realSwitch.spec.color)

        engine.player.x = baitSwitch.spec.rect.left - 50f
        engine.player.y = baitSwitch.spec.rect.bottom - engine.player.height
        engine.player.facingRight = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(12) { engine.update(dt, InputSnapshot()) }
        assertTrue(baitSwitch.triggeredAsBait)
        assertFalse(gate.unlocked)
    }

    @Test
    fun `wall sign clue and extending 2_5x spikes trigger on stage 1 trap roof`() {
        val engine = GameEngine(initialStage = 1, initialUnlockedStage = 1)
        assertTrue("Stage 1 should include HERE wall sign clue", World1Chambers.configFor(1).wallSigns.any { it.text == "HERE" })
        val ext = engine.extendingSpikes.first()
        assertEquals(1.0f, ext.currentScale, 0.01f)

        // Enter the "HERE" upper-right roof triggerZone to sprout 2.5x spikes, then walk into them
        engine.player.x = ext.spec.triggerZone.left + 8f
        engine.player.y = ext.spec.baseY - engine.player.height
        repeat(12) { engine.update(dt, InputSnapshot()) }

        assertTrue("Extending spikes should trigger", ext.triggered)
        assertEquals(2.5f, ext.currentScale, 0.05f)

        repeat(15) {
            if (engine.phase == GamePhase.PLAYING) {
                engine.update(dt, InputSnapshot(moveRight = true))
            }
        }
        assertEquals(GamePhase.GAME_OVER, engine.phase)
    }

    @Test
    fun `fake M9 save box triggers popup spikes on touch or shot`() {
        val engine = GameEngine(initialStage = 1, initialUnlockedStage = 1)
        val m9 = engine.fakeM9Saves.first()
        engine.player.x = m9.left - 50f
        engine.player.y = m9.top + 4f
        engine.player.facingRight = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(12) { engine.update(dt, InputSnapshot()) }

        assertTrue("Fake M9 save box should trigger spikes when shot", m9.triggered)
        assertTrue("Fake M9 save box should sprout spikes", m9.spikeHeight > 10f)
    }

    @Test
    fun `entering stage 1 exit door advances to stage 2 and changes theme randomly`() {
        var reportedStage = 1
        var reportedUnlocked = 1
        val engine = GameEngine(
            onStageChanged = { stage, unlocked ->
                reportedStage = stage
                reportedUnlocked = unlocked
            }
        )
        val initialTheme = engine.currentTheme
        engine.player.x = Stage1Data.exitDoor.left + 12f
        engine.player.y = Stage1Data.exitDoor.top + 20f
        engine.update(dt, InputSnapshot())

        assertEquals(2, engine.currentStage)
        assertEquals(2, engine.unlockedStage)
        assertEquals(2, reportedStage)
        assertEquals(2, reportedUnlocked)
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(Stage2Data.PLAYER_START_X, engine.player.x, 0.1f)
        assertNotEquals("Theme should change randomly on stage advance", initialTheme, engine.currentTheme)
    }

    @Test
    fun `stage 2 save box turns green when shot and saves respawn point`() {
        val engine = GameEngine(initialStage = 2, initialUnlockedStage = 2)
        engine.player.x = Stage2Data.SAVE_BOX_X - 50f
        engine.player.y = 380f
        engine.player.facingRight = true
        engine.player.isGrounded = true

        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(15) { engine.update(dt, InputSnapshot()) }

        assertTrue("Save box should turn green/saved when shot", engine.saveBox.isSaved)

        engine.player.y = Stage1Data.WORLD_HEIGHT + 30f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.GAME_OVER, engine.phase)

        engine.resetStage()
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(Stage2Data.SAVE_RESPAWN_X, engine.player.x, 0.1f)
        assertEquals(Stage2Data.SAVE_RESPAWN_Y, engine.player.y, 0.1f)
    }

    @Test
    fun `stage 2 moving spikes patrol horizontally across top story bridge`() {
        val engine = GameEngine(initialStage = 2, initialUnlockedStage = 2)
        val startX = engine.movingSpikes.x

        repeat(40) { engine.update(dt, InputSnapshot()) }
        assertTrue("Moving spikes should move right", engine.movingSpikes.x > startX)

        repeat(120) { engine.update(dt, InputSnapshot()) }
        assertTrue(
            "Moving spikes should stay bounded within bridge patrol limits",
            engine.movingSpikes.x in Stage2Data.MOVING_SPIKES_MIN_X..Stage2Data.MOVING_SPIKES_MAX_X
        )
    }

    @Test
    fun `stage 2 slamming ceiling block slams down then rises back up`() {
        val engine = GameEngine(initialStage = 2, initialUnlockedStage = 2)
        engine.player.x = Stage2Data.SLAM_BLOCK_TRIGGER_LEFT + 15f
        engine.player.y = 380f
        engine.player.isGrounded = true

        engine.update(dt, InputSnapshot())
        assertEquals(SlamPhase.SLAMMING, engine.slammingBlock.slamPhase)

        engine.player.x = 500f
        engine.player.y = 380f
        repeat(45) { engine.update(dt, InputSnapshot()) }
        assertTrue(
            "Slamming block should have hit floor and paused or started rising",
            engine.slammingBlock.slamPhase == SlamPhase.PAUSED || engine.slammingBlock.slamPhase == SlamPhase.RISING
        )

        repeat(180) { engine.update(dt, InputSnapshot()) }
        assertEquals(SlamPhase.IDLE, engine.slammingBlock.slamPhase)
        assertEquals(Stage2Data.SLAM_BLOCK_REST_Y, engine.slammingBlock.y, 0.5f)
    }

    @Test
    fun `stage 2 troll exit door slides right and entering it advances to stage 3`() {
        val engine = GameEngine(initialStage = 2, initialUnlockedStage = 2)
        val initialDoorLeft = engine.movingDoor.left

        engine.player.x = 520f
        engine.player.y = 580f
        engine.player.isGrounded = true

        engine.update(dt, InputSnapshot(moveRight = true))
        assertTrue("Moving exit door should trigger within 120px", engine.movingDoor.triggered)

        repeat(45) { engine.update(dt, InputSnapshot()) }
        assertTrue("Door should slide further right", engine.movingDoor.left > initialDoorLeft + 100f)
        assertEquals(Stage2Data.DOOR_TARGET_LEFT, engine.movingDoor.left, 0.5f)

        engine.player.x = engine.movingDoor.left + 12f
        engine.player.y = engine.movingDoor.top + 20f
        engine.update(dt, InputSnapshot())

        assertEquals(3, engine.currentStage)
        assertEquals(3, engine.unlockedStage)
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(Stage3Data.PLAYER_START_X, engine.player.x, 0.1f)
    }

    @Test
    fun `theme cycles through all 6 designs and randomizes every 3 deaths`() {
        val engine = GameEngine()
        val seen = mutableSetOf(engine.currentTheme)
        repeat(5) {
            seen.add(engine.cycleTheme())
        }
        assertEquals(6, seen.size)
        assertEquals(BackgroundTheme.MIDNIGHT_CYBER, engine.cycleTheme())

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
    fun `stage 3 invisible blocker bonks upward jump and reveals`() {
        val engine = GameEngine(initialStage = 3, initialUnlockedStage = 3)
        val firstBlock = Stage3Data.invisibleBlockerBlocks[0]
        engine.player.x = firstBlock.left + 20f
        engine.player.y = firstBlock.bottom + 4f
        engine.player.vy = -400f

        engine.update(dt, InputSnapshot())
        assertTrue("Invisible block should reveal on head bonk", engine.invisibleBlocks[0].revealTimer > 0f)
        assertTrue("Player upward velocity should stop/reverse on bonk", engine.player.vy >= 0f)
    }

    @Test
    fun `stage 3 reverse gravity zone pulls player upward and jump thrusts downward`() {
        val engine = GameEngine(initialStage = 3, initialUnlockedStage = 3)
        engine.player.x = Stage3Data.GRAVITY_ZONE_LEFT + 40f
        engine.player.y = 400f
        engine.player.vy = 0f
        engine.player.jumpsRemaining = 2

        repeat(10) { engine.update(dt, InputSnapshot()) }
        assertTrue("Player should be inside reverse gravity zone", engine.isInReverseGravity)
        assertTrue("Reverse gravity should accelerate player upward (negative vy)", engine.player.vy < -100f)

        engine.update(dt, InputSnapshot(jumpHeld = true, jumpJustPressed = true))
        assertTrue("Jump in reverse gravity zone should push downward", engine.player.vy > 200f)
    }

    @Test
    fun `stage 3 vertical screen wrap shaft warps falling player to top at high speed`() {
        val engine = GameEngine(initialStage = 3, initialUnlockedStage = 3)
        engine.player.x = 870f
        engine.player.y = Stage1Data.WORLD_HEIGHT + 10f
        engine.player.vy = 300f

        engine.update(dt, InputSnapshot())
        assertEquals("Player inside wrap shaft should not die at bottom", GamePhase.PLAYING, engine.phase)
        assertTrue("Player should wrap to top of screen", engine.player.y < 20f)
        assertTrue("Wrapped player should fall at high speed", engine.player.vy >= 560f)

        // Falling outside wrap shaft still causes death
        engine.player.x = 240f
        engine.player.y = Stage1Data.WORLD_HEIGHT + 24f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.GAME_OVER, engine.phase)
    }

    @Test
    fun `stage 3 fake save launches ambush gallon and exit advances to stage 4`() {
        val engine = GameEngine(initialStage = 3, initialUnlockedStage = 3)
        engine.player.x = Stage3Data.FAKE_SAVE_X - 50f
        engine.player.y = 540f
        engine.player.facingRight = true
        engine.player.isGrounded = true

        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(15) { engine.update(dt, InputSnapshot()) }

        assertTrue("Fake save should trigger when shot", engine.fakeSaveBox.triggered)
        assertTrue("Ambush 5GAL gallon should launch from right", engine.ambushGallon.active)
        assertTrue(engine.ambushGallon.x < Stage3Data.AMBUSH_GALLON_START_X)

        // Move safely onto EXIT door -> advances to Stage 4
        engine.player.x = Stage3Data.exitDoor.left + 12f
        engine.player.y = Stage3Data.exitDoor.top + 20f
        engine.update(dt, InputSnapshot())
        assertEquals(4, engine.currentStage)
        assertEquals(4, engine.unlockedStage)
        assertEquals(GamePhase.PLAYING, engine.phase)
    }

    @Test
    fun `stage 3 trap 1 is passable with low hop and double jump`() {
        val engine = GameEngine(initialStage = 3, initialUnlockedStage = 3)
        engine.player.x = 162f
        engine.player.y = 560f
        engine.player.isGrounded = true

        // Short hop (press jump 1 frame, release immediately) while moving right
        engine.update(dt, InputSnapshot(moveRight = true, jumpHeld = true, jumpJustPressed = true))
        engine.update(dt, InputSnapshot(moveRight = true, jumpHeld = false, jumpJustReleased = true))
        repeat(24) { engine.update(dt, InputSnapshot(moveRight = true)) }

        // Double jump once past the first invisible block
        engine.update(dt, InputSnapshot(moveRight = true, jumpHeld = true, jumpJustPressed = true))
        repeat(30) { engine.update(dt, InputSnapshot(moveRight = true, jumpHeld = true)) }

        assertEquals(GamePhase.PLAYING, engine.phase)
        assertTrue(
            "Player should cross pit onto reverse gravity shaft floor",
            engine.player.x >= Stage3Data.solidPlatforms[1].left
        )
    }

    @Test
    fun `stage 4 spawns alternating gallons explodes fake save shifts bridge and disappears bridge`() {
        val engine = GameEngine(initialStage = 4, initialUnlockedStage = 4)

        // Wait for two periodic gallons at alternating heights
        repeat(140) { engine.update(dt, InputSnapshot()) }
        assertTrue("Stage 4 should spawn periodic horizontal gallons", engine.dynamicGallons.size >= 2)
        assertNotEquals(
            "Consecutive gallons should spawn at alternating heights",
            engine.dynamicGallons[0].y,
            engine.dynamicGallons[1].y
        )

        // Shoot decoy fake save box on mid-left step
        engine.dynamicGallons.clear()
        engine.player.x = World1StagesData.Stage4.FAKE_SAVE_X - 55f
        engine.player.y = 430f
        engine.player.facingRight = true
        engine.player.isGrounded = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(15) { engine.update(dt, InputSnapshot()) }
        assertTrue("Stage 4 decoy SAVE? box should explode when shot", engine.fakeSaveBox.triggered)

        // Trigger opposite-color Cyan switch -> unlocks Magenta gate & shifts lower bridge into place
        val realSwitch = engine.colorSwitches.first { !it.spec.isBait }
        engine.player.x = realSwitch.spec.rect.left + 6f
        engine.player.y = realSwitch.spec.rect.bottom - engine.player.height
        repeat(45) {
            engine.dynamicGallons.clear()
            engine.update(dt, InputSnapshot())
        }
        assertTrue("Magenta gate should unlock", engine.colorGates.first().unlocked)
        assertTrue("Shifting bridge should become active", engine.shiftingWalls.first().active)
        assertEquals(600f, engine.shiftingWalls.first().currentTop, 1f)

        // Step on disappearing bridge
        engine.player.x = World1StagesData.Stage4.disappearingBridge.left + 40f
        engine.player.y = World1StagesData.Stage4.disappearingBridge.top - engine.player.height - 2f
        repeat(6) {
            engine.dynamicGallons.clear()
            engine.update(dt, InputSnapshot())
        }
        assertTrue("Disappearing bridge should trigger when stepped on", engine.stage4Bridge.steppedOn)
        repeat(20) {
            engine.dynamicGallons.clear()
            engine.update(dt, InputSnapshot())
        }
        assertTrue("Disappearing bridge should vanish shortly after stepping on it", engine.stage4Bridge.gone)
    }

    @Test
    fun `stage 5 conveyors push player and ceiling spikes drop in basement`() {
        val engine = GameEngine(initialStage = 5, initialUnlockedStage = 5)
        val firstConv = World1StagesData.Stage5.conveyors[0]
        engine.player.x = firstConv.rect.left + 200f
        engine.player.y = firstConv.rect.top - engine.player.height
        engine.player.isGrounded = true
        val startX = engine.player.x

        repeat(20) { engine.update(dt, InputSnapshot()) }
        assertTrue("Top conveyor should push player leftward without input", engine.player.x < startX - 30f)

        val initSpikeY = engine.stage5CeilingSpikeY
        engine.player.x = World1StagesData.Stage5.CEILING_SPIKES_TRIGGER_X - 10f
        engine.player.y = 570f
        repeat(20) { engine.update(dt, InputSnapshot()) }
        assertTrue("Dropping ceiling spikes should trigger and descend", engine.stage5CeilingSpikeTriggered)
        assertTrue(engine.stage5CeilingSpikeY > initSpikeY + 50f)
    }

    @Test
    fun `stage 6 invisible maze reveals switch unlocks gate and fake exit drops`() {
        val engine = GameEngine(initialStage = 6, initialUnlockedStage = 6)
        val maze0 = World1StagesData.Stage6.invisibleMazeBlocks[0]
        engine.player.x = maze0.left + 20f
        engine.player.y = maze0.top - engine.player.height + 2f
        engine.player.vy = 60f
        engine.update(dt, InputSnapshot())
        assertTrue("Invisible maze block should reveal when stepped on", engine.stage6MazeBlocks[0].revealTimer > 0f)

        // Touch fake exit door
        val fakeDoor = World1StagesData.Stage6.fakeExitDoor
        engine.player.x = fakeDoor.left + 10f
        engine.player.y = fakeDoor.top + 20f
        engine.update(dt, InputSnapshot())
        assertTrue("Decoy EXIT door should drop when touched", engine.stage6FakeExitTriggered)
        repeat(10) { engine.update(dt, InputSnapshot()) }
        assertTrue(engine.stage6FakeExitDropY > 10f)

        // Activate Yellow switch then enter real upper exit door -> Stage 7
        val realSwitch = engine.colorSwitches.first { !it.spec.isBait }
        engine.player.x = realSwitch.spec.rect.left + 8f
        engine.player.y = realSwitch.spec.rect.bottom - engine.player.height
        engine.update(dt, InputSnapshot())
        assertTrue("Green gate should unlock", engine.colorGates.first().unlocked)

        val realDoor = World1StagesData.Stage6.realExitDoor
        engine.player.x = realDoor.left + 12f
        engine.player.y = realDoor.top + 20f
        engine.update(dt, InputSnapshot())
        assertEquals(7, engine.currentStage)
    }

    @Test
    fun `stage 7 supports two separate reverse gravity zones`() {
        val engine = GameEngine(initialStage = 7, initialUnlockedStage = 7)
        val zone1 = World1StagesData.Stage7.gravityZones[0]
        val zone2 = World1StagesData.Stage7.gravityZones[1]

        engine.player.x = zone1.left + 40f
        engine.player.y = 320f
        engine.update(dt, InputSnapshot())
        assertTrue("Player should be in first reverse gravity zone", engine.isInReverseGravity)

        engine.player.x = World1StagesData.Stage7.SAVE_X
        engine.player.y = 190f
        engine.update(dt, InputSnapshot())
        assertFalse("Middle save catwalk should have normal gravity", engine.isInReverseGravity)

        engine.player.x = zone2.left + 40f
        engine.player.y = 320f
        engine.update(dt, InputSnapshot())
        assertTrue("Player should be in second reverse gravity zone", engine.isInReverseGravity)
    }

    @Test
    fun `stage 8 platforms crumble after 0_4s top gallons rain and wrap shaft loops`() {
        val engine = GameEngine(initialStage = 8, initialUnlockedStage = 8)
        val c0 = World1StagesData.Stage8.crumblePlatforms[0]
        engine.player.x = c0.left + 30f
        engine.player.y = c0.top - engine.player.height - 1f
        repeat(4) { engine.update(dt, InputSnapshot()) }
        assertTrue("Crumble platform should trigger on step", engine.stage8Crumbles[0].steppedOn)

        repeat(28) { engine.update(dt, InputSnapshot()) }
        assertTrue("Crumble platform should vanish after 0.4s", engine.stage8Crumbles[0].gone)

        // Move player to safe start floor while waiting for raining gallons
        engine.player.x = World1StagesData.Stage8.START_X
        engine.player.y = World1StagesData.Stage8.START_Y
        engine.player.vy = 0f
        repeat(45) { engine.update(dt, InputSnapshot()) }
        assertTrue("Raining 5GAL gallons should spawn in Stage 8", engine.dynamicGallons.isNotEmpty())

        // Verify right-side screen wrap shaft
        engine.dynamicGallons.clear()
        engine.player.x = 1140f
        engine.player.y = Stage1Data.WORLD_HEIGHT + 10f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertTrue(engine.player.y < 20f)
    }

    @Test
    fun `stage 9 lasers pulse and chasing spike wall advances in lower sprint corridor`() {
        val engine = GameEngine(initialStage = 9, initialUnlockedStage = 9)
        var sawActiveLaser = false
        repeat(130) {
            engine.update(dt, InputSnapshot())
            if (engine.stage9Lasers.any { it.isActive }) {
                sawActiveLaser = true
            }
        }
        assertTrue("Timed pulsing lasers should become active during cycle", sawActiveLaser)

        val initWallX = engine.stage9WallX
        engine.player.x = World1StagesData.Stage9.WALL_TRIGGER_X + 20f
        engine.player.y = 560f
        engine.update(dt, InputSnapshot())
        assertTrue("Chasing spike wall should activate", engine.stage9WallActive)
        repeat(20) { engine.update(dt, InputSnapshot()) }
        assertTrue("Chasing spike wall should rush rightward", engine.stage9WallX > initWallX + 50f)
    }

    @Test
    fun `stage 10 multi-tiered arena has upper platforms and defeating gallon king advances to stage 11`() {
        val engine = GameEngine(initialStage = 10, initialUnlockedStage = 10)
        assertEquals(World1StagesData.Stage10.BOSS_MAX_HP, engine.boss.hp)
        assertTrue("Stage 10 should expose multi-tiered upper dodge platforms", engine.currentSolidPlatforms().size >= 5)

        // Boss performs attacks over time (bouncing gallons, shockwaves, droppable floors)
        var sawBossAttack = false
        repeat(260) {
            engine.update(dt, InputSnapshot())
            if (engine.dynamicGallons.isNotEmpty() ||
                engine.shockwaves.isNotEmpty() ||
                engine.stage10Floors.any { it.phase != FloorDropPhase.SOLID }
            ) {
                sawBossAttack = true
            }
        }
        assertTrue("Gallon King Boss should execute attack phases", sawBossAttack)

        // Shoot boss from upper sniper perch until defeated
        engine.dynamicGallons.clear()
        engine.shockwaves.clear()
        engine.player.x = 760f
        engine.player.y = 375f
        engine.player.facingRight = true
        val initialHp = engine.boss.hp

        repeat(450) {
            if (!engine.boss.isDefeated) {
                engine.player.y = 375f
                engine.player.vy = 0f
                engine.dynamicGallons.clear()
                engine.shockwaves.clear()
                engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
            }
        }
        assertTrue("Boss HP should decrease when shot", initialHp > engine.boss.hp)
        assertTrue("Boss should be defeated after 30 hits", engine.boss.isDefeated)

        // Enter victory exit door -> unlocks and advances to Stage 11 (World 2)
        val door = World1StagesData.Stage10.victoryExitDoor
        engine.player.x = door.left + 12f
        engine.player.y = door.top + 20f
        engine.update(dt, InputSnapshot())
        assertEquals(11, engine.currentStage)
        assertEquals(11, engine.unlockedStage)
        assertEquals(GamePhase.PLAYING, engine.phase)
    }

    @Test
    fun `stage 11 sawblades patrol and ceiling saw drops near gated exit`() {
        val engine = GameEngine(initialStage = 11, initialUnlockedStage = 11)
        val sawStartX = engine.stage11Saws[0].x
        repeat(25) { engine.update(dt, InputSnapshot()) }
        assertNotEquals("Sawblade should patrol horizontally", sawStartX, engine.stage11Saws[0].x)

        val initCeilY = engine.stage11CeilingSaw.y
        engine.player.x = World2StagesData.Stage11.CEILING_SAW_TRIGGER_X + 10f
        engine.player.y = 560f
        repeat(20) { engine.update(dt, InputSnapshot()) }
        assertTrue("Ceiling saw should trigger and drop", engine.stage11CeilingSaw.triggered)
        assertTrue(engine.stage11CeilingSaw.y > initCeilY + 40f)
    }

    @Test
    fun `stage 12 portals and wrap shaft connect chambers`() {
        val engine = GameEngine(initialStage = 12, initialUnlockedStage = 12)
        val pair0 = World2StagesData.Stage12.portalPairs[0]
        engine.player.x = pair0.entryRect.left + 5f
        engine.player.y = pair0.entryRect.top + 20f
        engine.update(dt, InputSnapshot())

        assertTrue("Player should warp near exit portal", engine.player.x >= pair0.exitRect.left - 10f)
        assertEquals(2, engine.player.jumpsRemaining)

        // Screen-wrap shaft wraps player from bottom pit to top
        engine.player.x = 560f
        engine.player.y = Stage1Data.WORLD_HEIGHT + 10f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertTrue(engine.player.y < 20f)
    }

    @Test
    fun `stage 13 springs bounce player high and extending spikes grow 2_5x`() {
        val engine = GameEngine(initialStage = 13, initialUnlockedStage = 13)
        val s0 = World2StagesData.Stage13.springs[0]
        engine.player.x = s0.rect.left + 10f
        engine.player.y = s0.rect.top - engine.player.height - 1f
        engine.player.vy = 20f
        engine.update(dt, InputSnapshot())

        assertTrue("Spring pad should launch player upward", engine.player.vy < -500f)

        val ext = engine.extendingSpikes.first()
        engine.player.x = ext.spec.triggerZone.left + 8f
        engine.player.y = ext.spec.baseY - engine.player.height
        repeat(12) { engine.update(dt, InputSnapshot()) }
        assertTrue(ext.triggered)
        assertEquals(2.5f, ext.currentScale, 0.05f)
    }

    @Test
    fun `stage 14 save preserves unlocked color gate across respawn`() {
        val engine = GameEngine(initialStage = 14, initialUnlockedStage = 14)
        val realSwitch = engine.colorSwitches.first { !it.spec.isBait }

        // Unlock Magenta gate via Green switch on upper balcony
        engine.player.x = realSwitch.spec.rect.left + 8f
        engine.player.y = realSwitch.spec.rect.bottom - engine.player.height
        engine.update(dt, InputSnapshot())
        assertTrue(engine.colorGates.first().unlocked)

        // Activate Save Box in lower catacombs
        engine.player.x = World2StagesData.Stage14.SAVE_X - 50f
        engine.player.y = World2StagesData.Stage14.SAVE_Y + 4f
        engine.player.facingRight = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(12) { engine.update(dt, InputSnapshot()) }
        assertTrue(engine.saveBox.isSaved)

        // Die and respawn -> gate must stay unlocked so player is never soft-locked!
        engine.player.y = Stage1Data.WORLD_HEIGHT + 30f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.GAME_OVER, engine.phase)
        engine.resetStage()
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertTrue("Unlocked gate must remain unlocked on checkpoint respawn", engine.colorGates.first().unlocked)
    }

    @Test
    fun `stage 15 glitch zone swaps left and right movement inputs`() {
        val engine = GameEngine(initialStage = 15, initialUnlockedStage = 15)
        val gz = World2StagesData.Stage15.glitchZone
        engine.player.x = gz.left + 60f
        engine.player.y = 220f
        engine.player.isGrounded = true
        val startX = engine.player.x

        repeat(10) { engine.update(dt, InputSnapshot(moveRight = true)) }
        assertTrue("Glitch zone should reverse controls", engine.isControlsReversed)
        assertTrue("Pressing Right inside glitch zone should move player Left", engine.player.x < startX)
    }

    @Test
    fun `stage 16 pistons slam together and floor tilts and collapses after 0_6s`() {
        val engine = GameEngine(initialStage = 16, initialUnlockedStage = 16)
        var sawPistonClosing = false
        repeat(120) {
            engine.update(dt, InputSnapshot())
            if (engine.stage16Pistons.any { it.isClosing }) {
                sawPistonClosing = true
            }
        }
        assertTrue("Pistons should cycle closed", sawPistonClosing)

        val tf = World2StagesData.Stage16.tiltingFloor
        engine.player.x = tf.left + 40f
        engine.player.y = tf.top - engine.player.height - 1f
        repeat(5) { engine.update(dt, InputSnapshot()) }
        assertTrue("Tilting floor should trigger when stepped on", engine.stage16TiltingFloor.steppedOn)
        repeat(40) { engine.update(dt, InputSnapshot()) }
        assertTrue("Tilting floor should collapse after >0.6s", engine.stage16TiltingFloor.collapsed)
    }

    @Test
    fun `stage 17 zero gravity drift lets shooting shatter mine holder blocks`() {
        val engine = GameEngine(initialStage = 17, initialUnlockedStage = 17)
        val h0 = engine.stage17Holders[0]
        engine.player.x = h0.blockRect.left - 80f
        engine.player.y = h0.blockRect.top + 8f
        engine.player.facingRight = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        assertTrue("Player should be in Zero-G zone", engine.isInZeroGravity)

        repeat(15) {
            engine.player.y = h0.blockRect.top + 8f
            engine.player.vy = 0f
            engine.update(dt, InputSnapshot())
        }
        assertTrue("Fragile mine-holder block should shatter when shot", h0.blockDestroyed)
        assertTrue("Attached mine should start dropping once holder is destroyed", h0.mineDropping)
    }

    @Test
    fun `stage 18 shooting save box shifts return floors upward by 80px and moves shifting wall`() {
        val engine = GameEngine(initialStage = 18, initialUnlockedStage = 18)
        val baseShiftTop = World2StagesData.Stage18.shiftableSolids[0].top
        engine.player.x = World2StagesData.Stage18.SAVE_X - 55f
        engine.player.y = 200f
        engine.player.facingRight = true
        engine.player.isGrounded = true

        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(20) { engine.update(dt, InputSnapshot()) }

        assertTrue("Save box should activate", engine.saveBox.isSaved)
        assertTrue("Floor shift should trigger when SAVE is shot", engine.stage18FloorShifted)
        assertEquals(World2StagesData.Stage18.SHIFT_AMOUNT_Y, engine.stage18ShiftOffset, 0.5f)
        val shiftedSolids = engine.currentSolidPlatforms()
        assertTrue(
            "Shifted floors should be 80px higher",
            shiftedSolids.any { kotlin.math.abs(it.top - (baseShiftTop - 80f)) < 1f }
        )
        assertTrue("Shifting wall should activate on save", engine.shiftingWalls.first().active)
    }

    @Test
    fun `stage 20 cyber core arena has upper dodge platforms and victory clears world 2`() {
        val engine = GameEngine(initialStage = 20, initialUnlockedStage = 20)
        assertEquals(World2StagesData.Stage20.CORE_MAX_HP, engine.cyberBoss.hp)
        assertTrue("Stage 20 should have multi-tiered dodge platforms", engine.currentSolidPlatforms().size >= 6)

        // Wait for rotating lasers & homing electric orb
        var sawLaser = false
        var sawOrb = false
        repeat(220) {
            engine.player.x = 120f
            engine.player.y = 540f
            engine.update(dt, InputSnapshot())
            if (engine.cyberBoss.beamsActive) sawLaser = true
            if (engine.electricOrbs.isNotEmpty()) {
                sawOrb = true
                engine.electricOrbs.clear()
            }
        }
        assertTrue("Cyber Core should activate rotating laser beams", sawLaser)
        assertTrue("Cyber Core should spawn homing electric orbs", sawOrb)

        // Shoot down an electric orb
        engine.electricOrbs.clear()
        engine.cyberBoss.attackTimer = 5f
        engine.electricOrbs.add(com.melvin.minigetroll.game.ElectricOrbProjectile(x = 240f, y = 558f, vx = 0f, vy = 0f))
        engine.player.x = 150f
        engine.player.y = 540f
        engine.player.facingRight = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(12) { engine.update(dt, InputSnapshot()) }
        assertTrue("Player bullets should destroy homing electric orbs", engine.electricOrbs.isEmpty())

        // Verify final 30% HP rage phase flips gravity, then defeat boss
        engine.cyberBoss.hp = (engine.cyberBoss.maxHp * 0.25f).toInt()
        var sawGravityFlip = false
        repeat(240) {
            engine.player.x = 120f
            engine.player.y = 200f
            engine.player.vy = 0f
            engine.electricOrbs.clear()
            engine.update(dt, InputSnapshot())
            if (engine.cyberBoss.gravityFlipped) sawGravityFlip = true
        }
        assertTrue("Cyber Core final 30% rage phase should flip gravity", sawGravityFlip)

        // Defeat boss by shooting
        engine.player.x = 760f
        engine.cyberBoss.gravityFlipped = false
        repeat(500) {
            if (!engine.cyberBoss.isDefeated) {
                engine.player.y = engine.cyberBoss.centerY - engine.player.height * 0.5f
                engine.player.vy = 0f
                engine.electricOrbs.clear()
                engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
            }
        }
        assertTrue("Cyber Core Boss should be defeated", engine.cyberBoss.isDefeated)

        // Enter World 2 EXIT door
        val door = World2StagesData.Stage20.victoryExitDoor
        engine.player.x = door.left + 12f
        engine.player.y = door.top + 20f
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.STAGE_CLEARED, engine.phase)
    }

    @Test
    fun `stages 5 14 17 and 18 maintain fair jump and tunnel clearances`() {
        // Stage 5: dropping ceiling spikes leave >= 50px walk-under clearance above basement floor (610)
        val s5BottomOfSpikes = World1StagesData.Stage5.CEILING_SPIKES_TARGET_Y +
            World1StagesData.Stage5.droppingCeilingSpikes.spikeHeight
        assertTrue("Stage 5 basement walk-under clearance >= 50px", 610f - s5BottomOfSpikes >= 50f)

        // Stage 5: mid-tier conveyor spike tips have >= 140px (3.5x player height) clearance below top ceiling
        val s5MidSpikeTip = World1StagesData.Stage5.conveyorSpikes.baseY - World1StagesData.Stage5.conveyorSpikes.spikeHeight
        val s5TopCeilingBottom = World1StagesData.Stage5.solids[1].bottom
        assertTrue("Stage 5 mid conveyor clearance >= 140px", s5MidSpikeTip - s5TopCeilingBottom >= 140f)

        // Stage 14: basement spike tips have >= 140px (3.5x player height) clearance below divider ceiling
        val s14CeilingBottom = World2StagesData.Stage14.solids[3].bottom
        val s14SpikeTip = World2StagesData.Stage14.spikes[1].baseY - World2StagesData.Stage14.spikes[1].spikeHeight
        assertTrue("Stage 14 basement spike clearance >= 140px", s14SpikeTip - s14CeilingBottom >= 140f)

        // Stage 17: Zero-G switch balcony is comfortably within Zero-G double-jump reach from Save island
        val s17SaveTop = World2StagesData.Stage17.solids[2].top
        val s17SwitchTop = World2StagesData.Stage17.solids[3].top
        assertTrue("Stage 17 switch balcony <= 170px above Save island", s17SaveTop - s17SwitchTop <= 170f)

        // Stage 18: shifted floor (580 + (-80) = 500) leaves >= 140px (3.5x) clearance below overhead ceiling
        val s18ShiftedTop = World2StagesData.Stage18.shiftableSolids[0].top + World2StagesData.Stage18.SHIFT_AMOUNT_Y
        val s18CeilingBottom = World2StagesData.Stage18.fixedSolids[6].bottom
        assertTrue("Stage 18 shifted corridor clearance >= 140px", s18ShiftedTop - s18CeilingBottom >= 140f)
    }

    @Test
    fun `killer trees drop apple rings launch upward and topple sideways`() {
        // Stage 1 tree drops a ring of red apples when player walks underneath
        val s1 = GameEngine(initialStage = 1, initialUnlockedStage = 1)
        val tree1 = s1.killerTrees.first()
        s1.player.x = tree1.spec.triggerZone.left + 15f
        s1.player.y = 560f
        s1.update(dt, InputSnapshot())
        assertTrue("Stage 1 killer tree should trigger", tree1.triggered)
        assertTrue("Stage 1 killer tree should spawn ring of apples", s1.apples.size >= 6)

        // Stage 2 tree launches upward when player approaches
        val s2 = GameEngine(initialStage = 2, initialUnlockedStage = 2)
        val tree2 = s2.killerTrees.first()
        s2.player.x = tree2.spec.triggerZone.left + 20f
        s2.player.y = 380f
        s2.update(dt, InputSnapshot())
        assertTrue("Stage 2 killer tree should trigger upward launch", tree2.triggered)
        repeat(10) { s2.update(dt, InputSnapshot()) }
        assertTrue("Stage 2 killer tree should launch upward", tree2.currentYOffset < -50f)

        // Stage 3 tree topples sideways when approached
        val s3 = GameEngine(initialStage = 3, initialUnlockedStage = 3)
        val tree3 = s3.killerTrees.first()
        s3.player.x = tree3.spec.triggerZone.left + 15f
        s3.player.y = 540f
        s3.update(dt, InputSnapshot())
        assertTrue("Stage 3 killer tree should trigger sideways topple", tree3.triggered)
        s3.player.y = 430f // jump over toppling tree to observe full sideways rotation
        s3.player.vy = 0f
        repeat(15) {
            s3.player.vy = 0f
            s3.update(dt, InputSnapshot())
        }
        assertTrue("Stage 3 killer tree should rotate sideways", kotlin.math.abs(tree3.toppleAngle) > 45f)
    }

    @Test
    fun `decoy explosive save box swells into giant red hazard when shot`() {
        val engine = GameEngine(initialStage = 6, initialUnlockedStage = 6)
        val es = engine.explosiveSaves.first()
        engine.player.x = es.left - 65f
        engine.player.y = es.top + 4f
        engine.player.facingRight = true
        engine.update(dt, InputSnapshot(shootHeld = true, shootJustPressed = true))
        repeat(18) { engine.update(dt, InputSnapshot()) }

        assertTrue("Explosive decoy save box should trigger when shot", es.triggered)
        assertTrue("Explosive decoy save box should swell > 2x size", es.scale > 2.0f)

        // Walking near swollen hazard kills player
        engine.player.x = es.centerX + es.spec.size * 0.8f
        engine.player.y = es.centerY
        engine.update(dt, InputSnapshot())
        assertEquals(GamePhase.GAME_OVER, engine.phase)
    }

    @Test
    fun `drop shaft rotating and sliding wall sections activate mid-drop`() {
        // Stage 2 shaft wall rotates 45 degrees
        val s2 = GameEngine(initialStage = 2, initialUnlockedStage = 2)
        val rw2 = s2.rotatingWalls.first()
        s2.player.x = rw2.spec.triggerZone.left + 40f
        s2.player.y = rw2.spec.triggerZone.top + 10f
        s2.update(dt, InputSnapshot())
        assertTrue("Stage 2 shaft wall should trigger", rw2.triggered)
        repeat(12) { s2.update(dt, InputSnapshot()) }
        assertEquals(45f, rw2.currentAngle, 0.5f)

        // Stage 8 shaft wall slides open horizontally
        val s8 = GameEngine(initialStage = 8, initialUnlockedStage = 8)
        val rw8 = s8.rotatingWalls.first()
        s8.player.x = rw8.spec.triggerZone.left + 40f
        s8.player.y = rw8.spec.triggerZone.top + 20f
        s8.update(dt, InputSnapshot())
        assertTrue("Stage 8 shaft wall should trigger", rw8.triggered)
        repeat(16) { s8.update(dt, InputSnapshot()) }
        assertTrue("Stage 8 shaft wall should slide open", rw8.currentOffsetX > 40f)
    }

    @Test
    fun `stage 15 rainbow apple shower tilts screen and spawns spiraling exit ring`() {
        val engine = GameEngine(initialStage = 15, initialUnlockedStage = 15)
        val room = engine.rainbowAppleRoom!!

        // Rainbow apples rain from floating tree
        repeat(45) { engine.update(dt, InputSnapshot()) }
        assertTrue("Floating rainbow tree should rain colorful apples", engine.apples.isNotEmpty())

        // Entering tilt trigger (clear of spikes at 570..622) tilts camera briefly
        engine.apples.clear()
        engine.player.x = 660f
        engine.player.y = 220f
        engine.update(dt, InputSnapshot())
        assertTrue(room.tiltTriggered)
        repeat(40) {
            engine.apples.clear()
            engine.update(dt, InputSnapshot())
        }
        assertTrue("Camera should tilt briefly in survival room", kotlin.math.abs(engine.cameraTiltDegrees) > 1.0f)

        // Approaching exit ledge triggers spiraling red apple ring
        engine.apples.clear()
        engine.player.x = room.spec.spiralTriggerZone.left + 20f
        engine.player.y = 560f
        repeat(40) { engine.update(dt, InputSnapshot()) }
        assertTrue("Exit approach should trigger spiraling red-apple ring", room.spiralTriggered)
        assertTrue("Spiraling red-apple ring should spawn 8 apples", room.spiralSpawned == 8)
    }

    @Test
    fun `stage 12 bait portal pitfall splits raised center floor when approached`() {
        val engine = GameEngine(initialStage = 12, initialUnlockedStage = 12)
        val bp = engine.baitPortalPitfall!!
        assertEquals(1, bp.splitHalves().size)

        engine.player.x = bp.spec.triggerZone.left + 10f
        engine.player.y = 540f
        engine.update(dt, InputSnapshot())
        assertTrue("Bait portal pitfall should trigger when approached", bp.triggered)

        repeat(12) { engine.update(dt, InputSnapshot()) }
        val halves = bp.splitHalves()
        assertEquals("Center platform should split into two separated halves", 2, halves.size)
        assertTrue("Split should open a pitfall gap between halves", halves[1].left - halves[0].right >= 80f)
    }
}
