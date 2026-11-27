package com.melvin.minigetroll.game

import android.content.Context
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.melvin.minigetroll.audio.SoundEffects
import com.melvin.minigetroll.controls.ControlButtonId
import com.melvin.minigetroll.controls.ControlConfig
import com.melvin.minigetroll.controls.InputTracker
import com.melvin.minigetroll.controls.NormalizedPoint
import kotlin.math.hypot
import kotlin.math.min

class GameSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SurfaceView(context, attrs), SurfaceHolder.Callback {

    interface GameCallbacks {
        fun onDeathCountUpdated(deaths: Int)
        fun onControlLayoutSaved(config: ControlConfig)
        fun onStageUpdated(currentStage: Int, unlockedStage: Int)
        fun onThemeUpdated(theme: BackgroundTheme)
        fun onPhaseChanged(phase: GamePhase)
    }

    var callbacks: GameCallbacks? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private val stateLock = Any()

    private val soundEffects = SoundEffects()
    private val engine = GameEngine(
        soundEffects = soundEffects,
        onDeathCountChanged = { count ->
            mainHandler.post { callbacks?.onDeathCountUpdated(count) }
        },
        onStageChanged = { stage, unlocked ->
            mainHandler.post { callbacks?.onStageUpdated(stage, unlocked) }
        },
        onThemeChanged = { theme ->
            mainHandler.post { callbacks?.onThemeUpdated(theme) }
        },
        onPhaseChanged = { phase ->
            mainHandler.post { callbacks?.onPhaseChanged(phase) }
        }
    )
    private val renderer = GameRenderer(resources.displayMetrics.density)
    private val inputTracker = InputTracker()

    private var controlConfig = ControlConfig()
    private var isPaused = false
    private var isEditMode = false
    private var draggingButton: ControlButtonId? = null
    private var dragPointerId: Int = MotionEvent.INVALID_POINTER_ID
    private var dragOffsetX: Float = 0f
    private var dragOffsetY: Float = 0f

    @Volatile
    private var renderThread: Thread? = null
    @Volatile
    private var isRunning = false

    init {
        holder.addCallback(this)
        isFocusable = true
        isFocusableInTouchMode = true
    }

    fun applyControlConfig(config: ControlConfig) {
        synchronized(stateLock) {
            controlConfig = config
            soundEffects.isMuted = config.isMuted
        }
    }

    fun applyStageProgress(currentStage: Int, unlockedStage: Int) {
        synchronized(stateLock) {
            engine.restoreProgress(currentStage, unlockedStage)
        }
    }

    fun selectStage(stage: Int) {
        synchronized(stateLock) {
            inputTracker.clearAll()
            engine.selectStage(stage)
        }
    }

    fun openHub() {
        synchronized(stateLock) {
            inputTracker.clearAll()
            engine.openHub()
        }
    }

    fun getPhase(): GamePhase {
        synchronized(stateLock) {
            return engine.phase
        }
    }

    fun cycleTheme(): BackgroundTheme {
        synchronized(stateLock) {
            return engine.cycleTheme()
        }
    }

    fun getCurrentTheme(): BackgroundTheme {
        synchronized(stateLock) {
            return engine.currentTheme
        }
    }

    fun setPaused(paused: Boolean) {
        synchronized(stateLock) {
            isPaused = paused
            if (paused) {
                inputTracker.clearAll()
            }
        }
    }

    fun setEditMode(editMode: Boolean) {
        synchronized(stateLock) {
            isEditMode = editMode
            draggingButton = null
            dragPointerId = MotionEvent.INVALID_POINTER_ID
            inputTracker.clearAll()
        }
    }

    fun retryStage() {
        synchronized(stateLock) {
            inputTracker.clearAll()
            engine.resetStage()
        }
    }

    fun releaseResources() {
        stopLoop()
        soundEffects.release()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        requestFocus()
        startLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        // Auto-scaling is computed dynamically per frame from Surface width & height.
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        stopLoop()
    }

