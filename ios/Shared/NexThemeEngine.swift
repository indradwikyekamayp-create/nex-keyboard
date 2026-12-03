import SwiftUI
import UIKit
import AVFoundation

struct NexLanguageOption: Identifiable, Hashable {
    let code: String
    let name: String
    let shortCode: String
    let allowAsTarget: Bool
    var id: String { code }
}

enum NexSupportedLanguages {
    static let all: [NexLanguageOption] = [
        NexLanguageOption(code: "auto", name: "Deteksi", shortCode: "AUTO", allowAsTarget: false),
        NexLanguageOption(code: "id", name: "Indonesia", shortCode: "ID", allowAsTarget: true),
        NexLanguageOption(code: "en", name: "English", shortCode: "EN", allowAsTarget: true),
        NexLanguageOption(code: "zh", name: "Mandarin", shortCode: "ZH", allowAsTarget: true),
        NexLanguageOption(code: "ja", name: "Jepang", shortCode: "JA", allowAsTarget: true),
        NexLanguageOption(code: "ko", name: "Korea", shortCode: "KO", allowAsTarget: true),
        NexLanguageOption(code: "ar", name: "Arab", shortCode: "AR", allowAsTarget: true),
        NexLanguageOption(code: "ms", name: "Melayu", shortCode: "MS", allowAsTarget: true),
        NexLanguageOption(code: "th", name: "Thailand", shortCode: "TH", allowAsTarget: true)
    ]

    static let targets: [NexLanguageOption] = all.filter { $0.allowAsTarget }
}

struct NexTheme: Identifiable {
    let id: String
    let name: String
    let tagline: String
    let pattern: String
    let isLight: Bool
    let bgColor: Color
    let bgEndColor: Color
    let glow1: Color
    let glow2: Color
    let toolbarBg: Color
    let keyBg: Color
    let keyPressed: Color
    let keyBorder: Color
    let specialBg: Color
    let accent: Color
    let accentSoft: Color
    let textColor: Color
    let hintColor: Color
    let cardBg: Color
    let inputBg: Color
}

