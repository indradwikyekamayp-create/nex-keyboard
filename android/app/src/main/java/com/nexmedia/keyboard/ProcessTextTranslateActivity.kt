package com.nexmedia.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.nexmedia.keyboard.data.ChatGender
import com.nexmedia.keyboard.data.RelationStage
import com.nexmedia.keyboard.data.TranslateTone
import com.nexmedia.keyboard.data.TranslationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Muncul otomatis saat user menekan & memilih teks chat teman di aplikasi lain
 * (WhatsApp, Telegram, Instagram, dll) -> pilih "Terjemahkan (NEX)".
 */
class ProcessTextTranslateActivity : AppCompatActivity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val repo = TranslationRepository()
    private var translatedResult: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val selectedText = (
            intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
                ?: intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            )?.toString()?.trim().orEmpty()
        if (selectedText.isEmpty()) {
            finish()
            return
        }

        val prefs = getSharedPreferences("nex_keyboard_prefs", MODE_PRIVATE)
        val genderId = prefs.getString("gender", ChatGender.MALE.id)
        val stageId = prefs.getString("stage", RelationStage.KENALAN.id)
        val toneId = prefs.getString("tone", TranslateTone.CHILL.id)
        val gender = ChatGender.entries.firstOrNull { it.id == genderId } ?: ChatGender.MALE
        val stage = RelationStage.entries.firstOrNull { it.id == stageId } ?: RelationStage.KENALAN
        val mood = TranslateTone.entries.firstOrNull { it.id == toneId } ?: TranslateTone.CHILL

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_translate_card)
            val pad = dp(18)
            setPadding(pad, pad, pad, pad)
            layoutParams = ViewGroup.LayoutParams(
                (resources.displayMetrics.widthPixels * 0.90f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val header = TextView(this).apply {
            text = "NEX Translate (ke Indonesia)"
            setTextColor(ContextCompat.getColor(context, R.color.nex_accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTypeface(null, Typeface.BOLD)
        }

        val sourceLabel = TextView(this).apply {
            text = selectedText
            setTextColor(ContextCompat.getColor(context, R.color.kb_hint))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setPadding(0, dp(10), 0, dp(8))
        }

        val resultLabel = TextView(this).apply {
            text = "Menerjemahkan..."
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(ContextCompat.getColor(context, R.color.kb_translate_input))
        }

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(0, dp(14), 0, 0)
        }

        val btnCopy = TextView(this).apply {
            text = "Salin"
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_key_action)
            setTextColor(ContextCompat.getColor(context, R.color.kb_white))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(18), dp(9), dp(18), dp(9))
            setOnClickListener {
                val txt = translatedResult.ifBlank { selectedText }
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("NEX Translation", txt))
                Toast.makeText(this@ProcessTextTranslateActivity, "Terjemahan disalin", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        val btnClose = TextView(this).apply {
            text = "Tutup"
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_key_special)
            setTextColor(ContextCompat.getColor(context, R.color.kb_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(16), dp(9), dp(16), dp(9))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(8)
            }
            setOnClickListener { finish() }
        }

        btnRow.addView(btnClose)
        btnRow.addView(btnCopy)

        card.addView(header)
        card.addView(sourceLabel)
        card.addView(resultLabel)
        card.addView(btnRow)

        val wrapper = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setOnClickListener { finish() }
            addView(card)
        }
        card.setOnClickListener { /* keep open when tapping inside card */ }

        setContentView(wrapper)

        scope.launch {
            val res = repo.translate(
                text = selectedText,
                sourceLang = "en",
                targetLang = "id",
                tone = mood,
                gender = gender,
                stage = stage
            )
            translatedResult = res.translatedText.ifBlank { selectedText }
            resultLabel.text = translatedResult
        }
    }

    private fun dp(v: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            v.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
