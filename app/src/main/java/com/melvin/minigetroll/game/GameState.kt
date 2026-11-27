package com.melvin.minigetroll.game

import com.melvin.minigetroll.audio.SoundEffects
import com.melvin.minigetroll.controls.InputSnapshot
import com.melvin.minigetroll.controls.StageProgressPreferences
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class GameEngine(
    initialStage: Int = 1,
    initialUnlockedStage: Int = 1,
    initialPhase: GamePhase = GamePhase.HUB,
    private val soundEffects: SoundEffects? = null,
    private val onDeathCountChanged: ((Int) -> Unit)? = null,
    private val onStageChanged: ((currentStage: Int, unlockedStage: Int) -> Unit)? = null,
    private val onThemeChanged: ((BackgroundTheme) -> Unit)? = null,
    private val onPhaseChanged: ((GamePhase) -> Unit)? = null
) {
    var currentStage: Int = initialStage.coerceIn(1, MAX_STAGE)
        private set

    var unlockedStage: Int = maxOf(initialUnlockedStage, currentStage).coerceIn(1, MAX_STAGE)
        private set

    var currentTheme: BackgroundTheme = BackgroundTheme.forStage(currentStage)
        private set

    var phase: GamePhase = initialPhase
        private set

    var deathCount: Int = 0
        private set

    val player = PlayerState()
    val saveBox = SaveBoxState()
    val portalTransition = PortalTransitionState()

    // Stages 1..8 (Level Devil Blueprint) runtime states
    lateinit var s1Slab1: ShiftingSlabState
    lateinit var s1Slab2: ShiftingSlabState
    lateinit var s2Wave1: SpikeWaveState
    lateinit var s2Wave2: SpikeWaveState
    lateinit var s3ChasingWall: ChasingSpikeWallState
    lateinit var s3DoorSpikes: DoorPopupSpikesState
    val s4Coins = mutableListOf<TrollCoin>()
    var s4WallSpawned: Boolean = false
    val s5CheckpointCrossed = BooleanArray(3)
    val s6Springs = mutableListOf<ShiftingSpringState>()
    var s6ShiftTriggered: Boolean = false
    val s7Portals = mutableListOf<AnimatedPortalNodeState>()
    var s8Finale = Stage8FinaleState()

    // Stage 9 (Stage1Data U-Turn Chamber) trap states
    val fakeFloor = FakeFloorState()
    val flyingGallon = FlyingGallonState()
    val popupSpikes = PopupSpikesState()

    // Stage 10 (Gallon King Citadel Boss) states
    val dynamicGallons = mutableListOf<DynamicGallon>()
    val stage10Floors = World1StagesData.Stage10.droppableFloors.map { DroppableFloorState(it) }
    val boss = BossState()
    val shockwaves = mutableListOf<ShockwaveProjectile>()
    var bossDropFloorIdx: Int = 0

    // Stage 11 (Stage3Data Gravity Wrap) trap states
    val invisibleBlocks = Stage3Data.invisibleBlockerBlocks.map { InvisibleBlockState(it) }
    val fakeSaveBox = FakeSaveBoxState()
    val ambushGallon = AmbushGallonState()
    var isInReverseGravity: Boolean = false
        private set

    // Stage 12 (Stage2Data Slam & Backtrack) trap states
    val movingSpikes = MovingSpikesState()
    val slammingBlock = SlammingBlockState()
    val movingDoor = MovingDoorState()

    // Stage 13 (Stage5 Conveyor Maze) trap states
    var activeConveyorPush: Float = 0f
        private set
    var stage5CeilingSpikeY: Float = World1StagesData.Stage5.CEILING_SPIKES_INIT_Y
    var stage5CeilingSpikeTriggered: Boolean = false

    // Stage 14 (Stage6 Invisible Maze Tower) trap states
    val stage6MazeBlocks = World1StagesData.Stage6.invisibleMazeBlocks.map { InvisibleBlockState(it) }
    var stage6FakeExitTriggered: Boolean = false
    var stage6FakeExitDropY: Float = 0f
    var stage6FakeExitDropVy: Float = 0f

    // Stage 16..20 mechanical & cyber trap states
    var portalCooldown: Float = 0f
    var isControlsReversed: Boolean = false
    val stage16Pistons = World2StagesData.Stage16.pistons.map { PistonPairState(it) }
    val stage16TiltingFloor = TiltingFloorState()
    var isInZeroGravity: Boolean = false
        private set
    val stage17Holders = World2StagesData.Stage17.mineHolders.map {
        MineHolderState(
            blockRect = it.blockRect,
            mineX = it.blockRect.left + it.mineOffsetX,
            mineY = it.blockRect.top + it.mineOffsetY,
            mineRadius = it.mineRadius
        )
    }
    var stage18FloorShifted: Boolean = false
    var stage18ShiftOffset: Float = 0f
    val cyberBoss = CyberCoreBossState()
    val electricOrbs = mutableListOf<ElectricOrbProjectile>()

    val bloodParticles = mutableListOf<BloodParticle>()
    val bloodStains = mutableListOf<BloodStain>()
    val sparks = mutableListOf<SparkParticle>()

    var screenShakeTimer: Float = 0f
        private set
    var screenShakeOffsetX: Float = 0f
        private set
    var screenShakeOffsetY: Float = 0f
        private set

    var worldTime: Float = 0f
        private set
    var phaseElapsedTime: Float = 0f
        private set
    var stageBannerTimer: Float = 0f
        private set
    var stageBannerText: String = ""
        private set

    // Unified multi-tiered chamber state (Stages 9..20)
    var chamberConfig: ChamberConfig = ChamberConfig()
    val colorGates = mutableListOf<ColorGateState>()
    val colorSwitches = mutableListOf<ColorSwitchState>()
    val extendingSpikes = mutableListOf<ExtendingSpikeState>()
    val fakeM9Saves = mutableListOf<FakeM9SaveState>()
    val shiftingWalls = mutableListOf<ShiftingWallState>()
    val activatedTriggerIds = mutableSetOf<String>()
    val activatedTriggerIdsAtSave = mutableSetOf<String>()

    // Environmental betrayal trap state (Stages 9..20)
    val killerTrees = mutableListOf<KillerTreeState>()
    val apples = mutableListOf<AppleProjectile>()
    val explosiveSaves = mutableListOf<ExplosiveSaveState>()
    val rotatingWalls = mutableListOf<RotatingWallState>()
    var rainbowAppleRoom: RainbowAppleRoomState? = null
    var baitPortalPitfall: BaitPortalPitfallState? = null
    var cameraTiltDegrees: Float = 0f

    private val rng = Random(System.nanoTime())

    init {
        if (initialPhase == GamePhase.HUB) {
            openHub()
        } else {
            resetStageInternal(clearSaveBox = true)
        }
    }

    fun cycleTheme(): BackgroundTheme {
        currentTheme = currentTheme.next()
        onThemeChanged?.invoke(currentTheme)
        return currentTheme
    }

    private fun pickRandomTheme() {
        currentTheme = BackgroundTheme.randomExcluding(currentTheme, rng)
        onThemeChanged?.invoke(currentTheme)
    }

    fun openHub() {
        phase = GamePhase.HUB
        phaseElapsedTime = 0f
        stageBannerTimer = 0f
        stageBannerText = ""
        cameraTiltDegrees = 0f
        isControlsReversed = false
        isInReverseGravity = false
        isInZeroGravity = false
        portalTransition.phase = PortalTransitionPhase.NONE
        portalTransition.timer = 0f

        chamberConfig = ChamberConfig()
        colorGates.clear()
        colorSwitches.clear()
        extendingSpikes.clear()
        fakeM9Saves.clear()
        shiftingWalls.clear()
        killerTrees.clear()
        apples.clear()
        explosiveSaves.clear()
        rotatingWalls.clear()
        rainbowAppleRoom = null
        baitPortalPitfall = null

        bloodParticles.clear()
        bloodStains.clear()
        sparks.clear()
        screenShakeTimer = 0f
        screenShakeOffsetX = 0f
        screenShakeOffsetY = 0f

        Stage1To8Logic.resetStageState(this)
        currentTheme = BackgroundTheme.WARM_TAN
        onThemeChanged?.invoke(currentTheme)

        player.apply {
            x = Stage1To8Data.Hub.START_X
            y = Stage1To8Data.Hub.START_Y
            vx = 0f
            vy = 0f
            facingRight = true
            isGrounded = false
            jumpsRemaining = 2
            coyoteTimer = 0f
            jumpBufferTimer = 0f
            walkAnimTimer = 0f
            isAlive = true
            respawnPhase = RespawnAnimPhase.APPEARING
            respawnTimer = RESPAWN_ANIM_DURATION
            stompGraceTimer = 0f
        }
        onPhaseChanged?.invoke(phase)
    }

    fun enterStageFromHub(stage: Int): Boolean {
        val target = stage.coerceIn(1, MAX_STAGE)
        if (target > unlockedStage) return false
        selectStage(target)
        return true
    }

    fun restoreProgress(stage: Int, unlocked: Int, stayInHub: Boolean = true) {
        currentStage = stage.coerceIn(1, MAX_STAGE)
        unlockedStage = maxOf(unlocked, currentStage).coerceIn(1, MAX_STAGE)
        stageBannerTimer = 0f
        stageBannerText = ""
        if (stayInHub) {
            openHub()
        } else {
            currentTheme = BackgroundTheme.forStage(currentStage)
            onThemeChanged?.invoke(currentTheme)
            resetStageInternal(clearSaveBox = true)
        }
    }

    fun selectStage(stage: Int) {
        val target = stage.coerceIn(1, MAX_STAGE)
        currentStage = target
        unlockedStage = maxOf(unlockedStage, target)
        currentTheme = BackgroundTheme.forStage(currentStage)
        onThemeChanged?.invoke(currentTheme)
        stageBannerTimer = 0f
        stageBannerText = ""
        resetStageInternal(clearSaveBox = true)
        onStageChanged?.invoke(currentStage, unlockedStage)
    }

    fun resetStage() {
        resetStageInternal(clearSaveBox = false)
    }

    private fun resetStageInternal(clearSaveBox: Boolean) {
        phase = GamePhase.PLAYING
        phaseElapsedTime = 0f
        portalTransition.phase = PortalTransitionPhase.NONE
        portalTransition.timer = 0f

        if (clearSaveBox) {
            saveBox.isSaved = false
            saveBox.flashTimer = 0f
            activatedTriggerIdsAtSave.clear()
        }

        configureSaveBoxForStage()
        Stage1To8Logic.resetStageState(this)
        if (currentStage >= 9) {
            ChamberLogic.loadChamber(
                engine = this,
                stage = currentStage,
                preserveCheckpointTriggers = !clearSaveBox && saveBox.isSaved
            )
        } else {
            chamberConfig = ChamberConfig()
            colorGates.clear()
            colorSwitches.clear()
            extendingSpikes.clear()
            fakeM9Saves.clear()
            shiftingWalls.clear()
            killerTrees.clear()
            apples.clear()
            explosiveSaves.clear()
            rotatingWalls.clear()
            rainbowAppleRoom = null
            baitPortalPitfall = null
            cameraTiltDegrees = 0f
        }

        val useCheckpoint = (currentStage in 11..19) && saveBox.isSaved
        val (startX, startY) = stageStartCoords(currentStage)
        player.apply {
            x = if (useCheckpoint) saveBox.respawnX else startX
            y = if (useCheckpoint) saveBox.respawnY else startY
            vx = 0f
            vy = 0f
            facingRight = true
            isGrounded = false
            jumpsRemaining = 2
            coyoteTimer = 0f
            jumpBufferTimer = 0f
            walkAnimTimer = 0f
            isAlive = true
            respawnPhase = RespawnAnimPhase.APPEARING
            respawnTimer = RESPAWN_ANIM_DURATION
            stompGraceTimer = 0f
        }

        // Reset Stage 9 (Stage1Data) traps
        fakeFloor.apply {
            left = Stage1Data.fakeFloorInitial.left
            top = Stage1Data.fakeFloorInitial.top
            right = Stage1Data.fakeFloorInitial.right
            bottom = Stage1Data.fakeFloorInitial.bottom
            triggered = false
            vy = 0f
            shakeOffset = 0f
            triggerTimer = 0f
        }
        flyingGallon.apply {
            x = Stage1Data.GALLON_INIT_X
            y = Stage1Data.GALLON_INIT_Y
            triggered = false
            landed = false
            vy = 0f
            wobbleTimer = 0f
        }
        popupSpikes.apply {
            triggered = false
            currentHeight = 0f
        }

        // Reset Stage 10 (Gallon King Boss)
        dynamicGallons.clear()
        for (floor in stage10Floors) {
            floor.phase = FloorDropPhase.SOLID
            floor.timer = 0f
            floor.yOffset = 0f
        }
        boss.apply {
            x = World1StagesData.Stage10.BOSS_X
            y = World1StagesData.Stage10.BOSS_Y
            hp = World1StagesData.Stage10.BOSS_MAX_HP
            isDefeated = false
            hitFlashTimer = 0f
            attackTimer = 1.2f
            attackIndex = 0
            slamOffsetY = 0f
            zapSwitchIdx = 0
            zapCooldown = 0f
        }
        shockwaves.clear()
        bossDropFloorIdx = 0

        // Reset Stage 11 (Stage3Data) traps
        for (block in invisibleBlocks) block.revealTimer = 0f
        fakeSaveBox.apply {
            x = Stage3Data.FAKE_SAVE_X
            y = Stage3Data.FAKE_SAVE_Y
            triggered = false
            flashTimer = 0f
        }
        ambushGallon.apply {
            x = Stage3Data.AMBUSH_GALLON_START_X
            y = Stage3Data.AMBUSH_GALLON_Y
            active = false
            vx = Stage3Data.AMBUSH_GALLON_SPEED_X
        }
        isInReverseGravity = false

        // Reset Stage 12 (Stage2Data) traps
        movingSpikes.apply {
            x = Stage2Data.MOVING_SPIKES_MIN_X
            vx = Stage2Data.MOVING_SPIKES_SPEED
        }
        slammingBlock.apply {
            x = Stage2Data.SLAM_BLOCK_X
            y = Stage2Data.SLAM_BLOCK_REST_Y
            vy = 0f
            slamPhase = SlamPhase.IDLE
            pauseTimer = 0f
        }
        movingDoor.apply {
            left = Stage2Data.DOOR_INIT_LEFT
            top = Stage2Data.DOOR_INIT_TOP
            triggered = false
            pitCoverTop = Stage2Data.hiddenPitCover.top
            pitCoverBottom = Stage2Data.hiddenPitCover.bottom
            pitCoverVy = 0f
        }

        // Reset Stage 13 (Stage5 Conveyor Maze) traps
        activeConveyorPush = 0f
        stage5CeilingSpikeY = World1StagesData.Stage5.CEILING_SPIKES_INIT_Y
        stage5CeilingSpikeTriggered = false

        // Reset Stage 14 (Stage6 Invisible Tower) traps
        for (block in stage6MazeBlocks) block.revealTimer = 0f
        stage6FakeExitTriggered = false
        stage6FakeExitDropY = 0f
        stage6FakeExitDropVy = 0f

        // Reset Stages 16..20 traps
        portalCooldown = 0f
        isControlsReversed = (currentStage == 5)
        for (piston in stage16Pistons) {
            piston.leftArmRight = piston.spec.leftStartX
            piston.rightArmLeft = piston.spec.rightStartX
            piston.isClosing = false
        }
        stage16TiltingFloor.apply {
            steppedOn = false
            timer = 0f
            collapsed = false
            respawnTimer = 0f
            yOffset = 0f
            tiltDegrees = 0f
        }
        isInZeroGravity = false
        World2StagesData.Stage17.mineHolders.forEachIndexed { idx, spec ->
            stage17Holders[idx].apply {
                steppedOn = false
                shatterTimer = 0f
                blockDestroyed = false
                mineX = spec.blockRect.left + spec.mineOffsetX
                mineY = spec.blockRect.top + spec.mineOffsetY
                mineDropping = false
                mineVy = 0f
            }
        }
        stage18FloorShifted = (currentStage == 19 && saveBox.isSaved)
        stage18ShiftOffset = if (stage18FloorShifted) World2StagesData.Stage18.SHIFT_AMOUNT_Y else 0f
        cyberBoss.apply {
            x = World2StagesData.Stage20.CORE_X
            y = World2StagesData.Stage20.CORE_Y
            hp = World2StagesData.Stage20.CORE_MAX_HP
            isDefeated = false
            hitFlashTimer = 0f
            attackTimer = 1.0f
            attackIndex = 0
            beamAngle = 0f
            beamPhaseTimer = 0f
            beamsWarning = false
            beamsActive = false
            gravityFlipTimer = 0f
            gravityFlipped = false
            overloadSwitchIdx = 0
            overloadCooldown = 0f
        }
        electricOrbs.clear()

        bloodParticles.clear()
        bloodStains.clear()
        sparks.clear()

        screenShakeTimer = 0f
        screenShakeOffsetX = 0f
        screenShakeOffsetY = 0f
        onPhaseChanged?.invoke(phase)
    }

    private fun configureSaveBoxForStage() {
        when (currentStage) {
            11 -> setSaveBox(Stage3Data.SAVE_BOX_X, Stage3Data.SAVE_BOX_Y, Stage3Data.SAVE_RESPAWN_X, Stage3Data.SAVE_RESPAWN_Y)
            12 -> setSaveBox(Stage2Data.SAVE_BOX_X, Stage2Data.SAVE_BOX_Y, Stage2Data.SAVE_RESPAWN_X, Stage2Data.SAVE_RESPAWN_Y)
            13 -> setSaveBox(World1StagesData.Stage5.SAVE_X, World1StagesData.Stage5.SAVE_Y, World1StagesData.Stage5.SAVE_RESPAWN_X, World1StagesData.Stage5.SAVE_RESPAWN_Y)
            14 -> setSaveBox(World1StagesData.Stage6.SAVE_X, World1StagesData.Stage6.SAVE_Y, World1StagesData.Stage6.SAVE_RESPAWN_X, World1StagesData.Stage6.SAVE_RESPAWN_Y)
            15 -> setSaveBox(World2StagesData.Stage14.SAVE_X, World2StagesData.Stage14.SAVE_Y, World2StagesData.Stage14.SAVE_RESPAWN_X, World2StagesData.Stage14.SAVE_RESPAWN_Y)
            16 -> setSaveBox(World2StagesData.Stage15.SAVE_X, World2StagesData.Stage15.SAVE_Y, World2StagesData.Stage15.SAVE_RESPAWN_X, World2StagesData.Stage15.SAVE_RESPAWN_Y)
            17 -> setSaveBox(World2StagesData.Stage16.SAVE_X, World2StagesData.Stage16.SAVE_Y, World2StagesData.Stage16.SAVE_RESPAWN_X, World2StagesData.Stage16.SAVE_RESPAWN_Y)
            18 -> setSaveBox(World2StagesData.Stage17.SAVE_X, World2StagesData.Stage17.SAVE_Y, World2StagesData.Stage17.SAVE_RESPAWN_X, World2StagesData.Stage17.SAVE_RESPAWN_Y)
            19 -> setSaveBox(World2StagesData.Stage18.SAVE_X, World2StagesData.Stage18.SAVE_Y, World2StagesData.Stage18.SAVE_RESPAWN_X, World2StagesData.Stage18.SAVE_RESPAWN_Y)
            else -> setSaveBox(Stage2Data.SAVE_BOX_X, Stage2Data.SAVE_BOX_Y, Stage2Data.SAVE_RESPAWN_X, Stage2Data.SAVE_RESPAWN_Y)
        }
    }

    private fun setSaveBox(bx: Float, by: Float, rx: Float, ry: Float) {
        saveBox.x = bx
        saveBox.y = by
        saveBox.respawnX = rx
        saveBox.respawnY = ry
    }

    private fun stageStartCoords(stage: Int): Pair<Float, Float> {
        return when (stage) {
            1 -> Stage1To8Data.Stage1.START_X to Stage1To8Data.Stage1.START_Y
            2 -> Stage1To8Data.Stage2.START_X to Stage1To8Data.Stage2.START_Y
            3 -> Stage1To8Data.Stage3.START_X to Stage1To8Data.Stage3.START_Y
            4 -> Stage1To8Data.Stage4.START_X to Stage1To8Data.Stage4.START_Y
            5 -> Stage1To8Data.Stage5.START_X to Stage1To8Data.Stage5.START_Y
            6 -> Stage1To8Data.Stage6.START_X to Stage1To8Data.Stage6.START_Y
            7 -> Stage1To8Data.Stage7.START_X to Stage1To8Data.Stage7.START_Y
            8 -> Stage1To8Data.Stage8.START_X to Stage1To8Data.Stage8.START_Y
            9 -> Stage1Data.PLAYER_START_X to Stage1Data.PLAYER_START_Y
            10 -> World1StagesData.Stage10.START_X to World1StagesData.Stage10.START_Y
            11 -> Stage3Data.PLAYER_START_X to Stage3Data.PLAYER_START_Y
            12 -> Stage2Data.PLAYER_START_X to Stage2Data.PLAYER_START_Y
            13 -> World1StagesData.Stage5.START_X to World1StagesData.Stage5.START_Y
            14 -> World1StagesData.Stage6.START_X to World1StagesData.Stage6.START_Y
            15 -> World2StagesData.Stage14.START_X to World2StagesData.Stage14.START_Y
            16 -> World2StagesData.Stage15.START_X to World2StagesData.Stage15.START_Y
            17 -> World2StagesData.Stage16.START_X to World2StagesData.Stage16.START_Y
            18 -> World2StagesData.Stage17.START_X to World2StagesData.Stage17.START_Y
            19 -> World2StagesData.Stage18.START_X to World2StagesData.Stage18.START_Y
            else -> World2StagesData.Stage20.START_X to World2StagesData.Stage20.START_Y
        }
    }

    fun update(dt: Float, input: InputSnapshot) {
        worldTime += dt
        phaseElapsedTime += dt

        if (stageBannerTimer > 0f) {
            stageBannerTimer = max(0f, stageBannerTimer - dt)
        }
        if (saveBox.flashTimer > 0f) {
            saveBox.flashTimer = max(0f, saveBox.flashTimer - dt)
        }
        if (fakeSaveBox.flashTimer > 0f) {
            fakeSaveBox.flashTimer = max(0f, fakeSaveBox.flashTimer - dt)
        }
        if (player.stompGraceTimer > 0f) {
            player.stompGraceTimer = max(0f, player.stompGraceTimer - dt)
        }
        if (player.respawnPhase != RespawnAnimPhase.NONE) {
            player.respawnTimer = max(0f, player.respawnTimer - dt)
            if (player.respawnTimer <= 0f && player.respawnPhase == RespawnAnimPhase.APPEARING) {
                player.respawnPhase = RespawnAnimPhase.NONE
            }
        }
        for (block in currentInvisibleBlocks()) {
            if (block.revealTimer > 0f) {
                block.revealTimer = max(0f, block.revealTimer - dt)
            }
        }

        updateScreenShake(dt)
        updateParticles(dt)

        if (phase == GamePhase.HUB) {
            updatePlayer(dt, input)
            for (stage in 1..unlockedStage) {
                val door = Stage1To8Data.Hub.doorRectForStage(stage)
                if (rectsOverlap(player.left + 4f, player.top + 4f, player.right - 4f, player.bottom - 2f, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
                    enterStageFromHub(stage)
                    return
                }
            }
            return
        }

        if (phase != GamePhase.PLAYING) {
            return
        }

        if (portalTransition.isActive) {
            updatePortalTransition(dt)
            return
        }

        if (currentStage in 1..8) {
            updatePlayer(dt, input)
            Stage1To8Logic.updateTraps(this, dt)
            Stage1To8Logic.checkHazardsAndExit(this)
            return
        }

        ChamberLogic.updateChamber(this, dt)
        updatePlayer(dt, input)
        if (currentStage in 9..10) {
            World1StageLogic.updateTraps(this, dt)
            World1StageLogic.checkHazardsAndExit(this)
        } else {
            World2StageLogic.updateTraps(this, dt)
            World2StageLogic.checkHazardsAndExit(this)
        }
    }

    internal fun startPortalTransition(destX: Float, destY: Float, exitVy: Float) {
        portalTransition.apply {
            phase = PortalTransitionPhase.VANISHING
            timer = RESPAWN_ANIM_DURATION
            startX = player.x
            startY = player.y
            targetX = destX
            targetY = destY
            this.exitVy = exitVy
        }
        player.vx = 0f
        player.vy = 0f
        soundEffects?.playPortalWarp()
        spawnImpactSparks(player.centerX, player.centerY)
    }

    private fun updatePortalTransition(dt: Float) {
        val pt = portalTransition
        pt.timer = max(0f, pt.timer - dt)
        when (pt.phase) {
            PortalTransitionPhase.VANISHING -> {
                if (pt.timer <= 0f) {
                    pt.phase = PortalTransitionPhase.GLIDING
                    pt.timer = 0.22f
                }
            }
            PortalTransitionPhase.GLIDING -> {
                val progress = (1f - pt.timer / 0.22f).coerceIn(0f, 1f)
                player.x = pt.startX + (pt.targetX - pt.startX) * progress
                player.y = pt.startY + (pt.targetY - pt.startY) * progress
                if (pt.timer <= 0f) {
                    player.x = pt.targetX
                    player.y = pt.targetY
                    pt.phase = PortalTransitionPhase.APPEARING
                    pt.timer = RESPAWN_ANIM_DURATION
                    spawnImpactSparks(player.centerX, player.centerY)
                }
            }
            PortalTransitionPhase.APPEARING -> {
                if (pt.timer <= 0f) {
                    pt.phase = PortalTransitionPhase.NONE
                    player.vx = 0f
                    player.vy = pt.exitVy
                    player.isGrounded = false
                    player.jumpsRemaining = 2
                }
            }
            PortalTransitionPhase.NONE -> Unit
        }
    }

    internal fun currentSolidPlatforms(): List<Stage1Data.PlatformRect> {
        if (phase == GamePhase.HUB) {
            return Stage1To8Data.Hub.solids
        }
        if (currentStage in 1..8) {
            return Stage1To8Logic.solidPlatforms(this)
        }
        val base = when (currentStage) {
            9 -> Stage1Data.solidPlatforms
            10 -> listOf(World1StagesData.Stage10.leftSafeFloor, World1StagesData.Stage10.bossPedestal) +
                World1StagesData.Stage10.upperPlatforms
            11 -> Stage3Data.solidPlatforms
            12 -> Stage2Data.solidPlatforms
            13 -> World1StagesData.Stage5.solids
            14 -> World1StagesData.Stage6.solids
            15 -> World2StagesData.Stage14.solids
            16 -> World2StagesData.Stage15.solids
            17 -> World2StagesData.Stage16.solids
            18 -> World2StagesData.Stage17.solids
            19 -> World2StagesData.Stage18.fixedSolids + World2StagesData.Stage18.shiftableSolids.map {
                Stage1Data.PlatformRect(it.left, it.top + stage18ShiftOffset, it.right, it.bottom + stage18ShiftOffset)
            }
            else -> World2StagesData.Stage20.solids
        }
        val extraSlidingWalls = rotatingWalls
            .filter { it.spec.behavior == ShaftWallBehavior.SLIDE_OPEN }
            .map {
                val r = it.spec.rect
                Stage1Data.PlatformRect(r.left + it.currentOffsetX, r.top, r.right + it.currentOffsetX, r.bottom, r.kind)
            }
        val pitfallHalves = baitPortalPitfall?.splitHalves().orEmpty()
        return base + shiftingWalls.map { it.asPlatformRect() } + extraSlidingWalls + pitfallHalves
    }

    private fun currentInvisibleBlocks(): List<InvisibleBlockState> {
        return when (currentStage) {
            11 -> invisibleBlocks
            14 -> stage6MazeBlocks
            else -> emptyList()
        }
    }

    private fun updateScreenShake(dt: Float) {
        if (screenShakeTimer > 0f) {
            screenShakeTimer = max(0f, screenShakeTimer - dt)
            val intensity = (screenShakeTimer / SHAKE_DURATION) * SHAKE_MAGNITUDE
            screenShakeOffsetX = (rng.nextFloat() * 2f - 1f) * intensity
            screenShakeOffsetY = (rng.nextFloat() * 2f - 1f) * intensity
        } else {
            screenShakeOffsetX = 0f
            screenShakeOffsetY = 0f
        }
    }

    private fun isInsideReverseGravityZone(): Boolean {
        if (phase != GamePhase.PLAYING) return false
        return when (currentStage) {
            11 -> player.centerX in Stage3Data.GRAVITY_ZONE_LEFT..Stage3Data.GRAVITY_ZONE_RIGHT &&
                player.bottom > Stage3Data.GRAVITY_ZONE_TOP &&
                player.top < Stage3Data.GRAVITY_ZONE_BOTTOM
            20 -> !cyberBoss.isDefeated && cyberBoss.gravityFlipped
            else -> false
        }
    }

    private fun updatePlayer(dt: Float, input: InputSnapshot) {
        val rawMoveDir = when {
            input.moveLeft && !input.moveRight -> -1f
            input.moveRight && !input.moveLeft -> 1f
            else -> 0f
        }
        if (phase == GamePhase.PLAYING && currentStage == 16) {
            isControlsReversed = rectsOverlap(
                player.left, player.top, player.right, player.bottom,
                World2StagesData.Stage15.glitchZone.left,
                World2StagesData.Stage15.glitchZone.top,
                World2StagesData.Stage15.glitchZone.right,
                World2StagesData.Stage15.glitchZone.bottom
            )
        } else if (phase != GamePhase.PLAYING || currentStage != 5) {
            isControlsReversed = false
        }
        val moveDir = if (isControlsReversed) -rawMoveDir else rawMoveDir

        if (moveDir > 0f) player.facingRight = true
        else if (moveDir < 0f) player.facingRight = false

        if (moveDir != 0f && player.isGrounded) {
            player.walkAnimTimer += dt * 12f
        } else {
            player.walkAnimTimer = 0f
        }

        isInReverseGravity = isInsideReverseGravityZone()
        isInZeroGravity = phase == GamePhase.PLAYING && currentStage == 18 && rectsOverlap(
            player.left, player.top, player.right, player.bottom,
            World2StagesData.Stage17.zeroGZone.left,
            World2StagesData.Stage17.zeroGZone.top,
            World2StagesData.Stage17.zeroGZone.right,
            World2StagesData.Stage17.zeroGZone.bottom
        )

        if (player.isGrounded) {
            player.coyoteTimer = COYOTE_TIME
        } else {
            player.coyoteTimer = max(0f, player.coyoteTimer - dt)
        }

        if (input.jumpJustPressed) {
            player.jumpBufferTimer = JUMP_BUFFER_TIME
        } else {
            player.jumpBufferTimer = max(0f, player.jumpBufferTimer - dt)
        }

        // Jump & Double Jump
        if (player.jumpBufferTimer > 0f) {
            if (isInReverseGravity) {
                if (player.jumpsRemaining > 0) {
                    player.vy = REVERSE_GRAVITY_DOWN_THRUST
                    player.isGrounded = false
                    player.coyoteTimer = 0f
                    player.jumpsRemaining -= 1
                    player.jumpBufferTimer = 0f
                    activeConveyorPush = 0f
                    soundEffects?.playDoubleJump()
                    spawnJumpDust(player.centerX, player.top)
                }
            } else if (player.isGrounded || player.coyoteTimer > 0f) {
                player.vy = if (isInZeroGravity) ZERO_G_JUMP_VELOCITY else JUMP_VELOCITY
                player.isGrounded = false
                player.coyoteTimer = 0f
                player.jumpBufferTimer = 0f
                player.jumpsRemaining = 1
                activeConveyorPush = 0f
                soundEffects?.playJump()
                spawnJumpDust(player.centerX, player.bottom)
            } else if (player.jumpsRemaining > 0) {
                player.vy = if (isInZeroGravity) ZERO_G_DOUBLE_JUMP_VELOCITY else DOUBLE_JUMP_VELOCITY
                player.jumpsRemaining -= 1
                player.jumpBufferTimer = 0f
                soundEffects?.playDoubleJump()
                spawnJumpDust(player.centerX, player.bottom)
            }
        }

        if (!isInReverseGravity && !isInZeroGravity && input.jumpJustReleased && player.vy < -160f) {
            player.vy *= 0.52f
        }

        // Gravity (normal, zero-G space drift, or reversed upward)
        when {
            isInReverseGravity -> {
                player.vy = max(-MAX_REVERSE_RISE_SPEED, player.vy - GRAVITY * 0.90f * dt)
            }
            isInZeroGravity -> {
                player.vy = min(ZERO_G_MAX_FALL_SPEED, player.vy + GRAVITY * 0.24f * dt)
            }
            else -> {
                player.vy = min(MAX_FALL_SPEED, player.vy + GRAVITY * dt)
            }
        }

        // Apply ground speed or +10% horizontal air-control speed
        val currentMoveSpeed = if (player.isGrounded) MOVE_SPEED else AIR_MOVE_SPEED
        player.vx = moveDir * currentMoveSpeed

        // Horizontal movement (including Stage 13 conveyor push when grounded)
        val effectiveVx = player.vx + if (player.isGrounded) activeConveyorPush else 0f
        player.x += effectiveVx * dt
        player.x = player.x.coerceIn(0f, Stage1Data.WORLD_WIDTH - player.width)

        var cornerSnapped = false
        val solids = currentSolidPlatforms()
        for (plat in solids) {
            if (tryCornerForgivenessOrResolveHorizontal(plat.left, plat.top, plat.right, plat.bottom, effectiveVx, plat.kind, solids)) {
                cornerSnapped = true
            }
        }

        if (phase == GamePhase.PLAYING) {
            if (resolveExtraHorizontalCollisions(effectiveVx, solids)) {
                cornerSnapped = true
            }
        }

        // Vertical movement
        val prevBottom = player.bottom
        val prevTop = player.top
        player.y += player.vy * dt
        player.isGrounded = cornerSnapped
        activeConveyorPush = 0f

        for (plat in solids) {
            if (rectsOverlap(player.left, player.top, player.right, player.bottom, plat.left, plat.top, plat.right, plat.bottom)) {
                if (player.vy >= 0f && prevBottom <= plat.top + 14f) {
                    player.y = plat.top - player.height
                    player.vy = 0f
                    player.isGrounded = true
                    player.jumpsRemaining = 2
                } else if (player.vy < 0f && prevTop >= plat.bottom - 14f) {
                    player.y = plat.bottom
                    player.vy = 0f
                    if (isInReverseGravity) {
                        player.jumpsRemaining = 2
                    }
                } else if (player.vy < 0f) {
                    player.y = plat.bottom
                    player.vy = 0f
                    if (isInReverseGravity) {
                        player.jumpsRemaining = 2
                    }
                }
            }
        }

        if (phase == GamePhase.PLAYING) {
            resolveExtraVerticalCollisions(prevBottom, prevTop)
            if (currentStage >= 9) {
                BetrayalTrapLogic.resolveRotatingWallCollisions(this)
            }
        }
    }

    private fun tryCornerForgivenessOrResolveHorizontal(
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        effectiveVx: Float,
        kind: Stage1Data.PlatformKind,
        solids: List<Stage1Data.PlatformRect>
    ): Boolean {
        if (!rectsOverlap(player.left, player.top, player.right, player.bottom, l, t, r, b)) return false

        // Corner Forgiveness (ledge-nudge): if feet clip top 6px of a walkable side edge while jumping upward,
        // smoothly snap onto the platform surface instead of blocking the jump.
        val clipDepth = player.bottom - t
        if (!player.isGrounded &&
            player.vy < 0f &&
            kind != Stage1Data.PlatformKind.CEILING &&
            t >= 40f &&
            clipDepth > 0f &&
            clipDepth <= CORNER_FORGIVENESS_PX
        ) {
            val snapY = t - player.height
            val spaceClear = solids.none { other ->
                !(other.left == l && other.top == t && other.right == r && other.bottom == b) &&
                    rectsOverlap(player.left + 1f, snapY + 1f, player.right - 1f, t - 1f, other.left, other.top, other.right, other.bottom)
            }
            if (spaceClear) {
                player.y = snapY
                player.vy = 0f
                player.isGrounded = true
                player.jumpsRemaining = 2
                return true
            }
        }

        if (effectiveVx > 0f) {
            player.x = l - player.width
        } else if (effectiveVx < 0f) {
            player.x = r
        }
        return false
    }

    private fun resolveHorizontalRect(l: Float, t: Float, r: Float, b: Float, effectiveVx: Float): Boolean {
        if (!rectsOverlap(player.left, player.top, player.right, player.bottom, l, t, r, b)) return false
        if (effectiveVx > 0f) {
            player.x = l - player.width
        } else if (effectiveVx < 0f) {
            player.x = r
        }
        return true
    }

    private fun resolveExtraHorizontalCollisions(effectiveVx: Float, solids: List<Stage1Data.PlatformRect>): Boolean {
        if (currentStage in 1..8) return false
        var cornerSnapped = false

        for (gate in colorGates) {
            if (!gate.unlocked) {
                val r = gate.spec.rect
                resolveHorizontalRect(r.left, r.top, r.right, r.bottom, effectiveVx)
            }
        }
        when (currentStage) {
            10 -> {
                for (f in stage10Floors) {
                    if (f.isSolid) {
                        if (tryCornerForgivenessOrResolveHorizontal(f.rect.left, f.currentTop, f.rect.right, f.currentBottom, effectiveVx, f.rect.kind, solids)) {
                            cornerSnapped = true
                        }
                    }
                }
            }
            11, 14 -> {
                for (inv in currentInvisibleBlocks()) {
                    val r = inv.rect
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, r.top, r.right, r.bottom)) {
                        inv.revealTimer = 0.75f
                        if (tryCornerForgivenessOrResolveHorizontal(r.left, r.top, r.right, r.bottom, effectiveVx, r.kind, solids)) {
                            cornerSnapped = true
                        }
                    }
                }
                if (currentStage == 14 && stage6FakeExitDropY < 180f) {
                    val f = World1StagesData.Stage6.fakeExitFloor
                    if (tryCornerForgivenessOrResolveHorizontal(f.left, f.top + stage6FakeExitDropY, f.right, f.bottom + stage6FakeExitDropY, effectiveVx, f.kind, solids)) {
                        cornerSnapped = true
                    }
                }
            }
            12 -> {
                if (slammingBlock.slamPhase != SlamPhase.SLAMMING) {
                    resolveHorizontalRect(slammingBlock.left, slammingBlock.top, slammingBlock.right, slammingBlock.bottom, effectiveVx)
                }
            }
            13 -> {
                for (conv in World1StagesData.Stage5.conveyors) {
                    val r = conv.rect
                    if (tryCornerForgivenessOrResolveHorizontal(r.left, r.top, r.right, r.bottom, effectiveVx, r.kind, solids)) {
                        cornerSnapped = true
                    }
                }
            }
            17 -> {
                if (!stage16TiltingFloor.collapsed) {
                    val r = stage16TiltingFloor.rect
                    if (tryCornerForgivenessOrResolveHorizontal(r.left, r.top + stage16TiltingFloor.yOffset, r.right, r.bottom + stage16TiltingFloor.yOffset, effectiveVx, r.kind, solids)) {
                        cornerSnapped = true
                    }
                }
            }
            18 -> {
                for (h in stage17Holders) {
                    if (!h.blockDestroyed) {
                        val r = h.blockRect
                        if (tryCornerForgivenessOrResolveHorizontal(r.left, r.top, r.right, r.bottom, effectiveVx, r.kind, solids)) {
                            cornerSnapped = true
                        }
                    }
                }
            }
        }
        return cornerSnapped
    }

    private fun resolveExtraVerticalCollisions(prevBottom: Float, prevTop: Float) {
        if (currentStage in 1..8) return

        for (gate in colorGates) {
            if (!gate.unlocked) {
                val r = gate.spec.rect
                if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, r.top, r.right, r.bottom)) {
                    if (player.vy >= 0f && prevBottom <= r.top + 14f) {
                        player.y = r.top - player.height
                        player.vy = 0f
                        player.isGrounded = true
                        player.jumpsRemaining = 2
                    } else if (player.vy < 0f && prevTop >= r.bottom - 14f) {
                        player.y = r.bottom
                        player.vy = 0f
                    }
                }
            }
        }
        when (currentStage) {
            9 -> {
                if (!fakeFloor.triggered) {
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, fakeFloor.left, fakeFloor.top, fakeFloor.right, fakeFloor.bottom)) {
                        if (player.vy >= 0f && prevBottom <= fakeFloor.top + 14f) {
                            player.y = fakeFloor.top - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                            fakeFloor.triggered = true
                            fakeFloor.vy = 110f
                            soundEffects?.playTrapTrigger()
                        }
                    }
                }
            }
            10 -> {
                for (f in stage10Floors) {
                    if (f.isSolid) {
                        if (rectsOverlap(player.left, player.top, player.right, player.bottom, f.rect.left, f.currentTop, f.rect.right, f.currentBottom)) {
                            if (player.vy >= 0f && prevBottom <= f.currentTop + 14f) {
                                player.y = f.currentTop - player.height
                                player.vy = 0f
                                player.isGrounded = true
                                player.jumpsRemaining = 2
                            }
                        }
                    }
                }
            }
            11, 14 -> {
                for (inv in currentInvisibleBlocks()) {
                    val r = inv.rect
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, r.top, r.right, r.bottom)) {
                        if (player.vy < 0f && prevTop >= r.bottom - 16f) {
                            player.y = r.bottom
                            player.vy = 40f
                            if (inv.revealTimer <= 0f) {
                                soundEffects?.playTrapTrigger()
                            }
                            inv.revealTimer = 0.85f
                        } else if (player.vy >= 0f && prevBottom <= r.top + 14f) {
                            player.y = r.top - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                            inv.revealTimer = 0.85f
                        }
                    }
                }
                if (currentStage == 14 && stage6FakeExitDropY < 180f) {
                    val f = World1StagesData.Stage6.fakeExitFloor
                    val fTop = f.top + stage6FakeExitDropY
                    val fBottom = f.bottom + stage6FakeExitDropY
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, f.left, fTop, f.right, fBottom)) {
                        if (player.vy >= 0f && prevBottom <= fTop + 14f) {
                            player.y = fTop - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                        }
                    }
                }
            }
            12 -> {
                if (!movingDoor.triggered) {
                    val cover = Stage2Data.hiddenPitCover
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, cover.left, movingDoor.pitCoverTop, cover.right, movingDoor.pitCoverBottom)) {
                        if (player.vy >= 0f && prevBottom <= movingDoor.pitCoverTop + 14f) {
                            player.y = movingDoor.pitCoverTop - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                        }
                    }
                }

                if (slammingBlock.slamPhase != SlamPhase.SLAMMING) {
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, slammingBlock.left, slammingBlock.top, slammingBlock.right, slammingBlock.bottom)) {
                        if (player.vy >= 0f && prevBottom <= slammingBlock.top + 14f) {
                            player.y = slammingBlock.top - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                        } else if (player.vy < 0f) {
                            player.y = slammingBlock.bottom
                            player.vy = 0f
                        }
                    }
                }
            }
            13 -> {
                for (conv in World1StagesData.Stage5.conveyors) {
                    val r = conv.rect
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, r.top, r.right, r.bottom)) {
                        if (player.vy >= 0f && prevBottom <= r.top + 14f) {
                            player.y = r.top - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                            activeConveyorPush = conv.pushSpeed
                        }
                    }
                }
            }
            17 -> {
                if (!stage16TiltingFloor.collapsed) {
                    val r = stage16TiltingFloor.rect
                    val fTop = r.top + stage16TiltingFloor.yOffset
                    val fBottom = r.bottom + stage16TiltingFloor.yOffset
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, fTop, r.right, fBottom)) {
                        if (player.vy >= 0f && prevBottom <= fTop + 14f) {
                            player.y = fTop - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                            stage16TiltingFloor.steppedOn = true
                        }
                    }
                }
            }
            18 -> {
                for (h in stage17Holders) {
                    if (!h.blockDestroyed) {
                        val r = h.blockRect
                        if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, r.top, r.right, r.bottom)) {
                            if (player.vy >= 0f && prevBottom <= r.top + 14f) {
                                player.y = r.top - player.height
                                player.vy = 0f
                                player.isGrounded = true
                                player.jumpsRemaining = 2
                                if (!h.steppedOn) {
                                    h.steppedOn = true
                                    h.shatterTimer = 0f
                                }
                            } else if (player.vy < 0f && prevTop >= r.bottom - 14f) {
                                player.y = r.bottom
                                player.vy = 0f
                                if (!h.steppedOn) {
                                    h.steppedOn = true
                                    h.shatterTimer = 0f
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    internal fun activateSaveBox() {
        saveBox.isSaved = true
        saveBox.flashTimer = 0.28f
        activatedTriggerIdsAtSave.clear()
        activatedTriggerIdsAtSave.addAll(activatedTriggerIds)
        soundEffects?.playSave()
        spawnSaveSparks(saveBox.x + saveBox.size * 0.5f, saveBox.y + saveBox.size * 0.5f)
    }

    internal fun triggerStage18FloorShift() {
        stage18FloorShifted = true
        stage18ShiftOffset = World2StagesData.Stage18.SHIFT_AMOUNT_Y
        ChamberLogic.activateTriggerId(this, "s19_shift")
        activatedTriggerIdsAtSave.add("s19_shift")
        screenShakeTimer = 0.22f
        stageBannerTimer = 2.0f
        stageBannerText = "HUD GLITCH: FLOOR SHIFTED +80PX!"
        soundEffects?.playTrapTrigger()
    }

    internal fun onBossDefeated() {
        boss.hp = 0
        boss.isDefeated = true
        dynamicGallons.clear()
        shockwaves.clear()
        for (floor in stage10Floors) {
            floor.phase = FloorDropPhase.SOLID
            floor.timer = 0f
            floor.yOffset = 0f
        }
        screenShakeTimer = 0.32f
        soundEffects?.playStageClear()
        spawnCelebrationConfetti(boss.left + boss.width * 0.5f, boss.top + boss.height * 0.45f)
    }

    internal fun onCyberBossDefeated() {
        cyberBoss.hp = 0
        cyberBoss.isDefeated = true
        cyberBoss.beamsActive = false
        cyberBoss.beamsWarning = false
        cyberBoss.gravityFlipped = false
        isInReverseGravity = false
        electricOrbs.clear()
        screenShakeTimer = 0.35f
        soundEffects?.playStageClear()
        spawnCelebrationConfetti(cyberBoss.centerX, cyberBoss.centerY)
    }

    internal fun playTrapSound() {
        soundEffects?.playTrapTrigger()
    }

    internal fun playSpringSound() {
        soundEffects?.playDoubleJump()
    }

    internal fun playSwitchUnlockSound() {
        soundEffects?.playSave()
    }

    internal fun showShortBanner(text: String) {
        stageBannerText = text
        stageBannerTimer = 1.4f
    }

    internal fun triggerLightShake(duration: Float) {
        screenShakeTimer = max(screenShakeTimer, duration)
    }

    internal fun emitImpactSparks(x: Float, y: Float) {
        spawnImpactSparks(x, y)
    }

    internal fun advanceToNextStage(nextStage: Int, banner: String) {
        soundEffects?.playStageClear()
        currentStage = nextStage.coerceIn(1, MAX_STAGE)
        unlockedStage = maxOf(unlockedStage, currentStage)
        currentTheme = BackgroundTheme.forStage(currentStage)
        onThemeChanged?.invoke(currentTheme)
        resetStageInternal(clearSaveBox = true)
        stageBannerTimer = 2.4f
        stageBannerText = banner
        spawnCelebrationConfetti(player.centerX, player.centerY - 40f)
        onStageChanged?.invoke(currentStage, unlockedStage)
    }

    internal fun triggerDeath() {
        if (phase != GamePhase.PLAYING) return
        phase = GamePhase.GAME_OVER
        phaseElapsedTime = 0f
        player.isAlive = false
        player.respawnPhase = RespawnAnimPhase.VANISHING
        player.respawnTimer = RESPAWN_ANIM_DURATION
        deathCount += 1
        onDeathCountChanged?.invoke(deathCount)
        onPhaseChanged?.invoke(phase)

        if (deathCount % 3 == 0) {
            pickRandomTheme()
        }

        screenShakeTimer = SHAKE_DURATION
        soundEffects?.playDeath()
        spawnBloodExplosion(
            player.centerX,
            min(player.centerY, Stage1Data.WORLD_HEIGHT - 20f)
        )
    }

    internal fun triggerStageClear() {
        if (phase != GamePhase.PLAYING) return
        phase = GamePhase.STAGE_CLEARED
        phaseElapsedTime = 0f
        soundEffects?.playStageClear()
        onPhaseChanged?.invoke(phase)
        val door = World2StagesData.Stage20.victoryExitDoor
        spawnCelebrationConfetti(
            door.left + door.width * 0.5f,
            door.top + door.height * 0.4f
        )
    }

    private fun spawnBloodExplosion(cx: Float, cy: Float) {
        val bloodColors = intArrayOf(
            0xFFFF1E3C.toInt(),
            0xFFD90429.toInt(),
            0xFF9B001D.toInt(),
            0xFFFF4D6D.toInt()
        )
        for (i in 0 until 54) {
            val angle = rng.nextFloat() * (Math.PI.toFloat() * 2f)
            val speed = 130f + rng.nextFloat() * 430f
            val vx = kotlin.math.cos(angle) * speed
            val vy = kotlin.math.sin(angle) * speed - 180f
            val life = 0.65f + rng.nextFloat() * 0.75f
            bloodParticles.add(
                BloodParticle(
                    x = cx,
                    y = cy,
                    vx = vx,
                    vy = vy,
                    size = 3.5f + rng.nextFloat() * 5.5f,
                    color = bloodColors[i % bloodColors.size],
                    life = life,
                    maxLife = life
                )
            )
        }
    }

    private fun spawnJumpDust(x: Float, y: Float) {
        for (i in 0 until 6) {
            sparks.add(
                SparkParticle(
                    x = x + (rng.nextFloat() - 0.5f) * 16f,
                    y = y - 2f,
                    vx = (rng.nextFloat() - 0.5f) * 90f,
                    vy = -20f - rng.nextFloat() * 50f,
                    size = 3f + rng.nextFloat() * 2.5f,
                    color = 0xFF94A3B8.toInt(),
                    life = 0.22f,
                    maxLife = 0.22f
                )
            )
        }
    }

    private fun spawnImpactSparks(x: Float, y: Float) {
        val colors = intArrayOf(0xFF38BDF8.toInt(), 0xFFFFFFFF.toInt(), 0xFFFACC15.toInt())
        for (i in 0 until 8) {
            val angle = rng.nextFloat() * (Math.PI.toFloat() * 2f)
            val speed = 70f + rng.nextFloat() * 170f
            val life = 0.18f + rng.nextFloat() * 0.14f
            sparks.add(
                SparkParticle(
                    x = x,
                    y = y,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    size = 2.5f + rng.nextFloat() * 2.5f,
                    color = colors[i % colors.size],
                    life = life,
                    maxLife = life
                )
            )
        }
    }

    private fun spawnSaveSparks(x: Float, y: Float) {
        val colors = intArrayOf(0xFF2EE66B.toInt(), 0xFF86EFAC.toInt(), 0xFFFFFFFF.toInt())
        for (i in 0 until 18) {
            val angle = rng.nextFloat() * (Math.PI.toFloat() * 2f)
            val speed = 80f + rng.nextFloat() * 210f
            val life = 0.30f + rng.nextFloat() * 0.25f
            sparks.add(
                SparkParticle(
                    x = x,
                    y = y,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    size = 3f + rng.nextFloat() * 3f,
                    color = colors[i % colors.size],
                    life = life,
                    maxLife = life
                )
            )
        }
    }

    private fun spawnCelebrationConfetti(cx: Float, cy: Float) {
        val colors = intArrayOf(
            0xFF2EE66B.toInt(),
            0xFF38BDF8.toInt(),
            0xFFFACC15.toInt(),
            0xFFF472B6.toInt(),
            0xFFFFFFFF.toInt()
        )
        for (i in 0 until 64) {
            val angle = rng.nextFloat() * (Math.PI.toFloat() * 2f)
            val speed = 140f + rng.nextFloat() * 380f
            val life = 1.4f + rng.nextFloat() * 1.2f
            sparks.add(
                SparkParticle(
                    x = cx,
                    y = cy,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed - 200f,
                    size = 4f + rng.nextFloat() * 4.5f,
                    color = colors[i % colors.size],
                    life = life,
                    maxLife = life
                )
            )
        }
    }

    private fun updateParticles(dt: Float) {
        val solids = currentSolidPlatforms()
        val bloodIt = bloodParticles.iterator()
        while (bloodIt.hasNext()) {
            val p = bloodIt.next()
            p.life -= dt
            p.vy += 1250f * dt
            p.x += p.vx * dt
            p.y += p.vy * dt

            if (p.vy > 0f && bloodStains.size < 45) {
                for (plat in solids) {
                    if (p.x >= plat.left && p.x <= plat.right && p.y >= plat.top && p.y <= plat.top + 16f) {
                        bloodStains.add(
                            BloodStain(
                                x = p.x - p.size,
                                y = plat.top,
                                width = p.size * 2.2f,
                                height = 5f,
                                color = p.color
                            )
                        )
                        p.vy *= -0.22f
                        p.vx *= 0.45f
                        p.y = plat.top - 1f
                        break
                    }
                }
            }

            if (p.life <= 0f || p.y > Stage1Data.WORLD_HEIGHT + 60f) {
                bloodIt.remove()
            }
        }

        val sparkIt = sparks.iterator()
        while (sparkIt.hasNext()) {
            val s = sparkIt.next()
            s.life -= dt
            s.vy += if (phase == GamePhase.STAGE_CLEARED) 420f * dt else 200f * dt
            s.x += s.vx * dt
            s.y += s.vy * dt
            if (s.life <= 0f) {
                sparkIt.remove()
            }
        }
    }

    private fun rectsOverlap(
        l1: Float, t1: Float, r1: Float, b1: Float,
        l2: Float, t2: Float, r2: Float, b2: Float
    ): Boolean {
        return l1 < r2 && r1 > l2 && t1 < b2 && b1 > t2
    }

    companion object {
        const val MAX_STAGE = StageProgressPreferences.MAX_STAGE
        const val MOVE_SPEED = 310f
        const val AIR_MOVE_SPEED = 341f
        const val GRAVITY = 1650f
        const val MAX_FALL_SPEED = 980f
        const val MAX_REVERSE_RISE_SPEED = 620f
        const val ZERO_G_MAX_FALL_SPEED = 240f
        const val JUMP_VELOCITY = -680f
        const val DOUBLE_JUMP_VELOCITY = -560f
        const val ZERO_G_JUMP_VELOCITY = -348f
        const val ZERO_G_DOUBLE_JUMP_VELOCITY = -300f
        const val REVERSE_GRAVITY_DOWN_THRUST = 465f
        const val COYOTE_TIME = 0.120f
        const val JUMP_BUFFER_TIME = 0.095f
        const val CORNER_FORGIVENESS_PX = 6f
        const val RESPAWN_ANIM_DURATION = 0.25f
        const val SHAKE_DURATION = 0.28f
        const val SHAKE_MAGNITUDE = 14f
    }
}