enum NexThemeCatalog {
    static let all: [NexTheme] = [
        NexTheme(
            id: "super_amoled", name: "Super AMOLED", tagline: "Hitam Pekat #000000 • Tajam & Jernih",
            pattern: "amoled", isLight: false,
            bgColor: .black, bgEndColor: .black,
            glow1: Color(hex: 0x38BDF8, alpha: 0.24), glow2: Color(hex: 0x0EA5E9, alpha: 0.16),
            toolbarBg: Color(hex: 0x06080C, alpha: 0.94), keyBg: Color(hex: 0x0D1017, alpha: 0.90),
            keyPressed: Color(hex: 0x16263D), keyBorder: Color(hex: 0x38BDF8, alpha: 0.58),
            specialBg: Color(hex: 0x080A0F, alpha: 0.92), accent: Color(hex: 0x38BDF8),
            accentSoft: Color(hex: 0x38BDF8, alpha: 0.18), textColor: .white, hintColor: Color(hex: 0x7DD3FC),
            cardBg: Color(hex: 0x05070B, alpha: 0.96), inputBg: .black
        ),
        NexTheme(
            id: "astronot", name: "Astronot AMOLED", tagline: "Astronot & Planet • Hitam Pekat",
            pattern: "astronot", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x030712),
            glow1: Color(hex: 0x60A5FA, alpha: 0.30), glow2: Color(hex: 0x6366F1, alpha: 0.26),
            toolbarBg: Color(hex: 0x070B14, alpha: 0.92), keyBg: Color(hex: 0x0D1424, alpha: 0.85),
            keyPressed: Color(hex: 0x1D3557), keyBorder: Color(hex: 0x60A5FA, alpha: 0.60),
            specialBg: Color(hex: 0x080D18, alpha: 0.88), accent: Color(hex: 0x60A5FA),
            accentSoft: Color(hex: 0x60A5FA, alpha: 0.18), textColor: .white, hintColor: Color(hex: 0x93C5FD),
            cardBg: Color(hex: 0x060A14, alpha: 0.96), inputBg: Color(hex: 0x020617)
        ),
        NexTheme(
            id: "antarbintang", name: "Antarbintang", tagline: "Nebula Kosmik & Konstelasi Bintang",
            pattern: "interstellar", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x070312),
            glow1: Color(hex: 0xA855F7, alpha: 0.34), glow2: Color(hex: 0x06B6D4, alpha: 0.28),
            toolbarBg: Color(hex: 0x090612, alpha: 0.92), keyBg: Color(hex: 0x120D24, alpha: 0.85),
            keyPressed: Color(hex: 0x311F5E), keyBorder: Color(hex: 0xA78BFA, alpha: 0.60),
            specialBg: Color(hex: 0x0B0818, alpha: 0.88), accent: Color(hex: 0xC084FC),
            accentSoft: Color(hex: 0xC084FC, alpha: 0.20), textColor: .white, hintColor: Color(hex: 0xDDD6FE),
            cardBg: Color(hex: 0x080512, alpha: 0.96), inputBg: Color(hex: 0x05020E)
        ),
        NexTheme(
            id: "dark_rose", name: "Rose Gelap", tagline: "Mawar Merah Gelap • Hitam AMOLED",
            pattern: "rose", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x120206),
            glow1: Color(hex: 0xE11D48, alpha: 0.36), glow2: Color(hex: 0x9F1239, alpha: 0.30),
            toolbarBg: Color(hex: 0x100308, alpha: 0.92), keyBg: Color(hex: 0x1C060F, alpha: 0.85),
            keyPressed: Color(hex: 0x5C0F29), keyBorder: Color(hex: 0xF43F5E, alpha: 0.60),
            specialBg: Color(hex: 0x13040A, alpha: 0.88), accent: Color(hex: 0xFB7185),
            accentSoft: Color(hex: 0xFB7185, alpha: 0.20), textColor: Color(hex: 0xFFF1F2), hintColor: Color(hex: 0xFDA4AF),
            cardBg: Color(hex: 0x0E0307, alpha: 0.96), inputBg: Color(hex: 0x090104)
        ),
        NexTheme(
            id: "sakura_neon", name: "Sakura Hitam", tagline: "Bunga Sakura & Cahaya Neon AMOLED",
            pattern: "sakura", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x110218),
            glow1: Color(hex: 0xEC4899, alpha: 0.36), glow2: Color(hex: 0xA855F7, alpha: 0.28),
            toolbarBg: Color(hex: 0x0E0314, alpha: 0.92), keyBg: Color(hex: 0x1A0724, alpha: 0.85),
            keyPressed: Color(hex: 0x59146E), keyBorder: Color(hex: 0xEC4899, alpha: 0.60),
            specialBg: Color(hex: 0x120519, alpha: 0.88), accent: Color(hex: 0xF472B6),
            accentSoft: Color(hex: 0xF472B6, alpha: 0.20), textColor: Color(hex: 0xFDF2F8), hintColor: Color(hex: 0xF9A8D4),
            cardBg: Color(hex: 0x0D0312, alpha: 0.96), inputBg: Color(hex: 0x09010D)
        ),
        NexTheme(
            id: "bunga_lotus", name: "Bunga Malam", tagline: "Bunga Lotus & Cahaya Emas AMOLED",
            pattern: "lotus", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x120A16),
            glow1: Color(hex: 0xF59E0B, alpha: 0.30), glow2: Color(hex: 0xC084FC, alpha: 0.24),
            toolbarBg: Color(hex: 0x0C0910, alpha: 0.92), keyBg: Color(hex: 0x16111D, alpha: 0.85),
            keyPressed: Color(hex: 0x3D2B16), keyBorder: Color(hex: 0xFBBF24, alpha: 0.60),
            specialBg: Color(hex: 0x0F0B14, alpha: 0.88), accent: Color(hex: 0xFBBF24),
            accentSoft: Color(hex: 0xFBBF24, alpha: 0.20), textColor: Color(hex: 0xFEFCE8), hintColor: Color(hex: 0xFDE68A),
            cardBg: Color(hex: 0x0B0810, alpha: 0.96), inputBg: Color(hex: 0x07050A)
        ),
        NexTheme(
            id: "cyber_purple", name: "Cyber AMOLED", tagline: "Grid Neon Tajam & Hitam Pekat",
            pattern: "cyber", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x090418),
            glow1: Color(hex: 0x8B5CF6, alpha: 0.34), glow2: Color(hex: 0x22D3EE, alpha: 0.24),
            toolbarBg: Color(hex: 0x080514, alpha: 0.92), keyBg: Color(hex: 0x110B26, alpha: 0.85),
            keyPressed: Color(hex: 0x342073), keyBorder: Color(hex: 0x8B5CF6, alpha: 0.60),
            specialBg: Color(hex: 0x0C071B, alpha: 0.88), accent: Color(hex: 0xA78BFA),
            accentSoft: Color(hex: 0xA78BFA, alpha: 0.20), textColor: .white, hintColor: Color(hex: 0xC4B5FD),
            cardBg: Color(hex: 0x070412, alpha: 0.96), inputBg: Color(hex: 0x05020C)
        ),
        NexTheme(
            id: "dark_luxury", name: "Luxury Gold", tagline: "Hitam Pekat & Kilau Emas 24K",
            pattern: "luxury", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x0E0B04),
            glow1: Color(hex: 0xF59E0B, alpha: 0.26), glow2: Color(hex: 0xD97706, alpha: 0.20),
            toolbarBg: Color(hex: 0x0A0906, alpha: 0.92), keyBg: Color(hex: 0x14120D, alpha: 0.86),
            keyPressed: Color(hex: 0x3B3014), keyBorder: Color(hex: 0xD97706, alpha: 0.60),
            specialBg: Color(hex: 0x0E0C08, alpha: 0.88), accent: Color(hex: 0xF59E0B),
            accentSoft: Color(hex: 0xF59E0B, alpha: 0.20), textColor: Color(hex: 0xFEFCE8), hintColor: Color(hex: 0xFCD34D),
            cardBg: Color(hex: 0x090805, alpha: 0.96), inputBg: Color(hex: 0x060503)
        ),
        NexTheme(
            id: "aurora_borealis", name: "Aurora AMOLED", tagline: "Gelombang Aurora & Hitam Pekat",
            pattern: "aurora", isLight: false,
            bgColor: .black, bgEndColor: Color(hex: 0x021210),
            glow1: Color(hex: 0x10B981, alpha: 0.34), glow2: Color(hex: 0x38BDF8, alpha: 0.26),
            toolbarBg: Color(hex: 0x040E0D, alpha: 0.92), keyBg: Color(hex: 0x081C19, alpha: 0.85),
            keyPressed: Color(hex: 0x10423A), keyBorder: Color(hex: 0x34D399, alpha: 0.60),
            specialBg: Color(hex: 0x051311, alpha: 0.88), accent: Color(hex: 0x34D399),
            accentSoft: Color(hex: 0x34D399, alpha: 0.20), textColor: Color(hex: 0xECFDF5), hintColor: Color(hex: 0x6EE7B7),
            cardBg: Color(hex: 0x030C0B, alpha: 0.96), inputBg: Color(hex: 0x020807)
        ),
        NexTheme(
            id: "nex_light", name: "White Blue Clean", tagline: "Putih Bersih & Biru Modern",
            pattern: "white_blue", isLight: true,
            bgColor: Color(hex: 0xF5F8FF), bgEndColor: Color(hex: 0xE3EEFF),
            glow1: Color(hex: 0x3B82F6, alpha: 0.18), glow2: Color(hex: 0x06B6D4, alpha: 0.14),
            toolbarBg: Color.white.opacity(0.95), keyBg: .white,
            keyPressed: Color(hex: 0xDBEAFE), keyBorder: Color(hex: 0x94B8EB, alpha: 0.72),
            specialBg: Color(hex: 0xE4EEFC), accent: Color(hex: 0x2563EB),
            accentSoft: Color(hex: 0xDBEAFE), textColor: Color(hex: 0x0F172A), hintColor: Color(hex: 0x334155),
            cardBg: .white, inputBg: Color(hex: 0xF1F6FF)
        ),
        NexTheme(
            id: "minimal_white", name: "Crystal Light", tagline: "Putih Kristal & Cahaya Pastel",
            pattern: "crystal", isLight: true,
            bgColor: Color(hex: 0xEEF3FB), bgEndColor: Color(hex: 0xDCE7F9),
            glow1: Color(hex: 0x60A5FA, alpha: 0.22), glow2: Color(hex: 0xC084FC, alpha: 0.16),
            toolbarBg: Color.white.opacity(0.92), keyBg: .white.opacity(0.96),
            keyPressed: Color(hex: 0xDBEAFE), keyBorder: Color(hex: 0xCBD5E1),
            specialBg: Color(hex: 0xE2EAF6), accent: Color(hex: 0x2563EB),
            accentSoft: Color(hex: 0xDBEAFE), textColor: Color(hex: 0x0F172A), hintColor: Color(hex: 0x475569),
            cardBg: .white, inputBg: Color(hex: 0xF4F7FC)
        ),
        NexTheme(
            id: "nex_dark", name: "Dark Glow", tagline: "Mode Gelap & Cahaya Neon Halus",
            pattern: "dark_glow", isLight: false,
            bgColor: Color(hex: 0x080B12), bgEndColor: Color(hex: 0x111827),
            glow1: Color(hex: 0x38BDF8, alpha: 0.36), glow2: Color(hex: 0x818CF8, alpha: 0.30),
            toolbarBg: Color(hex: 0x0E1523, alpha: 0.94), keyBg: Color(hex: 0x162033, alpha: 0.88),
            keyPressed: Color(hex: 0x1E3A5F), keyBorder: Color(hex: 0x38BDF8, alpha: 0.62),
            specialBg: Color(hex: 0x0F172A, alpha: 0.90), accent: Color(hex: 0x38BDF8),
            accentSoft: Color(hex: 0x38BDF8, alpha: 0.20), textColor: Color(hex: 0xF8FAFC), hintColor: Color(hex: 0x93C5FD),
            cardBg: Color(hex: 0x0C1322, alpha: 0.96), inputBg: Color(hex: 0x090E1A)
        )
    ]

    static func resolve(_ id: String) -> NexTheme {
        all.first { $0.id == id } ?? all[0]
    }
}

extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }
}

/// App Group shared configuration store syncing Host App & Keyboard Extension.
final class NexConfigStore: ObservableObject {
    static let appGroupId = "group.com.nexmedia.keyboard"
    static let shared = NexConfigStore()

    let defaults: UserDefaults

    @Published var themeId: String { didSet { defaults.set(themeId, forKey: "nex_themeId") } }
    @Published var keyShape: String { didSet { defaults.set(keyShape, forKey: "nex_keyShape") } }
    @Published var fontStyle: String { didSet { defaults.set(fontStyle, forKey: "nex_fontStyle") } }
    @Published var keyHeightDp: Double { didSet { defaults.set(keyHeightDp, forKey: "nex_keyHeightDp") } }
    @Published var keySpacingDp: Double { didSet { defaults.set(keySpacingDp, forKey: "nex_keySpacingDp") } }
    @Published var transparencyPct: Double { didSet { defaults.set(transparencyPct, forKey: "nex_transparencyPct") } }
    @Published var showToolbar: Bool { didSet { defaults.set(showToolbar, forKey: "nex_showToolbar") } }
    @Published var animationsEnabled: Bool { didSet { defaults.set(animationsEnabled, forKey: "nex_animationsEnabled") } }

    // Pengetikan
    @Published var glideTyping: Bool { didSet { defaults.set(glideTyping, forKey: "nex_glideTyping") } }
    @Published var keyPreviewPopup: Bool { didSet { defaults.set(keyPreviewPopup, forKey: "nex_keyPreviewPopup") } }
    @Published var wordPrediction: Bool { didSet { defaults.set(wordPrediction, forKey: "nex_wordPrediction") } }
    @Published var autoCap: Bool { didSet { defaults.set(autoCap, forKey: "nex_autoCap") } }
    @Published var autoSpacePeriod: Bool { didSet { defaults.set(autoSpacePeriod, forKey: "nex_autoSpacePeriod") } }