    private fun startLoop() {
        if (isRunning) return
        isRunning = true
        val thread = Thread({
            var lastTimeNs = System.nanoTime()
            var accumulator = 0f

            while (isRunning) {
                val frameStartNs = System.nanoTime()
                val rawDt = (frameStartNs - lastTimeNs) / 1_000_000_000f
                lastTimeNs = frameStartNs
                val clampedDt = min(rawDt.coerceAtLeast(0f), 0.05f)

                synchronized(stateLock) {
                    if (!isPaused && !isEditMode) {
                        accumulator += clampedDt
                        while (accumulator >= FIXED_DT) {
                            val snapshot = inputTracker.consumeFrameSnapshot()
                            engine.update(FIXED_DT, snapshot)
                            accumulator -= FIXED_DT
                        }
                    } else {
                        accumulator = 0f
                    }
                }

                var canvas: Canvas? = null
                try {
                    canvas = holder.lockCanvas()
                    if (canvas != null) {
                        val w = canvas.width
                        val h = canvas.height
                        synchronized(stateLock) {
                            renderer.render(
                                canvas = canvas,
                                screenWidth = w,
                                screenHeight = h,
                                engine = engine,
                                controlConfig = controlConfig,
                                inputTracker = inputTracker,
                                isEditMode = isEditMode,
                                draggingButton = draggingButton
                            )
                        }
                    }
                } catch (_: Throwable) {
                    // Surface may be tearing down concurrently.
                } finally {
                    if (canvas != null) {
                        try {
                            holder.unlockCanvasAndPost(canvas)
                        } catch (_: Throwable) {
                        }
                    }
                }

                val elapsedNs = System.nanoTime() - frameStartNs
                val sleepNs = TARGET_FRAME_TIME_NS - elapsedNs
                if (sleepNs > 1_000_000L) {
                    try {
                        Thread.sleep(sleepNs / 1_000_000L, (sleepNs % 1_000_000L).toInt())
                    } catch (_: InterruptedException) {
                    }
                }
            }
        }, "MinigeGameLoop")
        renderThread = thread
        thread.start()
    }

