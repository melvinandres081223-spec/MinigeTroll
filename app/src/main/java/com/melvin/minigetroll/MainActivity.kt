package com.melvin.minigetroll

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.melvin.minigetroll.controls.ControlConfig
import com.melvin.minigetroll.controls.ControlPreferences
import com.melvin.minigetroll.controls.StageProgress
import com.melvin.minigetroll.controls.StageProgressPreferences
import com.melvin.minigetroll.game.BackgroundTheme
import com.melvin.minigetroll.game.GamePhase
import com.melvin.minigetroll.game.GameSurfaceView
import com.melvin.minigetroll.game.World1StagesData
import com.melvin.minigetroll.game.World2StagesData

class MainActivity : Activity() {

    private lateinit var controlPrefs: ControlPreferences
    private lateinit var stagePrefs: StageProgressPreferences
    private lateinit var currentConfig: ControlConfig
    private var stageProgress = StageProgress()

    private lateinit var rootLayout: FrameLayout
    private lateinit var gameSurfaceView: GameSurfaceView
    private lateinit var topHudBar: LinearLayout
    private lateinit var backToHubButton: Button
    private lateinit var stageBadgeTextView: TextView
    private lateinit var deathsTextView: TextView

    private lateinit var editModeBanner: LinearLayout
    private lateinit var settingsOverlay: FrameLayout
    private lateinit var stageSelectorOverlay: FrameLayout
    private val stageButtons = mutableListOf<Button>()
    private lateinit var world1TabBtn: Button
    private lateinit var world2TabBtn: Button
    private var selectedWorldTab = 1
    private lateinit var cycleThemeBtn: Button
    private lateinit var muteSwitch: Switch
    private lateinit var sizeLabel: TextView
    private lateinit var sizeSeekBar: SeekBar
    private lateinit var opacityLabel: TextView
    private lateinit var opacitySeekBar: SeekBar

    private var isSettingsOpen = false
    private var isStageSelectOpen = false
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureFullscreenImmersive()