    // Translate
    @Published var translateEnabled: Bool { didSet { defaults.set(translateEnabled, forKey: "nex_translateEnabled") } }
    @Published var sourceLang: String { didSet { defaults.set(sourceLang, forKey: "nex_sourceLang") } }
    @Published var targetLang: String { didSet { defaults.set(targetLang, forKey: "nex_targetLang") } }
    @Published var genderRaw: String { didSet { defaults.set(genderRaw, forKey: "nex_gender") } }
    @Published var stageRaw: String { didSet { defaults.set(stageRaw, forKey: "nex_stage") } }
    @Published var moodRaw: String { didSet { defaults.set(moodRaw, forKey: "nex_mood") } }

    // Emoji & Fitur
    @Published var showGif: Bool { didSet { defaults.set(showGif, forKey: "nex_showGif") } }
    @Published var clipboardEnabled: Bool { didSet { defaults.set(clipboardEnabled, forKey: "nex_clipboardEnabled") } }
    @Published var autoExpandEnabled: Bool { didSet { defaults.set(autoExpandEnabled, forKey: "nex_autoExpandEnabled") } }
    @Published var incognitoMode: Bool { didSet { defaults.set(incognitoMode, forKey: "nex_incognitoMode") } }

    // Suara & Haptic
    @Published var soundEnabled: Bool { didSet { defaults.set(soundEnabled, forKey: "nex_soundEnabled") } }
    @Published var soundEffect: String { didSet { defaults.set(soundEffect, forKey: "nex_soundEffect") } }
    @Published var soundVolumePct: Double { didSet { defaults.set(soundVolumePct, forKey: "nex_soundVolumePct") } }
    @Published var hapticEnabled: Bool { didSet { defaults.set(hapticEnabled, forKey: "nex_hapticEnabled") } }