    private fun stopLoop() {
        isRunning = false
        val thread = renderThread
        renderThread = null
        if (thread != null) {
            try {
                thread.join(500)
            } catch (_: InterruptedException) {
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (width <= 0 || height <= 0) return false

        synchronized(stateLock) {
            if (isEditMode) {
                return handleEditModeTouch(event)
            }

            if (isPaused) {
                return false
            }

            // Tapping anywhere on Game Over resets; Stage Cleared returns to Stage Hub
            if (engine.phase == GamePhase.GAME_OVER || engine.phase == GamePhase.STAGE_CLEARED) {
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    inputTracker.clearAll()
                    if (engine.phase == GamePhase.STAGE_CLEARED) {
                        engine.openHub()
                    } else {
                        engine.resetStage()
                    }
                    return true
                }
                return true
            }

            // In Hub, tapping directly on an unlocked stage door enters that stage immediately
            if (engine.phase == GamePhase.HUB && event.actionMasked == MotionEvent.ACTION_DOWN) {
                val scale = min(
                    width / Stage1Data.WORLD_WIDTH,
                    height / Stage1Data.WORLD_HEIGHT
                )
                if (scale > 0f) {
                    val worldPixelW = Stage1Data.WORLD_WIDTH * scale
                    val worldPixelH = Stage1Data.WORLD_HEIGHT * scale
                    val offsetX = (width - worldPixelW) * 0.5f
                    val offsetY = (height - worldPixelH) * 0.5f
                    val worldX = (event.x - offsetX) / scale
                    val worldY = (event.y - offsetY) / scale

                    for (stage in 1..engine.unlockedStage) {
                        val door = Stage1To8Data.Hub.doorRectForStage(stage)
                        if (worldX in (door.left - 8f)..(door.right + 8f) &&
                            worldY in (door.top - 8f)..(door.bottom + 8f)
                        ) {
                            inputTracker.clearAll()
                            engine.enterStageFromHub(stage)
                            return true
                        }
                    }
                }
            }

            // Active gameplay or Hub walking: multi-touch 3-button virtual control evaluation
            val geometries = renderer.computeButtonGeometries(width, height, controlConfig)
            val action = event.actionMasked
            val actionIndex = event.actionIndex

            var leftDown = false
            var rightDown = false
            var jumpDown = false

            for (i in 0 until event.pointerCount) {
                val isLifting = (action == MotionEvent.ACTION_UP ||
                    action == MotionEvent.ACTION_POINTER_UP ||
                    action == MotionEvent.ACTION_CANCEL) && i == actionIndex
                if (isLifting) continue

                val px = event.getX(i)
                val py = event.getY(i)

                for ((id, geo) in geometries) {
                    val hitRadius = geo.radius * 1.18f
                    if (hypot(px - geo.cx, py - geo.cy) <= hitRadius) {
                        when (id) {
                            ControlButtonId.LEFT -> leftDown = true
                            ControlButtonId.RIGHT -> rightDown = true
                            ControlButtonId.JUMP -> jumpDown = true
                        }
                    }
                }
            }

            inputTracker.touchLeft = leftDown
            inputTracker.touchRight = rightDown
            inputTracker.touchJump = jumpDown
            return true
        }
    }

    private fun handleEditModeTouch(event: MotionEvent): Boolean {
        val geometries = renderer.computeButtonGeometries(width, height, controlConfig)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val px = event.x
                val py = event.y
                var bestId: ControlButtonId? = null
                var bestDist = Float.MAX_VALUE
                for ((id, geo) in geometries) {
                    val d = hypot(px - geo.cx, py - geo.cy)
                    if (d <= geo.radius * 1.3f && d < bestDist) {
                        bestDist = d
                        bestId = id
                    }
                }
                if (bestId != null) {
                    val geo = geometries.getValue(bestId)
                    draggingButton = bestId
                    dragPointerId = event.getPointerId(0)
                    dragOffsetX = geo.cx - px
                    dragOffsetY = geo.cy - py
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val activeId = draggingButton ?: return true
                val idx = event.findPointerIndex(dragPointerId)
                if (idx < 0) return true
                val newCx = event.getX(idx) + dragOffsetX
                val newCy = event.getY(idx) + dragOffsetY
                val normX = (newCx / width.toFloat()).coerceIn(0.05f, 0.95f)
                val normY = (newCy / height.toFloat()).coerceIn(0.14f, 0.92f)
                val updatedMap = controlConfig.positions.toMutableMap()
                updatedMap[activeId] = NormalizedPoint(normX, normY)
                controlConfig = controlConfig.copy(positions = updatedMap)
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (draggingButton != null) {
                    draggingButton = null
                    dragPointerId = MotionEvent.INVALID_POINTER_ID
                    val snapshot = controlConfig
                    mainHandler.post { callbacks?.onControlLayoutSaved(snapshot) }
                }
                return true
            }
        }
        return true
    }

    fun handleKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        synchronized(stateLock) {
            if (isPaused || isEditMode) return false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                    inputTracker.padDpadLeft = true
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                    inputTracker.padDpadRight = true
                    return true
                }
                KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> {
                    if (event.repeatCount == 0) {
                        inputTracker.padJump = true
                    }
                    return true
                }
                KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_R -> {
                    if (event.repeatCount == 0 && engine.phase != GamePhase.HUB) {
                        inputTracker.clearAll()
                        if (engine.phase == GamePhase.STAGE_CLEARED) {
                            engine.openHub()
                        } else {
                            engine.resetStage()
                        }
                    }
                    return true
                }
            }
        }
        return false
    }

    fun handleKeyUp(keyCode: Int): Boolean {
        synchronized(stateLock) {
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                    inputTracker.padDpadLeft = false
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                    inputTracker.padDpadRight = false
                    return true
                }
                KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> {
                    inputTracker.padJump = false
                    return true
                }
            }
        }
        return false
    }

    fun handleMotionEvent(event: MotionEvent): Boolean {
        val isJoystickOrDpad = (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
            (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (event.source and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD
        if (!isJoystickOrDpad || event.action != MotionEvent.ACTION_MOVE) return false

        synchronized(stateLock) {
            if (isPaused || isEditMode) return false
            inputTracker.padAxisX = event.getAxisValue(MotionEvent.AXIS_X)
            inputTracker.padHatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            return true
        }
    }

    companion object {
        private const val FIXED_DT = 1f / 60f
        private const val TARGET_FRAME_TIME_NS = 16_666_667L
    }
}
