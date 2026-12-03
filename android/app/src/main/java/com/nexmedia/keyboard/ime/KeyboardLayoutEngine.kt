package com.nexmedia.keyboard.ime

enum class KeyboardMode {
    QWERTY,
    SYMBOLS,
    SYMBOLS_MORE,
    EMOJI,
    GIF_STICKER,
    THEME_PICKER,
    CLIPBOARD
}

enum class KeyType {
    CHAR,
    SHIFT,
    BACKSPACE,
    MODE_SYMBOLS,
    MODE_ABC,
    MODE_SYMBOLS_MORE,
    EMOJI,
    SPACE,
    ENTER
}

data class KeySpec(
    val label: String,
    val output: String = label,
    val hint: String? = null,
    val weight: Float = 1f,
    val type: KeyType = KeyType.CHAR
)

data class EmojiCategory(
    val id: String,
    val label: String,
    val emojis: List<String>
)

object KeyboardLayoutEngine {

    private val baseEmojiCategories: List<EmojiCategory> = listOf(
        EmojiCategory(
            id = "faces",
            label = "☺",
            emojis = listOf(
                // Senyum & Bahagia
                "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
                "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩",
                "😘", "😗", "😚", "😙", "🥲", "😋", "😛", "😜",
                // Ekspresif & Jahil
                "🤪", "😝", "🤑", "🤗", "🤭", "🫢", "🫣", "🤫",
                "🤔", "🫡", "🤐", "🤨", "😐", "😑", "😶", "🫥",
                "😏", "😒", "🙄", "😬", "😮‍💨", "🤥", "😌", "😔",
                // Mengantuk & Sakit
                "😪", "🤤", "😴", "😷", "🤒", "🤕", "🤢", "🤮",
                "🤧", "🥵", "🥶", "🥴", "😵", "😵‍💫", "🤯", "🤠",
                // Keren, Bingung & Sedih
                "🥳", "🥸", "😎", "🤓", "🧐", "😕", "🫤", "😟",
                "🙁", "☹️", "😮", "😯", "😲", "😳", "🥺", "🥹",
                "😦", "😧", "😨", "😰", "😥", "😢", "😭", "😱",
                // Kesal, Marah & Karakter
                "😖", "😣", "😞", "😓", "😩", "😫", "🥱", "😤",
                "😡", "😠", "🤬", "😈", "👿", "💀", "☠️", "💩",
                "🤡", "👹", "👺", "👻", "👽", "👾", "🤖", "😺",
                // Bayi, Anak, Ibu & Gender
                "👶", "👧", "🧒", "👦", "👩", "🧑", "👨", "👩‍🦱",
                "👨‍🦱", "👩‍🦰", "👨‍🦰", "👱‍♀️", "👱‍♂️", "👩‍🦳", "👨‍🦳", "👩‍🦲",
                "👨‍🦲", "🧔‍♀️", "🧔‍♂️", "👵", "🧓", "👴", "🤰", "🤱",
                "👩‍🍼", "👨‍🍼", "🧑‍🍼", "👼", "👸", "🤴", "👰‍♀️", "👰‍♂️",
                "🤵‍♀️", "🤵‍♂️", "🙇‍♀️", "🙇‍♂️", "💁‍♀️", "💁‍♂️", "🙅‍♀️", "🙅‍♂️",
                "🙆‍♀️", "🙆‍♂️", "🙋‍♀️", "🙋‍♂️", "🤦‍♀️", "🤦‍♂️", "🤷‍♀️", "🤷‍♂️",
                // Profesi & Aktivitas Orang
                "👩‍⚕️", "👨‍⚕️", "👩‍🎓", "👨‍🎓", "👩‍🏫", "👨‍🏫", "👩‍💻", "👨‍💻",
                "👩‍💼", "👨‍💼", "👩‍🍳", "👨‍🍳", "👩‍🔧", "👨‍🔧", "👩‍🔬", "👨‍🔬",
                "👩‍🎨", "👨‍🎨", "👩‍✈️", "👨‍✈️", "👩‍🚀", "👨‍🚀", "👮‍♀️", "👮‍♂️",
                "👷‍♀️", "👷‍♂️", "💂‍♀️", "💂‍♂️", "🕵️‍♀️", "🕵️‍♂️", "🦸‍♀️", "🦸‍♂️",
                "🧙‍♀️", "🧙‍♂️", "🧚‍♀️", "🧚‍♂️", "🚶‍♀️", "🚶‍♂️", "🏃‍♀️", "🏃‍♂️",
                "💃", "🕺", "🧘‍♀️", "🧘‍♂️", "🏋️‍♀️", "🏋️‍♂️", "🚴‍♀️", "🚴‍♂️"
            )
        ),
        EmojiCategory(
            id = "love",
            label = "♡",
            emojis = listOf(
                // Hati & Cinta
                "❤️", "🩷", "🧡", "💛", "💚", "💙", "🩵", "💜",
                "🤎", "🖤", "🩶", "🤍", "💔", "❤️‍🔥", "❤️‍🩹", "❣️",
                "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟",
                "💌", "💋", "🫂", "💍", "💐", "🌹", "🌷", "🌸",
                // Pasangan, Ibu Anak & Keluarga
                "👩‍❤️‍👨", "👩‍❤️‍👩", "👨‍❤️‍👨", "💑", "💏", "👩‍❤️‍💋‍👨", "👩‍❤️‍💋‍👩", "👨‍❤️‍💋‍👨",
                "👨‍👩‍👦", "👨‍👩‍👧", "👨‍👩‍👧‍👦", "👨‍👩‍👦‍👦", "👨‍👩‍👧‍👧", "👩‍👦", "👩‍👧", "👩‍👧‍👦",
                "👩‍👦‍👦", "👩‍👧‍👧", "👨‍👦", "👨‍👧", "👨‍👧‍👦", "👨‍👦‍👦", "👨‍👧‍👧", "👥",
                // Tangan & Gestur
                "👍", "👎", "👌", "🤌", "🤏", "✌️", "🤞", "🫰",
                "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "☝️",
                "👋", "🤚", "🖐️", "✋", "🖖", "👏", "🙌", "👐",
                "🤲", "🤝", "🙏", "🫶", "✍️", "💅", "💪", "✨"
            )
        ),
        EmojiCategory(
            id = "fun",
            label = "🎉",
            emojis = listOf(
                // Pesta & Perayaan
                "🎉", "🎊", "🎈", "🎁", "🎀", "🎂", "🍰", "🧁",
                "🥂", "🍾", "🎆", "🎇", "🧨", "✨", "🪩", "🪅",
                // Penghargaan, Game & Musik
                "🏆", "🥇", "🥈", "🥉", "🏅", "🎖️", "👑", "💎",
                "🎮", "🕹️", "🎲", "🎯", "🎳", "🎤", "🎧", "🎵",
                "🎶", "🎸", "🎹", "🥁", "🎬", "🎨", "🎭", "📸",
                // Olahraga
                "⚽", "🏀", "🏈", "⚾", "🎾", "🏐", "🏸", "🏓",
                "🥊", "🥋", "⛳", "🏊‍♀️", "🏊‍♂️", "🏄‍♀️", "🏄‍♂️", "🛹",
                // Hewan & Alam
                "🐶", "🐱", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
                "🦁", "🐮", "🐷", "🐸", "🐵", "🐧", "🐦", "🐤",
                "🦋", "🐝", "🐞", "🐢", "🐬", "🐳", "🦄", "🐉",
                "🔥", "💯", "⚡", "💥", "💫", "🌟", "⭐", "🌙",
                "☀️", "🌤️", "⛅", "🌧️", "⛈️", "🌈", "❄️", "🌺"
            )
        ),
        EmojiCategory(
            id = "food",
            label = "🍔",
            emojis = listOf(
                // Makanan Utama
                "🍔", "🍕", "🌭", "🥪", "🌮", "🌯", "🥙", "🍟",
                "🍗", "🍖", "🥩", "🥓", "🍳", "🧀", "🥐", "🥖",
                // Asia & Berkuah
                "🍜", "🍝", "🍛", "🍣", "🍤", "🍥", "🥟", "🍚",
                "🍙", "🍘", "🍢", "🍲", "🥗", "🍿", "🧈", "🥫",
                // Buah & Camilan
                "🍎", "🍓", "🍒", "🍑", "🥭", "🍍", "🍉", "🍇",
                "🍌", "🍋", "🍊", "🥑", "🍩", "🍪", "🍫", "🍬",
                "🍭", "🍮", "🍯", "🍦", "🍧", "🍨", "🥧", "🧁",
                // Minuman
                "☕", "🍵", "🧋", "🥤", "🧃", "🥛", "🍺", "🍹"
            )
        ),
        EmojiCategory(
            id = "travel",
            label = "🚗",
            emojis = listOf(
                // Kendaraan Darat
                "🚗", "🚕", "🚙", "🚌", "🚎", "🏎️", "🚓", "🚑",
                "🚒", "🚐", "🛻", "🚚", "🚛", "🚜", "🛵", "🏍️",
                "🚲", "🛴", "🚂", "🚆", "🚇", "🚊", "🚝", "🚄",
                // Udara, Laut & Tempat
                "✈️", "🛫", "🛬", "🚁", "🚀", "🛸", "⛵", "🚤",
                "🛳️", "⛴️", "🚢", "⚓", "⛽", "🚦", "🗺️", "🧭",
                "🏠", "🏡", "🏢", "🏥", "🏫", "🏨", "🏪", "🕌",
                "⛪", "🏖️", "🏝️", "🏔️", "🌋", "🏕️", "🗼", "🗽"
            )
        ),
        EmojiCategory(
            id = "objects",
            label = "💡",
            emojis = listOf(
                // Teknologi & Kerja
                "💡", "📱", "📲", "💻", "⌨️", "🖥️", "🖨️", "🖱️",
                "📷", "📸", "🎥", "📹", "📺", "📻", "🎙️", "🔋",
                "🔌", "💾", "💿", "📀", "⏰", "⏱️", "⏳", "📅",
                // Kantor, Uang & Rumah
                "📌", "📍", "📎", "✂️", "📏", "📐", "📝", "✏️",
                "🖊️", "📚", "📖", "📰", "✉️", "📧", "📦", "🏷️",
                "🔒", "🔓", "🔑", "🗝️", "🔨", "🔧", "⚙️", "🛡️",
                "💸", "💵", "💰", "💳", "🪙", "💎", "🛍️", "🛒"
            )
        ),
        EmojiCategory(
            id = "symbols",
            label = "!?#",
            emojis = listOf(
                "✅", "❌", "❎", "⚠️", "🚫", "⛔", "🛑", "❗",
                "❓", "❕", "❔", "‼️", "⁉️", "💯", "💬", "💭",
                "🗨️", "🗯️", "🔔", "🔕", "🔊", "🔇", "📢", "📣",
                "➕", "➖", "✖️", "➗", "♾️", "💲", "♻️", "🔱",
                "⭕", "🔴", "🟠", "🟡", "🟢", "🔵", "🟣", "⚫",
                "⚪", "🔺", "🔻", "🔷", "🔶", "🆕", "🆗", "🆘",
                "⬆️", "⬇️", "⬅️", "➡️", "↗️", "↘️", "↙️", "↖️",
                "♀️", "♂️", "⚧️", "♈", "♉", "♊", "♋", "♌"
            )
        ),
        EmojiCategory(
            id = "flags",
            label = "🏳",
            emojis = listOf(
                // Asia Tenggara & Asia Timur
                "🇮🇩", "🇲🇾", "🇸🇬", "🇧🇳", "🇹🇭", "🇻🇳", "🇵🇭", "🇹🇱",
                "🇰🇭", "🇱🇦", "🇲🇲", "🇯🇵", "🇰🇷", "🇰🇵", "🇨🇳", "🇹🇼",
                "🇭🇰", "🇲🇴", "🇲🇳",
                // Asia Selatan & Tengah
                "🇮🇳", "🇵🇰", "🇧🇩", "🇱🇰", "🇳🇵", "🇧🇹", "🇲🇻", "🇦🇫",
                "🇰🇿", "🇺🇿", "🇹🇲", "🇰🇬", "🇹🇯",
                // Timur Tengah & Afrika Utara
                "🇸🇦", "🇦🇪", "🇶🇦", "🇰🇼", "🇧🇭", "🇴🇲", "🇾🇪", "🇯🇴",
                "🇱🇧", "🇸🇾", "🇮🇶", "🇮🇷", "🇵🇸", "🇮🇱", "🇹🇷", "🇪🇬",
                "🇲🇦", "🇩🇿", "🇹🇳", "🇱🇾", "🇸🇩",
                // Eropa
                "🇬🇧", "🇮🇪", "🇫🇷", "🇩🇪", "🇮🇹", "🇪🇸", "🇵🇹", "🇳🇱",
                "🇧🇪", "🇱🇺", "🇨🇭", "🇦🇹", "🇵🇱", "🇨🇿", "🇸🇰", "🇭🇺",
                "🇷🇴", "🇧🇬", "🇬🇷", "🇸🇪", "🇳🇴", "🇩🇰", "🇫🇮", "🇮🇸",
                "🇷🇺", "🇺🇦", "🇧🇾", "🇭🇷", "🇷🇸", "🇸🇮", "🇧🇦", "🇦🇱",
                // Amerika & Oseania
                "🇺🇸", "🇨🇦", "🇲🇽", "🇧🇷", "🇦🇷", "🇨🇱", "🇨🇴", "🇵🇪",
                "🇻🇪", "🇪🇨", "🇺🇾", "🇵🇾", "🇧🇴", "🇨🇺", "🇯🇲", "🇵🇦",
                "🇦🇺", "🇳🇿", "🇫🇯", "🇵🇬",
                // Afrika & Bendera Khusus
                "🇿🇦", "🇳🇬", "🇰🇪", "🇪🇹", "🇬🇭", "🇨🇲", "🇸🇳", "🇹🇿",
                "🇺🇬", "🇿🇼", "🇲🇬", "🇲🇺",
                "🏁", "🚩", "🎌", "🏴", "🏳️", "🏳️‍🌈", "🏴‍☠️", "🇺🇳"
            )
        )
    )