    // Lists
    @Published var recentEmojis: [String] { didSet { defaults.set(recentEmojis, forKey: "nex_recentEmojis") } }
    @Published var clipHistory: [String] { didSet { defaults.set(clipHistory, forKey: "nex_clipHistory") } }
    @Published var trHistory: [String] { didSet { defaults.set(trHistory, forKey: "nex_trHistory") } }
    @Published var personalDict: [String] { didSet { defaults.set(personalDict, forKey: "nex_personalDict") } }

    private init() {
        let d = UserDefaults(suiteName: NexConfigStore.appGroupId) ?? .standard
        self.defaults = d
        d.register(defaults: [
            "nex_themeId": "super_amoled",
            "nex_keyShape": "rounded",
            "nex_fontStyle": "sans",
            "nex_keyHeightDp": 44.0,
            "nex_keySpacingDp": 4.0,
            "nex_transparencyPct": 96.0,
            "nex_showToolbar": true,
            "nex_animationsEnabled": true,
            "nex_glideTyping": true,
            "nex_keyPreviewPopup": true,
            "nex_wordPrediction": true,
            "nex_autoCap": true,
            "nex_autoSpacePeriod": true,
            "nex_translateEnabled": true,
            "nex_sourceLang": "id",
            "nex_targetLang": "en",
            "nex_gender": ChatGender.female.rawValue,
            "nex_stage": RelationStage.pdkt.rawValue,
            "nex_mood": TranslateMood.chill.rawValue,
            "nex_showGif": true,
            "nex_clipboardEnabled": true,
            "nex_autoExpandEnabled": true,
            "nex_incognitoMode": false,
            "nex_soundEnabled": false,
            "nex_soundEffect": "soft",
            "nex_soundVolumePct": 70.0,
            "nex_hapticEnabled": true,
            "nex_recentEmojis": ["😍","❤️","😂","👍","🎉","🔥","👏","🙏"],
            "nex_clipHistory": ["Halo, lagi otw sekarang ya!", "Terima kasih banyak"],
            "nex_trHistory": [],
            "nex_personalDict": ["Halo", "Makasih", "Semangat", "Kabari", "Sayang", "Oke", "Siap"]
        ])
        self.themeId = d.string(forKey: "nex_themeId") ?? "super_amoled"
        self.keyShape = d.string(forKey: "nex_keyShape") ?? "rounded"
        self.fontStyle = d.string(forKey: "nex_fontStyle") ?? "sans"
        self.keyHeightDp = d.double(forKey: "nex_keyHeightDp")
        self.keySpacingDp = d.double(forKey: "nex_keySpacingDp")
        self.transparencyPct = d.double(forKey: "nex_transparencyPct")
        self.showToolbar = d.bool(forKey: "nex_showToolbar")
        self.animationsEnabled = d.bool(forKey: "nex_animationsEnabled")
        self.glideTyping = d.bool(forKey: "nex_glideTyping")
        self.keyPreviewPopup = d.bool(forKey: "nex_keyPreviewPopup")
        self.wordPrediction = d.bool(forKey: "nex_wordPrediction")
        self.autoCap = d.bool(forKey: "nex_autoCap")
        self.autoSpacePeriod = d.bool(forKey: "nex_autoSpacePeriod")
        self.translateEnabled = d.bool(forKey: "nex_translateEnabled")
        self.sourceLang = d.string(forKey: "nex_sourceLang") ?? "id"
        self.targetLang = d.string(forKey: "nex_targetLang") ?? "en"
        self.genderRaw = d.string(forKey: "nex_gender") ?? ChatGender.female.rawValue
        self.stageRaw = d.string(forKey: "nex_stage") ?? RelationStage.pdkt.rawValue
        self.moodRaw = d.string(forKey: "nex_mood") ?? TranslateMood.chill.rawValue
        self.showGif = d.bool(forKey: "nex_showGif")
        self.clipboardEnabled = d.bool(forKey: "nex_clipboardEnabled")
        self.autoExpandEnabled = d.bool(forKey: "nex_autoExpandEnabled")
        self.incognitoMode = d.bool(forKey: "nex_incognitoMode")
        self.soundEnabled = d.bool(forKey: "nex_soundEnabled")
        self.soundEffect = d.string(forKey: "nex_soundEffect") ?? "soft"
        self.soundVolumePct = d.double(forKey: "nex_soundVolumePct")
        self.hapticEnabled = d.bool(forKey: "nex_hapticEnabled")
        self.recentEmojis = d.stringArray(forKey: "nex_recentEmojis") ?? []
        self.clipHistory = d.stringArray(forKey: "nex_clipHistory") ?? []
        self.trHistory = d.stringArray(forKey: "nex_trHistory") ?? []
        self.personalDict = d.stringArray(forKey: "nex_personalDict") ?? []
    }

