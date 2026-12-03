package com.nexmedia.keyboard

import android.Manifest
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.materialswitch.MaterialSwitch
import com.nexmedia.keyboard.data.ChatGender
import com.nexmedia.keyboard.data.KeySoundEngine
import com.nexmedia.keyboard.data.KeyboardConfig
import com.nexmedia.keyboard.data.KeyboardSettingsStore
import com.nexmedia.keyboard.data.KeyboardThemeEngine
import com.nexmedia.keyboard.data.RelationStage
import com.nexmedia.keyboard.data.SupportedLanguages
import com.nexmedia.keyboard.data.TranslateTone
import com.nexmedia.keyboard.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var config: KeyboardConfig
    private var currentSection: String? = null

    private data class MenuSpec(
        val id: String,
        val icon: String,
        val title: String,
        val subtitle: String
    )

    private val menus = listOf(
        MenuSpec("general", "⚙", "Umum", "Aktifkan keyboard, bahasa, mode satu tangan, ukuran, tinggi, layout"),
        MenuSpec("theme", "🎨", "Tampilan & Tema", "Tema, warna, transparansi, animasi, bentuk tombol, font"),
        MenuSpec("typing", "A", "Pengetikan", "Prediksi kata, koreksi otomatis, auto kapital, spasi, kamus pribadi"),
        MenuSpec("translate", "🌐", "Translate (Penerjemah)", "Bahasa utama, mood, gender, relations, auto translate, riwayat"),
        MenuSpec("emoji", "☺", "Emoji, GIF & Stiker", "Emoji style, kategori, favorit, GIF, stiker, emoji custom"),
        MenuSpec("sound", "🔊", "Suara & Getaran", "Suara tombol, efek suara, volume, getaran haptic, intensitas"),
        MenuSpec("privacy", "🛡", "Privasi & Keamanan", "Mode privat, izin aplikasi, enkripsi data, hapus riwayat"),
        MenuSpec("smart", "⚡", "Pintasan & Fitur Cerdas", "Clipboard, Ketik Suara, Quick Text, Auto Expand, Macro"),
        MenuSpec("backup", "☁", "Cadangan & Sinkronisasi", "Akun, backup JSON, pulihkan data, sinkronisasi antarperangkat"),
        MenuSpec("about", "ℹ", "Tentang", "Versi aplikasi, pembaruan, bantuan, kebijakan privasi")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        config = KeyboardSettingsStore.load(this)

        binding.btnBackMenu.setOnClickListener {
            openSection(null)
        }

        binding.btnResetAll.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset Pengaturan")
                .setMessage("Kembalikan seluruh pengaturan NEX Keyboard ke default awal?")
                .setPositiveButton("Reset") { _, _ ->
                    config = KeyboardSettingsStore.reset(this)
                    renderCurrentScreen()
                    Toast.makeText(this, "Pengaturan dikembalikan ke awal", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (currentSection != null) {
                    openSection(null)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        renderCurrentScreen()
        if (intent.getBooleanExtra("request_mic", false)) {
            requestMicPermission()
        }
    }

    private fun requestMicPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        } else {
            Toast.makeText(this, "Izin Mikrofon sudah aktif", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        config = KeyboardSettingsStore.load(this)
        updateNetworkIndicator()
        renderCurrentScreen()
    }

    private fun updateConfig(transform: (KeyboardConfig) -> KeyboardConfig) {
        config = transform(config)
        KeyboardSettingsStore.save(this, config)
    }

    private fun openSection(sectionId: String?) {
        val goingBack = sectionId == null
        currentSection = sectionId
        renderCurrentScreen()
        binding.settingsScroll.scrollTo(0, 0)
        binding.settingsContent.alpha = 0f
        binding.settingsContent.translationX = (if (goingBack) -dp(24) else dp(24)).toFloat()
        binding.settingsContent.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(180)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun isOnline(): Boolean = try {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = cm?.activeNetwork
        val caps = if (network != null) cm.getNetworkCapabilities(network) else null
        caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    } catch (_: Throwable) {
        false
    }

    private fun updateNetworkIndicator() {
        val online = isOnline()
        binding.txtNetStatus.text = if (online) "● Online" else "● Offline"
        binding.txtNetStatus.setTextColor(
            ContextCompat.getColor(this, if (online) R.color.nex_accent else R.color.kb_hint)
        )
    }

    private fun renderCurrentScreen() {
        updateNetworkIndicator()
        val container = binding.settingsContent
        container.removeAllViews()

        val activeMenu = menus.firstOrNull { it.id == currentSection }
        binding.btnBackMenu.visibility = if (activeMenu != null) View.VISIBLE else View.GONE
        binding.txtHeaderTitle.text = activeMenu?.title ?: "Pengaturan Keyboard"
        binding.btnResetAll.visibility = if (activeMenu == null) View.VISIBLE else View.GONE

        when (currentSection) {
            null -> renderMainHub(container)
            "general" -> renderGeneralSection(container)
            "theme" -> renderThemeSection(container)
            "typing" -> renderTypingSection(container)
            "translate" -> renderTranslateSection(container)
            "emoji" -> renderEmojiSection(container)
            "sound" -> renderSoundSection(container)
            "privacy" -> renderPrivacySection(container)
            "smart" -> renderSmartSection(container)
            "backup" -> renderBackupSection(container)
            "about" -> renderAboutSection(container)
        }
    }

    private fun renderMainHub(container: LinearLayout) {
        val activeTheme = KeyboardThemeEngine.resolve(config.themeId)

        // Hero Pro Card
        val heroCard = makeCard().apply {
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        heroCard.addView(TextView(this).apply {
            text = "NEX Keyboard"
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            setTypeface(null, Typeface.BOLD)
        })
        heroCard.addView(TextView(this).apply {
            val modeTxt = if (config.incognitoMode) "Mode Privat Aktif" else "Tema: ${activeTheme.name}"
            text = "Smart • Translate • AI • $modeTxt"
            setTextColor(ContextCompat.getColor(context, R.color.nex_accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(0, dp(3), 0, dp(10))
        })

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        actionRow.addView(makeActionPill("1. Aktifkan Keyboard", true) {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f).apply { marginEnd = dp(6) }
        })
        actionRow.addView(makeActionPill("2. Pilih NEX Keyboard", false) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f)
        })
        heroCard.addView(actionRow)
        container.addView(heroCard)

        // 10 Menu List
        menus.forEach { m ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_translate_card)
                setPadding(dp(12), dp(12), dp(12), dp(12))
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(8) }
                setOnClickListener { openSection(m.id) }
            }

            row.addView(TextView(this).apply {
                text = m.icon
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setTextColor(ContextCompat.getColor(context, R.color.nex_accent))
                setBackgroundResource(R.drawable.bg_pill_accent)
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(12) }
            })

            val textCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            textCol.addView(TextView(this).apply {
                text = m.title
                setTextColor(ContextCompat.getColor(context, R.color.kb_text))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setTypeface(null, Typeface.BOLD)
            })
            textCol.addView(TextView(this).apply {
                text = m.subtitle
                setTextColor(ContextCompat.getColor(context, R.color.kb_hint))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            })
            row.addView(textCol)

            row.addView(TextView(this).apply {
                text = "›"
                setTextColor(ContextCompat.getColor(context, R.color.kb_hint))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                setPadding(dp(8), 0, 0, 0)
            })

            container.addView(row)
        }

        // Playground to test keyboard immediately
        container.addView(TextView(this).apply {
            text = "Area Uji Coba Keyboard"
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(16), 0, dp(6))
        })
        container.addView(EditText(this).apply {
            hint = getString(R.string.playground_hint)
            setHintTextColor(ContextCompat.getColor(context, R.color.kb_hint))
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setBackgroundResource(R.drawable.bg_translate_card)
            gravity = Gravity.TOP or Gravity.START
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(100))
        })
    }

    // 1. UMUM
    private fun renderGeneralSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeActionRow("Aktifkan NEX Keyboard", "Buka pengaturan input method Android") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        card.addView(makeActionRow("Pilih Keyboard Aktif", "Ganti keyboard sistem ke NEX Keyboard") {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        card.addView(makeChoiceRow(
            title = "Mode Penggunaan",
            options = listOf("standard" to "Standar", "left" to "Satu Tangan Kiri", "right" to "Satu Tangan Kanan", "floating" to "Kompak"),
            selectedId = config.oneHandedMode
        ) { id ->
            updateConfig { it.copy(oneHandedMode = id) }
            renderCurrentScreen()
        })
        card.addView(makeSliderRow("Ukuran Lebar Keyboard", config.keyboardScalePct, 75, 100, "%") { v ->
            updateConfig { it.copy(keyboardScalePct = v) }
        })
        card.addView(makeSliderRow("Tinggi Tombol", config.keyHeightDp, 40, 62, "dp") { v ->
            updateConfig { it.copy(keyHeightDp = v) }
        })
        card.addView(makeSliderRow("Jarak Antar Tombol", config.keySpacingDp, 1, 6, "dp") { v ->
            updateConfig { it.copy(keySpacingDp = v) }
        })
        card.addView(makeChoiceRow(
            title = "Tata Letak Keyboard",
            options = listOf("qwerty" to "QWERTY (Default)", "qwertz" to "QWERTZ"),
            selectedId = config.keyboardLayout
        ) { id ->
            updateConfig { it.copy(keyboardLayout = id) }
            renderCurrentScreen()
        })
        card.addView(makeToggleRow("Tampilkan Bar Alat (Toolbar)", "Translate, Emoji, GIF, Clipboard, Tema", config.showToolbar) { on ->
            updateConfig { it.copy(showToolbar = on) }
        })
        container.addView(card)
    }

    // 2. TAMPILAN & TEMA
    private fun renderThemeSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeSectionLabel("Pilih Tema Keyboard"))
        KeyboardThemeEngine.themes.forEach { t ->
            val selected = t.id == config.themeId
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(if (selected) R.drawable.bg_key_action else R.drawable.bg_key_special)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(6) }
                setOnClickListener {
                    updateConfig { it.copy(themeId = t.id) }
                    renderCurrentScreen()
                }
            }
            item.addView(View(this).apply {
                setBackgroundColor(t.accent)
                layoutParams = LinearLayout.LayoutParams(dp(18), dp(18)).apply { marginEnd = dp(10) }
            })
            item.addView(TextView(this).apply {
                text = t.name
                setTextColor(ContextCompat.getColor(context, if (selected) R.color.kb_white else R.color.kb_text))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTypeface(null, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            if (selected) {
                item.addView(TextView(this).apply {
                    text = "✓ Aktif"
                    setTextColor(ContextCompat.getColor(context, R.color.kb_white))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                })
            }
            card.addView(item)
        }

        card.addView(makeSliderRow("Transparansi Tombol", config.transparencyPct, 50, 100, "%") { v ->
            updateConfig { it.copy(transparencyPct = v) }
        })
        card.addView(makeChoiceRow(
            title = "Bentuk Tombol",
            options = listOf("flat" to "Rata", "rounded" to "Rounded", "pill" to "Pill", "bubble" to "Bubble"),
            selectedId = config.keyShape
        ) { id ->
            updateConfig { it.copy(keyShape = id) }
            renderCurrentScreen()
        })
        card.addView(makeChoiceRow(
            title = "Font Keyboard",
            options = listOf("sans" to "NEX Sans", "serif" to "Serif", "mono" to "Monospace"),
            selectedId = config.fontStyle
        ) { id ->
            updateConfig { it.copy(fontStyle = id) }
            renderCurrentScreen()
        })
        card.addView(makeToggleRow("Animasi Tekan Tombol", "Efek visual saat tombol ditekan", config.animationsEnabled) { on ->
            updateConfig { it.copy(animationsEnabled = on) }
        })
        container.addView(card)
    }

    // 3. PENGETIKAN
    private fun renderTypingSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeToggleRow("Ketik Usap / Coret-Coret", "Usap melintasi huruf dengan jejak cahaya untuk ketik cepat", config.glideTyping) { on ->
            updateConfig { it.copy(glideTyping = on) }
        })
        card.addView(makeToggleRow("Bubble Huruf Saat Ketik", "Tampilkan balon huruf besar di atas tombol yang ditekan", config.keyPreviewPopup) { on ->
            updateConfig { it.copy(keyPreviewPopup = on) }
        })
        card.addView(makeToggleRow("Prediksi Kata (Next Word)", "Tampilkan saran kata di toolbar atas", config.wordPrediction) { on ->
            updateConfig { it.copy(wordPrediction = on) }
        })
        card.addView(makeToggleRow("Koreksi Otomatis", "Perbaiki salah ketik umum otomatis", config.autoCorrect) { on ->
            updateConfig { it.copy(autoCorrect = on) }
        })
        card.addView(makeToggleRow("Auto Kapitalisasi", "Huruf pertama kalimat otomatis kapital", config.autoCap) { on ->
            updateConfig { it.copy(autoCap = on) }
        })
        card.addView(makeToggleRow("Spasi Otomatis (Titik Cepat)", "Ketuk Spasi 2x untuk menambahkan titik", config.autoSpacePeriod) { on ->
            updateConfig { it.copy(autoSpacePeriod = on) }
        })
        card.addView(makeToggleRow("Belajar dari Pengetikan", "Simpan kata baru ke kamus pribadi", config.learnTyping) { on ->
            updateConfig { it.copy(learnTyping = on) }
        })

        val dictWords = KeyboardSettingsStore.getPersonalDictionary(this)
        card.addView(makeActionRow("Tambah Kata ke Kamus Pribadi", "Saat ini tersimpan ${dictWords.size} kata") {
            val input = EditText(this).apply { hint = "Contoh: Makasihh" }
            AlertDialog.Builder(this)
                .setTitle("Tambah Kata Kamus")
                .setView(input)
                .setPositiveButton("Simpan") { _, _ ->
                    KeyboardSettingsStore.addPersonalWord(this, input.text.toString())
                    renderCurrentScreen()
                }
                .setNegativeButton("Batal", null)
                .show()
        })
        card.addView(makeActionRow("Hapus Kamus Pribadi", "Kosongkan daftar kata pribadi") {
            KeyboardSettingsStore.clearPersonalDictionary(this)
            renderCurrentScreen()
            Toast.makeText(this, "Kamus pribadi dibersihkan", Toast.LENGTH_SHORT).show()
        })
        container.addView(card)
    }

    // 4. TRANSLATE
    private fun renderTranslateSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeToggleRow("Aktifkan Fitur Translate", "Tampilkan tombol Translate di keyboard", config.translateEnabled) { on ->
            updateConfig { it.copy(translateEnabled = on) }
        })
        card.addView(makeChoiceRow(
            title = "Bahasa Sumber Default",
            options = SupportedLanguages.all.filter { it.code != "auto" }.take(4).map { it.code to it.name },
            selectedId = config.sourceLangCode
        ) { id ->
            updateConfig { it.copy(sourceLangCode = id) }
            renderCurrentScreen()
        })
        card.addView(makeChoiceRow(
            title = "Bahasa Tujuan Default",
            options = SupportedLanguages.targets.take(4).map { it.code to it.name },
            selectedId = config.targetLangCode
        ) { id ->
            updateConfig { it.copy(targetLangCode = id) }
            renderCurrentScreen()
        })
        card.addView(makeChoiceRow(
            title = "Gender Default",
            options = ChatGender.entries.map { it.id to it.label },
            selectedId = config.genderId
        ) { id ->
            updateConfig { it.copy(genderId = id) }
            renderCurrentScreen()
        })
        card.addView(makeChoiceRow(
            title = "Mood Default",
            options = TranslateTone.entries.map { it.id to it.label },
            selectedId = config.toneId
        ) { id ->
            updateConfig { it.copy(toneId = id) }
            renderCurrentScreen()
        })
        card.addView(makeChoiceRow(
            title = "Relations Default",
            options = RelationStage.entries.map { it.id to it.label },
            selectedId = config.stageId
        ) { id ->
            updateConfig { it.copy(stageId = id) }
            renderCurrentScreen()
        })
        card.addView(makeToggleRow("Auto Translate Clipboard", "Terjemahkan teks yang baru disalin otomatis", config.autoTranslateClipboard) { on ->
            updateConfig { it.copy(autoTranslateClipboard = on) }
        })

        val history = KeyboardSettingsStore.getTranslationHistory(this)
        card.addView(makeActionRow("Riwayat Terjemahan", "${history.size} riwayat tersimpan (ketuk untuk lihat)") {
            val msg = if (history.isEmpty()) "Belum ada riwayat terjemahan." else history.take(12).joinToString("\n• ", prefix = "• ")
            AlertDialog.Builder(this)
                .setTitle("Riwayat Terjemahan")
                .setMessage(msg)
                .setPositiveButton("Tutup", null)
                .setNeutralButton("Hapus Riwayat") { _, _ ->
                    KeyboardSettingsStore.clearTranslationHistory(this)
                    renderCurrentScreen()
                }
                .show()
        })
        container.addView(card)
    }

    // 5. EMOJI, GIF & STIKER
    private fun renderEmojiSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeToggleRow("Emoji Modern (NEX Style)", "Grid 8 kolom + kategori ikon outline", config.emojiModernStyle) { on ->
            updateConfig { it.copy(emojiModernStyle = on) }
        })
        card.addView(makeToggleRow("Tampilkan Tombol GIF", "Akses cepat panel GIF/Kaomoji", config.showGif) { on ->
            updateConfig { it.copy(showGif = on) }
        })
        card.addView(makeToggleRow("Tampilkan Stiker", "Aktifkan paket stiker teks ekspresif", config.showSticker) { on ->
            updateConfig { it.copy(showSticker = on) }
        })
        val favs = KeyboardSettingsStore.getFavoriteEmojis(this)
        card.addView(makeActionRow("Emoji Favorit", favs.joinToString(" ")) {
            val input = EditText(this).apply { setText(favs.joinToString(",")) }
            AlertDialog.Builder(this)
                .setTitle("Edit Emoji Favorit (pisahkan koma)")
                .setView(input)
                .setPositiveButton("Simpan") { _, _ ->
                    val list = input.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    KeyboardSettingsStore.saveFavoriteEmojis(this, list)
                    renderCurrentScreen()
                }
                .setNegativeButton("Batal", null)
                .show()
        })
        container.addView(card)
    }

    // 6. SUARA & GETARAN
    private fun renderSoundSection(container: LinearLayout) {
        KeySoundEngine.init(this)
        val card = makeCard()
        card.addView(makeToggleRow("Suara Tombol", "Bunyikan efek suara saat mengetik", config.soundEnabled) { on ->
            updateConfig { it.copy(soundEnabled = on) }
            if (on) KeySoundEngine.play(this, config.soundEffect, config.soundVolumePct)
        })
        card.addView(makeChoiceRow(
            title = "Efek Suara",
            options = listOf("soft" to "Klik Lembut", "click" to "Mekanik", "type" to "Mesin Tik", "bubble" to "Pop Halus"),
            selectedId = config.soundEffect
        ) { id ->
            updateConfig { it.copy(soundEffect = id) }
            KeySoundEngine.play(this, id, config.soundVolumePct.coerceAtLeast(45))
            renderCurrentScreen()
        })
        card.addView(makeSliderRow("Volume Suara", config.soundVolumePct, 0, 100, "%") { v ->
            updateConfig { it.copy(soundVolumePct = v) }
            if (config.soundEnabled && v > 0) {
                KeySoundEngine.play(this, config.soundEffect, v)
            }
        })
        card.addView(makeToggleRow("Getaran (Haptic Feedback)", "Getaran lembut setiap menekan tombol", config.hapticEnabled) { on ->
            updateConfig { it.copy(hapticEnabled = on) }
        })
        card.addView(makeSliderRow("Kekuatan Getaran", config.hapticStrengthPct, 10, 100, "%") { v ->
            updateConfig { it.copy(hapticStrengthPct = v) }
        })
        container.addView(card)
    }

    // 7. PRIVASI & KEAMANAN
    private fun renderPrivacySection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeToggleRow("Mode Privat (Incognito)", "Jangan simpan riwayat terjemahan, clipboard, atau emoji", config.incognitoMode) { on ->
            updateConfig { it.copy(incognitoMode = on) }
        })
        card.addView(makeToggleRow("Proteksi Data Lokal", "Lindungi preferensi & kamus di penyimpanan internal", config.encryptLocalData) { on ->
            updateConfig { it.copy(encryptLocalData = on) }
        })
        card.addView(makeActionRow("Izin Mikrofon (Ketik Suara)", if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) "✓ Aktif — Ketik suara siap dipakai" else "Belum aktif — Ketuk untuk izinkan mikrofon") {
            requestMicPermission()
        })
        card.addView(makeActionRow("Izin Aplikasi", "INTERNET, VIBRATE & RECORD_AUDIO (Mikrofon)") {
            AlertDialog.Builder(this)
                .setTitle("Transparansi Izin")
                .setMessage("NEX Keyboard hanya meminta izin:\n• INTERNET: untuk terjemahan kalimat online.\n• VIBRATE: untuk getaran tombol.\n• RECORD_AUDIO: untuk fitur ketik suara otomatis.\n\nData ketikan tidak pernah dikirim saat Mode Privat aktif.")
                .setPositiveButton("OK", null)
                .show()
        })
        card.addView(makeActionRow("Hapus Semua Data Keyboard", "Hapus riwayat terjemahan, kamus pribadi, dan emoji terakhir") {
            AlertDialog.Builder(this)
                .setTitle("Hapus Data Keyboard?")
                .setMessage("Semua riwayat terjemahan, kata kamus pribadi, dan emoji terakhir akan dihapus.")
                .setPositiveButton("Hapus") { _, _ ->
                    KeyboardSettingsStore.clearAllUserData(this)
                    Toast.makeText(this, "Data riwayat & kamus telah dihapus", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        })
        container.addView(card)
    }

    // 8. PINTASAN & FITUR CERDAS
    private fun renderSmartSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeToggleRow("Clipboard Pintar & Papan Tempel", "Simpan salinan & tempel cepat dari toolbar", config.clipboardEnabled) { on ->
            updateConfig { it.copy(clipboardEnabled = on) }
        })
        card.addView(makeToggleRow("Auto Expand & Macro", "Ubah singkatan otomatis saat tekan Spasi (mis. otw)", config.autoExpandEnabled) { on ->
            updateConfig { it.copy(autoExpandEnabled = on) }
        })
        val expandMap = KeyboardSettingsStore.getAutoExpandMap(this)
        card.addView(makeActionRow("Kelola Quick Text & Macro", "${expandMap.size} pintasan aktif (ketuk untuk tambah)") {
            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(8), dp(18), 0)
            }
            val edtKey = EditText(this).apply { hint = "Singkatan (mis. /lokasi)" }
            val edtVal = EditText(this).apply { hint = "Teks lengkap" }
            layout.addView(edtKey)
            layout.addView(edtVal)
            val existing = expandMap.entries.joinToString("\n") { "${it.key} → ${it.value}" }
            layout.addView(TextView(this).apply {
                text = "\nPintasan aktif:\n$existing"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            })
            AlertDialog.Builder(this)
                .setTitle("Tambah Auto Expand / Macro")
                .setView(layout)
                .setPositiveButton("Tambah") { _, _ ->
                    val k = edtKey.text.toString().trim()
                    val v = edtVal.text.toString().trim()
                    if (k.isNotEmpty() && v.isNotEmpty()) {
                        expandMap[k] = v
                        KeyboardSettingsStore.saveAutoExpandMap(this, expandMap)
                        renderCurrentScreen()
                    }
                }
                .setNegativeButton("Tutup", null)
                .show()
        })
        container.addView(card)
    }

    // 9. CADANGAN & SINKRONISASI
    private fun renderBackupSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeActionRow("Status Koneksi", if (isOnline()) "Terhubung ke internet (Siap Sinkronisasi)" else "Offline (Mode Lokal)") {})
        card.addView(makeToggleRow("Sinkronisasi Otomatis", "Sinkronkan tema, kamus, dan pintasan", config.syncEnabled) { on ->
            updateConfig { it.copy(syncEnabled = on) }
        })
        card.addView(makeActionRow("Backup Data (Salin JSON)", "Ekspor seluruh pengaturan ke clipboard sebagai JSON") {
            val json = KeyboardSettingsStore.exportBackupJson(this)
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("NEX Keyboard Backup", json))
            Toast.makeText(this, "Backup JSON disalin ke clipboard!", Toast.LENGTH_SHORT).show()
        })
        card.addView(makeActionRow("Pulihkan Data (Restore JSON)", "Tempel JSON backup untuk memulihkan pengaturan") {
            val edt = EditText(this).apply {
                hint = "Tempel JSON backup di sini..."
                minLines = 4
            }
            AlertDialog.Builder(this)
                .setTitle("Pulihkan Data Backup")
                .setView(edt)
                .setPositiveButton("Pulihkan") { _, _ ->
                    val ok = KeyboardSettingsStore.importBackupJson(this, edt.text.toString())
                    if (ok) {
                        config = KeyboardSettingsStore.load(this)
                        renderCurrentScreen()
                        Toast.makeText(this, "Pengaturan berhasil dipulihkan!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Format JSON backup tidak valid", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        })
        container.addView(card)
    }

    // 10. TENTANG
    private fun renderAboutSection(container: LinearLayout) {
        val card = makeCard()
        card.addView(makeActionRow("Nex Keyboard", "Versi 1.0.0 • Pengembang: Indra Dwiky (© 2026)") {})
        card.addView(makeActionRow("Kontak Resmi", "indrabinaries@gmail.com • Berlaku: 3 Desember 2026") {})
        card.addView(makeActionRow("Status Koneksi Translate", if (isOnline()) "Online — Terjemahan Live Aktif" else "Offline — Menggunakan Kamus Lokal") {})
        card.addView(makeActionRow("Bagian I — Pemberitahuan Hak Cipta", "© 2026 Indra Dwiky. Seluruh Hak Dilindungi. (Ketuk untuk baca)") {
            showLongLegalDialog(
                "Pemberitahuan Hak Cipta — Nex Keyboard",
                """
                Nama Aplikasi: Nex Keyboard
                Pengembang & Pemegang Hak Cipta: Indra Dwiky
                Email Resmi: indrabinaries@gmail.com
                Tanggal Berlaku: 3 Desember 2026

                1. Kepemilikan Hak Cipta
                © 2026 Indra Dwiky. Seluruh Hak Dilindungi.
                Nex Keyboard merupakan aplikasi papan ketik pintar yang mengintegrasikan fungsi papan ketik dengan penerjemahan bahasa sehari-hari, slang, serta penyesuaian gaya komunikasi. Seluruh karya orisinal merupakan hak kekayaan intelektual Indra Dwiky dengan menghormati lisensi pihak ketiga.

                2. Cakupan Perlindungan
                Mencakup nama & merek Nex Keyboard, logo/ikon, desain UI/UX, tata letak papan ketik, fitur penerjemahan, kode program, tema/ilustrasi/animasi orisinal, serta dokumentasi.

                3. Larangan Penggunaan Tanpa Izin
                Dilarang menggandakan, mendistribusikan, memakai identitas untuk kepentingan komersial, menyalin desain/kode orisinal, atau mengaku sebagai pengembang resmi tanpa izin tertulis.

                4. Kontak Hak Cipta
                Email: indrabinaries@gmail.com
                """.trimIndent()
            )
        })
        card.addView(makeActionRow("Bagian II — Kebijakan Privasi", "Transparansi data, UU PDP No. 27/2022 & hak pengguna (Ketuk untuk baca)") {
            showLongLegalDialog(
                "Kebijakan Privasi — Nex Keyboard",
                """
                Terakhir Diperbarui: 3 Desember 2026
                Pengembang: Indra Dwiky • indrabinaries@gmail.com

                1. Pendahuluan & Tanpa Akun Wajib
                Nex Keyboard tidak mewajibkan pendaftaran akun, email, atau kata sandi untuk fungsi utama.

                2. Informasi yang Diproses & Metode Hybrid
                • Pemrosesan Lokal (Perangkat): Tema, ukuran, tata letak, suara/getaran, kamus pribadi, dan pengetikan lokal disimpan aman di perangkat.
                • Pemrosesan Server (Daring): Teks terjemahan daring (bahasa natural, slang, mood, gender, relasi) dapat diteruskan ke server/penyedia terjemahan saat fitur digunakan. Jangan masukkan kata sandi, PIN, OTP, atau data pembayaran ke fitur terjemahan.

                3. Privasi Input & Izin Aplikasi
                • Internet: koneksi fitur terjemahan daring.
                • Mikrofon: fitur ketik suara (Voice Typing).
                • Penyimpanan/Media: impor media atau backup/restore.
                • Papan Ketik: menjalankan fungsi pengetikan sistem.
                Kolom kata sandi tidak pernah sengaja dipakai untuk analisis atau terjemahan.

                4. Penyimpanan, Keamanan & Hak Pengguna
                Data lokal dapat dihapus langsung lewat menu Privasi & Keamanan → Hapus Semua Data Keyboard atau dengan mencopot aplikasi. Pengguna berhak meminta akses, koreksi, atau penghapusan data melalui email resmi.

                5. Dasar Hukum
                Disusun sesuai UU No. 27 Tahun 2022 tentang Pelindungan Data Pribadi (UU PDP), peraturan perlindungan konsumen RI, serta ketentuan Google Play Store & Apple App Store.

                NEX KEYBOARD — Mengetik Lebih Natural. Menerjemahkan Tanpa Kaku. Bebas Mengekspresikan Diri.
                """.trimIndent()
            )
        })
        container.addView(card)
    }

    private fun showLongLegalDialog(title: String, body: String) {
        val scroll = android.widget.ScrollView(this).apply {
            setPadding(dp(18), dp(12), dp(18), dp(8))
        }
        val tv = TextView(this).apply {
            text = body
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        scroll.addView(tv)
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(scroll)
            .setPositiveButton("Tutup", null)
            .show()
    }

    // UI Helper Builders
    private fun makeCard(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.bg_translate_card)
        setPadding(dp(12), dp(8), dp(12), dp(12))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun makeSectionLabel(label: String): TextView = TextView(this).apply {
        text = label
        setTextColor(ContextCompat.getColor(context, R.color.nex_accent))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(8), 0, dp(4))
    }

    private fun makeActionPill(label: String, primary: Boolean, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        setBackgroundResource(if (primary) R.drawable.bg_key_action else R.drawable.bg_key_special)
        setTextColor(ContextCompat.getColor(context, if (primary) R.color.kb_white else R.color.kb_text))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        setTypeface(null, Typeface.BOLD)
        setOnClickListener { onClick() }
    }

    private fun makeToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, dp(10))
        }
        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        textCol.addView(TextView(this).apply {
            text = title
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTypeface(null, Typeface.BOLD)
        })
        textCol.addView(TextView(this).apply {
            text = subtitle
            setTextColor(ContextCompat.getColor(context, R.color.kb_hint))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        })
        val sw = MaterialSwitch(this).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
        }
        row.addView(textCol)
        row.addView(sw)
        return row
    }

    private fun makeSliderRow(title: String, initial: Int, min: Int, max: Int, unit: String, onStop: (Int) -> Unit): View {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, dp(6))
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val titleTv = TextView(this).apply {
            text = title
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val valTv = TextView(this).apply {
            text = "$initial$unit"
            setTextColor(ContextCompat.getColor(context, R.color.nex_accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
        }
        header.addView(titleTv)
        header.addView(valTv)
        wrap.addView(header)

        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = (initial - min).coerceIn(0, max - min)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    valTv.text = "${min + progress}$unit"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    onStop(min + progress)
                }
            })
        }
        wrap.addView(seek)
        return wrap
    }

    private fun makeChoiceRow(
        title: String,
        options: List<Pair<String, String>>,
        selectedId: String,
        onSelect: (String) -> Unit
    ): View {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, dp(6))
        }
        wrap.addView(TextView(this).apply {
            text = title
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTypeface(null, Typeface.BOLD)
        })
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
        }
        options.forEachIndexed { idx, (id, label) ->
            val active = id == selectedId
            row.addView(TextView(this).apply {
                text = label
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                setTypeface(null, Typeface.BOLD)
                setBackgroundResource(if (active) R.drawable.bg_key_action else R.drawable.bg_key_special)
                setTextColor(ContextCompat.getColor(context, if (active) R.color.kb_white else R.color.kb_text))
                setPadding(dp(6), dp(6), dp(6), dp(6))
                layoutParams = LinearLayout.LayoutParams(0, dp(32), 1f).apply {
                    if (idx < options.lastIndex) marginEnd = dp(4)
                }
                setOnClickListener { onSelect(id) }
            })
        }
        wrap.addView(row)
        return wrap
    }

    private fun makeActionRow(title: String, subtitle: String, onClick: () -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, dp(10))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        row.addView(TextView(this).apply {
            text = title
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTypeface(null, Typeface.BOLD)
        })
        row.addView(TextView(this).apply {
            text = subtitle
            setTextColor(ContextCompat.getColor(context, R.color.kb_hint))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
        })
        return row
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