    val emojiCategories: List<EmojiCategory> = listOf(
        EmojiCategory(
            id = "all",
            label = "Semua",
            emojis = baseEmojiCategories.flatMap { it.emojis }
        )
    ) + baseEmojiCategories

    fun getEmojiBottomRow(): List<KeySpec> = listOf(
        KeySpec(label = "ABC", weight = 1.6f, type = KeyType.MODE_ABC),
        KeySpec(label = "Spasi", output = " ", weight = 4.8f, type = KeyType.SPACE),
        KeySpec(label = "⌫", weight = 1.6f, type = KeyType.BACKSPACE)
    )

    private val row1Hints = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    val gifStickers: List<String> = listOf(
        "(づ｡◕‿‿◕｡)づ", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "(╯°□°)╯︵ ┻━┻", "¯\\_(ツ)_/¯",
        "(ง •̀_•́)ง", "(｡♥‿♥｡)", "(✿◠‿◠)", "ʕ•ᴥ•ʔ",
        "(っ◔◡◔)っ ♥", "(☞ﾟヮﾟ)☞", "(¬‿¬)", "(T_T)",
        "✨ Semangat!", "❤️ Love U!", "😂 Ngakak!", "🔥 Gaspol!"
    )

    fun getRows(
        mode: KeyboardMode,
        shifted: Boolean,
        capsLock: Boolean,
        layoutVariant: String = "qwerty"
    ): List<List<KeySpec>> {
        return when (mode) {
            KeyboardMode.QWERTY -> buildQwertyRows(shifted || capsLock, capsLock, layoutVariant)
            KeyboardMode.SYMBOLS -> buildSymbolRows()
            KeyboardMode.SYMBOLS_MORE -> buildMoreSymbolRows()
            KeyboardMode.EMOJI -> buildEmojiRows()
            KeyboardMode.GIF_STICKER -> buildEmojiRows()
            KeyboardMode.THEME_PICKER -> buildEmojiRows()
            KeyboardMode.CLIPBOARD -> buildEmojiRows()
        }
    }

