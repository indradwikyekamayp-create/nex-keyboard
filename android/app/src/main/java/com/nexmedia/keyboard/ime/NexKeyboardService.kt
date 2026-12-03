package com.nexmedia.keyboard.ime

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Rect
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.nexmedia.keyboard.MainActivity
import com.nexmedia.keyboard.R
import com.nexmedia.keyboard.data.ChatGender
import com.nexmedia.keyboard.data.KeySoundEngine
import com.nexmedia.keyboard.data.KeyboardConfig
import com.nexmedia.keyboard.data.KeyboardSettingsStore
import com.nexmedia.keyboard.data.KeyboardThemeEngine
import com.nexmedia.keyboard.data.LanguageItem
import com.nexmedia.keyboard.data.RelationStage
import com.nexmedia.keyboard.data.SupportedLanguages
import com.nexmedia.keyboard.data.TranslateTone
import com.nexmedia.keyboard.data.TranslationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class NexKeyboardService : InputMethodService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val translationRepo = TranslationRepository()

    private lateinit var rootView: View
    private lateinit var keysStage: KeysStageFrame
    private lateinit var swipeTrailView: SwipeTrailView
    private lateinit var keysContainer: LinearLayout
    private var bubblePopupWindow: PopupWindow? = null
    private var bubblePopupText: TextView? = null
    private var popupHideJob: Job? = null
    private val keyHitTargets = mutableListOf<KeyHitTarget>()
    private val swipeTrailChars = StringBuilder()
    private var activeHoverKey: KeyHitTarget? = null
    private var activeDropdownPopup: PopupWindow? = null
    private lateinit var translatePanel: View
    private lateinit var btnToggleTranslate: TextView
    private lateinit var btnEmojiMode: TextView
    private lateinit var btnSourceLang: TextView
    private lateinit var btnTargetLang: TextView
    private lateinit var btnGenderCycle: TextView
    private lateinit var btnStageCycle: TextView
    private lateinit var btnToneCycle: TextView
    private lateinit var txtTranslateSource: TextView
    private lateinit var txtTranslateResult: TextView
    private lateinit var txtSourceHeader: TextView
    private lateinit var txtTargetHeader: TextView
    private lateinit var txtCharCount: TextView
    private lateinit var quickSuggestionsContainer: LinearLayout
    private lateinit var translateFilterSection: View
    private lateinit var btnToggleFilter: TextView
    private var isFilterOpen: Boolean = false
    private lateinit var clipboardBanner: View
    private lateinit var txtClipboardTranslation: TextView
    private lateinit var toolbarStrip: LinearLayout
    private lateinit var btnVoiceInput: ImageView
    private var predictionStrip: LinearLayout? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListeningVoice: Boolean = false
    private var lastClipText: String = ""
    private var clipboardJob: Job? = null

    private var config: KeyboardConfig = KeyboardConfig()
    private var lastAppliedThemeId: String = ""
    private var lastSpaceTapMs: Long = 0L
    private var activeQuickPanel: String? = null // null | "theme" | "ai"
    private var spaceKeyView: TextView? = null
    private var recentEmojisRowView: LinearLayout? = null
    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "config_json_v2") {
            reloadConfigAndApply()
        }
    }

    private var mode: KeyboardMode = KeyboardMode.QWERTY
    private var isShifted: Boolean = false
    private var isCapsLock: Boolean = false
    private var lastShiftClickMs: Long = 0L

    private var isTranslateOpen: Boolean = false
    private var sourceLang: LanguageItem = SupportedLanguages.all[1] // ID
    private var targetLang: LanguageItem = SupportedLanguages.targets[1] // EN
    private var gender: ChatGender = ChatGender.FEMALE
    private var stage: RelationStage = RelationStage.PDKT
    private var tone: TranslateTone = TranslateTone.CHILL
    private val translateBuffer = StringBuilder()
    private var latestTranslatedText: String = ""
    private var translateJob: Job? = null
    private var backspaceRepeatJob: Job? = null
    private var selectedEmojiCategoryId: String = KeyboardLayoutEngine.emojiCategories.first().id
    private val recentEmojis = mutableListOf<String>()

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onCreateInputView(): View {
        configureImeWindow()
        rootView = layoutInflater.inflate(R.layout.keyboard_view, null)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val sysBars = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(0, 0, 0, dp(12) + sysBars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(rootView)
        keysStage = rootView.findViewById(R.id.keysStage)
        swipeTrailView = rootView.findViewById(R.id.swipeTrailView)
        keysContainer = rootView.findViewById(R.id.keysContainer)
        KeySoundEngine.init(this)
        setupGlideStage()
        translatePanel = rootView.findViewById(R.id.translatePanel)
        btnToggleTranslate = rootView.findViewById(R.id.btnToggleTranslate)
        btnEmojiMode = rootView.findViewById(R.id.btnEmojiMode)
        btnSourceLang = rootView.findViewById(R.id.btnSourceLang)
        btnTargetLang = rootView.findViewById(R.id.btnTargetLang)
        btnGenderCycle = rootView.findViewById(R.id.btnGenderCycle)
        btnStageCycle = rootView.findViewById(R.id.btnStageCycle)
        btnToneCycle = rootView.findViewById(R.id.btnToneCycle)
        txtTranslateSource = rootView.findViewById(R.id.txtTranslateSource)
        txtTranslateResult = rootView.findViewById(R.id.txtTranslateResult)
        txtSourceHeader = rootView.findViewById(R.id.txtSourceHeader)
        txtTargetHeader = rootView.findViewById(R.id.txtTargetHeader)
        txtCharCount = rootView.findViewById(R.id.txtCharCount)
        quickSuggestionsContainer = rootView.findViewById(R.id.quickSuggestionsContainer)
        translateFilterSection = rootView.findViewById(R.id.translateFilterSection)
        btnToggleFilter = rootView.findViewById(R.id.btnToggleFilter)
        clipboardBanner = rootView.findViewById(R.id.clipboardBanner)
        txtClipboardTranslation = rootView.findViewById(R.id.txtClipboardTranslation)
        toolbarStrip = rootView.findViewById(R.id.toolbarStrip)
        btnVoiceInput = rootView.findViewById(R.id.btnVoiceInput)

        rootView.findViewById<View>(R.id.btnCloseClipboard).setOnClickListener {
            clipboardBanner.visibility = View.GONE
        }

        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.addPrimaryClipChangedListener {
            checkClipboardAndTranslate()
        }

        KeyboardSettingsStore.prefs(this).registerOnSharedPreferenceChangeListener(prefListener)
        loadPreferences()
        setupToolbarListeners()
        applyThemeAndSizing()
        updateTranslateHeader()
        renderKeyboard()
        return rootView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        val latest = KeyboardSettingsStore.load(this)
        val configChanged = latest != config
        if (configChanged || keysContainer.childCount == 0) {
            reloadConfigAndApply()
        } else {
            configureImeWindow()
        }
        if (config.autoCap && mode == KeyboardMode.QWERTY) {
            val before = currentInputConnection?.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            val shouldShift = before.isEmpty() || before.endsWith(". ") || before.endsWith("! ") || before.endsWith("? ") || before.endsWith("\n")
            if (shouldShift != isShifted && !isCapsLock) {
                isShifted = shouldShift
                renderKeyboard()
            } else if (config.wordPrediction && !isTranslateOpen) {
                refreshPredictionsInPlace()
            }
        }
        checkClipboardAndTranslate()
    }

    override fun onWindowShown() {
        super.onWindowShown()
        configureImeWindow()
    }

    private fun reloadConfigAndApply() {
        if (!::rootView.isInitialized) return
        val prev = config
        loadPreferences()
        applyThemeAndSizing()
        updateTranslateHeader()
        if (prev != config || keysContainer.childCount == 0) {
            renderKeyboard()
        }
    }

    private fun configureImeWindow() {
        val win = window?.window ?: return
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val bgColor = theme.bgColor
        win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        @Suppress("DEPRECATION")
        win.navigationBarColor = bgColor
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            win.isNavigationBarContrastEnforced = false
        }
        val isLight = KeyboardThemeEngine.isLightTheme(config.themeId)
        WindowInsetsControllerCompat(win, win.decorView).isAppearanceLightNavigationBars = isLight
    }

    private fun applyThemeAndSizing() {
        if (!::rootView.isInitialized) return
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        configureImeWindow()
        if (lastAppliedThemeId != config.themeId) {
            lastAppliedThemeId = config.themeId
            rootView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
            rootView.background = KeyboardThemeEngine.makeBackdropDrawable(theme)
        }
        swipeTrailView.setAccentColor(theme.accent)
        keysStage.glideEnabled = config.glideTyping && mode == KeyboardMode.QWERTY

        toolbarStrip.visibility = if (config.showToolbar) View.VISIBLE else View.GONE
        toolbarStrip.background = KeyboardThemeEngine.makeRoundedBox(theme.toolbarBg, theme.keyBorder, dp(20).toFloat(), dp(1))

        btnVoiceInput.visibility = View.VISIBLE
        if (!isListeningVoice) {
            btnVoiceInput.background = KeyboardThemeEngine.makeRoundedBox(theme.accentSoft, theme.accent, dp(17).toFloat(), 0)
            btnVoiceInput.imageTintList = ColorStateList.valueOf(theme.accent)
        }

        btnToggleTranslate.visibility = if (config.translateEnabled) View.VISIBLE else View.GONE
        btnToggleTranslate.background = KeyboardThemeEngine.makeRoundedBox(
            if (isTranslateOpen) theme.accent else theme.accentSoft,
            theme.accent,
            dp(16).toFloat(),
            0
        )
        val trTextColor = if (isTranslateOpen) 0xFFFFFFFF.toInt() else theme.accent
        btnToggleTranslate.setTextColor(trTextColor)
        btnToggleTranslate.compoundDrawableTintList = ColorStateList.valueOf(trTextColor)

        val btnGif = rootView.findViewById<TextView>(R.id.btnGifMode)
        btnGif.visibility = if (config.showGif) View.VISIBLE else View.GONE
        btnGif.background = KeyboardThemeEngine.makeRoundedBox(
            if (mode == KeyboardMode.GIF_STICKER) theme.accent else theme.specialBg,
            theme.keyBorder,
            dp(8).toFloat(),
            dp(1)
        )
        btnGif.setTextColor(if (mode == KeyboardMode.GIF_STICKER) 0xFFFFFFFF.toInt() else theme.textColor)

        val btnClip = rootView.findViewById<ImageView>(R.id.btnClipboardHistory)
        btnClip.visibility = if (config.clipboardEnabled) View.VISIBLE else View.GONE
        btnClip.imageTintList = ColorStateList.valueOf(if (mode == KeyboardMode.CLIPBOARD) theme.accent else theme.textColor)

        val btnTheme = rootView.findViewById<ImageView>(R.id.btnThemePicker)
        btnTheme.imageTintList = ColorStateList.valueOf(if (mode == KeyboardMode.THEME_PICKER) theme.accent else theme.textColor)

        rootView.findViewById<ImageView>(R.id.btnSettings).imageTintList = ColorStateList.valueOf(theme.textColor)

        // Translate Panel & Cards (high contrast for both Light and Dark themes)
        translatePanel.background = KeyboardThemeEngine.makeRoundedBox(theme.cardBg, theme.keyBorder, dp(12).toFloat(), dp(1))
        rootView.findViewById<View>(R.id.sourceCard).background = KeyboardThemeEngine.makeRoundedBox(theme.inputBg, theme.keyBorder, dp(10).toFloat(), dp(1))
        rootView.findViewById<View>(R.id.resultCard).background = KeyboardThemeEngine.makeRoundedBox(theme.inputBg, theme.keyBorder, dp(10).toFloat(), dp(1))

        btnSourceLang.background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(8).toFloat(), dp(1))
        btnSourceLang.setTextColor(theme.textColor)
        btnTargetLang.background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(8).toFloat(), dp(1))
        btnTargetLang.setTextColor(theme.textColor)

        rootView.findViewById<TextView>(R.id.btnSwapLang).apply {
            background = KeyboardThemeEngine.makeRoundedBox(theme.accentSoft, theme.accent, dp(15).toFloat(), 0)
            setTextColor(theme.accent)
        }
        btnToggleFilter.background = KeyboardThemeEngine.makeRoundedBox(
            if (isFilterOpen) theme.accent else theme.specialBg,
            theme.keyBorder,
            dp(8).toFloat(),
            dp(1)
        )
        btnToggleFilter.setTextColor(if (isFilterOpen) 0xFFFFFFFF.toInt() else theme.accent)

        rootView.findViewById<TextView>(R.id.btnHistoryTranslate).apply {
            background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(8).toFloat(), dp(1))
            setTextColor(theme.textColor)
        }
        rootView.findViewById<TextView>(R.id.btnCloseTranslate).setTextColor(theme.hintColor)
        txtSourceHeader.setTextColor(theme.hintColor)
        txtCharCount.setTextColor(theme.hintColor)
        rootView.findViewById<TextView>(R.id.btnClearTranslateSource).setTextColor(theme.hintColor)
        txtTranslateSource.setTextColor(theme.textColor)
        txtTranslateSource.setHintTextColor(theme.hintColor)
        txtTargetHeader.setTextColor(theme.accent)
        txtTranslateResult.setTextColor(theme.accent)

        rootView.findViewById<TextView>(R.id.btnCopyTranslation).apply {
            background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(6).toFloat(), dp(1))
            setTextColor(theme.textColor)
        }
        rootView.findViewById<TextView>(R.id.btnCommitTranslation).apply {
            background = KeyboardThemeEngine.makeRoundedBox(theme.accent, theme.accent, dp(6).toFloat(), 0)
            setTextColor(0xFFFFFFFF.toInt())
        }

        // Clipboard banner
        clipboardBanner.background = KeyboardThemeEngine.makeRoundedBox(theme.cardBg, theme.keyBorder, dp(12).toFloat(), dp(1))
        txtClipboardTranslation.setTextColor(theme.textColor)
        rootView.findViewById<TextView>(R.id.btnCloseClipboard).setTextColor(theme.hintColor)

        val lp = keysContainer.layoutParams as? LinearLayout.LayoutParams
        if (lp != null) {
            val screenWidth = resources.displayMetrics.widthPixels
            val pct = when (config.oneHandedMode) {
                "left", "right" -> config.keyboardScalePct.coerceAtMost(84)
                "floating" -> config.keyboardScalePct.coerceAtMost(92)
                else -> config.keyboardScalePct
            }
            lp.width = if (pct >= 100 && config.oneHandedMode == "standard") {
                LinearLayout.LayoutParams.MATCH_PARENT
            } else {
                (screenWidth * (pct / 100f)).toInt()
            }
            lp.gravity = when (config.oneHandedMode) {
                "left" -> Gravity.START
                "right" -> Gravity.END
                else -> Gravity.CENTER_HORIZONTAL
            }
            keysContainer.layoutParams = lp
        }
    }

    private fun checkClipboardAndTranslate() {
        if (!::clipboardBanner.isInitialized) return
        if (!config.clipboardEnabled || !config.autoTranslateClipboard || config.incognitoMode) return
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = cm.primaryClip ?: return
        if (clip.itemCount == 0) return
        val raw = clip.getItemAt(0)?.coerceToText(this)?.toString()?.trim().orEmpty()
        if (raw.isEmpty() || raw.length > 400 || raw == lastClipText) return
        // Abaikan jika hanya angka/URL
        if (raw.startsWith("http://") || raw.startsWith("https://")) return

        lastClipText = raw
        if (!config.incognitoMode) {
            KeyboardSettingsStore.addClipboardHistory(this, raw)
        }
        clipboardJob?.cancel()
        clipboardJob = serviceScope.launch {
            val res = translationRepo.translate(
                text = raw,
                sourceLang = "en",
                targetLang = "id",
                tone = tone,
                gender = gender,
                stage = stage
            )
            val translated = res.translatedText.trim()
            if (translated.isNotBlank() && !translated.equals(raw, ignoreCase = true)) {
                txtClipboardTranslation.text = translated
                clipboardBanner.visibility = View.VISIBLE
            }
        }
    }

    private fun loadPreferences() {
        config = KeyboardSettingsStore.load(this)
        val prefs = KeyboardSettingsStore.prefs(this)

        sourceLang = SupportedLanguages.all.firstOrNull { it.code == config.sourceLangCode } ?: SupportedLanguages.all[1]
        targetLang = SupportedLanguages.targets.firstOrNull { it.code == config.targetLangCode } ?: SupportedLanguages.targets[1]
        gender = ChatGender.entries.firstOrNull { it.id == config.genderId } ?: ChatGender.FEMALE
        stage = RelationStage.entries.firstOrNull { it.id == config.stageId } ?: RelationStage.PDKT
        tone = TranslateTone.entries.firstOrNull { it.id == config.toneId } ?: TranslateTone.CHILL

        val savedRecents = prefs.getString("recent_emojis", "😍,❤️,😂,👍,🎉,👑,🔥,👏") ?: ""
        recentEmojis.clear()
        savedRecents.split(",").filter { it.isNotBlank() }.forEach { recentEmojis.add(it) }
    }

    private fun saveRecentEmojis() {
        if (config.incognitoMode) return
        KeyboardSettingsStore.prefs(this).edit()
            .putString("recent_emojis", recentEmojis.joinToString(","))
            .apply()
    }

    private fun recordRecentEmoji(emoji: String) {
        if (config.incognitoMode) return
        recentEmojis.remove(emoji)
        recentEmojis.add(0, emoji)
        if (recentEmojis.size > 12) {
            recentEmojis.removeAt(recentEmojis.lastIndex)
        }
        saveRecentEmojis()
    }

    private fun savePreferences() {
        config = config.copy(
            sourceLangCode = sourceLang.code,
            targetLangCode = targetLang.code,
            genderId = gender.id,
            stageId = stage.id,
            toneId = tone.id
        )
        KeyboardSettingsStore.save(this, config)
    }

    private fun setupToolbarListeners() {
        btnVoiceInput.setOnClickListener {
            performKeyFeedback(it)
            toggleVoiceTyping()
        }

        btnToggleTranslate.setOnClickListener {
            toggleTranslatePanel(!isTranslateOpen)
        }

        rootView.findViewById<View>(R.id.btnCloseTranslate).setOnClickListener {
            toggleTranslatePanel(false)
        }

        btnEmojiMode.setOnClickListener {
            mode = if (mode == KeyboardMode.EMOJI) KeyboardMode.QWERTY else KeyboardMode.EMOJI
            updateToolbarButtons()
            renderKeyboard()
        }

        rootView.findViewById<View>(R.id.btnGifMode).setOnClickListener {
            performKeyFeedback(it)
            mode = if (mode == KeyboardMode.GIF_STICKER) KeyboardMode.QWERTY else KeyboardMode.GIF_STICKER
            renderKeyboard()
        }

        rootView.findViewById<View>(R.id.btnClipboardHistory).setOnClickListener {
            performKeyFeedback(it)
            mode = if (mode == KeyboardMode.CLIPBOARD) KeyboardMode.QWERTY else KeyboardMode.CLIPBOARD
            renderKeyboard()
        }

        rootView.findViewById<View>(R.id.btnThemePicker).setOnClickListener {
            performKeyFeedback(it)
            activeQuickPanel = null
            mode = if (mode == KeyboardMode.THEME_PICKER) KeyboardMode.QWERTY else KeyboardMode.THEME_PICKER
            renderKeyboard()
        }

        rootView.findViewById<View>(R.id.btnSettings).setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }

        btnSourceLang.setOnClickListener {
            showOptionDropdown(
                anchor = it,
                items = SupportedLanguages.all.map { lang -> lang.code to lang.name },
                selectedId = sourceLang.code
            ) { code ->
                sourceLang = SupportedLanguages.all.firstOrNull { l -> l.code == code } ?: sourceLang
                savePreferences()
                updateTranslateHeader()
                scheduleTranslate()
            }
        }

        btnTargetLang.setOnClickListener {
            showOptionDropdown(
                anchor = it,
                items = SupportedLanguages.targets.map { lang -> lang.code to lang.name },
                selectedId = targetLang.code
            ) { code ->
                targetLang = SupportedLanguages.targets.firstOrNull { l -> l.code == code } ?: targetLang
                savePreferences()
                updateTranslateHeader()
                scheduleTranslate()
            }
        }

        rootView.findViewById<View>(R.id.btnSwapLang).setOnClickListener {
            if (sourceLang.allowAsTarget) {
                val prevSource = sourceLang
                sourceLang = targetLang
                targetLang = prevSource
                savePreferences()
                updateTranslateHeader()
                scheduleTranslate()
            }
        }

        btnGenderCycle.setOnClickListener {
            showOptionDropdown(
                anchor = it,
                items = ChatGender.entries.map { g -> g.id to g.label },
                selectedId = gender.id
            ) { id ->
                gender = ChatGender.entries.firstOrNull { g -> g.id == id } ?: gender
                savePreferences()
                updateTranslateHeader()
                scheduleTranslate()
            }
        }

        btnStageCycle.setOnClickListener {
            showOptionDropdown(
                anchor = it,
                items = RelationStage.entries.map { s -> s.id to s.label },
                selectedId = stage.id
            ) { id ->
                stage = RelationStage.entries.firstOrNull { s -> s.id == id } ?: stage
                savePreferences()
                updateTranslateHeader()
                scheduleTranslate()
            }
        }

        btnToneCycle.setOnClickListener {
            showOptionDropdown(
                anchor = it,
                items = TranslateTone.entries.map { t -> t.id to t.label },
                selectedId = tone.id
            ) { id ->
                tone = TranslateTone.entries.firstOrNull { t -> t.id == id } ?: tone
                savePreferences()
                updateTranslateHeader()
                scheduleTranslate()
            }
        }

        rootView.findViewById<View>(R.id.btnCommitTranslation).setOnClickListener {
            commitTranslatedText()
        }

        rootView.findViewById<View>(R.id.btnClearTranslateSource).setOnClickListener {
            translateBuffer.clear()
            latestTranslatedText = ""
            refreshTranslateDisplay()
        }

        rootView.findViewById<View>(R.id.btnCopyTranslation).setOnClickListener {
            val textToCopy = latestTranslatedText.ifBlank { translateBuffer.toString() }.trim()
            if (textToCopy.isNotEmpty()) {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(android.content.ClipData.newPlainText("NEX Translation", textToCopy))
                Toast.makeText(this, "Terjemahan disalin", Toast.LENGTH_SHORT).show()
            }
        }

        rootView.findViewById<View>(R.id.btnHistoryTranslate).setOnClickListener {
            val hist = KeyboardSettingsStore.getTranslationHistory(this)
            if (hist.isEmpty()) {
                Toast.makeText(this, "Belum ada riwayat terjemahan", Toast.LENGTH_SHORT).show()
            } else {
                val latest = hist.first()
                Toast.makeText(this, "Terakhir: $latest", Toast.LENGTH_LONG).show()
            }
        }

        btnToggleFilter.setOnClickListener {
            val theme = KeyboardThemeEngine.resolve(config.themeId)
            isFilterOpen = !isFilterOpen
            translateFilterSection.visibility = if (isFilterOpen) View.VISIBLE else View.GONE
            btnToggleFilter.text = if (isFilterOpen) "Filter ▴" else "Filter ▾"
            btnToggleFilter.background = KeyboardThemeEngine.makeRoundedBox(
                if (isFilterOpen) theme.accent else theme.specialBg,
                theme.keyBorder,
                dp(8).toFloat(),
                dp(1)
            )
            btnToggleFilter.setTextColor(if (isFilterOpen) 0xFFFFFFFF.toInt() else theme.accent)
        }
    }

    private fun showOptionDropdown(
        anchor: View,
        items: List<Pair<String, String>>,
        selectedId: String,
        onSelect: (String) -> Unit
    ) {
        activeDropdownPopup?.dismiss()
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = true
        }
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }
        var popupRef: PopupWindow? = null
        items.forEach { (id, label) ->
            val isSelected = id == selectedId
            list.addView(TextView(this).apply {
                text = if (isSelected) "✓  $label" else "    $label"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (isSelected) 0xFFFFFFFF.toInt() else theme.textColor)
                if (isSelected) {
                    background = KeyboardThemeEngine.makeRoundedBox(theme.accent, theme.accent, dp(8).toFloat(), 0)
                }
                setPadding(dp(10), dp(8), dp(12), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(2) }
                setOnClickListener {
                    popupRef?.dismiss()
                    onSelect(id)
                }
            })
        }
        scroll.addView(list)
        val box = FrameLayout(this).apply {
            background = KeyboardThemeEngine.makeRoundedBox(theme.cardBg, theme.accent, dp(12).toFloat(), dp(1))
            elevation = dp(8).toFloat()
            addView(scroll)
        }
        val widthPx = maxOf(anchor.width, dp(148))
        val heightPx = minOf(dp(230), dp(items.size * 38 + 16))
        val popup = PopupWindow(box, widthPx, heightPx, true).apply {
            isOutsideTouchable = true
            elevation = dp(10).toFloat()
        }
        popupRef = popup
        activeDropdownPopup = popup
        popup.showAsDropDown(anchor, 0, dp(4))
    }

    private fun toggleTranslatePanel(open: Boolean) {
        isTranslateOpen = open
        translatePanel.visibility = if (open) View.VISIBLE else View.GONE
        if (!open) {
            translateBuffer.clear()
            latestTranslatedText = ""
            refreshTranslateDisplay()
        }
        applyThemeAndSizing()
        renderKeyboard()
    }

    private fun updateTranslateHeader() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        btnSourceLang.text = "${sourceLang.name} ▾"
        btnTargetLang.text = "${targetLang.name} ▾"
        txtSourceHeader.text = "Teks asli (${sourceLang.name})"
        txtTargetHeader.text = "Terjemahan (${targetLang.name})"
        btnGenderCycle.text = "Gender: ${gender.label} ▾"
        btnGenderCycle.background = KeyboardThemeEngine.makeRoundedBox(theme.accentSoft, theme.accent, dp(14).toFloat(), 0)
        btnGenderCycle.setTextColor(theme.accent)
        btnStageCycle.text = "Relasi: ${stage.label} ▾"
        btnStageCycle.background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(8).toFloat(), dp(1))
        btnStageCycle.setTextColor(theme.textColor)
        btnToneCycle.text = "Mood: ${tone.label} ▾"
        btnToneCycle.background = KeyboardThemeEngine.makeRoundedBox(theme.accentSoft, theme.accent, dp(14).toFloat(), 0)
        btnToneCycle.setTextColor(theme.accent)
        renderQuickSuggestions()
        spaceKeyView?.text = if (isTranslateOpen) "${sourceLang.shortCode} ⇄ ${targetLang.shortCode}" else "Spasi"
    }

    private fun renderQuickSuggestions() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        quickSuggestionsContainer.removeAllViews()
        val label = TextView(this).apply {
            text = "Saran Cepat:"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            setTextColor(theme.accent)
            setPadding(0, 0, dp(6), 0)
        }
        quickSuggestionsContainer.addView(label)

        val phrases = if (targetLang.code == "id") {
            listOf("Apa kabar?", "Lagi ngapain?", "Lagi sibuk nggak?")
        } else {
            listOf("How are you?", "What are you doing?", "Are you busy now?")
        }
        phrases.forEach { phrase ->
            val chip = TextView(this).apply {
                text = phrase
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                setPadding(dp(9), dp(3), dp(9), dp(3))
                background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(12).toFloat(), dp(1))
                setTextColor(theme.textColor)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dp(24)
                ).apply {
                    marginEnd = dp(5)
                }
                setOnClickListener {
                    currentInputConnection?.commitText(phrase, 1)
                }
            }
            quickSuggestionsContainer.addView(chip)
        }
    }

    private fun updateToolbarButtons() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val isEmoji = mode == KeyboardMode.EMOJI
        btnEmojiMode.text = if (isEmoji) "ABC" else "Emoji"
        btnEmojiMode.background = KeyboardThemeEngine.makeRoundedBox(
            if (isEmoji) theme.accent else theme.specialBg,
            theme.keyBorder,
            dp(16).toFloat(),
            dp(1)
        )
        val tintColor = if (isEmoji) 0xFFFFFFFF.toInt() else theme.textColor
        btnEmojiMode.setTextColor(tintColor)
        btnEmojiMode.compoundDrawableTintList = ColorStateList.valueOf(tintColor)

        val btnGif = rootView.findViewById<TextView>(R.id.btnGifMode)
        btnGif.background = KeyboardThemeEngine.makeRoundedBox(
            if (mode == KeyboardMode.GIF_STICKER) theme.accent else theme.specialBg,
            theme.keyBorder,
            dp(8).toFloat(),
            dp(1)
        )
        btnGif.setTextColor(if (mode == KeyboardMode.GIF_STICKER) 0xFFFFFFFF.toInt() else theme.textColor)

        rootView.findViewById<ImageView>(R.id.btnClipboardHistory).imageTintList =
            ColorStateList.valueOf(if (mode == KeyboardMode.CLIPBOARD) theme.accent else theme.textColor)
        rootView.findViewById<ImageView>(R.id.btnThemePicker).imageTintList =
            ColorStateList.valueOf(if (mode == KeyboardMode.THEME_PICKER) theme.accent else theme.textColor)
    }

    private fun renderKeyboard() {
        updateToolbarButtons()
        keysContainer.removeAllViews()
        predictionStrip = null

        renderInlineQuickPanel()

        if (mode == KeyboardMode.EMOJI) {
            renderEmojiPicker()
            animateContainerEntrance()
            return
        }
        if (mode == KeyboardMode.GIF_STICKER) {
            renderGifStickerPicker()
            animateContainerEntrance()
            return
        }
        if (mode == KeyboardMode.THEME_PICKER) {
            renderThemePicker()
            animateContainerEntrance()
            return
        }
        if (mode == KeyboardMode.CLIPBOARD) {
            renderClipboardPicker()
            animateContainerEntrance()
            return
        }

        if (config.wordPrediction && mode == KeyboardMode.QWERTY && !isTranslateOpen) {
            renderPredictionBar()
        }

        keysStage.glideEnabled = config.glideTyping && mode == KeyboardMode.QWERTY
        if (!keysStage.glideEnabled) swipeTrailView.clearImmediate()

        val rows = KeyboardLayoutEngine.getRows(mode, isShifted, isCapsLock, config.keyboardLayout)

        rows.forEachIndexed { rowIndex, rowKeys ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_HORIZONTAL
                val topMargin = if (rowIndex == 0) 0 else dp(5)
                val sidePad = if (mode == KeyboardMode.QWERTY && rowIndex == 1) dp(10) else 0
                setPadding(sidePad, 0, sidePad, 0)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(config.keyHeightDp)
                ).apply {
                    this.topMargin = topMargin
                }
            }

            rowKeys.forEachIndexed { colIndex, key ->
                rowLayout.addView(createKeyView(key, rowIndex * 11 + colIndex))
            }
            keysContainer.addView(rowLayout)
        }
    }

    private fun setupGlideStage() {
        keysStage.onGlideStart = start@{ x, y ->
            if (!config.glideTyping || mode != KeyboardMode.QWERTY) return@start false
            refreshSwipeHitTargets()
            val target = keyHitTargets.firstOrNull { it.contains(x.toInt(), y.toInt()) } ?: return@start false
            if (target.key.type != KeyType.CHAR) return@start false
            val ch = target.key.output.firstOrNull() ?: return@start false
            if (!ch.isLetter()) return@start false
            swipeTrailChars.clear()
            swipeTrailChars.append(ch.lowercaseChar())
            activeHoverKey = target
            swipeTrailView.startTrail(x, y)
            true
        }
        keysStage.onGlideMove = { x, y ->
            swipeTrailView.appendPoint(x, y)
            val target = keyHitTargets.firstOrNull { it.contains(x.toInt(), y.toInt()) }
            if (target != null && target.key.type == KeyType.CHAR) {
                val ch = target.key.output.firstOrNull()
                if (ch != null && ch.isLetter()) {
                    if (activeHoverKey?.view != target.view) {
                        activeHoverKey?.view?.isPressed = false
                        activeHoverKey = target
                        target.view.isPressed = true
                        showKeyPreviewBubble(target.view, target.key.label)
                    }
                    val lc = ch.lowercaseChar()
                    if (swipeTrailChars.isEmpty() || swipeTrailChars.last() != lc) {
                        swipeTrailChars.append(lc)
                    }
                }
            }
        }
        keysStage.onGlideEnd = { shouldCommit ->
            activeHoverKey?.view?.isPressed = false
            activeHoverKey = null
            hideKeyPreviewBubble(immediate = false)
            swipeTrailView.fadeOut()
            if (shouldCommit && swipeTrailChars.length >= 2) {
                val dict = KeyboardSettingsStore.getPersonalDictionary(this)
                var word = SwipeLexicon.resolveWord(swipeTrailChars.toString(), dict)
                if (word.isNotEmpty()) {
                    word = when {
                        isCapsLock -> word.uppercase()
                        isShifted -> word.replaceFirstChar { it.uppercase() }
                        else -> word
                    }
                    val trailingSpace = if (isTranslateOpen) " " else " "
                    handleTextInput("$word$trailingSpace")
                    if (isShifted && !isCapsLock) {
                        isShifted = false
                        renderKeyboard()
                    }
                }
            }
            swipeTrailChars.clear()
        }
    }

    private fun refreshSwipeHitTargets() {
        keyHitTargets.clear()
        for (i in 0 until keysContainer.childCount) {
            val row = keysContainer.getChildAt(i) as? ViewGroup ?: continue
            for (j in 0 until row.childCount) {
                val child = row.getChildAt(j)
                val spec = child.tag as? KeySpec ?: continue
                if (spec.type != KeyType.CHAR) continue
                val rect = Rect()
                child.getDrawingRect(rect)
                keysStage.offsetDescendantRectToMyCoords(child, rect)
                keyHitTargets.add(KeyHitTarget(spec, child, rect))
            }
        }
    }

    private fun showKeyPreviewBubble(keyView: View, label: String) {
        if (!config.keyPreviewPopup || !::rootView.isInitialized || rootView.windowToken == null) return
        if (label.isBlank() || label.length > 3) return
        popupHideJob?.cancel()
        val theme = KeyboardThemeEngine.resolve(config.themeId)

        val bw = maxOf(keyView.width + dp(14), dp(46))
        val bh = dp(54)

        val tv = bubblePopupText ?: TextView(this).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            setTypeface(null, Typeface.BOLD)
            elevation = dp(10).toFloat()
            bubblePopupText = this
        }
        tv.text = label
        tv.setTextColor(theme.textColor)
        tv.background = KeyboardThemeEngine.makeRoundedBox(theme.cardBg, theme.accent, dp(14).toFloat(), dp(2))

        val popup = bubblePopupWindow ?: PopupWindow(tv, bw, bh, false).apply {
            isTouchable = false
            isFocusable = false
            isOutsideTouchable = false
            isClippingEnabled = false
            bubblePopupWindow = this
        }

        val keyLoc = IntArray(2)
        val rootLoc = IntArray(2)
        keyView.getLocationInWindow(keyLoc)
        rootView.getLocationInWindow(rootLoc)

        val minX = rootLoc[0] + dp(4)
        val maxX = (rootLoc[0] + rootView.width - bw - dp(4)).coerceAtLeast(minX)
        val targetX = (keyLoc[0] + (keyView.width - bw) / 2).coerceIn(minX, maxX)
        val targetY = (keyLoc[1] - bh - dp(6)).coerceAtLeast(rootLoc[1] + dp(2))

        if (!popup.isShowing) {
            popup.width = bw
            popup.height = bh
            popup.showAtLocation(rootView, Gravity.TOP or Gravity.START, targetX, targetY)
        } else {
            popup.update(targetX, targetY, bw, bh)
        }
    }

    private fun hideKeyPreviewBubble(immediate: Boolean = false) {
        popupHideJob?.cancel()
        val popup = bubblePopupWindow ?: return
        if (immediate) {
            if (popup.isShowing) runCatching { popup.dismiss() }
            return
        }
        popupHideJob = serviceScope.launch {
            delay(55)
            if (popup.isShowing) runCatching { popup.dismiss() }
        }
    }

    private fun animateContainerEntrance() {
        if (!config.animationsEnabled) return
        keysContainer.alpha = 0.25f
        keysContainer.translationY = dp(6).toFloat()
        keysContainer.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(130)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun toggleVoiceTyping() {
        if (isListeningVoice) {
            stopVoiceTyping()
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Aktifkan izin Mikrofon di Pengaturan untuk Ketik Suara", Toast.LENGTH_LONG).show()
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("request_mic", true)
            }
            startActivity(intent)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Layanan pengenal suara tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show()
            return
        }
        isListeningVoice = true
        updateVoiceButtonVisual()
        var committedSoFar = ""
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    Toast.makeText(this@NexKeyboardService, "🎙 Silakan bicara...", Toast.LENGTH_SHORT).show()
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    isListeningVoice = false
                    updateVoiceButtonVisual()
                }
                override fun onResults(results: Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty().trim()
                    if (text.isNotEmpty() && text != committedSoFar) {
                        val delta = if (text.startsWith(committedSoFar)) text.removePrefix(committedSoFar).trimStart() else text
                        if (delta.isNotEmpty()) handleTextInput("$delta ")
                    }
                    isListeningVoice = false
                    updateVoiceButtonVisual()
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty().trim()
                    if (partial.isNotEmpty() && partial.length > committedSoFar.length) {
                        val delta = if (partial.startsWith(committedSoFar)) partial.removePrefix(committedSoFar) else ""
                        if (delta.isNotEmpty()) {
                            handleTextInput(delta)
                            committedSoFar = partial
                        }
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val langTag = if (sourceLang.code == "en") "en-US" else "id-ID"
        val recIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.startListening(recIntent)
    }

    private fun stopVoiceTyping() {
        isListeningVoice = false
        updateVoiceButtonVisual()
        speechRecognizer?.stopListening()
    }

    private fun updateVoiceButtonVisual() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        if (isListeningVoice) {
            btnVoiceInput.setBackgroundResource(R.drawable.bg_key_action)
            btnVoiceInput.imageTintList = ColorStateList.valueOf(0xFFFFFFFF.toInt())
        } else {
            btnVoiceInput.setBackgroundResource(R.drawable.bg_pill_accent)
            btnVoiceInput.imageTintList = ColorStateList.valueOf(theme.accent)
        }
    }

    private fun renderInlineQuickPanel() {
        val panel = activeQuickPanel ?: return
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(36)
            ).apply { bottomMargin = dp(6) }
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), 0)
        }

        if (panel == "theme") {
            KeyboardThemeEngine.themes.forEach { t ->
                val active = t.id == config.themeId
                row.addView(TextView(this).apply {
                    text = if (active) "✓ ${t.name}" else t.name
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                    setTypeface(null, Typeface.BOLD)
                    setPadding(dp(11), dp(4), dp(11), dp(4))
                    background = KeyboardThemeEngine.makeRoundedBox(
                        if (active) t.accent else theme.specialBg,
                        t.accent,
                        dp(16).toFloat(),
                        dp(1)
                    )
                    setTextColor(if (active) 0xFFFFFFFF.toInt() else theme.textColor)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        dp(28)
                    ).apply { marginEnd = dp(6) }
                    setOnClickListener {
                        config = config.copy(themeId = t.id)
                        KeyboardSettingsStore.save(this@NexKeyboardService, config)
                        applyThemeAndSizing()
                        renderKeyboard()
                    }
                })
            }
        } else if (panel == "ai") {
            val actions = listOf(
                "Rapikan" to "clean",
                "😊 Santai" to "chill",
                "💼 Formal" to "formal",
                "❤️ Romantis" to "romantic"
            )
            actions.forEach { (label, style) ->
                row.addView(TextView(this).apply {
                    text = label
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                    setTypeface(null, Typeface.BOLD)
                    setPadding(dp(11), dp(4), dp(11), dp(4))
                    background = KeyboardThemeEngine.makeRoundedBox(theme.accentSoft, theme.accent, dp(16).toFloat(), dp(1))
                    setTextColor(theme.accent)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        dp(28)
                    ).apply { marginEnd = dp(6) }
                    setOnClickListener {
                        applyAiRewrite(style)
                    }
                })
            }
        }

        scroll.addView(row)
        keysContainer.addView(scroll)
    }

    private fun applyAiRewrite(style: String) {
        val raw = if (isTranslateOpen && translateBuffer.isNotEmpty()) {
            translateBuffer.toString().trim()
        } else {
            currentInputConnection?.getTextBeforeCursor(120, 0)?.toString()?.trim().orEmpty()
        }
        if (raw.isEmpty()) {
            Toast.makeText(this, "Ketik teks dulu untuk dirapikan AI", Toast.LENGTH_SHORT).show()
            return
        }
        val rewritten = when (style) {
            "formal" -> raw.replaceFirstChar { it.uppercase() }
                .replace(Regex("\\baku\\b", RegexOption.IGNORE_CASE), "saya")
                .replace(Regex("\\bkamu\\b", RegexOption.IGNORE_CASE), "Anda")
                .replace(Regex("\\bga\\b|\\bnggak\\b", RegexOption.IGNORE_CASE), "tidak")
                .let { if (it.endsWith(".") || it.endsWith("?") || it.endsWith("!")) it else "$it." }
            "romantic" -> "$raw ❤️"
            "chill" -> raw.lowercase().replace(Regex("\\bsaya\\b"), "aku").replace(Regex("[.]+$"), "")
            else -> raw.replace(Regex("\\s+"), " ").replaceFirstChar { it.uppercase() }
        }
        if (isTranslateOpen && translateBuffer.isNotEmpty()) {
            translateBuffer.clear()
            translateBuffer.append(rewritten)
            refreshTranslateDisplay()
            scheduleTranslate()
        } else {
            currentInputConnection?.deleteSurroundingText(raw.length, 0)
            currentInputConnection?.commitText(rewritten, 1)
        }
        activeQuickPanel = null
        renderKeyboard()
    }

    private fun renderPredictionBar() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val before = currentInputConnection?.getTextBeforeCursor(30, 0)?.toString().orEmpty()
        val token = before.substringAfterLast(' ').substringAfterLast('\n').trim()
        val dict = KeyboardSettingsStore.getPersonalDictionary(this)
        val baseWords = listOf(
            "Halo", "Makasih", "Semangat", "Baik", "Bisa", "Nanti", "Sebentar",
            "Maaf", "Sayang", "Kabari", "Oke", "Siap", "Thanks", "Sorry"
        )
        val pool = (dict + baseWords).distinct()
        val suggestions = if (token.isNotEmpty()) {
            pool.filter { it.startsWith(token, ignoreCase = true) && !it.equals(token, ignoreCase = true) }.take(4)
        } else {
            pool.take(4)
        }
        if (suggestions.isEmpty()) return

        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(30)
            ).apply { bottomMargin = dp(4) }
        }
        predictionStrip = strip
        keysContainer.addView(strip)
        refreshPredictionsInPlace()
    }

    private fun refreshPredictionsInPlace() {
        val strip = predictionStrip ?: return
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val before = currentInputConnection?.getTextBeforeCursor(30, 0)?.toString().orEmpty()
        val token = before.substringAfterLast(' ').substringAfterLast('\n').trim()
        val dict = KeyboardSettingsStore.getPersonalDictionary(this)
        val baseWords = listOf(
            "Halo", "Makasih", "Semangat", "Baik", "Bisa", "Nanti", "Sebentar",
            "Maaf", "Sayang", "Kabari", "Oke", "Siap", "Thanks", "Sorry"
        )
        val pool = (dict + baseWords).distinct()
        val suggestions = if (token.isNotEmpty()) {
            pool.filter { it.startsWith(token, ignoreCase = true) && !it.equals(token, ignoreCase = true) }.take(4)
        } else {
            pool.take(4)
        }
        strip.removeAllViews()
        suggestions.forEach { word ->
            strip.addView(TextView(this).apply {
                text = word
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setTextColor(theme.textColor)
                background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(12).toFloat(), dp(1))
                layoutParams = LinearLayout.LayoutParams(0, dp(26), 1f).apply {
                    marginStart = dp(2)
                    marginEnd = dp(2)
                }
                setOnClickListener {
                    performKeyFeedback(it)
                    if (token.isNotEmpty()) {
                        currentInputConnection?.deleteSurroundingText(token.length, 0)
                    }
                    currentInputConnection?.commitText("$word ", 1)
                    refreshPredictionsInPlace()
                }
            })
        }
    }

    private fun renderClipboardPicker() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val currentClip = cm?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()?.trim().orEmpty()
        if (currentClip.isNotEmpty() && !config.incognitoMode) {
            KeyboardSettingsStore.addClipboardHistory(this, currentClip)
        }
        val history = KeyboardSettingsStore.getClipboardHistory(this)

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(2), dp(6), dp(6))
        }
        headerRow.addView(TextView(this).apply {
            text = "📋 Papan Klip & Tempel Cepat"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(theme.textColor)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        if (history.isNotEmpty()) {
            headerRow.addView(TextView(this).apply {
                text = "Hapus Semua"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                setTypeface(null, Typeface.BOLD)
                setTextColor(theme.hintColor)
                setPadding(dp(8), dp(3), dp(8), dp(3))
                background = KeyboardThemeEngine.makeRoundedBox(theme.specialBg, theme.keyBorder, dp(10).toFloat(), 1)
                setOnClickListener {
                    KeyboardSettingsStore.clearClipboardHistory(this@NexKeyboardService)
                    renderKeyboard()
                }
            })
        }
        keysContainer.addView(headerRow)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(192))
        }
        val listCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        if (history.isEmpty() && currentClip.isEmpty()) {
            listCol.addView(TextView(this).apply {
                text = "Belum ada teks yang disalin.\nSalin teks dari chat atau web, lalu tempel dengan 1 ketukan di sini."
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setTextColor(theme.hintColor)
                setPadding(dp(16), dp(36), dp(16), dp(36))
            })
        } else {
            val items = (listOf(currentClip).filter { it.isNotEmpty() } + history).distinct().take(12)
            items.forEachIndexed { idx, clipText ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                    background = KeyboardThemeEngine.makeRoundedBox(theme.cardBg, theme.keyBorder, dp(10).toFloat(), dp(1))
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                        if (idx > 0) topMargin = dp(5)
                    }
                }
                card.addView(TextView(this).apply {
                    text = clipText
                    maxLines = 2
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    setTextColor(theme.textColor)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginEnd = dp(8)
                    }
                })
                card.addView(TextView(this).apply {
                    text = "Tempel"
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(0xFFFFFFFF.toInt())
                    setPadding(dp(10), dp(5), dp(10), dp(5))
                    background = KeyboardThemeEngine.makeRoundedBox(theme.accent, theme.accent, dp(8).toFloat(), 0)
                    setOnClickListener {
                        performKeyFeedback(it)
                        handleTextInput(clipText)
                        mode = KeyboardMode.QWERTY
                        renderKeyboard()
                    }
                })
                listCol.addView(card)
            }
        }
        scroll.addView(listCol)
        keysContainer.addView(scroll)

        keysContainer.addView(TextView(this).apply {
            text = "✓ Kembali ke Keyboard"
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
            background = KeyboardThemeEngine.makeRoundedBox(theme.accent, theme.accent, dp(10).toFloat(), 0)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(40)).apply {
                topMargin = dp(6)
            }
            setOnClickListener {
                performKeyFeedback(it)
                mode = KeyboardMode.QWERTY
                renderKeyboard()
            }
        })
    }

    private fun renderGifStickerPicker() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(190))
        }
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        KeyboardLayoutEngine.gifStickers.chunked(2).forEachIndexed { idx, pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(42)).apply {
                    if (idx > 0) topMargin = dp(4)
                }
            }
            pair.forEach { item ->
                row.addView(TextView(this).apply {
                    text = item
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                    setTextColor(theme.textColor)
                    background = KeyboardThemeEngine.makeRoundedBox(theme.keyBg, theme.keyBorder, dp(10).toFloat(), dp(1))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                        marginStart = dp(3)
                        marginEnd = dp(3)
                    }
                    setOnClickListener {
                        performKeyFeedback(it)
                        handleTextInput(item)
                    }
                })
            }
            grid.addView(row)
        }
        scroll.addView(grid)
        keysContainer.addView(scroll)

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(config.keyHeightDp)).apply {
                topMargin = dp(6)
            }
        }
        KeyboardLayoutEngine.getEmojiBottomRow().forEach { bottomRow.addView(createKeyView(it)) }
        keysContainer.addView(bottomRow)
    }

    private fun renderThemePicker() {
        val currentTheme = KeyboardThemeEngine.resolve(config.themeId)

        val header = TextView(this).apply {
            text = "🎨 Pilih Tema HD (${KeyboardThemeEngine.themes.size} Desain)"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(currentTheme.textColor)
            setPadding(dp(6), dp(2), dp(6), dp(6))
        }
        keysContainer.addView(header)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(196))
        }
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        KeyboardThemeEngine.themes.chunked(2).forEachIndexed { idx, pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    if (idx > 0) topMargin = dp(6)
                }
            }
            pair.forEach { t ->
                val isActive = t.id == config.themeId
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    background = KeyboardThemeEngine.makeRoundedBox(
                        t.cardBg,
                        if (isActive) t.accent else t.keyBorder,
                        dp(12).toFloat(),
                        dp(if (isActive) 2 else 1)
                    )
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = dp(3)
                        marginEnd = dp(3)
                    }
                    setOnClickListener {
                        performKeyFeedback(it)
                        config = config.copy(themeId = t.id)
                        KeyboardSettingsStore.save(this@NexKeyboardService, config)
                        applyThemeAndSizing()
                        renderKeyboard()
                    }
                }

                // Mini HD Backdrop Preview + Mini Keys
                val previewBox = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                    background = KeyboardThemeEngine.makeBackdropDrawable(t, dp(8).toFloat())
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48))
                }
                val miniRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                }
                listOf("Q", "W", "E", "R", "T", "Y").forEach { ch ->
                    miniRow.addView(TextView(this).apply {
                        text = ch
                        gravity = Gravity.CENTER
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f)
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(t.textColor)
                        background = KeyboardThemeEngine.makeRoundedBox(t.keyBg, t.keyBorder, dp(4).toFloat(), 1)
                        layoutParams = LinearLayout.LayoutParams(dp(18), dp(18)).apply {
                            marginStart = dp(1)
                            marginEnd = dp(1)
                        }
                    })
                }
                previewBox.addView(miniRow)
                card.addView(previewBox)

                card.addView(TextView(this).apply {
                    text = if (isActive) "✓ ${t.name}" else t.name
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(if (isActive) t.accent else t.textColor)
                    setPadding(0, dp(5), 0, 0)
                })
                card.addView(TextView(this).apply {
                    text = t.tagline
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                    setTextColor(t.hintColor)
                    maxLines = 1
                })
                row.addView(card)
            }
            if (pair.size == 1) {
                row.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
            }
            grid.addView(row)
        }
        scroll.addView(grid)
        keysContainer.addView(scroll)

        // Back to Keyboard Button (ABC)
        val backBtn = TextView(this).apply {
            text = "✓ Selesai • Kembali ke Keyboard"
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
            background = KeyboardThemeEngine.makeRoundedBox(currentTheme.accent, currentTheme.accent, dp(10).toFloat(), 0)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(40)).apply {
                topMargin = dp(6)
            }
            setOnClickListener {
                performKeyFeedback(it)
                mode = KeyboardMode.QWERTY
                renderKeyboard()
            }
        }
        keysContainer.addView(backBtn)
    }

    private fun renderEmojiPicker() {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val categories = KeyboardLayoutEngine.emojiCategories
        val activeCategory = categories.firstOrNull { it.id == selectedEmojiCategoryId } ?: categories.first()

        // Category Tabs Bar (Semua | outline icons with vertical dividers)
        val tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = KeyboardThemeEngine.makeRoundedBox(theme.toolbarBg, theme.keyBorder, dp(18).toFloat(), dp(1))
            setPadding(dp(6), dp(3), dp(6), dp(3))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(36)
            ).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
                bottomMargin = dp(4)
            }
        }
        val categoryIconMap = mapOf(
            "faces" to R.drawable.ic_emoji,
            "love" to R.drawable.ic_cat_love,
            "fun" to R.drawable.ic_cat_fun,
            "food" to R.drawable.ic_cat_food,
            "travel" to R.drawable.ic_cat_travel,
            "objects" to R.drawable.ic_cat_objects,
            "flags" to R.drawable.ic_cat_flags
        )
        categories.forEachIndexed { idx, cat ->
            val isActive = cat.id == activeCategory.id
            val iconRes = categoryIconMap[cat.id]
            val tabView: View = if (iconRes != null) {
                ImageView(this).apply {
                    setImageResource(iconRes)
                    imageTintList = ColorStateList.valueOf(
                        if (isActive) 0xFFFFFFFF.toInt() else theme.textColor
                    )
                    if (isActive) {
                        background = KeyboardThemeEngine.makeRoundedBox(theme.accent, theme.accent, dp(10).toFloat(), 0)
                    }
                    setPadding(dp(6), dp(5), dp(6), dp(5))
                    layoutParams = LinearLayout.LayoutParams(0, dp(28), 1f)
                }
            } else {
                TextView(this).apply {
                    text = cat.label
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                    if (isActive) {
                        background = KeyboardThemeEngine.makeRoundedBox(theme.accent, theme.accent, dp(10).toFloat(), 0)
                    }
                    setTextColor(if (isActive) 0xFFFFFFFF.toInt() else theme.textColor)
                    setPadding(dp(8), dp(2), dp(8), dp(2))
                    layoutParams = LinearLayout.LayoutParams(
                        if (cat.id == "all") LinearLayout.LayoutParams.WRAP_CONTENT else 0,
                        dp(28),
                        if (cat.id == "all") 0f else 1f
                    )
                }
            }
            tabView.setOnClickListener {
                performKeyFeedback(it)
                selectedEmojiCategoryId = cat.id
                renderKeyboard()
            }
            tabBar.addView(tabView)
            if (idx < categories.lastIndex && idx > 0) {
                tabBar.addView(View(this).apply {
                    setBackgroundColor(theme.keyBorder)
                    layoutParams = LinearLayout.LayoutParams(dp(1), dp(14)).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }
                })
            }
        }
        keysContainer.addView(tabBar)

        // Scrollable 8-column Emoji Grid
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(152)
            )
        }
        val gridContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        activeCategory.emojis.chunked(8).forEachIndexed { idx, chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(38)
                ).apply {
                    if (idx > 0) topMargin = dp(2)
                }
            }
            chunk.forEach { emo ->
                row.addView(createScrollableEmojiCell(emo))
            }
            repeat(8 - chunk.size) {
                row.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }
                })
            }
            gridContainer.addView(row)
        }
        scroll.addView(gridContainer)
        keysContainer.addView(scroll)

        // "Terakhir digunakan" Section (no duplicate delete button)
        val recentHeader = TextView(this).apply {
            text = "🕒 Terakhir digunakan"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(theme.hintColor)
            setPadding(dp(6), dp(4), dp(6), dp(2))
        }
        keysContainer.addView(recentHeader)

        val recentScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(36)
            ).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
        }
        val recentItems = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        recentEmojisRowView = recentItems
        refreshRecentEmojisInPlace()
        recentScroll.addView(recentItems)
        keysContainer.addView(recentScroll)

        // Bottom ABC | Spasi | Backspace bar (single delete key)
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(6)
            }
        }
        KeyboardLayoutEngine.getEmojiBottomRow().forEach { key ->
            bottomRow.addView(createKeyView(key))
        }
        keysContainer.addView(bottomRow)
    }

    private fun createScrollableEmojiCell(emo: String): View {
        return TextView(this).apply {
            text = emo
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                marginStart = dp(2)
                marginEnd = dp(2)
            }
            setOnClickListener {
                performKeyFeedback(it)
                handleTextInput(emo)
                recordRecentEmoji(emo)
                refreshRecentEmojisInPlace()
            }
        }
    }

    private fun refreshRecentEmojisInPlace() {
        val container = recentEmojisRowView ?: return
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        container.removeAllViews()
        if (recentEmojis.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Belum ada emoji terakhir"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                setTextColor(theme.hintColor)
                setPadding(dp(4), 0, dp(4), 0)
            })
        } else {
            recentEmojis.take(10).forEach { emo ->
                container.addView(TextView(this).apply {
                    text = emo
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                    layoutParams = LinearLayout.LayoutParams(dp(34), dp(34))
                    setOnClickListener {
                        performKeyFeedback(it)
                        handleTextInput(emo)
                        recordRecentEmoji(emo)
                        refreshRecentEmojisInPlace()
                    }
                })
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createKeyView(key: KeySpec, keyIndex: Int = 0): View {
        val theme = KeyboardThemeEngine.resolve(config.themeId)
        val radiusPx = dp(KeyboardThemeEngine.cornerRadiusDp(config.keyShape).toInt()).toFloat()
        val displayLabel = if (key.type == KeyType.SPACE && isTranslateOpen) {
            "${sourceLang.shortCode} ⇄ ${targetLang.shortCode}"
        } else {
            key.label
        }
        val tv = TextView(this).apply {
            tag = key
            text = displayLabel
            gravity = Gravity.CENTER
            includeFontPadding = false
            typeface = when (config.fontStyle) {
                "serif" -> Typeface.SERIF
                "mono" -> Typeface.MONOSPACE
                else -> Typeface.DEFAULT
            }
            if (key.type == KeyType.SPACE) {
                spaceKeyView = this
            }
            setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                when (key.type) {
                    KeyType.SPACE -> 13f
                    KeyType.MODE_SYMBOLS, KeyType.MODE_ABC, KeyType.MODE_SYMBOLS_MORE -> 13f
                    KeyType.EMOJI -> 18f
                    else -> if (mode == KeyboardMode.EMOJI) 22f else 20f
                }
            )

            background = when (key.type) {
                KeyType.ENTER -> KeyboardThemeEngine.makeKeyDrawable(
                    KeyboardThemeEngine.withAlpha(theme.accent, config.transparencyPct),
                    theme.keyPressed,
                    theme.accent,
                    radiusPx,
                    0,
                    theme.patternType,
                    keyIndex,
                    theme.accent
                )
                KeyType.SHIFT, KeyType.BACKSPACE, KeyType.MODE_SYMBOLS,
                KeyType.MODE_ABC, KeyType.MODE_SYMBOLS_MORE, KeyType.EMOJI -> KeyboardThemeEngine.makeKeyDrawable(
                    KeyboardThemeEngine.withAlpha(theme.specialBg, config.transparencyPct),
                    theme.specialPressed,
                    theme.keyBorder,
                    radiusPx,
                    dp(1),
                    theme.patternType,
                    keyIndex,
                    theme.accent
                )
                else -> KeyboardThemeEngine.makeKeyDrawable(
                    KeyboardThemeEngine.withAlpha(theme.keyBg, config.transparencyPct),
                    theme.keyPressed,
                    theme.keyBorder,
                    radiusPx,
                    if (mode == KeyboardMode.EMOJI) 0 else dp(1),
                    theme.patternType,
                    keyIndex,
                    theme.accent
                )
            }

            val textColor = when {
                key.type == KeyType.ENTER -> 0xFFFFFFFF.toInt()
                key.type == KeyType.SHIFT && (isShifted || isCapsLock) -> theme.accent
                key.type == KeyType.SPACE -> theme.hintColor
                else -> theme.textColor
            }
            setTextColor(textColor)

            val spacing = dp(config.keySpacingDp)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, key.weight).apply {
                marginStart = spacing
                marginEnd = spacing
            }

            if (key.type == KeyType.BACKSPACE) {
                setOnTouchListener { v, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            v.isPressed = true
                            performKeyFeedback(v)
                            handleBackspace()
                            backspaceRepeatJob?.cancel()
                            backspaceRepeatJob = serviceScope.launch {
                                delay(380)
                                while (isActive) {
                                    handleBackspace()
                                    delay(55)
                                }
                            }
                            true
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            v.isPressed = false
                            backspaceRepeatJob?.cancel()
                            true
                        }
                        else -> false
                    }
                }
            } else {
                val deferCommitToUp = config.glideTyping && mode == KeyboardMode.QWERTY && key.type == KeyType.CHAR
                setOnTouchListener { v, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            v.isPressed = true
                            if (config.animationsEnabled) {
                                v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(35).start()
                            }
                            if (key.type == KeyType.CHAR) {
                                showKeyPreviewBubble(v, displayLabel)
                            }
                            performKeyFeedback(v)
                            if (!deferCommitToUp) {
                                onKeyPressed(key)
                            }
                            true
                        }
                        MotionEvent.ACTION_UP -> {
                            v.isPressed = false
                            if (config.animationsEnabled) {
                                v.animate().scaleX(1f).scaleY(1f).setDuration(80).setInterpolator(DecelerateInterpolator()).start()
                            }
                            hideKeyPreviewBubble(immediate = false)
                            if (deferCommitToUp) {
                                onKeyPressed(key)
                            }
                            true
                        }
                        MotionEvent.ACTION_CANCEL -> {
                            v.isPressed = false
                            if (config.animationsEnabled) {
                                v.animate().scaleX(1f).scaleY(1f).setDuration(80).setInterpolator(DecelerateInterpolator()).start()
                            }
                            hideKeyPreviewBubble(immediate = true)
                            true
                        }
                        else -> false
                    }
                }
            }
        }
        return tv
    }

    private fun performKeyFeedback(view: View) {
        if (config.hapticEnabled) {
            val strength = config.hapticStrengthPct.coerceIn(10, 100)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = ((strength / 100f) * 200).toInt().coerceIn(20, 255)
                val dur = (8 + (strength / 12)).toLong()
                val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                vib?.vibrate(VibrationEffect.createOneShot(dur, amp))
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
        if (config.soundEnabled && config.soundVolumePct > 0) {
            KeySoundEngine.play(this, config.soundEffect, config.soundVolumePct)
        }
    }

    private fun onKeyPressed(key: KeySpec) {
        when (key.type) {
            KeyType.CHAR -> {
                handleTextInput(key.output)
                if (mode == KeyboardMode.EMOJI) {
                    recordRecentEmoji(key.output)
                } else if (isShifted && !isCapsLock) {
                    isShifted = false
                    renderKeyboard()
                }
            }
            KeyType.SPACE -> handleSpacePressed()
            KeyType.SHIFT -> handleShift()
            KeyType.BACKSPACE -> handleBackspace()
            KeyType.ENTER -> {
                if (isTranslateOpen && translateBuffer.isNotEmpty()) {
                    commitTranslatedText()
                } else {
                    tryAutoExpandBeforeCommit()
                    currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                    currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                    if (config.autoCap && mode == KeyboardMode.QWERTY) {
                        isShifted = true
                        renderKeyboard()
                    }
                }
            }
            KeyType.MODE_SYMBOLS -> {
                mode = KeyboardMode.SYMBOLS
                renderKeyboard()
            }
            KeyType.MODE_SYMBOLS_MORE -> {
                mode = KeyboardMode.SYMBOLS_MORE
                renderKeyboard()
            }
            KeyType.MODE_ABC -> {
                mode = KeyboardMode.QWERTY
                renderKeyboard()
            }
            KeyType.EMOJI -> {
                mode = if (mode == KeyboardMode.EMOJI) KeyboardMode.QWERTY else KeyboardMode.EMOJI
                renderKeyboard()
            }
        }
    }

    private fun handleSpacePressed() {
        if (isTranslateOpen) {
            handleTextInput(" ")
            return
        }
        val now = System.currentTimeMillis()
        if (config.autoSpacePeriod && now - lastSpaceTapMs < 350L) {
            val before = currentInputConnection?.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            if (before.endsWith(" ") && before.trim().isNotEmpty()) {
                currentInputConnection?.deleteSurroundingText(1, 0)
                currentInputConnection?.commitText(". ", 1)
                lastSpaceTapMs = 0L
                if (config.autoCap && mode == KeyboardMode.QWERTY) {
                    isShifted = true
                    renderKeyboard()
                }
                return
            }
        }
        lastSpaceTapMs = now
        tryAutoExpandBeforeCommit()
        handleTextInput(" ")
    }

    private fun tryAutoExpandBeforeCommit() {
        if (!config.autoExpandEnabled || isTranslateOpen) return
        val before = currentInputConnection?.getTextBeforeCursor(32, 0)?.toString().orEmpty()
        val token = before.substringAfterLast(' ').substringAfterLast('\n')
        if (token.isEmpty()) return
        val expandMap = KeyboardSettingsStore.getAutoExpandMap(this)
        val replacement = expandMap.entries.firstOrNull { it.key.equals(token, ignoreCase = true) }?.value
        if (!replacement.isNullOrEmpty()) {
            currentInputConnection?.deleteSurroundingText(token.length, 0)
            currentInputConnection?.commitText(replacement, 1)
        } else if (config.learnTyping && !config.incognitoMode && token.length >= 3) {
            KeyboardSettingsStore.addPersonalWord(this, token)
        }
    }

    private fun handleShift() {
        val now = System.currentTimeMillis()
        if (now - lastShiftClickMs < 350L && isShifted) {
            isCapsLock = true
            isShifted = true
        } else if (isCapsLock) {
            isCapsLock = false
            isShifted = false
        } else {
            isShifted = !isShifted
        }
        lastShiftClickMs = now
        renderKeyboard()
    }

    private fun handleTextInput(text: String) {
        if (isTranslateOpen) {
            translateBuffer.append(text)
            refreshTranslateDisplay()
            scheduleTranslate()
        } else {
            currentInputConnection?.commitText(text, 1)
            if (config.wordPrediction && mode == KeyboardMode.QWERTY && !isTranslateOpen) {
                refreshPredictionsInPlace()
            }
        }
    }

    private fun lastGraphemeLength(text: CharSequence): Int {
        if (text.isEmpty()) return 0
        val str = text.toString()
        val iterator = java.text.BreakIterator.getCharacterInstance()
        iterator.setText(str)
        val end = iterator.last()
        val start = iterator.previous()
        return if (start != java.text.BreakIterator.DONE && end > start) {
            (end - start).coerceAtLeast(1)
        } else {
            1
        }
    }

    private fun handleBackspace() {
        if (isTranslateOpen) {
            if (translateBuffer.isNotEmpty()) {
                val len = lastGraphemeLength(translateBuffer)
                translateBuffer.delete(translateBuffer.length - len, translateBuffer.length)
                refreshTranslateDisplay()
                scheduleTranslate()
            }
        } else {
            val before = currentInputConnection?.getTextBeforeCursor(24, 0)
            val len = if (!before.isNullOrEmpty()) lastGraphemeLength(before) else 1
            currentInputConnection?.deleteSurroundingText(len, 0)
            if (config.wordPrediction && mode == KeyboardMode.QWERTY && !isTranslateOpen) {
                refreshPredictionsInPlace()
            }
        }
    }

    private fun scheduleTranslate() {
        translateJob?.cancel()
        val query = translateBuffer.toString().trim()
        if (query.isEmpty()) {
            latestTranslatedText = ""
            refreshTranslateDisplay()
            return
        }
        txtTranslateResult.visibility = View.VISIBLE
        txtTranslateResult.text = "Menerjemahkan..."
        translateJob = serviceScope.launch {
            delay(160) // Cepat & responsif, tetap hemat request
            val result = translationRepo.translate(
                text = query,
                sourceLang = sourceLang.code,
                targetLang = targetLang.code,
                tone = tone,
                gender = gender,
                stage = stage
            )
            latestTranslatedText = result.translatedText
            refreshTranslateDisplay()
        }
    }

    private fun commitTranslatedText() {
        val query = translateBuffer.toString().trim()
        if (query.isEmpty()) return

        if (translateJob?.isActive == true || latestTranslatedText.isBlank()) {
            translateJob?.cancel()
            translateJob = serviceScope.launch {
                val result = translationRepo.translate(
                    text = query,
                    sourceLang = sourceLang.code,
                    targetLang = targetLang.code,
                    tone = tone,
                    gender = gender,
                    stage = stage
                )
                val toCommit = result.translatedText.ifBlank { query }.trim()
                if (toCommit.isNotEmpty()) {
                    currentInputConnection?.commitText(toCommit, 1)
                    if (!config.incognitoMode) {
                        KeyboardSettingsStore.addTranslationHistory(this@NexKeyboardService, query, toCommit)
                    }
                    translateBuffer.clear()
                    latestTranslatedText = ""
                    refreshTranslateDisplay()
                }
            }
            return
        }

        val toCommit = latestTranslatedText.trim()
        if (toCommit.isNotEmpty()) {
            currentInputConnection?.commitText(toCommit, 1)
            if (!config.incognitoMode) {
                KeyboardSettingsStore.addTranslationHistory(this, query, toCommit)
            }
            translateBuffer.clear()
            latestTranslatedText = ""
            refreshTranslateDisplay()
        }
    }

    private fun refreshTranslateDisplay() {
        txtTranslateSource.text = translateBuffer.toString()
        txtCharCount.text = "${translateBuffer.length} huruf"
        if (latestTranslatedText.isNotBlank()) {
            txtTranslateResult.visibility = View.VISIBLE
            txtTranslateResult.text = latestTranslatedText
        } else {
            txtTranslateResult.visibility = View.GONE
            txtTranslateResult.text = ""
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        hideKeyPreviewBubble(immediate = true)
        activeDropdownPopup?.dismiss()
        activeDropdownPopup = null
    }

    override fun onDestroy() {
        super.onDestroy()
        hideKeyPreviewBubble(immediate = true)
        activeDropdownPopup?.dismiss()
        speechRecognizer?.destroy()
        KeyboardSettingsStore.prefs(this).unregisterOnSharedPreferenceChangeListener(prefListener)
        serviceScope.cancel()
    }
}
