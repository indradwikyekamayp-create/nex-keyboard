package com.nexmedia.keyboard.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class KeyboardConfig(
    // 1. Umum
    val oneHandedMode: String = "standard", // standard | left | right | floating
    val keyboardScalePct: Int = 100,        // 75..100
    val keyHeightDp: Int = 50,              // 40..62
    val keySpacingDp: Int = 2,              // 1..6
    val keyboardLayout: String = "qwerty",  // qwerty | qwertz
    val showToolbar: Boolean = true,

    // 2. Tampilan & Tema
    val themeId: String = "super_amoled",   // super_amoled | astronot | antarbintang | dark_rose | sakura_neon | bunga_lotus | cyber_purple | dark_luxury | minimal_white
    val transparencyPct: Int = 96,          // 50..100
    val keyShape: String = "rounded",       // flat | rounded | pill | bubble
    val fontStyle: String = "sans",         // sans | serif | mono
    val animationsEnabled: Boolean = true,

    // 3. Pengetikan
    val wordPrediction: Boolean = true,
    val autoCorrect: Boolean = false,
    val autoCap: Boolean = true,
    val autoSpacePeriod: Boolean = true,
    val learnTyping: Boolean = true,
    val keyPreviewPopup: Boolean = true,
    val glideTyping: Boolean = true,

    // 4. Translate
    val translateEnabled: Boolean = true,
    val sourceLangCode: String = "id",
    val targetLangCode: String = "en",
    val genderId: String = ChatGender.FEMALE.id,
    val stageId: String = RelationStage.PDKT.id,
    val toneId: String = TranslateTone.CHILL.id,
    val autoTranslateClipboard: Boolean = true,

    // 5. Emoji, GIF & Stiker
    val emojiModernStyle: Boolean = true,
    val showSticker: Boolean = true,
    val showGif: Boolean = true,

    // 6. Suara & Getaran
    val soundEnabled: Boolean = false,
    val soundEffect: String = "soft",       // soft | click | type
    val soundVolumePct: Int = 70,           // 0..100
    val hapticEnabled: Boolean = true,
    val hapticStrengthPct: Int = 60,        // 0..100

    // 7. Privasi & Keamanan
    val incognitoMode: Boolean = false,
    val encryptLocalData: Boolean = true,

    // 8. Pintasan & Fitur Cerdas
    val clipboardEnabled: Boolean = true,
    val autoExpandEnabled: Boolean = true,
    val aiAssistantEnabled: Boolean = true,

    // 9. Cadangan & Sinkronisasi
    val syncEnabled: Boolean = false,
    val accountEmail: String = ""
)

object KeyboardSettingsStore {
    const val PREFS_NAME = "nex_keyboard_prefs"
    private const val KEY_JSON_CONFIG = "config_json_v2"
    private const val KEY_AUTO_EXPAND = "auto_expand_map"
    private const val KEY_PERSONAL_DICT = "personal_dictionary"
    private const val KEY_TR_HISTORY = "translation_history"
    private const val KEY_FAV_EMOJIS = "favorite_emojis"
    private const val KEY_CLIP_HISTORY = "clipboard_history"

