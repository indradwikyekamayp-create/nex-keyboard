package com.nexmedia.keyboard.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class TranslationResult(
    val translatedText: String,
    val detectedLang: String? = null,
    val isFallbackDemo: Boolean = false
)

/**
 * Repository translate 2 arah (ID <-> EN) + NEX Style Engine.
 * - Normalisasi singkatan chat ID/EN sebelum lookup & API call
 * - Kamus frasa kurasi + MyMemory + Lingva fallback
 * - Gaya Kenalan natural (non-slang, tanpa kaku) vs PDKT/Gebetan (slang)
 */
class TranslationRepository(
    private val endpointUrl: String = "",
    private val authTokenProvider: () -> String? = { null }
) {
    private val slangRules: List<Pair<Regex, String>> = listOf(
        Regex("\\bwhat do you mean\\b", RegexOption.IGNORE_CASE) to "wdym",
        Regex("\\bwhat does that mean\\b", RegexOption.IGNORE_CASE) to "wdym",
        Regex("\\bwhat are you doing\\b", RegexOption.IGNORE_CASE) to "wyd",
        Regex("\\bwhat is up\\b", RegexOption.IGNORE_CASE) to "wassup",
        Regex("\\bhow are you doing\\b", RegexOption.IGNORE_CASE) to "hru",
        Regex("\\bhow are you\\b", RegexOption.IGNORE_CASE) to "how r u",
        Regex("\\bwhere are you\\b", RegexOption.IGNORE_CASE) to "where r u",
        Regex("\\bi love you so much\\b", RegexOption.IGNORE_CASE) to "ilysm",
        Regex("\\bi love you\\b", RegexOption.IGNORE_CASE) to "ily",
        Regex("\\bi miss you so much\\b", RegexOption.IGNORE_CASE) to "i miss u sm",
        Regex("\\bi miss you\\b", RegexOption.IGNORE_CASE) to "i miss u",
        Regex("\\bi like you\\b", RegexOption.IGNORE_CASE) to "i like u",
        Regex("\\bdo you like\\b", RegexOption.IGNORE_CASE) to "do u like",
        Regex("\\bdo you want\\b", RegexOption.IGNORE_CASE) to "do u want",
        Regex("\\bdo you know\\b", RegexOption.IGNORE_CASE) to "do u know",
        Regex("\\bwhat do you think\\b", RegexOption.IGNORE_CASE) to "wdyt",
        Regex("\\bwhat is your\\b", RegexOption.IGNORE_CASE) to "what's ur",
        Regex("\\bare you okay\\b", RegexOption.IGNORE_CASE) to "r u ok",
        Regex("\\bare you free\\b", RegexOption.IGNORE_CASE) to "r u free",
        Regex("\\bi don't know\\b", RegexOption.IGNORE_CASE) to "idk",
        Regex("\\bi don't care\\b", RegexOption.IGNORE_CASE) to "idc",
        Regex("\\bthank you so much\\b", RegexOption.IGNORE_CASE) to "tysm",
        Regex("\\bthank you\\b", RegexOption.IGNORE_CASE) to "ty",
        Regex("\\bthanks\\b", RegexOption.IGNORE_CASE) to "thx",
        Regex("\\bsee you later\\b", RegexOption.IGNORE_CASE) to "cya",
        Regex("\\bsee you\\b", RegexOption.IGNORE_CASE) to "cya",
        Regex("\\btalk to you later\\b", RegexOption.IGNORE_CASE) to "ttyl",
        Regex("\\byou are\\b", RegexOption.IGNORE_CASE) to "ur",
        Regex("\\bi am\\b", RegexOption.IGNORE_CASE) to "im",
        Regex("\\bi will\\b", RegexOption.IGNORE_CASE) to "ill",
        Regex("\\bi have\\b", RegexOption.IGNORE_CASE) to "ive",
        Regex("\\bdo not\\b", RegexOption.IGNORE_CASE) to "dont",
        Regex("\\bcannot\\b", RegexOption.IGNORE_CASE) to "cant",
        Regex("\\bwhat is\\b", RegexOption.IGNORE_CASE) to "whats",
        Regex("\\bthat is\\b", RegexOption.IGNORE_CASE) to "thats",
        Regex("\\byou\\b", RegexOption.IGNORE_CASE) to "u",
        Regex("\\byour\\b", RegexOption.IGNORE_CASE) to "ur",
        Regex("\\byours\\b", RegexOption.IGNORE_CASE) to "urs",
        Regex("\\bgoing to\\b", RegexOption.IGNORE_CASE) to "gonna",
        Regex("\\bwant to\\b", RegexOption.IGNORE_CASE) to "wanna",
        Regex("\\bhave to\\b", RegexOption.IGNORE_CASE) to "gotta",
        Regex("\\bgot to\\b", RegexOption.IGNORE_CASE) to "gotta",
        Regex("\\bkind of\\b", RegexOption.IGNORE_CASE) to "kinda",
        Regex("\\blet me\\b", RegexOption.IGNORE_CASE) to "lemme",
        Regex("\\bgive me\\b", RegexOption.IGNORE_CASE) to "gimme",
        Regex("\\bcome on\\b", RegexOption.IGNORE_CASE) to "cmon",
        Regex("\\bbecause\\b", RegexOption.IGNORE_CASE) to "cuz",
        Regex("\\bprobably\\b", RegexOption.IGNORE_CASE) to "prolly",
        Regex("\\bdefinitely\\b", RegexOption.IGNORE_CASE) to "def",
        Regex("\\bto be honest\\b", RegexOption.IGNORE_CASE) to "tbh",
        Regex("\\bby the way\\b", RegexOption.IGNORE_CASE) to "btw",
        Regex("\\bright now\\b", RegexOption.IGNORE_CASE) to "rn",
        Regex("\\bfor real\\b", RegexOption.IGNORE_CASE) to "fr fr",
        Regex("\\boh my god\\b", RegexOption.IGNORE_CASE) to "omg",
        Regex("\\breally\\b", RegexOption.IGNORE_CASE) to "rly",
        Regex("\\byes\\b", RegexOption.IGNORE_CASE) to "yea",
        Regex("\\bplease\\b", RegexOption.IGNORE_CASE) to "pls",
        Regex("\\btomorrow\\b", RegexOption.IGNORE_CASE) to "tmrw",
        Regex("\\btonight\\b", RegexOption.IGNORE_CASE) to "tonite",
        Regex("\\btoday\\b", RegexOption.IGNORE_CASE) to "tdy",
        Regex("\\bpeople\\b", RegexOption.IGNORE_CASE) to "ppl",
        Regex("\\babout\\b", RegexOption.IGNORE_CASE) to "abt",
        Regex("\\bforever\\b", RegexOption.IGNORE_CASE) to "4ever",
        Regex("\\blater\\b", RegexOption.IGNORE_CASE) to "l8r",
        Regex("\\bgreat\\b", RegexOption.IGNORE_CASE) to "gr8",
        Regex("\\blove\\b", RegexOption.IGNORE_CASE) to "luv",
        Regex("\\bon my way\\b", RegexOption.IGNORE_CASE) to "omw",
        Regex("\\bbe right back\\b", RegexOption.IGNORE_CASE) to "brb",
        Regex("\\blet me know\\b", RegexOption.IGNORE_CASE) to "lmk",
        Regex("\\bgot to go\\b", RegexOption.IGNORE_CASE) to "gtg",
        Regex("\\bnever mind\\b", RegexOption.IGNORE_CASE) to "nvm",
        Regex("\\bsorry\\b", RegexOption.IGNORE_CASE) to "sry",
        Regex("\\bno problem\\b", RegexOption.IGNORE_CASE) to "np",
        Regex("\\bnot going to lie\\b", RegexOption.IGNORE_CASE) to "ngl",
        Regex("\\bof course\\b", RegexOption.IGNORE_CASE) to "ofc"
    )

    suspend fun translate(
        text: String,
        sourceLang: String,
        targetLang: String,
        tone: TranslateTone,
        gender: ChatGender = ChatGender.MALE,
        stage: RelationStage = RelationStage.KENALAN
    ): TranslationResult = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return@withContext TranslationResult("")
        }

        val normalized = when (sourceLang) {
            "id" -> normalizeIndoChat(trimmed)
            "en" -> expandEnglishSlang(trimmed)
            else -> trimmed
        }

        if (endpointUrl.isNotBlank()) {
            return@withContext callBackendApi(normalized, sourceLang, targetLang, tone, gender, stage)
        }

        val curated = findCuratedPhrase(normalized, sourceLang, targetLang)
        val fullyKnown = curated == null && OfflineDictionary.isFullyKnownOffline(normalized, sourceLang)
        val rawTranslation = curated
            ?: (if (fullyKnown) OfflineDictionary.translateOfflineSentence(normalized, sourceLang, targetLang) else null)
            ?: callLingvaFallback(normalized, sourceLang, targetLang)
            ?: callMyMemoryFallback(normalized, sourceLang, targetLang)
            ?: demoTranslateRaw(normalized, sourceLang, targetLang)

        val styled = when (targetLang) {
            "en" -> applyEnStyle(fixLiteralEnArtifacts(rawTranslation), gender, stage, tone)
            "id" -> applyIndoStyle(rawTranslation, gender, stage, tone)
            else -> rawTranslation
        }

        if (curated == null && !fullyKnown) {
            delay(30)
        }
        TranslationResult(
            translatedText = styled,
            detectedLang = sourceLang,
            isFallbackDemo = curated == null && !fullyKnown
        )
    }

    fun normalizeIndoChat(text: String): String {
        var s = text.trim().replace(Regex("\\s+"), " ")
        val replacements = listOf(
            Regex("\\b(km|kmu)\\b", RegexOption.IGNORE_CASE) to "kamu",
            Regex("\\b(aq|gw|gue)\\b", RegexOption.IGNORE_CASE) to "aku",
            Regex("\\blg\\b", RegexOption.IGNORE_CASE) to "lagi",
            Regex("\\b(skrg|skg)\\b", RegexOption.IGNORE_CASE) to "sekarang",
            Regex("\\b(udh|sdh|dah)\\b", RegexOption.IGNORE_CASE) to "sudah",
            Regex("\\bblm\\b", RegexOption.IGNORE_CASE) to "belum",
            Regex("\\bmkn\\b", RegexOption.IGNORE_CASE) to "makan",
            Regex("\\b(mksh|makasih|makasi)\\b", RegexOption.IGNORE_CASE) to "terima kasih",
            Regex("\\bbgt\\b", RegexOption.IGNORE_CASE) to "banget",
            Regex("\\b(ga|gak|gk|nggak|ngga|nda)\\b", RegexOption.IGNORE_CASE) to "tidak",
            Regex("\\b(sbntr|bntr|bentar)\\b", RegexOption.IGNORE_CASE) to "sebentar",
            Regex("\\bjln\\b", RegexOption.IGNORE_CASE) to "jalan",
            Regex("\\b(gpp|gapapa|ga papa|gak papa)\\b", RegexOption.IGNORE_CASE) to "tidak apa-apa",
            Regex("\\bsm\\b", RegexOption.IGNORE_CASE) to "sama",
            Regex("\\bdmn\\b", RegexOption.IGNORE_CASE) to "dimana",
            Regex("\\bkpn\\b", RegexOption.IGNORE_CASE) to "kapan",
            Regex("\\bknp\\b", RegexOption.IGNORE_CASE) to "kenapa",
            Regex("\\byg\\b", RegexOption.IGNORE_CASE) to "yang",
            Regex("\\b(utk|bt)\\b", RegexOption.IGNORE_CASE) to "untuk"
        )
        for ((pat, rep) in replacements) {
            s = s.replace(pat, rep)
        }
        if (!Regex("^(ya|yah)$", RegexOption.IGNORE_CASE).matches(s)) {
            s = s.replace(Regex("\\b(ya|yah|dong|nih|sih|deh|loh|kok)\\b(?=[?!.,\\s]*$)", RegexOption.IGNORE_CASE), "").trim()
            s = s.replace(Regex("\\b(tunggu sebentar|sebentar|bentar|makasih|terima kasih|maaf|tolong|salam kenal|hati-hati|hati hati)[,\\s]+(ya|yah|dong|nih|sih)\\b", RegexOption.IGNORE_CASE), "$1")
            s = s.replace(Regex(",\\s*(ya|yah|dong|nih|sih)\\b", RegexOption.IGNORE_CASE), "")
        }
        return s.replace(Regex("\\s+"), " ").trim()
    }

    fun expandEnglishSlang(text: String): String {
        var s = text.trim().replace(Regex("\\s+"), " ")
        val rules = listOf(
            Regex("\\bwyd\\b", RegexOption.IGNORE_CASE) to "what are you doing",
            Regex("\\bwdym\\b", RegexOption.IGNORE_CASE) to "what do you mean",
            Regex("\\bhru\\b", RegexOption.IGNORE_CASE) to "how are you",
            Regex("\\bhow r u\\b", RegexOption.IGNORE_CASE) to "how are you",
            Regex("\\brn\\b", RegexOption.IGNORE_CASE) to "right now",
            Regex("\\btysm\\b", RegexOption.IGNORE_CASE) to "thank you so much",
            Regex("\\b(thxx|thx|ty)\\b", RegexOption.IGNORE_CASE) to "thank you",
            Regex("\\bilysm\\b", RegexOption.IGNORE_CASE) to "i love you so much",
            Regex("\\bily\\b", RegexOption.IGNORE_CASE) to "i love you",
            Regex("\\bmiss u sm\\b", RegexOption.IGNORE_CASE) to "miss you so much",
            Regex("\\bmiss u\\b", RegexOption.IGNORE_CASE) to "miss you",
            Regex("\\bomw\\b", RegexOption.IGNORE_CASE) to "i am on my way",
            Regex("\\bbrb\\b", RegexOption.IGNORE_CASE) to "be right back",
            Regex("\\blmk\\b", RegexOption.IGNORE_CASE) to "let me know",
            Regex("\\bidk\\b", RegexOption.IGNORE_CASE) to "i do not know",
            Regex("\\btbh\\b", RegexOption.IGNORE_CASE) to "to be honest",
            Regex("\\bbtw\\b", RegexOption.IGNORE_CASE) to "by the way",
            Regex("\\bgonna\\b", RegexOption.IGNORE_CASE) to "going to",
            Regex("\\bwanna\\b", RegexOption.IGNORE_CASE) to "want to",
            Regex("\\bgotta\\b", RegexOption.IGNORE_CASE) to "have to",
            Regex("\\b(cuz|bc)\\b", RegexOption.IGNORE_CASE) to "because",
            Regex("\\bpls\\b", RegexOption.IGNORE_CASE) to "please",
            Regex("\\b(sryy|sry)\\b", RegexOption.IGNORE_CASE) to "sorry",
            Regex("\\b(heyyyyy|heyyy|heyy)\\b", RegexOption.IGNORE_CASE) to "hey",
            Regex("\\b(hiii|hii)\\b", RegexOption.IGNORE_CASE) to "hi",
            Regex("\\bur\\b", RegexOption.IGNORE_CASE) to "your",
            Regex("\\bu\\b", RegexOption.IGNORE_CASE) to "you",
            Regex("\\bsm\\b", RegexOption.IGNORE_CASE) to "so much",
            Regex("\\bim\\b", RegexOption.IGNORE_CASE) to "i am",
            Regex("\\bdont\\b", RegexOption.IGNORE_CASE) to "do not",
            Regex("\\bcant\\b", RegexOption.IGNORE_CASE) to "cannot"
        )
        for ((pat, rep) in rules) {
            s = s.replace(pat, rep)
        }
        return s.replace(Regex("\\s+"), " ").trim()
    }

    private fun findCuratedPhrase(normalized: String, sourceLang: String, targetLang: String): String? {
        val key = normalized.lowercase()
            .replace(Regex("[?!.,]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return when {
            sourceLang == "id" && targetLang == "en" -> OfflineDictionary.curatedIdToEn[key]
            sourceLang == "en" && targetLang == "id" -> OfflineDictionary.curatedEnToId[key]
            else -> null
        }
    }

    private fun fixLiteralEnArtifacts(text: String): String {
        return text
            .replace(Regex("\\bwhat are you again\\b", RegexOption.IGNORE_CASE), "what are you doing")
            .replace(Regex("\\byou are again what\\b", RegexOption.IGNORE_CASE), "what are you doing")
            .replace(Regex("\\bare you again what\\b", RegexOption.IGNORE_CASE), "what are you doing")
            .replace(Regex("\\bhave you eaten or not\\b", RegexOption.IGNORE_CASE), "have you eaten yet")
            .replace(Regex("\\bdid you eat or not\\b", RegexOption.IGNORE_CASE), "have you eaten yet")
            .replace(Regex("\\bwhere are you again\\b", RegexOption.IGNORE_CASE), "where are you right now")
    }

    private fun callBackendApi(
        text: String,
        sourceLang: String,
        targetLang: String,
        tone: TranslateTone,
        gender: ChatGender,
        stage: RelationStage
    ): TranslationResult {
        val conn = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 5000
            readTimeout = 8000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            authTokenProvider()?.let { setRequestProperty("Authorization", "Bearer $it") }
        }

        val payload = JSONObject().apply {
            put("text", text)
            put("sourceLang", sourceLang)
            put("targetLang", targetLang)
            put("style", if (stage == RelationStage.KENALAN) "conversational" else "slang")
            put("gender", gender.id)
            put("stage", stage.id)
            put("mood", tone.id)
        }

        OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }

        return if (conn.responseCode in 200..299) {
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val raw = json.optString("translatedText", text)
            val styled = when (targetLang) {
                "en" -> applyEnStyle(raw, gender, stage, tone)
                "id" -> applyIndoStyle(raw, gender, stage, tone)
                else -> raw
            }
            TranslationResult(
                translatedText = styled,
                detectedLang = json.optString("detectedLang", sourceLang)
            )
        } else {
            val fallback = demoTranslateRaw(text, sourceLang, targetLang)
            val styled = when (targetLang) {
                "en" -> applyEnStyle(fallback, gender, stage, tone)
                "id" -> applyIndoStyle(fallback, gender, stage, tone)
                else -> fallback
            }
            TranslationResult(translatedText = styled, isFallbackDemo = true)
        }
    }

    private fun callMyMemoryFallback(text: String, sourceLang: String, targetLang: String): String? {
        return try {
            val src = if (sourceLang == "auto") "id" else sourceLang
            if (src == targetLang) return text
            val pair = URLEncoder.encode("$src|$targetLang", "UTF-8")
            val q = URLEncoder.encode(text, "UTF-8")
            val conn = (URL("https://api.mymemory.translated.net/get?q=$q&langpair=$pair").openConnection() as HttpURLConnection).apply {
                connectTimeout = 3500
                readTimeout = 4500
            }
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            if (json.optInt("responseStatus") == 200) {
                json.optJSONObject("responseData")?.optString("translatedText")
                    ?.takeIf { it.isNotBlank() && !it.contains("MYMEMORY WARNING", ignoreCase = true) }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun callLingvaFallback(text: String, sourceLang: String, targetLang: String): String? {
        return try {
            val src = if (sourceLang == "auto") "id" else sourceLang
            if (src == targetLang) return text
            val q = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
            val conn = (URL("https://translate.plausibility.cloud/api/v1/$src/$targetLang/$q").openConnection() as HttpURLConnection).apply {
                connectTimeout = 3500
                readTimeout = 4500
            }
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(body).optString("translation").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private fun applyKenalanEnStyle(
        text: String,
        gender: ChatGender,
        mood: TranslateTone
    ): String {
        var result = text.trim()
            .replace(Regex("\\bi am\\b", RegexOption.IGNORE_CASE), "I'm")
            .replace(Regex("\\byou are\\b", RegexOption.IGNORE_CASE), "you're")
            .replace(Regex("\\bit is\\b", RegexOption.IGNORE_CASE), "it's")
            .replace(Regex("\\bdo not\\b", RegexOption.IGNORE_CASE), "don't")
            .replace(Regex("\\bcannot\\b", RegexOption.IGNORE_CASE), "can't")
            .replace(Regex("\\bi will\\b", RegexOption.IGNORE_CASE), "I'll")
            .replace(Regex("\\bi have\\b", RegexOption.IGNORE_CASE), "I've")

        if (mood == TranslateTone.KESAL) {
            result = result.replaceFirst(Regex("^(hello|hi|hey)[,.\\s]*", RegexOption.IGNORE_CASE), "")
            if (result.isBlank()) result = "hello."
            return result.lowercase().replace(Regex("[!?.]*$"), ".").trim()
        }

        val greetRegex = Regex("^(hello|hi|hey)(?=[,.!\\s]|$)", RegexOption.IGNORE_CASE)
        if (greetRegex.containsMatchIn(result)) {
            val chosen = when (mood) {
                TranslateTone.CHILL -> if (gender == ChatGender.MALE) "hey" else "hii"
                TranslateTone.ROMANTIC -> if (gender == ChatGender.MALE) "hey beautiful" else "hii handsome"
                TranslateTone.PLAYFUL -> if (gender == ChatGender.MALE) "heyy" else "heyyy"
                TranslateTone.KANGEN -> if (gender == ChatGender.MALE) "hey.." else "hii.."
                TranslateTone.SEDIH -> "hey..."
                TranslateTone.KESAL -> ""
            }
            result = if (mood == TranslateTone.KANGEN || mood == TranslateTone.SEDIH) {
                result.replaceFirst(Regex("^(hello|hi|hey)[,.\\s]*", RegexOption.IGNORE_CASE), "$chosen ")
            } else {
                result.replaceFirst(greetRegex, chosen)
            }
        }

        result = result.lowercase().replace(Regex("\\bi(?=('m|'ll|'ve|'d)?\\b)"), "I")
        if (mood == TranslateTone.PLAYFUL && gender == ChatGender.FEMALE && !result.contains("hehe")) {
            result = "$result hehe"
        } else if (mood == TranslateTone.SEDIH) {
            result = result.replace(Regex("[!?.]*$"), "...")
        }
        return result.trim()
    }

    fun applyEnStyle(
        text: String,
        gender: ChatGender,
        stage: RelationStage,
        mood: TranslateTone
    ): String {
        if (stage == RelationStage.KENALAN) {
            return applyKenalanEnStyle(text, gender, mood)
        }

        var result = text
        for ((pattern, replacement) in slangRules) {
            result = result.replace(pattern, replacement)
        }

        val greetingPattern = Regex("^(hello|hi|hey)(?=[,.!\\s]|$)", RegexOption.IGNORE_CASE)
        if (greetingPattern.containsMatchIn(result)) {
            val greetingReplacement = when (mood) {
                TranslateTone.CHILL -> if (gender == ChatGender.MALE) {
                    if (stage == RelationStage.PDKT) "hey cutie" else "yo babe"
                } else {
                    if (stage == RelationStage.PDKT) "hiii" else "heyy babe"
                }
                TranslateTone.ROMANTIC -> if (gender == ChatGender.MALE) "hey gorgeous" else "hey handsome"
                TranslateTone.PLAYFUL -> if (gender == ChatGender.MALE) "sup cutie" else "heyyyyy"
                TranslateTone.KANGEN -> if (gender == ChatGender.MALE) "hey.. miss u" else "hii.. miss u sm"
                TranslateTone.SEDIH -> "hey.."
                TranslateTone.KESAL -> if (gender == ChatGender.MALE) "yo" else "hey"
            }
            result = result.replaceFirst(greetingPattern, greetingReplacement)
        }

        result = when (gender) {
            ChatGender.MALE -> result.replace(
                Regex("\\b(ty|thx)\\b", RegexOption.IGNORE_CASE),
                if (mood == TranslateTone.ROMANTIC) "thx my luv" else if (stage == RelationStage.PDKT) "thx" else "thx babe"
            )
            ChatGender.FEMALE -> result
                .replace(
                    Regex("\\b(ty|thx)\\b", RegexOption.IGNORE_CASE),
                    if (mood == TranslateTone.ROMANTIC) "tysm baby" else if (mood == TranslateTone.PLAYFUL) "hehe thxx" else "tysm"
                )
                .replace(Regex("\\bsry\\b", RegexOption.IGNORE_CASE), "sryy")
        }

        when (stage) {
            RelationStage.PDKT -> result = result.replace(Regex("\\bfriend\\b", RegexOption.IGNORE_CASE), "cutie")
            RelationStage.GEBETAN -> result = result.replace(Regex("\\bfriend\\b", RegexOption.IGNORE_CASE), "babe")
            RelationStage.KENALAN -> Unit
        }

        when (mood) {
            TranslateTone.CHILL -> result = result.lowercase().replace(Regex("\\.+$"), "")
            TranslateTone.ROMANTIC, TranslateTone.PLAYFUL -> {
                result = result.lowercase()
                    .replace(Regex("\\b(hey|hi)\\b"), "$1yy")
                    .replace(Regex("\\bso\\b"), "sooo")
                    .replace(Regex("\\btoo\\b"), "tooo")
                    .replace(Regex("\\b(love|luv)\\b"), "loove")
                    .replace(Regex("\\bmiss\\b"), "misss")
                    .replace(Regex("\\.+$"), "")
                if (mood == TranslateTone.PLAYFUL && gender == ChatGender.FEMALE && !result.contains("hehe")) {
                    result = "$result hehe"
                }
            }
            TranslateTone.KANGEN -> result = result.lowercase().replace(Regex("[!?.]*$"), "..")
            TranslateTone.SEDIH -> result = result.lowercase().replace(Regex("[!?.]*$"), "...")
            TranslateTone.KESAL -> {
                result = result.replace(Regex("[!?.]*$"), ".")
                result = if (result.length < 18 && gender == ChatGender.MALE) result.uppercase() else result.lowercase()
            }
        }
        return result.trim()
    }

    fun applyIndoStyle(
        text: String,
        gender: ChatGender,
        stage: RelationStage,
        mood: TranslateTone
    ): String {
        var result = text.trim()
            .replace(Regex("\\bsaya\\b", RegexOption.IGNORE_CASE), "aku")
            .replace(Regex("\\banda\\b", RegexOption.IGNORE_CASE), "kamu")
            .replace(Regex("\\bapa yang sedang (kamu|aku) lakukan\\b", RegexOption.IGNORE_CASE), "$1 lagi ngapain")
            .replace(Regex("\\bsedang melakukan apa\\b", RegexOption.IGNORE_CASE), "lagi ngapain")
            .replace(Regex("\\bsaat ini\\b", RegexOption.IGNORE_CASE), "sekarang")
            .replace(Regex("\\bmohon tunggu sebentar\\b", RegexOption.IGNORE_CASE), "tunggu sebentar ya")
            .replace(Regex("\\baku sangat merindukanmu\\b", RegexOption.IGNORE_CASE), "aku kangen banget sama kamu")
            .replace(Regex("\\baku merindukanmu\\b", RegexOption.IGNORE_CASE), "aku kangen kamu")
            .replace(Regex("\\b(baby|babe)\\b", RegexOption.IGNORE_CASE), "sayang")

        result = if (stage == RelationStage.KENALAN) {
            result
                .replace(Regex("\\bterima kasih banyak\\b", RegexOption.IGNORE_CASE), "makasih banyak ya")
                .replace(Regex("\\bterima kasih\\b", RegexOption.IGNORE_CASE), if (gender == ChatGender.MALE) "makasih ya" else "makasih yaa")
        } else {
            result
                .replace(Regex("\\bterima kasih banyak\\b", RegexOption.IGNORE_CASE), if (gender == ChatGender.MALE) "makasih banyak ya" else "makasih banyakk yaa")
                .replace(Regex("\\bterima kasih\\b", RegexOption.IGNORE_CASE), if (gender == ChatGender.MALE) "makasih ya" else "makasihh ya")
        }

        val greetRegex = Regex("^(halo|hai)(?=[,.\\s]|$)", RegexOption.IGNORE_CASE)
        if (greetRegex.containsMatchIn(result)) {
            val g = when (mood) {
                TranslateTone.CHILL -> if (gender == ChatGender.MALE) "halo" else "haii"
                TranslateTone.ROMANTIC -> if (gender == ChatGender.MALE) {
                    if (stage == RelationStage.GEBETAN) "hai sayang" else "hai cantik"
                } else {
                    if (stage == RelationStage.GEBETAN) "haii sayang" else "haii ganteng"
                }
                TranslateTone.PLAYFUL -> if (gender == ChatGender.MALE) "haloo" else "haiii"
                TranslateTone.KANGEN -> if (gender == ChatGender.MALE) "halo.." else "haii.."
                TranslateTone.SEDIH -> if (gender == ChatGender.MALE) "halo..." else "hai..."
                TranslateTone.KESAL -> if (gender == ChatGender.MALE) "halo." else "hai."
            }
            result = result.replaceFirst(greetRegex, g)
        }

        result = result.lowercase()
        if (mood == TranslateTone.PLAYFUL && gender == ChatGender.FEMALE && !result.contains("hehe")) {
            result = "$result hehe"
        } else if (mood == TranslateTone.SEDIH) {
            result = result.replace(Regex("[!?.]*$"), "...")
        } else if (mood == TranslateTone.KESAL) {
            result = result.replace(Regex("[!?.]*$"), ".")
        }
        return result.trim()
    }

    private fun demoTranslateRaw(text: String, sourceLang: String, targetLang: String): String {
        return OfflineDictionary.translateOfflineSentence(text, sourceLang, targetLang)
    }
}