    func reloadFromDefaults() {
        defaults.synchronize()
        themeId = defaults.string(forKey: "nex_themeId") ?? "super_amoled"
        keyShape = defaults.string(forKey: "nex_keyShape") ?? "rounded"
        fontStyle = defaults.string(forKey: "nex_fontStyle") ?? "sans"
        keyHeightDp = defaults.double(forKey: "nex_keyHeightDp")
        keySpacingDp = defaults.double(forKey: "nex_keySpacingDp")
        transparencyPct = defaults.double(forKey: "nex_transparencyPct")
        showToolbar = defaults.bool(forKey: "nex_showToolbar")
        animationsEnabled = defaults.bool(forKey: "nex_animationsEnabled")
        glideTyping = defaults.bool(forKey: "nex_glideTyping")
        keyPreviewPopup = defaults.bool(forKey: "nex_keyPreviewPopup")
        wordPrediction = defaults.bool(forKey: "nex_wordPrediction")
        autoCap = defaults.bool(forKey: "nex_autoCap")
        autoSpacePeriod = defaults.bool(forKey: "nex_autoSpacePeriod")
        translateEnabled = defaults.bool(forKey: "nex_translateEnabled")
        sourceLang = defaults.string(forKey: "nex_sourceLang") ?? "id"
        targetLang = defaults.string(forKey: "nex_targetLang") ?? "en"
        genderRaw = defaults.string(forKey: "nex_gender") ?? ChatGender.female.rawValue
        stageRaw = defaults.string(forKey: "nex_stage") ?? RelationStage.pdkt.rawValue
        moodRaw = defaults.string(forKey: "nex_mood") ?? TranslateMood.chill.rawValue
        showGif = defaults.bool(forKey: "nex_showGif")
        clipboardEnabled = defaults.bool(forKey: "nex_clipboardEnabled")
        autoExpandEnabled = defaults.bool(forKey: "nex_autoExpandEnabled")
        incognitoMode = defaults.bool(forKey: "nex_incognitoMode")
        soundEnabled = defaults.bool(forKey: "nex_soundEnabled")
        soundEffect = defaults.string(forKey: "nex_soundEffect") ?? "soft"
        soundVolumePct = defaults.double(forKey: "nex_soundVolumePct")
        hapticEnabled = defaults.bool(forKey: "nex_hapticEnabled")
    }