    private fun buildQwertyRows(upper: Boolean, capsLock: Boolean, layoutVariant: String): List<List<KeySpec>> {
        val r1Chars = if (layoutVariant == "qwertz") {
            listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p")
        } else {
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
        }
        val r2Chars = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
        val r3Chars = if (layoutVariant == "qwertz") {
            listOf("y", "x", "c", "v", "b", "n", "m")
        } else {
            listOf("z", "x", "c", "v", "b", "n", "m")
        }

        fun fmt(c: String) = if (upper) c.uppercase() else c

        val row1 = r1Chars.mapIndexed { idx, c ->
            KeySpec(label = fmt(c), output = fmt(c), hint = row1Hints[idx])
        }
        val row2 = r2Chars.map { c ->
            KeySpec(label = fmt(c), output = fmt(c))
        }
        val shiftLabel = when {
            capsLock -> "⇪"
            upper -> "⬆"
            else -> "⇧"
        }
        val row3 = buildList {
            add(KeySpec(label = shiftLabel, weight = 1.45f, type = KeyType.SHIFT))
            r3Chars.forEach { c -> add(KeySpec(label = fmt(c), output = fmt(c))) }
            add(KeySpec(label = "⌫", weight = 1.45f, type = KeyType.BACKSPACE))
        }
        val row4 = listOf(
            KeySpec(label = "?123", weight = 1.35f, type = KeyType.MODE_SYMBOLS),
            KeySpec(label = "☺", weight = 0.95f, type = KeyType.EMOJI),
            KeySpec(label = ",", output = ",", weight = 0.85f),
            KeySpec(label = "Spasi", output = " ", weight = 4.30f, type = KeyType.SPACE),
            KeySpec(label = ".", output = ".", weight = 0.85f),
            KeySpec(label = "↵", output = "\n", weight = 1.70f, type = KeyType.ENTER)
        )

        return listOf(row1, row2, row3, row4)
    }

