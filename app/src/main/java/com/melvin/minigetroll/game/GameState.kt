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
    private val soundEffects: SoundEffects? = null,
    private val onDeathCountChanged: ((Int) -> Unit)? = null,
    private val onStageChanged: ((currentStage: Int, unlockedStage: Int) -> Unit)? = null,
    private val onThemeChanged: ((BackgroundTheme) -> Unit)? = null
) {
    var currentStage: Int = initialStage.coerceIn(1, MAX_STAGE)
        private set

    var unlockedStage: Int = maxOf(initialUnlockedStage, currentStage).coerceIn(1, MAX_STAGE)
        private set

    var currentTheme: BackgroundTheme = BackgroundTheme.MIDNIGHT_CYBER
        private set

    var phase: GamePhase = GamePhase.PLAYING
        private set

    var deathCount: Int = 0
        private set

    val player = PlayerState()
    val saveBox = SaveBoxState()

    // Stage 1 trap states
    val fakeFloor = FakeFloorState()
    val flyingGallon = FlyingGallonState()
    val popupSpikes = PopupSpikesState()

    // Stage 2 trap states
    val movingSpikes = MovingSpikesState()
    val slammingBlock = SlammingBlockState()
    val movingDoor = MovingDoorState()

    // Stage 3 trap states
    val invisibleBlocks = Stage3Data.invisibleBlockerBlocks.map { InvisibleBlockState(it) }
    val fakeSaveBox = FakeSaveBoxState()
    val ambushGallon = AmbushGallonState()
    var isInReverseGravity: Boolean = false
        private set

    // World 1 Stages 4..10 trap states
    val dynamicGallons = mutableListOf<DynamicGallon>()
    var stage4GallonTimer: Float = 0.7f
    var stage4GallonHighNext: Boolean = false
    val stage4Bridge = DisappearingBridgeState(World1StagesData.Stage4.disappearingBridge)

    var activeConveyorPush: Float = 0f
        private set
    var stage5CeilingSpikeY: Float = World1StagesData.Stage5.CEILING_SPIKES_INIT_Y
    var stage5CeilingSpikeTriggered: Boolean = false

    val stage6MazeBlocks = World1StagesData.Stage6.invisibleMazeBlocks.map { InvisibleBlockState(it) }
    var stage6FakeExitTriggered: Boolean = false
    var stage6FakeExitDropY: Float = 0f
    var stage6FakeExitDropVy: Float = 0f

    val stage8Crumbles = World1StagesData.Stage8.crumblePlatforms.map { CrumblePlatformState(it) }
    var stage8RainTimer: Float = 0.65f
    var stage8RainLaneIdx: Int = 0

    val stage9Lasers = World1StagesData.Stage9.lasers.map { LaserBeamState(it) }
    var stage9WallActive: Boolean = false
    var stage9WallX: Float = World1StagesData.Stage9.WALL_START_X

    val stage10Floors = World1StagesData.Stage10.droppableFloors.map { DroppableFloorState(it) }
    val boss = BossState()
    val shockwaves = mutableListOf<ShockwaveProjectile>()
    var bossDropFloorIdx: Int = 0

    // World 2 Stages 11..20 trap states
    val stage11Saws = World2StagesData.Stage11.saws.map {
        SawbladeState(it.startX, it.startY, it.speedX, it.speedY, it.minX, it.maxX, it.minY, it.maxY, it.radius)
    }
    val stage11CeilingSaw = CeilingSawState()
    var portalCooldown: Float = 0f
    var isControlsReversed: Boolean = false
        private set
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
    val stage19Saws = World2StagesData.Stage19.saws.map {
        SawbladeState(it.startX, it.startY, it.speedX, it.speedY, it.minX, it.maxX, it.minY, it.maxY, it.radius)
    }
    val cyberBoss = CyberCoreBossState()
    val electricOrbs = mutableListOf<ElectricOrbProjectile>()

    val bullets = mutableListOf<Bullet>()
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

    // Unified multi-tiered chamber state (Stages 1..20)
    var chamberConfig: ChamberConfig = ChamberConfig()
    val colorGates = mutableListOf<ColorGateState>()
    val colorSwitches = mutableListOf<ColorSwitchState>()
    val extendingSpikes = mutableListOf<ExtendingSpikeState>()
    val fakeM9Saves = mutableListOf<FakeM9SaveState>()
    val shiftingWalls = mutableListOf<ShiftingWallState>()
    val activatedTriggerIds = mutableSetOf<String>()
    val activatedTriggerIdsAtSave = mutableSetOf<String>()

    // Environmental betrayal trap state (Stages 1..20)
    val killerTrees = mutableListOf<KillerTreeState>()
    val apples = mutableListOf<AppleProjectile>()
    val explosiveSaves = mutableListOf<ExplosiveSaveState>()
    val rotatingWalls = mutableListOf<RotatingWallState>()
    var rainbowAppleRoom: RainbowAppleRoomState? = null
    var baitPortalPitfall: BaitPortalPitfallState? = null
    var cameraTiltDegrees: Float = 0f

    private val rng = Random(System.nanoTime())

    init {
        resetStageInternal(clearSaveBox = true)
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

    fun restoreProgress(stage: Int, unlocked: Int) {
        currentStage = stage.coerceIn(1, MAX_STAGE)
        unlockedStage = maxOf(unlocked, currentStage).coerceIn(1, MAX_STAGE)
        stageBannerTimer = 0f
        stageBannerText = ""
        resetStageInternal(clearSaveBox = true)
    }

    fun selectStage(stage: Int) {
        val target = stage.coerceIn(1, MAX_STAGE)
        currentStage = target
        unlockedStage = maxOf(unlockedStage, target)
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

        if (clearSaveBox) {
            saveBox.isSaved = false
            saveBox.flashTimer = 0f
            activatedTriggerIdsAtSave.clear()
        }

        configureSaveBoxForStage()
        ChamberLogic.loadChamber(
            engine = this,
            stage = currentStage,
            preserveCheckpointTriggers = !clearSaveBox && saveBox.isSaved
        )

        val useCheckpoint = (currentStage in 2..9 || currentStage in 11..19) && saveBox.isSaved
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
            shootCooldown = 0f
            muzzleFlashTimer = 0f
            walkAnimTimer = 0f
            isAlive = true
        }

        // Reset Stage 1 traps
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

        // Reset Stage 2 traps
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

        // Reset Stage 3 traps
        for (block in invisibleBlocks) block.revealTimer = 0f
        fakeSaveBox.apply {
            x = if (currentStage == 4) World1StagesData.Stage4.FAKE_SAVE_X else Stage3Data.FAKE_SAVE_X
            y = if (currentStage == 4) World1StagesData.Stage4.FAKE_SAVE_Y else Stage3Data.FAKE_SAVE_Y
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

        // Reset Stages 4..10 traps
        dynamicGallons.clear()
        stage4GallonTimer = 0.7f
        stage4GallonHighNext = false
        stage4Bridge.apply {
            steppedOn = false
            timer = 0f
            gone = false
        }

        activeConveyorPush = 0f
        stage5CeilingSpikeY = World1StagesData.Stage5.CEILING_SPIKES_INIT_Y
        stage5CeilingSpikeTriggered = false

        for (block in stage6MazeBlocks) block.revealTimer = 0f
        stage6FakeExitTriggered = false
        stage6FakeExitDropY = 0f
        stage6FakeExitDropVy = 0f

        for (c in stage8Crumbles) {
            c.steppedOn = false
            c.timer = 0f
            c.gone = false
            c.respawnTimer = 0f
        }
        stage8RainTimer = 0.65f
        stage8RainLaneIdx = 0

        for (laser in stage9Lasers) {
            laser.cycleTimer = 0f
            laser.isActive = false
            laser.isWarning = false
        }
        stage9WallActive = false
        stage9WallX = World1StagesData.Stage9.WALL_START_X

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
        }
        shockwaves.clear()
        bossDropFloorIdx = 0

        // Reset World 2 Stages 11..20 traps
        World2StagesData.Stage11.saws.forEachIndexed { idx, spec ->
            stage11Saws[idx].apply {
                x = spec.startX; y = spec.startY; vx = spec.speedX; vy = spec.speedY; angle = 0f
            }
        }
        stage11CeilingSaw.apply {
            x = World2StagesData.Stage11.CEILING_SAW_X
            y = World2StagesData.Stage11.CEILING_SAW_REST_Y
            triggered = false
            vy = 0f
            angle = 0f
        }
        portalCooldown = 0f
        isControlsReversed = false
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
                blockDestroyed = false
                mineX = spec.blockRect.left + spec.mineOffsetX
                mineY = spec.blockRect.top + spec.mineOffsetY
                mineDropping = false
                mineVy = 0f
            }
        }
        stage18FloorShifted = (currentStage == 18 && saveBox.isSaved)
        stage18ShiftOffset = if (stage18FloorShifted) World2StagesData.Stage18.SHIFT_AMOUNT_Y else 0f
        World2StagesData.Stage19.saws.forEachIndexed { idx, spec ->
            stage19Saws[idx].apply {
                x = spec.startX; y = spec.startY; vx = spec.speedX; vy = spec.speedY; angle = 0f
            }
        }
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
        }
        electricOrbs.clear()

        bullets.clear()
        bloodParticles.clear()
        bloodStains.clear()
        sparks.clear()

        screenShakeTimer = 0f
        screenShakeOffsetX = 0f
        screenShakeOffsetY = 0f
    }

    private fun configureSaveBoxForStage() {
        when (currentStage) {
            2 -> setSaveBox(Stage2Data.SAVE_BOX_X, Stage2Data.SAVE_BOX_Y, Stage2Data.SAVE_RESPAWN_X, Stage2Data.SAVE_RESPAWN_Y)
            3 -> setSaveBox(Stage3Data.SAVE_BOX_X, Stage3Data.SAVE_BOX_Y, Stage3Data.SAVE_RESPAWN_X, Stage3Data.SAVE_RESPAWN_Y)
            4 -> setSaveBox(World1StagesData.Stage4.REAL_SAVE_X, World1StagesData.Stage4.REAL_SAVE_Y, World1StagesData.Stage4.REAL_SAVE_RESPAWN_X, World1StagesData.Stage4.REAL_SAVE_RESPAWN_Y)
            5 -> setSaveBox(World1StagesData.Stage5.SAVE_X, World1StagesData.Stage5.SAVE_Y, World1StagesData.Stage5.SAVE_RESPAWN_X, World1StagesData.Stage5.SAVE_RESPAWN_Y)
            6 -> setSaveBox(World1StagesData.Stage6.SAVE_X, World1StagesData.Stage6.SAVE_Y, World1StagesData.Stage6.SAVE_RESPAWN_X, World1StagesData.Stage6.SAVE_RESPAWN_Y)
            7 -> setSaveBox(World1StagesData.Stage7.SAVE_X, World1StagesData.Stage7.SAVE_Y, World1StagesData.Stage7.SAVE_RESPAWN_X, World1StagesData.Stage7.SAVE_RESPAWN_Y)
            8 -> setSaveBox(World1StagesData.Stage8.SAVE_X, World1StagesData.Stage8.SAVE_Y, World1StagesData.Stage8.SAVE_RESPAWN_X, World1StagesData.Stage8.SAVE_RESPAWN_Y)
            9 -> setSaveBox(World1StagesData.Stage9.SAVE_X, World1StagesData.Stage9.SAVE_Y, World1StagesData.Stage9.SAVE_RESPAWN_X, World1StagesData.Stage9.SAVE_RESPAWN_Y)
            11 -> setSaveBox(World2StagesData.Stage11.SAVE_X, World2StagesData.Stage11.SAVE_Y, World2StagesData.Stage11.SAVE_RESPAWN_X, World2StagesData.Stage11.SAVE_RESPAWN_Y)
            12 -> setSaveBox(World2StagesData.Stage12.SAVE_X, World2StagesData.Stage12.SAVE_Y, World2StagesData.Stage12.SAVE_RESPAWN_X, World2StagesData.Stage12.SAVE_RESPAWN_Y)
            13 -> setSaveBox(World2StagesData.Stage13.SAVE_X, World2StagesData.Stage13.SAVE_Y, World2StagesData.Stage13.SAVE_RESPAWN_X, World2StagesData.Stage13.SAVE_RESPAWN_Y)
            14 -> setSaveBox(World2StagesData.Stage14.SAVE_X, World2StagesData.Stage14.SAVE_Y, World2StagesData.Stage14.SAVE_RESPAWN_X, World2StagesData.Stage14.SAVE_RESPAWN_Y)
            15 -> setSaveBox(World2StagesData.Stage15.SAVE_X, World2StagesData.Stage15.SAVE_Y, World2StagesData.Stage15.SAVE_RESPAWN_X, World2StagesData.Stage15.SAVE_RESPAWN_Y)
            16 -> setSaveBox(World2StagesData.Stage16.SAVE_X, World2StagesData.Stage16.SAVE_Y, World2StagesData.Stage16.SAVE_RESPAWN_X, World2StagesData.Stage16.SAVE_RESPAWN_Y)
            17 -> setSaveBox(World2StagesData.Stage17.SAVE_X, World2StagesData.Stage17.SAVE_Y, World2StagesData.Stage17.SAVE_RESPAWN_X, World2StagesData.Stage17.SAVE_RESPAWN_Y)
            18 -> setSaveBox(World2StagesData.Stage18.SAVE_X, World2StagesData.Stage18.SAVE_Y, World2StagesData.Stage18.SAVE_RESPAWN_X, World2StagesData.Stage18.SAVE_RESPAWN_Y)
            19 -> setSaveBox(World2StagesData.Stage19.SAVE_X, World2StagesData.Stage19.SAVE_Y, World2StagesData.Stage19.SAVE_RESPAWN_X, World2StagesData.Stage19.SAVE_RESPAWN_Y)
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
            1 -> Stage1Data.PLAYER_START_X to Stage1Data.PLAYER_START_Y
            2 -> Stage2Data.PLAYER_START_X to Stage2Data.PLAYER_START_Y
            3 -> Stage3Data.PLAYER_START_X to Stage3Data.PLAYER_START_Y
            4 -> World1StagesData.Stage4.START_X to World1StagesData.Stage4.START_Y
            5 -> World1StagesData.Stage5.START_X to World1StagesData.Stage5.START_Y
            6 -> World1StagesData.Stage6.START_X to World1StagesData.Stage6.START_Y
            7 -> World1StagesData.Stage7.START_X to World1StagesData.Stage7.START_Y
            8 -> World1StagesData.Stage8.START_X to World1StagesData.Stage8.START_Y
            9 -> World1StagesData.Stage9.START_X to World1StagesData.Stage9.START_Y
            10 -> World1StagesData.Stage10.START_X to World1StagesData.Stage10.START_Y
            11 -> World2StagesData.Stage11.START_X to World2StagesData.Stage11.START_Y
            12 -> World2StagesData.Stage12.START_X to World2StagesData.Stage12.START_Y
            13 -> World2StagesData.Stage13.START_X to World2StagesData.Stage13.START_Y
            14 -> World2StagesData.Stage14.START_X to World2StagesData.Stage14.START_Y
            15 -> World2StagesData.Stage15.START_X to World2StagesData.Stage15.START_Y
            16 -> World2StagesData.Stage16.START_X to World2StagesData.Stage16.START_Y
            17 -> World2StagesData.Stage17.START_X to World2StagesData.Stage17.START_Y
            18 -> World2StagesData.Stage18.START_X to World2StagesData.Stage18.START_Y
            19 -> World2StagesData.Stage19.START_X to World2StagesData.Stage19.START_Y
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
        for (block in currentInvisibleBlocks()) {
            if (block.revealTimer > 0f) {
                block.revealTimer = max(0f, block.revealTimer - dt)
            }
        }

        updateScreenShake(dt)
        updateParticles(dt)

        if (phase != GamePhase.PLAYING) {
            return
        }

        ChamberLogic.updateChamber(this, dt)
        updatePlayer(dt, input)
        updateBullets(dt)
        when (currentStage) {
            1 -> {
                updateStage1Traps(dt)
                checkStage1HazardsAndExit()
            }
            2 -> {
                updateStage2Traps(dt)
                checkStage2HazardsAndExit()
            }
            3 -> {
                updateStage3Traps(dt)
                checkStage3HazardsAndExit()
            }
            in 4..10 -> {
                World1StageLogic.updateTraps(this, dt)
                World1StageLogic.checkHazardsAndExit(this)
            }
            else -> {
                World2StageLogic.updateTraps(this, dt)
                World2StageLogic.checkHazardsAndExit(this)
            }
        }
    }

    internal fun currentSolidPlatforms(): List<Stage1Data.PlatformRect> {
        val base = when (currentStage) {
            1 -> Stage1Data.solidPlatforms
            2 -> Stage2Data.solidPlatforms
            3 -> Stage3Data.solidPlatforms
            4 -> World1StagesData.Stage4.solids
            5 -> World1StagesData.Stage5.solids
            6 -> World1StagesData.Stage6.solids
            7 -> World1StagesData.Stage7.solids
            8 -> World1StagesData.Stage8.solids
            9 -> World1StagesData.Stage9.solids
            10 -> listOf(World1StagesData.Stage10.leftSafeFloor, World1StagesData.Stage10.bossPedestal) +
                World1StagesData.Stage10.upperPlatforms
            11 -> World2StagesData.Stage11.solids
            12 -> World2StagesData.Stage12.solids
            13 -> World2StagesData.Stage13.solids
            14 -> World2StagesData.Stage14.solids
            15 -> World2StagesData.Stage15.solids
            16 -> World2StagesData.Stage16.solids
            17 -> World2StagesData.Stage17.solids
            18 -> World2StagesData.Stage18.fixedSolids + World2StagesData.Stage18.shiftableSolids.map {
                Stage1Data.PlatformRect(it.left, it.top + stage18ShiftOffset, it.right, it.bottom + stage18ShiftOffset)
            }
            19 -> World2StagesData.Stage19.solids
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
            3 -> invisibleBlocks
            6 -> stage6MazeBlocks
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
        return when (currentStage) {
            3 -> player.centerX in Stage3Data.GRAVITY_ZONE_LEFT..Stage3Data.GRAVITY_ZONE_RIGHT &&
                player.bottom > Stage3Data.GRAVITY_ZONE_TOP &&
                player.top < Stage3Data.GRAVITY_ZONE_BOTTOM
            7 -> World1StagesData.Stage7.gravityZones.any { z ->
                player.centerX in z.left..z.right &&
                    player.bottom > z.top &&
                    player.top < z.bottom
            }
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
        isControlsReversed = currentStage == 15 && rectsOverlap(
            player.left, player.top, player.right, player.bottom,
            World2StagesData.Stage15.glitchZone.left,
            World2StagesData.Stage15.glitchZone.top,
            World2StagesData.Stage15.glitchZone.right,
            World2StagesData.Stage15.glitchZone.bottom
        )
        val moveDir = if (isControlsReversed) -rawMoveDir else rawMoveDir

        player.vx = moveDir * MOVE_SPEED
        if (moveDir > 0f) player.facingRight = true
        else if (moveDir < 0f) player.facingRight = false

        if (moveDir != 0f && player.isGrounded) {
            player.walkAnimTimer += dt * 12f
        } else {
            player.walkAnimTimer = 0f
        }

        isInReverseGravity = isInsideReverseGravityZone()
        isInZeroGravity = currentStage == 17 && rectsOverlap(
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

        // Shooting
        player.shootCooldown = max(0f, player.shootCooldown - dt)
        player.muzzleFlashTimer = max(0f, player.muzzleFlashTimer - dt)
        if ((input.shootJustPressed || input.shootHeld) && player.shootCooldown <= 0f && bullets.size < MAX_BULLETS) {
            val dir = if (player.facingRight) 1f else -1f
            val spawnX = if (player.facingRight) player.right + 2f else player.left - 2f
            val spawnY = player.top + player.height * 0.46f
            bullets.add(Bullet(x = spawnX, y = spawnY, vx = dir * BULLET_SPEED))
            player.shootCooldown = SHOOT_COOLDOWN
            player.muzzleFlashTimer = 0.06f
            soundEffects?.playShoot()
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

        // Horizontal movement (including Stage 5 conveyor push when grounded on conveyor)
        val effectiveVx = player.vx + if (player.isGrounded) activeConveyorPush else 0f
        player.x += effectiveVx * dt
        player.x = player.x.coerceIn(0f, Stage1Data.WORLD_WIDTH - player.width)

        val solids = currentSolidPlatforms()
        for (plat in solids) {
            resolveHorizontalRect(plat.left, plat.top, plat.right, plat.bottom, effectiveVx)
        }

        resolveExtraHorizontalCollisions(effectiveVx)

        // Vertical movement
        val prevBottom = player.bottom
        val prevTop = player.top
        player.y += player.vy * dt
        player.isGrounded = false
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

        resolveExtraVerticalCollisions(prevBottom, prevTop)
        BetrayalTrapLogic.resolveRotatingWallCollisions(this)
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

    private fun resolveExtraHorizontalCollisions(effectiveVx: Float) {
        for (gate in colorGates) {
            if (!gate.unlocked) {
                val r = gate.spec.rect
                resolveHorizontalRect(r.left, r.top, r.right, r.bottom, effectiveVx)
            }
        }
        when (currentStage) {
            2 -> {
                if (slammingBlock.slamPhase != SlamPhase.SLAMMING) {
                    resolveHorizontalRect(slammingBlock.left, slammingBlock.top, slammingBlock.right, slammingBlock.bottom, effectiveVx)
                }
            }
            3, 6 -> {
                for (inv in currentInvisibleBlocks()) {
                    val r = inv.rect
                    if (resolveHorizontalRect(r.left, r.top, r.right, r.bottom, effectiveVx)) {
                        inv.revealTimer = 0.75f
                    }
                }
                if (currentStage == 6 && stage6FakeExitDropY < 180f) {
                    val f = World1StagesData.Stage6.fakeExitFloor
                    resolveHorizontalRect(f.left, f.top + stage6FakeExitDropY, f.right, f.bottom + stage6FakeExitDropY, effectiveVx)
                }
            }
            4 -> {
                if (!stage4Bridge.gone) {
                    val r = stage4Bridge.rect
                    resolveHorizontalRect(r.left, r.top, r.right, r.bottom, effectiveVx)
                }
            }
            5 -> {
                for (conv in World1StagesData.Stage5.conveyors) {
                    val r = conv.rect
                    resolveHorizontalRect(r.left, r.top, r.right, r.bottom, effectiveVx)
                }
            }
            8 -> {
                for (c in stage8Crumbles) {
                    if (!c.gone) {
                        val r = c.rect
                        resolveHorizontalRect(r.left, r.top, r.right, r.bottom, effectiveVx)
                    }
                }
            }
            10 -> {
                for (f in stage10Floors) {
                    if (f.isSolid) {
                        resolveHorizontalRect(f.rect.left, f.currentTop, f.rect.right, f.currentBottom, effectiveVx)
                    }
                }
            }
            16 -> {
                if (!stage16TiltingFloor.collapsed) {
                    val r = stage16TiltingFloor.rect
                    resolveHorizontalRect(r.left, r.top + stage16TiltingFloor.yOffset, r.right, r.bottom + stage16TiltingFloor.yOffset, effectiveVx)
                }
            }
            17 -> {
                for (h in stage17Holders) {
                    if (!h.blockDestroyed) {
                        val r = h.blockRect
                        resolveHorizontalRect(r.left, r.top, r.right, r.bottom, effectiveVx)
                    }
                }
            }
        }
    }

    private fun resolveExtraVerticalCollisions(prevBottom: Float, prevTop: Float) {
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
            1 -> {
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
            2 -> {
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
            3, 6 -> {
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
                if (currentStage == 6 && stage6FakeExitDropY < 180f) {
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
            4 -> {
                if (!stage4Bridge.gone) {
                    val r = stage4Bridge.rect
                    if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, r.top, r.right, r.bottom)) {
                        if (player.vy >= 0f && prevBottom <= r.top + 14f) {
                            player.y = r.top - player.height
                            player.vy = 0f
                            player.isGrounded = true
                            player.jumpsRemaining = 2
                            stage4Bridge.steppedOn = true
                        }
                    }
                }
            }
            5 -> {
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
            8 -> {
                for (c in stage8Crumbles) {
                    if (!c.gone) {
                        val r = c.rect
                        if (rectsOverlap(player.left, player.top, player.right, player.bottom, r.left, r.top, r.right, r.bottom)) {
                            if (player.vy >= 0f && prevBottom <= r.top + 14f) {
                                player.y = r.top - player.height
                                player.vy = 0f
                                player.isGrounded = true
                                player.jumpsRemaining = 2
                                c.steppedOn = true
                            } else if (player.vy < 0f && prevTop >= r.bottom - 14f) {
                                player.y = r.bottom
                                player.vy = 0f
                            }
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
            16 -> {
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
            17 -> {
                for (h in stage17Holders) {
                    if (!h.blockDestroyed) {
                        val r = h.blockRect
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
            }
        }
    }

    private fun updateBullets(dt: Float) {
        val solids = currentSolidPlatforms()
        val iterator = bullets.iterator()
        while (iterator.hasNext()) {
            val b = iterator.next()
            b.x += b.vx * dt
            if (b.x < -20f || b.x > Stage1Data.WORLD_WIDTH + 20f) {
                iterator.remove()
                continue
            }

            if (ChamberLogic.handleBulletHitsChamber(this, b)) {
                iterator.remove()
                continue
            }

            if (currentStage >= 11) {
                if (World2StageLogic.updateBulletsForWorld2(this, b, solids)) {
                    iterator.remove()
                }
                continue
            }

            if (currentStage in 4..10) {
                if (World1StageLogic.updateBulletsForStages4To10(this, b, solids)) {
                    iterator.remove()
                }
                continue
            }

            // Stage 2 & Stage 3 real Save Box activation
            if ((currentStage == 2 || currentStage == 3) &&
                b.x + b.radius >= saveBox.left && b.x - b.radius <= saveBox.right &&
                b.y + b.radius >= saveBox.top && b.y - b.radius <= saveBox.bottom
            ) {
                activateSaveBox()
                iterator.remove()
                continue
            }

            // Stage 3 Trap 3: Decoy "SAVE?" box triggers horizontal 5GAL gallon ambush!
            if (currentStage == 3 &&
                b.x + b.radius >= fakeSaveBox.left && b.x - b.radius <= fakeSaveBox.right &&
                b.y + b.radius >= fakeSaveBox.top && b.y - b.radius <= fakeSaveBox.bottom
            ) {
                if (!fakeSaveBox.triggered) {
                    fakeSaveBox.triggered = true
                    fakeSaveBox.flashTimer = 0.65f
                    ambushGallon.active = true
                    ambushGallon.x = Stage3Data.AMBUSH_GALLON_START_X
                    ambushGallon.y = Stage3Data.AMBUSH_GALLON_Y
                    soundEffects?.playTrapTrigger()
                }
                spawnImpactSparks(b.x, b.y)
                iterator.remove()
                continue
            }

            var hit = false
            for (plat in solids) {
                if (b.x + b.radius >= plat.left && b.x - b.radius <= plat.right &&
                    b.y + b.radius >= plat.top && b.y - b.radius <= plat.bottom
                ) {
                    hit = true
                    break
                }
            }

            when (currentStage) {
                1 -> {
                    if (!hit && b.x + b.radius >= fakeFloor.left && b.x - b.radius <= fakeFloor.right &&
                        b.y + b.radius >= fakeFloor.top && b.y - b.radius <= fakeFloor.bottom
                    ) {
                        hit = true
                    }
                    if (!hit && b.x + b.radius >= flyingGallon.left && b.x - b.radius <= flyingGallon.right &&
                        b.y + b.radius >= flyingGallon.top && b.y - b.radius <= flyingGallon.bottom
                    ) {
                        hit = true
                        flyingGallon.wobbleTimer = 0.12f
                    }
                }
                2 -> {
                    if (!hit && b.x + b.radius >= slammingBlock.left && b.x - b.radius <= slammingBlock.right &&
                        b.y + b.radius >= slammingBlock.top && b.y - b.radius <= slammingBlock.bottom
                    ) {
                        hit = true
                    }
                }
                else -> {
                    if (!hit && ambushGallon.active &&
                        b.x + b.radius >= ambushGallon.left && b.x - b.radius <= ambushGallon.right &&
                        b.y + b.radius >= ambushGallon.top && b.y - b.radius <= ambushGallon.bottom
                    ) {
                        hit = true
                    }
                }
            }

            if (hit) {
                spawnImpactSparks(b.x, b.y)
                iterator.remove()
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
        ChamberLogic.activateTriggerId(this, "s18_shift")
        activatedTriggerIdsAtSave.add("s18_shift")
        screenShakeTimer = 0.22f
        stageBannerTimer = 2.0f
        stageBannerText = "HUD GLITCH: FLOOR SHIFTED +80PX!"
        soundEffects?.playTrapTrigger()
    }

    internal fun triggerStage4FakeSaveExplosion() {
        if (!fakeSaveBox.triggered) {
            fakeSaveBox.triggered = true
            fakeSaveBox.flashTimer = 0.5f
            soundEffects?.playTrapTrigger()
            val cx = fakeSaveBox.left + fakeSaveBox.size * 0.5f
            val cy = fakeSaveBox.top + fakeSaveBox.size * 0.5f
            for (i in 0 until 14) {
                val angle = (i / 14f) * (Math.PI.toFloat() * 2f)
                sparks.add(
                    SparkParticle(
                        x = cx,
                        y = cy,
                        vx = kotlin.math.cos(angle) * 260f,
                        vy = kotlin.math.sin(angle) * 260f,
                        size = 4.5f,
                        color = 0xFFFF1E3C.toInt(),
                        life = 0.35f,
                        maxLife = 0.35f
                    )
                )
            }
        }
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

    private fun updateStage1Traps(dt: Float) {
        if (fakeFloor.triggered) {
            fakeFloor.triggerTimer += dt
            fakeFloor.vy = min(1300f, fakeFloor.vy + 2200f * dt)
            fakeFloor.top += fakeFloor.vy * dt
            fakeFloor.bottom += fakeFloor.vy * dt
            fakeFloor.shakeOffset = if (fakeFloor.triggerTimer < 0.15f) {
                (rng.nextFloat() * 2f - 1f) * 3.5f
            } else 0f
        }

        if (!flyingGallon.triggered) {
            if (player.right > Stage1Data.GALLON_TRIGGER_LEFT &&
                player.left < Stage1Data.GALLON_TRIGGER_RIGHT &&
                player.bottom <= Stage1Data.GALLON_LAND_Y + 14f
            ) {
                flyingGallon.triggered = true
                flyingGallon.vy = 290f
                soundEffects?.playTrapTrigger()
            }
        } else if (!flyingGallon.landed) {
            flyingGallon.vy = min(1600f, flyingGallon.vy + 2650f * dt)
            flyingGallon.y += flyingGallon.vy * dt
            val landY = Stage1Data.GALLON_LAND_Y
            if (flyingGallon.bottom >= landY) {
                flyingGallon.y = landY - flyingGallon.height
                flyingGallon.vy = 0f
                flyingGallon.landed = true
                screenShakeTimer = 0.10f
                spawnImpactSparks(flyingGallon.left + flyingGallon.width * 0.5f, landY)
            }
        }
        if (flyingGallon.wobbleTimer > 0f) {
            flyingGallon.wobbleTimer = max(0f, flyingGallon.wobbleTimer - dt)
        }

        if (!popupSpikes.triggered &&
            player.bottom > 520f &&
            player.right >= Stage1Data.POPUP_SPIKES_TRIGGER_X
        ) {
            popupSpikes.triggered = true
            soundEffects?.playTrapTrigger()
        }
        if (popupSpikes.triggered && popupSpikes.currentHeight < Stage1Data.popupSpikesSpec.spikeHeight) {
            popupSpikes.currentHeight = min(
                Stage1Data.popupSpikesSpec.spikeHeight,
                popupSpikes.currentHeight + 650f * dt
            )
        }
    }

    private fun updateStage2Traps(dt: Float) {
        movingSpikes.x += movingSpikes.vx * dt
        if (movingSpikes.x <= movingSpikes.minX) {
            movingSpikes.x = movingSpikes.minX
            movingSpikes.vx = Stage2Data.MOVING_SPIKES_SPEED
        } else if (movingSpikes.x >= movingSpikes.maxX) {
            movingSpikes.x = movingSpikes.maxX
            movingSpikes.vx = -Stage2Data.MOVING_SPIKES_SPEED
        }

        when (slammingBlock.slamPhase) {
            SlamPhase.IDLE -> {
                if (player.right > Stage2Data.SLAM_BLOCK_TRIGGER_LEFT &&
                    player.left < Stage2Data.SLAM_BLOCK_TRIGGER_RIGHT &&
                    player.bottom in 270f..(Stage2Data.SLAM_BLOCK_FLOOR_Y + 8f)
                ) {
                    slammingBlock.slamPhase = SlamPhase.SLAMMING
                    slammingBlock.vy = 360f
                    soundEffects?.playTrapTrigger()
                }
            }
            SlamPhase.SLAMMING -> {
                slammingBlock.vy = min(1700f, slammingBlock.vy + 2800f * dt)
                slammingBlock.y += slammingBlock.vy * dt
                if (slammingBlock.y >= slammingBlock.maxY) {
                    slammingBlock.y = slammingBlock.maxY
                    slammingBlock.vy = 0f
                    slammingBlock.slamPhase = SlamPhase.PAUSED
                    slammingBlock.pauseTimer = 0.35f
                    screenShakeTimer = 0.12f
                    spawnImpactSparks(
                        slammingBlock.left + slammingBlock.width * 0.5f,
                        Stage2Data.SLAM_BLOCK_FLOOR_Y
                    )
                }
            }
            SlamPhase.PAUSED -> {
                slammingBlock.pauseTimer -= dt
                if (slammingBlock.pauseTimer <= 0f) {
                    slammingBlock.slamPhase = SlamPhase.RISING
                    slammingBlock.vy = -120f
                }
            }
            SlamPhase.RISING -> {
                slammingBlock.y += slammingBlock.vy * dt
                if (slammingBlock.y <= slammingBlock.restY) {
                    slammingBlock.y = slammingBlock.restY
                    slammingBlock.vy = 0f
                    slammingBlock.slamPhase = SlamPhase.IDLE
                }
            }
        }

        if (!movingDoor.triggered && player.right >= movingDoor.left - Stage2Data.DOOR_TRIGGER_DISTANCE) {
            movingDoor.triggered = true
            movingDoor.pitCoverVy = 180f
            soundEffects?.playTrapTrigger()
        }

        if (movingDoor.triggered) {
            if (movingDoor.left < Stage2Data.DOOR_TARGET_LEFT) {
                movingDoor.left = min(Stage2Data.DOOR_TARGET_LEFT, movingDoor.left + 740f * dt)
            }
            if (movingDoor.top > Stage2Data.DOOR_TARGET_TOP) {
                movingDoor.top = max(Stage2Data.DOOR_TARGET_TOP, movingDoor.top - 110f * dt)
            }
            if (movingDoor.pitCoverVisible) {
                movingDoor.pitCoverVy = min(1400f, movingDoor.pitCoverVy + 2400f * dt)
                movingDoor.pitCoverTop += movingDoor.pitCoverVy * dt
                movingDoor.pitCoverBottom += movingDoor.pitCoverVy * dt
            }
        }
    }

    private fun updateStage3Traps(dt: Float) {
        if (ambushGallon.active) {
            ambushGallon.x += ambushGallon.vx * dt
            if (ambushGallon.right < -40f) {
                ambushGallon.active = false
            }
        }
    }

    private fun checkStage1HazardsAndExit() {
        val pLeft = player.left + 4f
        val pRight = player.right - 4f
        val pTop = player.top + 3f
        val pBottom = player.bottom - 2f

        if (!ChamberLogic.checkVerticalScreenWrap(this) && player.top > Stage1Data.WORLD_HEIGHT + 16f) {
            triggerDeath()
            return
        }

        if (ChamberLogic.checkChamberHazards(this)) return

        if (rectsOverlap(pLeft, pTop, pRight, pBottom, flyingGallon.left + 5f, flyingGallon.top + 6f, flyingGallon.right - 5f, flyingGallon.bottom - 4f)) {
            triggerDeath()
            return
        }

        if (popupSpikes.currentHeight >= 8f) {
            val spec = Stage1Data.popupSpikesSpec
            if (rectsOverlap(pLeft, pTop, pRight, pBottom, spec.left + 6f, spec.baseY - popupSpikes.currentHeight + 6f, spec.right - 6f, spec.baseY)) {
                triggerDeath()
                return
            }
        }

        for (strip in Stage1Data.pitSpikes) {
            if (rectsOverlap(pLeft, pTop, pRight, pBottom, strip.left + 5f, strip.baseY - strip.spikeHeight + 6f, strip.right - 5f, strip.baseY)) {
                triggerDeath()
                return
            }
        }

        val door = Stage1Data.exitDoor
        if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
            advanceToNextStage(nextStage = 2, banner = "STAGE 1 CLEARED!  WELCOME TO STAGE 2")
        }
    }

    private fun checkStage2HazardsAndExit() {
        val pLeft = player.left + 4f
        val pRight = player.right - 4f
        val pTop = player.top + 3f
        val pBottom = player.bottom - 2f

        if (!ChamberLogic.checkVerticalScreenWrap(this) && player.top > Stage1Data.WORLD_HEIGHT + 16f) {
            triggerDeath()
            return
        }

        if (ChamberLogic.checkChamberHazards(this)) return

        if (rectsOverlap(pLeft, pTop, pRight, pBottom, movingSpikes.x + 5f, movingSpikes.baseY - movingSpikes.spikeHeight + 6f, movingSpikes.right - 5f, movingSpikes.baseY)) {
            triggerDeath()
            return
        }

        if (slammingBlock.slamPhase == SlamPhase.SLAMMING &&
            rectsOverlap(pLeft, pTop, pRight, pBottom, slammingBlock.left + 4f, slammingBlock.top + 4f, slammingBlock.right - 4f, slammingBlock.bottom - 2f)
        ) {
            triggerDeath()
            return
        }

        if (movingDoor.triggered) {
            val pit = Stage2Data.hiddenPitSpikes
            if (rectsOverlap(pLeft, pTop, pRight, pBottom, pit.left + 5f, pit.baseY - pit.spikeHeight + 6f, pit.right - 5f, pit.baseY)) {
                triggerDeath()
                return
            }
        }

        if (rectsOverlap(pLeft, pTop, pRight, pBottom, movingDoor.left + 8f, movingDoor.top + 8f, movingDoor.right - 8f, movingDoor.bottom)) {
            advanceToNextStage(nextStage = 3, banner = "STAGE 2 CLEARED!  WELCOME TO STAGE 3")
        }
    }

    private fun checkStage3HazardsAndExit() {
        val pLeft = player.left + 4f
        val pRight = player.right - 4f
        val pTop = player.top + 3f
        val pBottom = player.bottom - 2f

        if (!ChamberLogic.checkVerticalScreenWrap(this) && player.top > Stage1Data.WORLD_HEIGHT + 16f) {
            triggerDeath()
            return
        }

        if (ChamberLogic.checkChamberHazards(this)) return

        val cs = Stage3Data.ceilingSpikes
        if (rectsOverlap(pLeft, pTop, pRight, pBottom, cs.left + 5f, cs.baseY, cs.right - 5f, cs.baseY + cs.spikeHeight - 6f)) {
            triggerDeath()
            return
        }

        if (ambushGallon.active &&
            rectsOverlap(pLeft, pTop, pRight, pBottom, ambushGallon.left + 5f, ambushGallon.top + 6f, ambushGallon.right - 5f, ambushGallon.bottom - 4f)
        ) {
            triggerDeath()
            return
        }

        val door = Stage3Data.exitDoor
        if (rectsOverlap(pLeft, pTop, pRight, pBottom, door.left + 8f, door.top + 8f, door.right - 8f, door.bottom)) {
            advanceToNextStage(nextStage = 4, banner = "STAGE 3 CLEARED!  WELCOME TO STAGE 4")
        }
    }

    internal fun advanceToNextStage(nextStage: Int, banner: String) {
        soundEffects?.playStageClear()
        currentStage = nextStage.coerceIn(1, MAX_STAGE)
        unlockedStage = maxOf(unlockedStage, currentStage)
        pickRandomTheme()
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
        deathCount += 1
        onDeathCountChanged?.invoke(deathCount)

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
        const val GRAVITY = 1650f
        const val MAX_FALL_SPEED = 980f
        const val MAX_REVERSE_RISE_SPEED = 620f
        const val ZERO_G_MAX_FALL_SPEED = 240f
        const val JUMP_VELOCITY = -575f
        const val DOUBLE_JUMP_VELOCITY = -525f
        const val ZERO_G_JUMP_VELOCITY = -295f
        const val ZERO_G_DOUBLE_JUMP_VELOCITY = -265f
        const val REVERSE_GRAVITY_DOWN_THRUST = 465f
        const val COYOTE_TIME = 0.085f
        const val JUMP_BUFFER_TIME = 0.095f
        const val BULLET_SPEED = 780f
        const val SHOOT_COOLDOWN = 0.16f
        const val MAX_BULLETS = 6
        const val SHAKE_DURATION = 0.28f
        const val SHAKE_MAGNITUDE = 14f
    }
}