    func cornerRadius() -> CGFloat {
        switch keyShape {
        case "flat": return 3
        case "pill": return 16
        case "bubble": return 22
        default: return 8
        }
    }

    func resetAll() {
        themeId = "super_amoled"
        keyShape = "rounded"
        fontStyle = "sans"
        keyHeightDp = 44
        keySpacingDp = 4
        transparencyPct = 96
        showToolbar = true
        animationsEnabled = true
        glideTyping = true
        keyPreviewPopup = true
        wordPrediction = true
        autoCap = true
        autoSpacePeriod = true
        translateEnabled = true
        sourceLang = "id"
        targetLang = "en"
        genderRaw = ChatGender.female.rawValue
        stageRaw = RelationStage.pdkt.rawValue
        moodRaw = TranslateMood.chill.rawValue
        showGif = true
        clipboardEnabled = true
        autoExpandEnabled = true
        incognitoMode = false
        soundEnabled = false
        soundEffect = "soft"
        soundVolumePct = 70
        hapticEnabled = true
    }
}

/// Tactile synthesized key sound player (in-memory WAV buffers via AVAudioPlayer).
final class NexKeySoundPlayer {
    static let shared = NexKeySoundPlayer()
    private var wavCache: [String: Data] = [:]
    private var activePlayer: AVAudioPlayer?

    func play(effect: String, volumePct: Double) {
        let vol = Float(max(0.0, min(1.0, volumePct / 100.0)))
        guard vol > 0 else { return }
        let key = ["soft", "click", "type", "bubble"].contains(effect) ? effect : "soft"
        let wav = wavCache[key] ?? {
            let built = buildWav(for: key)
            wavCache[key] = built
            return built
        }()
        do {
            let p = try AVAudioPlayer(data: wav)
            p.volume = vol
            p.prepareToPlay()
            p.play()
            activePlayer = p
        } catch {
            // Audio unavailable in restricted sandbox without Full Access
        }
    }