    private val defaultExpandMap = linkedMapOf(
        "otw" to "On the way!",
        "gws" to "Get well soon!",
        "tysm" to "Thank you so much!",
        "/alamat" to "Jl. Merdeka No. 10, Jakarta",
        "/salam" to "Halo, selamat pagi! Ada yang bisa dibantu?"
    )

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): KeyboardConfig {
        val p = prefs(context)
        val raw = p.getString(KEY_JSON_CONFIG, null)
        if (!raw.isNullOrBlank()) {
            return runCatching { fromJson(JSONObject(raw)) }.getOrElse { KeyboardConfig() }
        }
        // Migrate legacy flat keys if present
        return KeyboardConfig(
            sourceLangCode = p.getString("source_lang", "id") ?: "id",
            targetLangCode = p.getString("target_lang", "en") ?: "en",
            genderId = p.getString("gender", ChatGender.FEMALE.id) ?: ChatGender.FEMALE.id,
            stageId = p.getString("stage", RelationStage.PDKT.id) ?: RelationStage.PDKT.id,
            toneId = p.getString("tone", TranslateTone.CHILL.id) ?: TranslateTone.CHILL.id
        )
    }

    fun save(context: Context, config: KeyboardConfig) {
        prefs(context).edit()
            .putString(KEY_JSON_CONFIG, toJson(config).toString())
            // Keep legacy keys synced for compatibility
            .putString("source_lang", config.sourceLangCode)
            .putString("target_lang", config.targetLangCode)
            .putString("gender", config.genderId)
            .putString("stage", config.stageId)
            .putString("tone", config.toneId)
            .apply()
    }

    fun reset(context: Context): KeyboardConfig {
        val def = KeyboardConfig()
        prefs(context).edit().clear().apply()
        save(context, def)
        saveAutoExpandMap(context, defaultExpandMap)
        return def
    }

    fun getAutoExpandMap(context: Context): LinkedHashMap<String, String> {
        val raw = prefs(context).getString(KEY_AUTO_EXPAND, null)
        if (raw.isNullOrBlank()) return LinkedHashMap(defaultExpandMap)
        return runCatching {
            val obj = JSONObject(raw)
            val map = LinkedHashMap<String, String>()
            obj.keys().forEach { k -> map[k] = obj.optString(k, "") }
            map
        }.getOrElse { LinkedHashMap(defaultExpandMap) }
    }

    fun saveAutoExpandMap(context: Context, map: Map<String, String>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        prefs(context).edit().putString(KEY_AUTO_EXPAND, obj.toString()).apply()
    }

    fun getPersonalDictionary(context: Context): MutableList<String> {
        val raw = prefs(context).getString(KEY_PERSONAL_DICT, null) ?: return mutableListOf("Makasih", "Semangat", "Kabari ya")
        return runCatching {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { arr.getString(it) }
        }.getOrElse { mutableListOf() }
    }

    fun addPersonalWord(context: Context, word: String) {
        val clean = word.trim()
        if (clean.isEmpty()) return
        val list = getPersonalDictionary(context)
        if (!list.any { it.equals(clean, ignoreCase = true) }) {
            list.add(0, clean)
            prefs(context).edit().putString(KEY_PERSONAL_DICT, JSONArray(list).toString()).apply()
        }
    }

    fun clearPersonalDictionary(context: Context) {
        prefs(context).edit().putString(KEY_PERSONAL_DICT, "[]").apply()
    }

    fun getTranslationHistory(context: Context): MutableList<String> {
        val raw = prefs(context).getString(KEY_TR_HISTORY, null) ?: return mutableListOf()
        return runCatching {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { arr.getString(it) }
        }.getOrElse { mutableListOf() }
    }

    fun addTranslationHistory(context: Context, source: String, result: String) {
        if (source.isBlank() || result.isBlank()) return
        val list = getTranslationHistory(context)
        val entry = "$source → $result"
        list.remove(entry)
        list.add(0, entry)
        if (list.size > 30) list.removeAt(list.lastIndex)
        prefs(context).edit().putString(KEY_TR_HISTORY, JSONArray(list).toString()).apply()
    }

    fun clearTranslationHistory(context: Context) {
        prefs(context).edit().remove(KEY_TR_HISTORY).apply()
    }

    fun getClipboardHistory(context: Context): MutableList<String> {
        val raw = prefs(context).getString(KEY_CLIP_HISTORY, null) ?: return mutableListOf()
        return runCatching {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { arr.getString(it) }
        }.getOrElse { mutableListOf() }
    }

    fun addClipboardHistory(context: Context, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val list = getClipboardHistory(context)
        list.remove(clean)
        list.add(0, clean)
        if (list.size > 15) list.removeAt(list.lastIndex)
        prefs(context).edit().putString(KEY_CLIP_HISTORY, JSONArray(list).toString()).apply()
    }

    fun clearClipboardHistory(context: Context) {
        prefs(context).edit().remove(KEY_CLIP_HISTORY).apply()
    }

    fun getFavoriteEmojis(context: Context): MutableList<String> {
        val raw = prefs(context).getString(KEY_FAV_EMOJIS, "❤️,😍,😂,🔥,👍,✨,🙏,🥳") ?: ""
        return raw.split(",").filter { it.isNotBlank() }.toMutableList()
    }

    fun saveFavoriteEmojis(context: Context, list: List<String>) {
        prefs(context).edit().putString(KEY_FAV_EMOJIS, list.joinToString(",")).apply()
    }

    fun clearAllUserData(context: Context) {
        prefs(context).edit()
            .remove(KEY_PERSONAL_DICT)
            .remove(KEY_TR_HISTORY)
            .remove("recent_emojis")
            .apply()
    }

    fun exportBackupJson(context: Context): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("config", toJson(load(context)))
        root.put("autoExpand", JSONObject(getAutoExpandMap(context)))
        root.put("dictionary", JSONArray(getPersonalDictionary(context)))
        root.put("favoriteEmojis", JSONArray(getFavoriteEmojis(context)))
        return root.toString(2)
    }

    fun importBackupJson(context: Context, rawJson: String): Boolean {
        return runCatching {
            val root = JSONObject(rawJson)
            root.optJSONObject("config")?.let { save(context, fromJson(it)) }
            root.optJSONObject("autoExpand")?.let { obj ->
                val map = LinkedHashMap<String, String>()
                obj.keys().forEach { k -> map[k] = obj.optString(k, "") }
                saveAutoExpandMap(context, map)
            }
            root.optJSONArray("dictionary")?.let { arr ->
                prefs(context).edit().putString(KEY_PERSONAL_DICT, arr.toString()).apply()
            }
            root.optJSONArray("favoriteEmojis")?.let { arr ->
                val list = List(arr.length()) { arr.getString(it) }
                saveFavoriteEmojis(context, list)
            }
            true
        }.getOrDefault(false)
    }

    private fun toJson(c: KeyboardConfig): JSONObject = JSONObject().apply {
        put("oneHandedMode", c.oneHandedMode)
        put("keyboardScalePct", c.keyboardScalePct)
        put("keyHeightDp", c.keyHeightDp)
        put("keySpacingDp", c.keySpacingDp)
        put("keyboardLayout", c.keyboardLayout)
        put("showToolbar", c.showToolbar)
        put("themeId", c.themeId)
        put("transparencyPct", c.transparencyPct)
        put("keyShape", c.keyShape)
        put("fontStyle", c.fontStyle)
        put("animationsEnabled", c.animationsEnabled)
        put("wordPrediction", c.wordPrediction)
        put("autoCorrect", c.autoCorrect)
        put("autoCap", c.autoCap)
        put("autoSpacePeriod", c.autoSpacePeriod)
        put("learnTyping", c.learnTyping)
        put("keyPreviewPopup", c.keyPreviewPopup)
        put("glideTyping", c.glideTyping)
        put("translateEnabled", c.translateEnabled)
        put("sourceLangCode", c.sourceLangCode)
        put("targetLangCode", c.targetLangCode)
        put("genderId", c.genderId)
        put("stageId", c.stageId)
        put("toneId", c.toneId)
        put("autoTranslateClipboard", c.autoTranslateClipboard)
        put("emojiModernStyle", c.emojiModernStyle)
        put("showSticker", c.showSticker)
        put("showGif", c.showGif)
        put("soundEnabled", c.soundEnabled)
        put("soundEffect", c.soundEffect)
        put("soundVolumePct", c.soundVolumePct)
        put("hapticEnabled", c.hapticEnabled)
        put("hapticStrengthPct", c.hapticStrengthPct)
        put("incognitoMode", c.incognitoMode)
        put("encryptLocalData", c.encryptLocalData)
        put("clipboardEnabled", c.clipboardEnabled)
        put("autoExpandEnabled", c.autoExpandEnabled)
        put("aiAssistantEnabled", c.aiAssistantEnabled)
        put("syncEnabled", c.syncEnabled)
        put("accountEmail", c.accountEmail)
    }

    private fun fromJson(o: JSONObject): KeyboardConfig {
        val d = KeyboardConfig()
        return KeyboardConfig(
            oneHandedMode = o.optString("oneHandedMode", d.oneHandedMode),
            keyboardScalePct = o.optInt("keyboardScalePct", d.keyboardScalePct).coerceIn(75, 100),
            keyHeightDp = o.optInt("keyHeightDp", d.keyHeightDp).coerceIn(40, 62),
            keySpacingDp = o.optInt("keySpacingDp", d.keySpacingDp).coerceIn(1, 6),
            keyboardLayout = o.optString("keyboardLayout", d.keyboardLayout),
            showToolbar = o.optBoolean("showToolbar", d.showToolbar),
            themeId = o.optString("themeId", d.themeId),
            transparencyPct = o.optInt("transparencyPct", d.transparencyPct).coerceIn(50, 100),
            keyShape = o.optString("keyShape", d.keyShape),
            fontStyle = o.optString("fontStyle", d.fontStyle),
            animationsEnabled = o.optBoolean("animationsEnabled", d.animationsEnabled),
            wordPrediction = o.optBoolean("wordPrediction", d.wordPrediction),
            autoCorrect = o.optBoolean("autoCorrect", d.autoCorrect),
            autoCap = o.optBoolean("autoCap", d.autoCap),
            autoSpacePeriod = o.optBoolean("autoSpacePeriod", d.autoSpacePeriod),
            learnTyping = o.optBoolean("learnTyping", d.learnTyping),
            keyPreviewPopup = o.optBoolean("keyPreviewPopup", d.keyPreviewPopup),
            glideTyping = o.optBoolean("glideTyping", d.glideTyping),
            translateEnabled = o.optBoolean("translateEnabled", d.translateEnabled),
            sourceLangCode = o.optString("sourceLangCode", d.sourceLangCode),
            targetLangCode = o.optString("targetLangCode", d.targetLangCode),
            genderId = o.optString("genderId", d.genderId),
            stageId = o.optString("stageId", d.stageId),
            toneId = o.optString("toneId", d.toneId),
            autoTranslateClipboard = o.optBoolean("autoTranslateClipboard", d.autoTranslateClipboard),
            emojiModernStyle = o.optBoolean("emojiModernStyle", d.emojiModernStyle),
            showSticker = o.optBoolean("showSticker", d.showSticker),
            showGif = o.optBoolean("showGif", d.showGif),
            soundEnabled = o.optBoolean("soundEnabled", d.soundEnabled),
            soundEffect = o.optString("soundEffect", d.soundEffect),
            soundVolumePct = o.optInt("soundVolumePct", d.soundVolumePct).coerceIn(0, 100),
            hapticEnabled = o.optBoolean("hapticEnabled", d.hapticEnabled),
            hapticStrengthPct = o.optInt("hapticStrengthPct", d.hapticStrengthPct).coerceIn(0, 100),
            incognitoMode = o.optBoolean("incognitoMode", d.incognitoMode),
            encryptLocalData = o.optBoolean("encryptLocalData", d.encryptLocalData),
            clipboardEnabled = o.optBoolean("clipboardEnabled", d.clipboardEnabled),
            autoExpandEnabled = o.optBoolean("autoExpandEnabled", d.autoExpandEnabled),
            aiAssistantEnabled = o.optBoolean("aiAssistantEnabled", d.aiAssistantEnabled),
            syncEnabled = o.optBoolean("syncEnabled", d.syncEnabled),
            accountEmail = o.optString("accountEmail", d.accountEmail)
        )
    }
}
