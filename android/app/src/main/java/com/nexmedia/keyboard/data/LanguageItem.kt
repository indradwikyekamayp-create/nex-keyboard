package com.nexmedia.keyboard.data

data class LanguageItem(
    val code: String,
    val name: String,
    val shortCode: String,
    val allowAsTarget: Boolean = true
)

enum class ChatGender(val id: String, val label: String) {
    MALE("male", "Cowo"),
    FEMALE("female", "Cewe");

    fun next(): ChatGender = if (this == MALE) FEMALE else MALE
}

enum class RelationStage(val id: String, val label: String) {
    KENALAN("kenalan", "Kenalan"),
    PDKT("pdkt", "PDKT"),
    GEBETAN("gebetan", "Gebetan");

    fun next(): RelationStage {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }
}

enum class TranslateTone(val id: String, val label: String) {
    CHILL("chill", "Santai"),
    ROMANTIC("romantic", "Romantis"),
    PLAYFUL("playful", "Goda"),
    KANGEN("kangen", "Kangen"),
    SEDIH("sedih", "Sedih"),
    KESAL("kesal", "Kesal");

    fun next(): TranslateTone {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }
}

object SupportedLanguages {
    val all: List<LanguageItem> = listOf(
        LanguageItem("auto", "Deteksi", "AUTO", allowAsTarget = false),
        LanguageItem("id", "Indonesia", "ID"),
        LanguageItem("en", "English", "EN"),
        LanguageItem("zh", "Mandarin", "ZH"),
        LanguageItem("ja", "Jepang", "JA"),
        LanguageItem("ko", "Korea", "KO"),
        LanguageItem("ar", "Arab", "AR"),
        LanguageItem("ms", "Melayu", "MS"),
        LanguageItem("th", "Thailand", "TH")
    )

    val targets: List<LanguageItem> = all.filter { it.allowAsTarget }
}