        controlPrefs = ControlPreferences(this)
        stagePrefs = StageProgressPreferences(this)
        currentConfig = controlPrefs.load()
        stageProgress = stagePrefs.load()

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#181A20"))
        }

        gameSurfaceView = GameSurfaceView(this).apply {
            applyControlConfig(currentConfig)
            applyStageProgress(stageProgress.currentStage, stageProgress.unlockedStage)
            callbacks = object : GameSurfaceView.GameCallbacks {
                override fun onDeathCountUpdated(deaths: Int) {
                    deathsTextView.text = "DEATHS: $deaths"
                }

                override fun onControlLayoutSaved(config: ControlConfig) {
                    currentConfig = config
                    controlPrefs.save(config)
                }

                override fun onStageUpdated(currentStage: Int, unlockedStage: Int) {
                    stageProgress = StageProgress(unlockedStage = unlockedStage, currentStage = currentStage)
                    stagePrefs.save(unlockedStage, currentStage)
                    val inHub = gameSurfaceView.getPhase() == GamePhase.HUB
                    stageBadgeTextView.text = if (inHub) "STAGE HUB" else "STAGE $currentStage"
                    backToHubButton.visibility = if (inHub) View.GONE else View.VISIBLE
                    syncStageSelectorButtons()
                }

                override fun onThemeUpdated(theme: BackgroundTheme) {
                    updateCycleThemeLabel(theme)
                }

                override fun onPhaseChanged(phase: GamePhase) {
                    val inHub = phase == GamePhase.HUB
                    backToHubButton.visibility = if (inHub) View.GONE else View.VISIBLE
                    stageBadgeTextView.text = if (inHub) "STAGE HUB" else "STAGE ${stageProgress.currentStage}"
                }
            }
        }
        rootLayout.addView(
            gameSurfaceView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        topHudBar = buildTopHudBar()
        rootLayout.addView(
            topHudBar,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        )

        editModeBanner = buildEditModeBanner().apply { visibility = View.GONE }
        rootLayout.addView(
            editModeBanner,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            )
        )

        settingsOverlay = buildSettingsOverlay().apply { visibility = View.GONE }
        rootLayout.addView(
            settingsOverlay,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        stageSelectorOverlay = buildStageSelectorOverlay().apply { visibility = View.GONE }
        rootLayout.addView(
            stageSelectorOverlay,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        applyCutoutSafeInsets()
        setContentView(rootLayout)
    }

    private fun configureFullscreenImmersive() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun applyCutoutSafeInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.systemBars()
            )
            val padH = maxOf(dp(12), bars.left, bars.right)
            val padTop = maxOf(dp(8), bars.top)
            topHudBar.setPadding(padH, padTop, padH, dp(4))
            (editModeBanner.layoutParams as FrameLayout.LayoutParams).topMargin = padTop
            insets
        }
    }

    private fun buildTopHudBar(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(4))
        }

        backToHubButton = Button(this).apply {
            text = "◀ BACK"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAllCaps = false
            background = pillDrawable("#CC1E222D", "#E2E8F0")
            minimumWidth = dp(48)
            minimumHeight = dp(48)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            contentDescription = "Back to Stage Hub"
            tag = "back_to_hub_button"
            visibility = View.GONE
            setOnClickListener {
                gameSurfaceView.openHub()
                gameSurfaceView.requestFocus()
            }
        }

        stageBadgeTextView = TextView(this).apply {
            text = "STAGE HUB"
            setTextColor(Color.parseColor("#38BDF8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            background = pillDrawable("#CC11141C", "#38BDF8")
            setPadding(dp(12), dp(6), dp(12), dp(6))
        }

        deathsTextView = TextView(this).apply {
            text = "DEATHS: 0"
            setTextColor(Color.parseColor("#FF4D6D"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            background = pillDrawable("#CC11141C", "#FF4D6D")
            setPadding(dp(12), dp(6), dp(12), dp(6))
        }

        val spacer = View(this)

        val retryButton = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            minimumWidth = dp(48)
            minimumHeight = dp(48)
            background = pillDrawable("#CC1E222D", "#FACC15")
            setPadding(dp(12), dp(6), dp(12), dp(6))
            contentDescription = "Retry Stage"
            tag = "retry_button"
            isClickable = true
            isFocusable = true
            setOnClickListener {
                gameSurfaceView.retryStage()
                gameSurfaceView.requestFocus()
            }

            val icon = ImageView(context).apply {
                setImageResource(R.drawable.ic_retry)
                setColorFilter(Color.parseColor("#FACC15"))
            }
            addView(icon, LinearLayout.LayoutParams(dp(18), dp(18)))

            val label = TextView(context).apply {
                text = "RETRY"
                setTextColor(Color.parseColor("#FACC15"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                setPadding(dp(6), 0, 0, 0)
            }
            addView(label)
        }

        val settingsButton = ImageButton(this).apply {
            setImageResource(R.drawable.ic_settings_gear)
            setColorFilter(Color.WHITE)
            background = pillDrawable("#CC1E222D", "#64748B")
            minimumWidth = dp(48)
            minimumHeight = dp(48)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(10), dp(10), dp(10), dp(10))
            contentDescription = "Settings"
            tag = "settings_button"
            setOnClickListener { openSettings() }
        }

        bar.addView(backToHubButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(48)
        ).apply { marginEnd = dp(10) })
        bar.addView(stageBadgeTextView)
        bar.addView(deathsTextView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = dp(10) })
        bar.addView(spacer, LinearLayout.LayoutParams(0, 0, 1f))
        bar.addView(retryButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(48)
        ).apply { marginEnd = dp(10) })
        bar.addView(settingsButton, LinearLayout.LayoutParams(dp(48), dp(48)))

        return bar
    }

    private fun buildEditModeBanner(): LinearLayout {
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillDrawable("#EE11141C", "#FACC15")
            setPadding(dp(14), dp(6), dp(10), dp(6))
        }

        val info = TextView(this).apply {
            text = "DRAG BUTTONS TO REPOSITION"
            setTextColor(Color.parseColor("#FACC15"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val resetBtn = retroButton("RESET", "#64748B", "#E2E8F0") {
            currentConfig = currentConfig.resetLayoutToDefault()
            saveAndApplyConfig()
            syncSettingsWidgets()
        }

        val doneBtn = retroButton("DONE", "#2EE66B", "#0F172A") {
            exitEditMode(reopenSettings = true)
        }

        banner.addView(info)
        banner.addView(resetBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(40)
        ).apply { marginStart = dp(12) })
        banner.addView(doneBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(40)
        ).apply { marginStart = dp(8) })
        return banner
    }

    private fun buildSettingsOverlay(): FrameLayout {
        val backdrop = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#880B0D12"))
            isClickable = true
            isFocusable = true
            setOnClickListener { closeSettings() }
        }

        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = true
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = pillDrawable("#F21E222D", "#38BDF8", cornerRadiusDp = 16)
            setPadding(dp(20), dp(16), dp(20), dp(18))
            isClickable = true
        }

        // Header row
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "SETTINGS & CONTROLS"
            setTextColor(Color.parseColor("#38BDF8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val closeBtn = retroButton("✕", "#334155", "#FFFFFF") {
            closeSettings()
        }.apply {
            contentDescription = "Close Settings"
            minimumWidth = dp(48)
            minimumHeight = dp(48)
        }
        header.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(closeBtn, LinearLayout.LayoutParams(dp(48), dp(48)))
        card.addView(header)

        // Mute Audio row
        val muteRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(10))
        }
        val muteText = TextView(this).apply {
            text = "Mute 8-Bit Sound Effects"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        muteSwitch = Switch(this).apply {
            isChecked = currentConfig.isMuted
            minimumHeight = dp(48)
            contentDescription = "Mute Sound Effects"
            setOnCheckedChangeListener { _, isChecked ->
                currentConfig = currentConfig.copy(isMuted = isChecked)
                saveAndApplyConfig()
            }
        }
        muteRow.addView(muteText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        muteRow.addView(muteSwitch)
        card.addView(muteRow)

        // Button Size Slider (70% to 150%)
        sizeLabel = TextView(this).apply {
            setTextColor(Color.parseColor("#E2E8F0"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        card.addView(sizeLabel)

        sizeSeekBar = SeekBar(this).apply {
            max = ControlConfig.MAX_SIZE_PERCENT - ControlConfig.MIN_SIZE_PERCENT
            minimumHeight = dp(48)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val percent = ControlConfig.MIN_SIZE_PERCENT + progress
                    sizeLabel.text = "Button Size: $percent%"
                    if (fromUser) {
                        currentConfig = currentConfig.copy(sizePercent = percent)
                        saveAndApplyConfig()
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        card.addView(sizeSeekBar, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) })

        // Button Opacity Slider (20% to 100%)
        opacityLabel = TextView(this).apply {
            setTextColor(Color.parseColor("#E2E8F0"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        card.addView(opacityLabel)

        opacitySeekBar = SeekBar(this).apply {
            max = ControlConfig.MAX_OPACITY_PERCENT - ControlConfig.MIN_OPACITY_PERCENT
            minimumHeight = dp(48)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val percent = ControlConfig.MIN_OPACITY_PERCENT + progress
                    opacityLabel.text = "Button Opacity: $percent%"
                    if (fromUser) {
                        currentConfig = currentConfig.copy(opacityPercent = percent)
                        saveAndApplyConfig()
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        card.addView(opacitySeekBar, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) })

        // Action buttons row 1: Stages + Edit Touch Layout
        val actionRow1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val stagesBtn = retroButton("STAGES", "#A855F7", "#FFFFFF") {
            openStageSelector()
        }
        val editLayoutBtn = retroButton("EDIT TOUCH LAYOUT", "#38BDF8", "#0F172A") {
            enterEditMode()
        }
        actionRow1.addView(stagesBtn, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(8) })
        actionRow1.addView(editLayoutBtn, LinearLayout.LayoutParams(0, dp(48), 1f))
        card.addView(actionRow1, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(10) })

        // Action buttons row 2: Swap Hands + Reset to Default
        val actionRow2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val swapHandsBtn = retroButton("SWAP LEFT/RIGHT HANDS", "#F59E0B", "#0F172A") {
            currentConfig = currentConfig.swappedHands()
            saveAndApplyConfig()
        }
        val resetBtn = retroButton("RESET TO DEFAULT", "#475569", "#FFFFFF") {
            currentConfig = currentConfig.resetLayoutToDefault()
            saveAndApplyConfig()
            syncSettingsWidgets()
        }
        actionRow2.addView(swapHandsBtn, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(8) })
        actionRow2.addView(resetBtn, LinearLayout.LayoutParams(0, dp(48), 1f))
        card.addView(actionRow2, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(10) })

        cycleThemeBtn = retroButton("CYCLE THEME: MIDNIGHT CYBER", "#1E293B", "#38BDF8") {
            val next = gameSurfaceView.cycleTheme()
            updateCycleThemeLabel(next)
        }.apply {
            background = pillDrawable("#1E293B", "#38BDF8", cornerRadiusDp = 10)
        }
        card.addView(cycleThemeBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(48)
        ).apply { bottomMargin = dp(10) })

        val resumeBtn = retroButton("RESUME GAME", "#2EE66B", "#0F172A") {
            closeSettings()
        }
        card.addView(resumeBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(48)
        ).apply { bottomMargin = dp(10) })

        val gamepadHint = TextView(this).apply {
            text = "Gamepad: D-Pad/L-Stick Move • A/Cross Jump • Start/Select Retry"
            setTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        card.addView(gamepadHint)

        scroll.addView(card)

        val modalLp = FrameLayout.LayoutParams(dp(500), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER).apply {
            setMargins(dp(16), dp(16), dp(16), dp(16))
        }
        backdrop.addView(scroll, modalLp)
        syncSettingsWidgets()
        return backdrop
    }

    private fun buildStageSelectorOverlay(): FrameLayout {
        val backdrop = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#AA0B0D12"))
            isClickable = true
            isFocusable = true
            setOnClickListener { closeStageSelector() }
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = pillDrawable("#F21E222D", "#A855F7", cornerRadiusDp = 16)
            setPadding(dp(20), dp(14), dp(20), dp(14))
            isClickable = true
        }

        val title = TextView(this).apply {
            text = "SELECT STAGE"
            setTextColor(Color.parseColor("#A855F7"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        card.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) })

        // World 1 & World 2 Tabs
        val tabRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        world1TabBtn = retroButton("WORLD 1: 1-10", "#1D4ED8", "#FFFFFF") {
            selectedWorldTab = 1
            syncStageSelectorButtons()
        }.apply { tag = "world1_tab_btn" }
        world2TabBtn = retroButton("WORLD 2: 11-20", "#1E293B", "#94A3B8") {
            selectedWorldTab = 2
            syncStageSelectorButtons()
        }.apply { tag = "world2_tab_btn" }

        tabRow.addView(world1TabBtn, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(8) })
        tabRow.addView(world2TabBtn, LinearLayout.LayoutParams(0, dp(48), 1f))
        card.addView(tabRow, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(10) })

        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = true
        }
        val listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        stageButtons.clear()
        for (stage in 1..StageProgressPreferences.MAX_STAGE) {
            val btn = retroButton("", "#1E293B", "#FFFFFF") {
                switchToStage(stage)
            }.apply {
                tag = "stage_select_btn_$stage"
            }
            stageButtons.add(btn)
            listContainer.addView(btn, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply { bottomMargin = dp(8) })
        }
        scroll.addView(listContainer)

        card.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        ).apply { bottomMargin = dp(10) })

        val backBtn = retroButton("BACK TO SETTINGS", "#475569", "#FFFFFF") {
            closeStageSelector()
        }
        card.addView(backBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(48)
        ))

        val maxCardH = minOf(dp(340), (resources.displayMetrics.heightPixels * 0.88f).toInt())
        backdrop.addView(
            card,
            FrameLayout.LayoutParams(dp(500), maxCardH, Gravity.CENTER).apply {
                setMargins(dp(16), dp(10), dp(16), dp(10))
            }
        )
        syncStageSelectorButtons()
        return backdrop
    }

    private fun syncStageSelectorButtons() {
        if (stageButtons.size < StageProgressPreferences.MAX_STAGE) return

        val w1Selected = selectedWorldTab == 1
        world1TabBtn.background = pillDrawable(
            if (w1Selected) "#1D4ED8" else "#111827",
            if (w1Selected) "#38BDF8" else "#475569",
            cornerRadiusDp = 10
        )
        world1TabBtn.setTextColor(Color.parseColor(if (w1Selected) "#FFFFFF" else "#94A3B8"))

        world2TabBtn.background = pillDrawable(
            if (!w1Selected) "#7E22CE" else "#111827",
            if (!w1Selected) "#E879F9" else "#475569",
            cornerRadiusDp = 10
        )
        world2TabBtn.setTextColor(Color.parseColor(if (!w1Selected) "#FFFFFF" else "#94A3B8"))

        for (index in 0 until StageProgressPreferences.MAX_STAGE) {
            val stage = index + 1
            val btn = stageButtons[index]
            val matchesTab = if (w1Selected) stage in 1..10 else stage in 11..20
            btn.visibility = if (matchesTab) View.VISIBLE else View.GONE
            if (!matchesTab) continue

            val name = World1StagesData.stageNames[stage]
                ?: World2StagesData.stageNames[stage]
                ?: "STAGE $stage"
            val isUnlocked = stage <= stageProgress.unlockedStage
            val isCurrent = stage == stageProgress.currentStage
            val isCleared = stage < stageProgress.unlockedStage

            val status = when {
                !isUnlocked -> "LOCKED"
                isCurrent -> "PLAYING"
                isCleared -> "CLEARED"
                else -> "UNLOCKED"
            }

            btn.text = "STAGE $stage: $name  [$status]"
            btn.isEnabled = isUnlocked
            btn.alpha = if (isUnlocked) 1.0f else 0.45f
            btn.setTextColor(Color.parseColor(if (isUnlocked) "#FFFFFF" else "#94A3B8"))

            val fillHex = when {
                !isUnlocked -> "#111827"
                isCurrent -> "#1D4ED8"
                isCleared -> "#14532D"
                else -> "#1E293B"
            }
            val strokeHex = when {
                !isUnlocked -> "#334155"
                isCurrent -> "#38BDF8"
                isCleared -> "#2EE66B"
                else -> "#A855F7"
            }
            btn.background = pillDrawable(fillHex, strokeHex, cornerRadiusDp = 10)
        }
    }

    private fun updateCycleThemeLabel(theme: BackgroundTheme) {
        if (::cycleThemeBtn.isInitialized) {
            cycleThemeBtn.text = "CYCLE THEME: ${theme.displayName.uppercase()}"
        }
    }

    private fun syncSettingsWidgets() {
        muteSwitch.isChecked = currentConfig.isMuted
        sizeSeekBar.progress = currentConfig.sizePercent - ControlConfig.MIN_SIZE_PERCENT
        sizeLabel.text = "Button Size: ${currentConfig.sizePercent}%"
        opacitySeekBar.progress = currentConfig.opacityPercent - ControlConfig.MIN_OPACITY_PERCENT
        opacityLabel.text = "Button Opacity: ${currentConfig.opacityPercent}%"
        updateCycleThemeLabel(gameSurfaceView.getCurrentTheme())
    }

    private fun saveAndApplyConfig() {
        controlPrefs.save(currentConfig)
        gameSurfaceView.applyControlConfig(currentConfig)
    }

    private fun openSettings() {
        isSettingsOpen = true
        isStageSelectOpen = false
        isEditMode = false
        stageSelectorOverlay.visibility = View.GONE
        editModeBanner.visibility = View.GONE
        topHudBar.visibility = View.GONE
        syncSettingsWidgets()
        settingsOverlay.visibility = View.VISIBLE
        gameSurfaceView.setEditMode(false)
        gameSurfaceView.setPaused(true)
    }

    private fun closeSettings() {
        isSettingsOpen = false
        isStageSelectOpen = false
        settingsOverlay.visibility = View.GONE
        stageSelectorOverlay.visibility = View.GONE
        topHudBar.visibility = View.VISIBLE
        gameSurfaceView.setPaused(false)
        gameSurfaceView.requestFocus()
    }

    private fun openStageSelector() {
        isSettingsOpen = false
        isStageSelectOpen = true
        selectedWorldTab = if (stageProgress.currentStage > 10) 2 else 1
        settingsOverlay.visibility = View.GONE
        syncStageSelectorButtons()
        stageSelectorOverlay.visibility = View.VISIBLE
    }

    private fun closeStageSelector() {
        isStageSelectOpen = false
        stageSelectorOverlay.visibility = View.GONE
        openSettings()
    }

    private fun switchToStage(stage: Int) {
        gameSurfaceView.selectStage(stage)
        closeSettings()
    }

    private fun enterEditMode() {
        isSettingsOpen = false
        isStageSelectOpen = false
        isEditMode = true
        settingsOverlay.visibility = View.GONE
        stageSelectorOverlay.visibility = View.GONE
        topHudBar.visibility = View.GONE
        editModeBanner.visibility = View.VISIBLE
        gameSurfaceView.setPaused(true)
        gameSurfaceView.setEditMode(true)
    }

    private fun exitEditMode(reopenSettings: Boolean) {
        isEditMode = false
        editModeBanner.visibility = View.GONE
        gameSurfaceView.setEditMode(false)
        saveAndApplyConfig()
        if (reopenSettings) {
            openSettings()
        } else {
            topHudBar.visibility = View.VISIBLE
            gameSurfaceView.setPaused(false)
            gameSurfaceView.requestFocus()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            isEditMode -> exitEditMode(reopenSettings = true)
            isStageSelectOpen -> closeStageSelector()
            isSettingsOpen -> closeSettings()
            else -> super.onBackPressed()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (!isSettingsOpen && !isStageSelectOpen && !isEditMode) {
            val handled = when (event.action) {
                KeyEvent.ACTION_DOWN -> gameSurfaceView.handleKeyDown(event.keyCode, event)
                KeyEvent.ACTION_UP -> gameSurfaceView.handleKeyUp(event.keyCode)
                else -> false
            }
            if (handled) return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        if (!isSettingsOpen && !isStageSelectOpen && !isEditMode) {
            if (gameSurfaceView.handleMotionEvent(ev)) {
                return true
            }
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            configureFullscreenImmersive()
        }
    }

    override fun onPause() {
        super.onPause()
        gameSurfaceView.setPaused(true)
    }

    override fun onResume() {
        super.onResume()
        configureFullscreenImmersive()
        if (!isSettingsOpen && !isStageSelectOpen && !isEditMode) {
            gameSurfaceView.setPaused(false)
        }
    }

    override fun onDestroy() {
        gameSurfaceView.releaseResources()
        super.onDestroy()
    }

    private fun retroButton(
        text: String,
        bgHex: String,
        textHex: String,
        onClick: () -> Unit
    ): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.parseColor(textHex))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAllCaps = false
            background = pillDrawable(bgHex, bgHex, cornerRadiusDp = 10)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            minimumHeight = dp(40)
            setOnClickListener { onClick() }
        }
    }

    private fun pillDrawable(
        fillHex: String,
        strokeHex: String,
        cornerRadiusDp: Int = 12
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(cornerRadiusDp).toFloat()
            setColor(Color.parseColor(fillHex))
            setStroke(dp(2), Color.parseColor(strokeHex))
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