    private func buildWav(for effect: String) -> Data {
        let sampleRate = 22050
        let duration: Double = effect == "type" ? 0.042 : (effect == "click" ? 0.026 : (effect == "bubble" ? 0.036 : 0.032))
        let count = Int(Double(sampleRate) * duration)
        var samples = [Int16](repeating: 0, count: count)
        var phase = 0.0

        for i in 0..<count {
            let t = Double(i) / Double(sampleRate)
            let prog = Double(i) / Double(max(1, count))
            let val: Double
            switch effect {
            case "click":
                let snap = sin(2.0 * .pi * 2100.0 * t) * exp(-t * 450.0)
                let body = sin(2.0 * .pi * 520.0 * t) * exp(-t * 340.0)
                val = snap * 0.55 + body * 0.45
            case "type":
                let freq = 820.0 - 580.0 * prog
                phase += 2.0 * .pi * freq / Double(sampleRate)
                let noise = Double(((i * 1103515245 + 12345) & 0x7FFF)) / 16384.0 - 1.0
                val = (sin(phase) * 0.58 + noise * 0.42) * exp(-t * 170.0)
            case "bubble":
                let freq = 360.0 + 620.0 * prog * prog
                phase += 2.0 * .pi * freq / Double(sampleRate)
                let attack = min(1.0, Double(i) / (Double(sampleRate) * 0.002))
                val = sin(phase) * attack * exp(-t * 115.0)
            default:
                let freq = 240.0 - 145.0 * prog
                phase += 2.0 * .pi * freq / Double(sampleRate)
                let attack = min(1.0, Double(i) / (Double(sampleRate) * 0.0025))
                val = (sin(phase) + 0.25 * sin(phase * 2.0)) * attack * exp(-t * 135.0)
            }
            let clamped = max(-32767, min(32767, Int(val * 26000.0)))
            samples[i] = Int16(clamped)
        }

        var data = Data()
        let dataSize = UInt32(count * 2)
        let totalSize = UInt32(36) + dataSize
        data.append(contentsOf: "RIFF".utf8)
        var le = totalSize.littleEndian
        data.append(Data(bytes: &le, count: 4))
        data.append(contentsOf: "WAVEfmt ".utf8)
        var chunk: UInt32 = 16
        data.append(Data(bytes: &chunk, count: 4))
        var fmt: UInt16 = 1
        data.append(Data(bytes: &fmt, count: 2))
        var ch: UInt16 = 1
        data.append(Data(bytes: &ch, count: 2))
        var sr = UInt32(sampleRate).littleEndian
        data.append(Data(bytes: &sr, count: 4))
        var br = UInt32(sampleRate * 2).littleEndian
        data.append(Data(bytes: &br, count: 4))
        var ba: UInt16 = 2
        data.append(Data(bytes: &ba, count: 2))
        var bps: UInt16 = 16
        data.append(Data(bytes: &bps, count: 2))
        data.append(contentsOf: "data".utf8)
        var ds = dataSize.littleEndian
        data.append(Data(bytes: &ds, count: 4))
        samples.withUnsafeBufferPointer { buf in
            data.append(UnsafeBufferPointer(start: UnsafeRawPointer(buf.baseAddress!).assumingMemoryBound(to: UInt8.self), count: Int(dataSize)))
        }
        return data
    }
}

enum NexSwipeLexicon {
    private static let words: [String] = [
        "halo","hai","apa","kabar","kamu","aku","saya","kita","lagi","ngapain","mau","bisa","boleh",
        "tidak","nggak","iya","sudah","udah","belum","nanti","sekarang","besok","hari","ini","pagi",
        "siang","sore","malam","tidur","makan","minum","jalan","pulang","kerja","rumah","sehat","baik",
        "santai","sibuk","maaf","sorry","makasih","terima","kasih","semangat","sayang","cinta","kangen",
        "rindu","cantik","ganteng","manis","lucu","keren","bagus","oke","siap","tunggu","sebentar",
        "dimana","kapan","kenapa","gimana","banget","otw","gws","tysm","hello","hey","how","are","you",
        "good","morning","night","thanks","thank","please","yes","okay","sure","love","miss","what",
        "doing","today","later","soon","home","work","busy","free","happy"
    ]

    static func resolve(_ rawTrail: String, extraWords: [String] = []) -> String {
        let clean = String(rawTrail.lowercased().filter { $0.isLetter && $0.isASCII })
        guard clean.count > 1 else { return clean }
        let pool = Array(Set((extraWords + words).map { String($0.lowercased().filter { $0.isLetter && $0.isASCII }) }.filter { $0.count >= 2 }))
        if pool.contains(clean) { return clean }

        func isSub(_ needle: String, in hay: String) -> Bool {
            var ni = needle.startIndex
            var hi = hay.startIndex
            while ni < needle.endIndex && hi < hay.endIndex {
                if needle[ni] == hay[hi] { ni = needle.index(after: ni) }
                hi = hay.index(after: hi)
            }
            return ni == needle.endIndex
        }

        let first = clean.first!
        let last = clean.last!
        var best: String? = nil
        var bestScore = -1
        for cand in pool {
            guard cand.first == first && cand.last == last else { continue }
            if isSub(cand, in: clean) {
                let score = 100 - abs(cand.count - clean.count) * 4 + cand.count * 3
                if score > bestScore { bestScore = score; best = cand }
            }
        }
        if let best { return best }
        for cand in pool where cand.first == first && isSub(cand, in: clean) {
            let score = 60 - abs(cand.count - clean.count) * 5 + cand.count * 2
            if score > bestScore { bestScore = score; best = cand }
        }
        return best ?? clean
    }
}