    private fun buildSymbolRows(): List<List<KeySpec>> {
        val row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec(it) }
        val row2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it) }
        val row3 = buildList {
            add(KeySpec(label = "=\\<", weight = 1.45f, type = KeyType.MODE_SYMBOLS_MORE))
            listOf("*", "\"", "'", ":", ";", "!", "?").forEach { add(KeySpec(it)) }
            add(KeySpec(label = "⌫", weight = 1.45f, type = KeyType.BACKSPACE))
        }
        val row4 = listOf(
            KeySpec(label = "ABC", weight = 1.35f, type = KeyType.MODE_ABC),
            KeySpec(label = "☺", weight = 0.95f, type = KeyType.EMOJI),
            KeySpec(label = ",", output = ",", weight = 0.85f),
            KeySpec(label = "Spasi", output = " ", weight = 4.30f, type = KeyType.SPACE),
            KeySpec(label = ".", output = ".", weight = 0.85f),
            KeySpec(label = "↵", output = "\n", weight = 1.70f, type = KeyType.ENTER)
        )
        return listOf(row1, row2, row3, row4)
    }

    private fun buildMoreSymbolRows(): List<List<KeySpec>> {
        val row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "△").map { KeySpec(it) }
        val row2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\").map { KeySpec(it) }
        val row3 = buildList {
            add(KeySpec(label = "?123", weight = 1.45f, type = KeyType.MODE_SYMBOLS))
            listOf("%", "©", "®", "™", "✓", "[", "]").forEach { add(KeySpec(it)) }
            add(KeySpec(label = "⌫", weight = 1.45f, type = KeyType.BACKSPACE))
        }
        val row4 = listOf(
            KeySpec(label = "ABC", weight = 1.35f, type = KeyType.MODE_ABC),
            KeySpec(label = "<", output = "<", weight = 0.95f),
            KeySpec(label = ">", output = ">", weight = 0.85f),
            KeySpec(label = "Spasi", output = " ", weight = 4.30f, type = KeyType.SPACE),
            KeySpec(label = ".", output = ".", weight = 0.85f),
            KeySpec(label = "↵", output = "\n", weight = 1.70f, type = KeyType.ENTER)
        )
        return listOf(row1, row2, row3, row4)
    }

    private fun buildEmojiRows(): List<List<KeySpec>> {
        val row1 = listOf("😀", "😂", "🥰", "😍", "🤩", "🙏", "👍", "🔥").map { KeySpec(it) }
        val row2 = listOf("❤️", "✨", "🎉", "👏", "🤝", "😊", "😎", "🥳").map { KeySpec(it) }
        val row3 = listOf("💯", "⚡", "🌟", "💬", "📌", "🙌", "🫶", "🚀").map { KeySpec(it) }
        val row4 = listOf(
            KeySpec(label = "ABC", weight = 1.6f, type = KeyType.MODE_ABC),
            KeySpec(label = "Spasi", output = " ", weight = 4.8f, type = KeyType.SPACE),
            KeySpec(label = "⌫", weight = 1.6f, type = KeyType.BACKSPACE)
        )
        return listOf(row1, row2, row3, row4)
    }
}
