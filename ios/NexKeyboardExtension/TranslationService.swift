import Foundation

enum ChatGender: String, CaseIterable {
    case male
    case female

    var label: String {
        switch self {
        case .male: return "Cowo"
        case .female: return "Cewe"
        }
    }

    func next() -> ChatGender {
        self == .male ? .female : .male
    }
}

enum RelationStage: String, CaseIterable {
    case kenalan
    case pdkt
    case gebetan

    var label: String {
        switch self {
        case .kenalan: return "Kenalan"
        case .pdkt: return "PDKT"
        case .gebetan: return "Gebetan"
        }
    }

    func next() -> RelationStage {
        let all = Self.allCases
        let idx = all.firstIndex(of: self) ?? 0
        return all[(idx + 1) % all.count]
    }
}

enum TranslateMood: String, CaseIterable {
    case chill
    case romantic
    case playful
    case kangen
    case sedih
    case kesal

    var label: String {
        switch self {
        case .chill: return "Santai"
        case .romantic: return "Romantis"
        case .playful: return "Goda"
        case .kangen: return "Kangen"
        case .sedih: return "Sedih"
        case .kesal: return "Kesal"
        }
    }

    func next() -> TranslateMood {
        let all = Self.allCases
        let idx = all.firstIndex(of: self) ?? 0
        return all[(idx + 1) % all.count]
    }
}

struct TranslationResponse: Decodable {
    let ok: Bool
    let translatedText: String
    let detectedLang: String?
}

struct MyMemoryResponse: Decodable {
    struct ResponseData: Decodable {
        let translatedText: String?
    }
    let responseStatus: Int?
    let responseData: ResponseData?
}

struct LingvaResponse: Decodable {
    let translation: String?
}

final class TranslationService {
    /// Isi dengan endpoint Cloud Functions NEX (docs/TRANSLATE_API_CONTRACT.md)
    private let endpointURL: URL?

    private let slangRules: [(String, String)] = [
        ("\\bwhat do you mean\\b", "wdym"),
        ("\\bwhat are you doing\\b", "wyd"),
        ("\\bwhat is up\\b", "wassup"),
        ("\\bhow are you doing\\b", "hru"),
        ("\\bhow are you\\b", "how r u"),
        ("\\bwhere are you\\b", "where r u"),
        ("\\bi love you so much\\b", "ilysm"),
        ("\\bi love you\\b", "ily"),
        ("\\bi miss you so much\\b", "i miss u sm"),
        ("\\bi miss you\\b", "i miss u"),
        ("\\bi like you\\b", "i like u"),
        ("\\bdo you want\\b", "do u want"),
        ("\\bdo you know\\b", "do u know"),
        ("\\bare you okay\\b", "r u ok"),
        ("\\bi don't know\\b", "idk"),
        ("\\bi don't care\\b", "idc"),
        ("\\bthank you so much\\b", "tysm"),
        ("\\bthank you\\b", "ty"),
        ("\\bthanks\\b", "thx"),
        ("\\bsee you later\\b", "cya"),
        ("\\bsee you\\b", "cya"),
        ("\\btalk to you later\\b", "ttyl"),
        ("\\byou are\\b", "ur"),
        ("\\bi am\\b", "im"),
        ("\\bdo not\\b", "dont"),
        ("\\bcannot\\b", "cant"),
        ("\\bwhat is\\b", "whats"),
        ("\\byou\\b", "u"),
        ("\\byour\\b", "ur"),
        ("\\bgoing to\\b", "gonna"),
        ("\\bwant to\\b", "wanna"),
        ("\\bhave to\\b", "gotta"),
        ("\\blet me\\b", "lemme"),
        ("\\bgive me\\b", "gimme"),
        ("\\bbecause\\b", "cuz"),
        ("\\bprobably\\b", "prolly"),
        ("\\bto be honest\\b", "tbh"),
        ("\\bby the way\\b", "btw"),
        ("\\bright now\\b", "rn"),
        ("\\bfor real\\b", "fr fr"),
        ("\\breally\\b", "rly"),
        ("\\byes\\b", "yea"),
        ("\\bplease\\b", "pls"),
        ("\\btomorrow\\b", "tmrw"),
        ("\\btonight\\b", "tonite"),
        ("\\btoday\\b", "tdy"),
        ("\\blater\\b", "l8r"),
        ("\\blove\\b", "luv"),
        ("\\bsorry\\b", "sry"),
        ("\\bno problem\\b", "np"),
        ("\\blet me know\\b", "lmk"),
        ("\\bon my way\\b", "omw"),
        ("\\bbe right back\\b", "brb"),
        ("\\bof course\\b", "ofc")
    ]

    private let curatedIdToEn: [String: String] = [
        "halo kamu lagi ngapain sekarang": "Hello, what are you doing right now?",
        "halo kamu lagi ngapain": "Hello, what are you doing?",
        "kamu lagi ngapain sekarang": "What are you doing right now?",
        "kamu lagi ngapain": "What are you doing?",
        "lagi ngapain sekarang": "What are you doing right now?",
        "lagi ngapain": "What are you doing?",
        "terima kasih aku kangen kamu": "Thank you, I miss you so much.",
        "terima kasih aku kangen banget sama kamu": "Thank you, I miss you so much.",
        "aku kangen kamu": "I miss you so much.",
        "aku kangen banget sama kamu": "I miss you so much.",
        "tunggu sebentar": "Please wait a moment.",
        "tunggu sebentar aku lagi di jalan": "Please wait a moment, I am on my way.",
        "tunggu sebentar aku di jalan": "Please wait a moment, I am on my way.",
        "maaf aku telat kamu marah": "Sorry I am late, are you mad?",
        "maaf aku telat": "Sorry I am late.",
        "halo apa kabar": "Hello, how are you?",
        "apa kabar": "How are you?",
        "kamu sudah makan belum": "Have you eaten yet?",
        "kamu sudah makan": "Have you eaten yet?",
        "kamu lagi sibuk tidak": "Are you busy right now?",
        "salam kenal": "Nice to meet you.",
        "hati-hati di jalan": "Take care on your way.",
        "selamat pagi": "Good morning.",
        "selamat malam": "Good evening.",
        "aku suka kamu": "I like you.",
        "aku sayang kamu": "I love you."
    ]

    private let curatedEnToId: [String: String] = [
        "hello, what are you doing right now": "Halo, kamu lagi ngapain sekarang?",
        "hey, what are you doing right now": "Halo, kamu lagi ngapain sekarang?",
        "hi, what are you doing right now": "Hai, kamu lagi ngapain sekarang?",
        "what are you doing right now": "Kamu lagi ngapain sekarang?",
        "what are you doing": "Kamu lagi ngapain?",
        "how are you": "Apa kabar?",
        "i miss you so much": "Aku kangen banget sama kamu.",
        "i miss you": "Aku kangen kamu.",
        "thank you so much": "Terima kasih banyak.",
        "thank you": "Terima kasih.",
        "please wait a moment": "Tunggu sebentar ya.",
        "wait a moment": "Tunggu sebentar ya.",
        "i am on my way": "Aku lagi di jalan.",
        "sorry i am late": "Maaf aku telat.",
        "have you eaten yet": "Kamu udah makan belum?",
        "are you busy right now": "Kamu lagi sibuk nggak?",
        "nice to meet you": "Salam kenal ya.",
        "i like you": "Aku suka kamu.",
        "i love you": "Aku sayang kamu.",
        "i love you so much": "Aku sayang banget sama kamu.",
        "good morning": "Selamat pagi.",
        "good evening": "Selamat malam.",
        "good night": "Selamat malam."
    ]

    init(endpointString: String = "") {
        self.endpointURL = endpointString.isEmpty ? nil : URL(string: endpointString)
    }

    func translate(
        text: String,
        sourceLang: String,
        targetLang: String,
        gender: ChatGender,
        stage: RelationStage,
        mood: TranslateMood
    ) async -> String {
        let trimmed = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return "" }

        let normalized: String
        if sourceLang == "id" {
            normalized = normalizeIndoChat(trimmed)
        } else if sourceLang == "en" {
            normalized = expandEnglishSlang(trimmed)
        } else {
            normalized = trimmed
        }

        if let url = endpointURL {
            do {
                var request = URLRequest(url: url)
                request.httpMethod = "POST"
                request.setValue("application/json", forHTTPHeaderField: "Content-Type")
                request.timeoutInterval = 8

                let body: [String: String] = [
                    "text": normalized,
                    "sourceLang": sourceLang,
                    "targetLang": targetLang,
                    "style": stage == .kenalan ? "conversational" : "slang",
                    "gender": gender.rawValue,
                    "stage": stage.rawValue,
                    "mood": mood.rawValue
                ]
                request.httpBody = try JSONSerialization.data(withJSONObject: body)

                let (data, _) = try await URLSession.shared.data(for: request)
                let decoded = try JSONDecoder().decode(TranslationResponse.self, from: data)
                if decoded.ok {
                    return styleOutput(decoded.translatedText, targetLang: targetLang, gender: gender, stage: stage, mood: mood)
                }
            } catch {
                // Fallback ke curated / MyMemory / Lingva
            }
        }

        if let curated = findCuratedPhrase(normalized, sourceLang: sourceLang, targetLang: targetLang) {
            return styleOutput(curated, targetLang: targetLang, gender: gender, stage: stage, mood: mood)
        }

        if let online = await callMyMemoryFallback(text: normalized, sourceLang: sourceLang, targetLang: targetLang) {
            return styleOutput(online, targetLang: targetLang, gender: gender, stage: stage, mood: mood)
        }

        if let lingva = await callLingvaFallback(text: normalized, sourceLang: sourceLang, targetLang: targetLang) {
            return styleOutput(lingva, targetLang: targetLang, gender: gender, stage: stage, mood: mood)
        }

        try? await Task.sleep(nanoseconds: 80_000_000)
        let raw = demoTranslateRaw(normalized, sourceLang: sourceLang, targetLang: targetLang)
        return styleOutput(raw, targetLang: targetLang, gender: gender, stage: stage, mood: mood)
    }

    private func styleOutput(
        _ raw: String,
        targetLang: String,
        gender: ChatGender,
        stage: RelationStage,
        mood: TranslateMood
    ) -> String {
        if targetLang == "en" {
            return applyEnStyle(raw, gender: gender, stage: stage, mood: mood)
        }
        if targetLang == "id" {
            return applyIndoStyle(raw, gender: gender, stage: stage, mood: mood)
        }
        return raw
    }

    func normalizeIndoChat(_ text: String) -> String {
        var s = text.trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
        let rules: [(String, String)] = [
            ("\\b(km|kmu)\\b", "kamu"),
            ("\\b(aq|gw|gue)\\b", "aku"),
            ("\\blg\\b", "lagi"),
            ("\\b(skrg|skg)\\b", "sekarang"),
            ("\\b(udh|sdh|dah)\\b", "sudah"),
            ("\\bblm\\b", "belum"),
            ("\\bmkn\\b", "makan"),
            ("\\b(mksh|makasih|makasi)\\b", "terima kasih"),
            ("\\bbgt\\b", "banget"),
            ("\\b(ga|gak|gk|nggak|ngga|nda)\\b", "tidak"),
            ("\\b(sbntr|bntr|bentar)\\b", "sebentar"),
            ("\\bjln\\b", "jalan"),
            ("\\b(gpp|gapapa|ga papa|gak papa)\\b", "tidak apa-apa"),
            ("\\bsm\\b", "sama"),
            ("\\bdmn\\b", "dimana"),
            ("\\bkpn\\b", "kapan"),
            ("\\bknp\\b", "kenapa"),
            ("\\byg\\b", "yang"),
            ("\\b(utk|bt)\\b", "untuk")
        ]
        for (pat, rep) in rules {
            s = s.replacingOccurrences(of: pat, with: rep, options: [.regularExpression, .caseInsensitive])
        }
        if s.range(of: "^(ya|yah)$", options: [.regularExpression, .caseInsensitive]) == nil {
            s = s.replacingOccurrences(of: "\\b(ya|yah|dong|nih|sih|deh|loh|kok)\\b(?=[?!.,\\s]*$)", with: "", options: [.regularExpression, .caseInsensitive])
            s = s.replacingOccurrences(of: "\\b(tunggu sebentar|sebentar|bentar|makasih|terima kasih|maaf|tolong|salam kenal|hati-hati|hati hati)[,\\s]+(ya|yah|dong|nih|sih)\\b", with: "$1", options: [.regularExpression, .caseInsensitive])
            s = s.replacingOccurrences(of: ",\\s*(ya|yah|dong|nih|sih)\\b", with: "", options: [.regularExpression, .caseInsensitive])
        }
        return s.replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }

    func expandEnglishSlang(_ text: String) -> String {
        var s = text.trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
        let rules: [(String, String)] = [
            ("\\bwyd\\b", "what are you doing"),
            ("\\bwdym\\b", "what do you mean"),
            ("\\bhru\\b", "how are you"),
            ("\\bhow r u\\b", "how are you"),
            ("\\brn\\b", "right now"),
            ("\\btysm\\b", "thank you so much"),
            ("\\b(thxx|thx|ty)\\b", "thank you"),
            ("\\bilysm\\b", "i love you so much"),
            ("\\bily\\b", "i love you"),
            ("\\bmiss u sm\\b", "miss you so much"),
            ("\\bmiss u\\b", "miss you"),
            ("\\bomw\\b", "i am on my way"),
            ("\\bbrb\\b", "be right back"),
            ("\\blmk\\b", "let me know"),
            ("\\bidk\\b", "i do not know"),
            ("\\btbh\\b", "to be honest"),
            ("\\bbtw\\b", "by the way"),
            ("\\bgonna\\b", "going to"),
            ("\\bwanna\\b", "want to"),
            ("\\bgotta\\b", "have to"),
            ("\\b(cuz|bc)\\b", "because"),
            ("\\bpls\\b", "please"),
            ("\\b(sryy|sry)\\b", "sorry"),
            ("\\b(heyyyyy|heyyy|heyy)\\b", "hey"),
            ("\\b(hiii|hii)\\b", "hi"),
            ("\\bur\\b", "your"),
            ("\\bu\\b", "you"),
            ("\\bsm\\b", "so much"),
            ("\\bim\\b", "i am"),
            ("\\bdont\\b", "do not"),
            ("\\bcant\\b", "cannot")
        ]
        for (pat, rep) in rules {
            s = s.replacingOccurrences(of: pat, with: rep, options: [.regularExpression, .caseInsensitive])
        }
        return s.replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }

    private func findCuratedPhrase(_ normalized: String, sourceLang: String, targetLang: String) -> String? {
        let key = normalized.lowercased()
            .replacingOccurrences(of: "[?!.]+$", with: "", options: .regularExpression)
            .trimmingCharacters(in: .whitespacesAndNewlines)
        if sourceLang == "id" && targetLang == "en" { return curatedIdToEn[key] }
        if sourceLang == "en" && targetLang == "id" { return curatedEnToId[key] }
        return nil
    }

    private func callMyMemoryFallback(text: String, sourceLang: String, targetLang: String) async -> String? {
        let src = sourceLang == "auto" ? "id" : sourceLang
        guard src != targetLang,
              let q = text.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
              let pair = "\(src)|\(targetLang)".addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
              let url = URL(string: "https://api.mymemory.translated.net/get?q=\(q)&langpair=\(pair)")
        else { return nil }

        do {
            var request = URLRequest(url: url)
            request.timeoutInterval = 4
            let (data, _) = try await URLSession.shared.data(for: request)
            let decoded = try JSONDecoder().decode(MyMemoryResponse.self, from: data)
            if decoded.responseStatus == 200,
               let result = decoded.responseData?.translatedText,
               !result.isEmpty,
               !result.uppercased().contains("MYMEMORY WARNING") {
                return result
            }
        } catch {
            return nil
        }
        return nil
    }

    private func callLingvaFallback(text: String, sourceLang: String, targetLang: String) async -> String? {
        let src = sourceLang == "auto" ? "id" : sourceLang
        guard src != targetLang,
              let q = text.addingPercentEncoding(withAllowedCharacters: .urlPathAllowed),
              let url = URL(string: "https://translate.plausibility.cloud/api/v1/\(src)/\(targetLang)/\(q)")
        else { return nil }

        do {
            var request = URLRequest(url: url)
            request.timeoutInterval = 4
            let (data, _) = try await URLSession.shared.data(for: request)
            let decoded = try JSONDecoder().decode(LingvaResponse.self, from: data)
            if let t = decoded.translation, !t.isEmpty {
                return t
            }
        } catch {
            return nil
        }
        return nil
    }

    private func applyKenalanEnStyle(
        _ text: String,
        gender: ChatGender,
        mood: TranslateMood
    ) -> String {
        var result = text.trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "\\bi am\\b", with: "I'm", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\byou are\\b", with: "you're", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bit is\\b", with: "it's", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bdo not\\b", with: "don't", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bcannot\\b", with: "can't", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bi will\\b", with: "I'll", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bi have\\b", with: "I've", options: [.regularExpression, .caseInsensitive])

        if mood == .kesal {
            result = result.replacingOccurrences(of: "^(hello|hi|hey)[,.\\s]*", with: "", options: [.regularExpression, .caseInsensitive])
            if result.isEmpty { result = "hello." }
            return result.lowercased()
                .replacingOccurrences(of: "[!?.]*$", with: ".", options: .regularExpression)
                .trimmingCharacters(in: .whitespacesAndNewlines)
        }

        let greetPattern = "^(hello|hi|hey)(?=[,.!\\s]|$)"
        if result.range(of: greetPattern, options: [.regularExpression, .caseInsensitive]) != nil {
            let chosen: String
            switch mood {
            case .chill: chosen = gender == .male ? "hey" : "hii"
            case .romantic: chosen = gender == .male ? "hey beautiful" : "hii handsome"
            case .playful: chosen = gender == .male ? "heyy" : "heyyy"
            case .kangen: chosen = gender == .male ? "hey.." : "hii.."
            case .sedih: chosen = "hey..."
            case .kesal: chosen = ""
            }
            if mood == .kangen || mood == .sedih {
                result = result.replacingOccurrences(of: "^(hello|hi|hey)[,.\\s]*", with: "\(chosen) ", options: [.regularExpression, .caseInsensitive])
            } else {
                result = result.replacingOccurrences(of: greetPattern, with: chosen, options: [.regularExpression, .caseInsensitive])
            }
        }

        result = result.lowercased().replacingOccurrences(of: "\\bi(?=('m|'ll|'ve|'d)?\\b)", with: "I", options: .regularExpression)
        if mood == .playful && gender == .female && !result.contains("hehe") {
            result += " hehe"
        } else if mood == .sedih {
            result = result.replacingOccurrences(of: "[!?.]*$", with: "...", options: .regularExpression)
        }
        return result.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    func applyEnStyle(
        _ text: String,
        gender: ChatGender,
        stage: RelationStage,
        mood: TranslateMood
    ) -> String {
        if stage == .kenalan {
            return applyKenalanEnStyle(text, gender: gender, mood: mood)
        }

        var result = text
        for (pattern, replacement) in slangRules {
            result = result.replacingOccurrences(
                of: pattern,
                with: replacement,
                options: [.regularExpression, .caseInsensitive]
            )
        }

        let greetingPattern = "^(hello|hi|hey)(?=[,.!\\s]|$)"
        if result.range(of: greetingPattern, options: [.regularExpression, .caseInsensitive]) != nil {
            let greeting: String
            switch mood {
            case .chill:
                greeting = gender == .male
                    ? (stage == .pdkt ? "hey cutie" : "yo babe")
                    : (stage == .pdkt ? "hiii" : "heyy babe")
            case .romantic:
                greeting = gender == .male ? "hey gorgeous" : "hey handsome"
            case .playful:
                greeting = gender == .male ? "sup cutie" : "heyyyyy"
            case .kangen:
                greeting = gender == .male ? "hey.. miss u" : "hii.. miss u sm"
            case .sedih:
                greeting = "hey.."
            case .kesal:
                greeting = gender == .male ? "yo" : "hey"
            }
            result = result.replacingOccurrences(
                of: greetingPattern,
                with: greeting,
                options: [.regularExpression, .caseInsensitive]
            )
        }

        if gender == .male {
            let thanksRep = mood == .romantic ? "thx my luv" : (stage == .pdkt ? "thx" : "thx babe")
            result = result.replacingOccurrences(of: "\\b(ty|thx)\\b", with: thanksRep, options: [.regularExpression, .caseInsensitive])
        } else {
            let thanksRep = mood == .romantic ? "tysm baby" : (mood == .playful ? "hehe thxx" : "tysm")
            result = result.replacingOccurrences(of: "\\b(ty|thx)\\b", with: thanksRep, options: [.regularExpression, .caseInsensitive])
            result = result.replacingOccurrences(of: "\\bsry\\b", with: "sryy", options: [.regularExpression, .caseInsensitive])
        }

        if stage == .pdkt {
            result = result.replacingOccurrences(of: "\\bfriend\\b", with: "cutie", options: [.regularExpression, .caseInsensitive])
        } else if stage == .gebetan {
            result = result.replacingOccurrences(of: "\\bfriend\\b", with: "babe", options: [.regularExpression, .caseInsensitive])
        }

        switch mood {
        case .chill:
            result = result.lowercased().replacingOccurrences(of: "\\.+$", with: "", options: .regularExpression)
        case .romantic, .playful:
            result = result.lowercased()
                .replacingOccurrences(of: "\\b(hey|hi)\\b", with: "$1yy", options: .regularExpression)
                .replacingOccurrences(of: "\\bso\\b", with: "sooo", options: .regularExpression)
                .replacingOccurrences(of: "\\btoo\\b", with: "tooo", options: .regularExpression)
                .replacingOccurrences(of: "\\b(love|luv)\\b", with: "loove", options: .regularExpression)
                .replacingOccurrences(of: "\\bmiss\\b", with: "misss", options: .regularExpression)
                .replacingOccurrences(of: "\\.+$", with: "", options: .regularExpression)
            if mood == .playful && gender == .female && !result.contains("hehe") {
                result += " hehe"
            }
        case .kangen:
            result = result.lowercased().replacingOccurrences(of: "[!?.]*$", with: "..", options: .regularExpression)
        case .sedih:
            result = result.lowercased().replacingOccurrences(of: "[!?.]*$", with: "...", options: .regularExpression)
        case .kesal:
            result = result.replacingOccurrences(of: "[!?.]*$", with: ".", options: .regularExpression)
            result = (result.count < 18 && gender == .male) ? result.uppercased() : result.lowercased()
        }

        return result.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    func applyIndoStyle(
        _ text: String,
        gender: ChatGender,
        stage: RelationStage,
        mood: TranslateMood
    ) -> String {
        var result = text.trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "\\bsaya\\b", with: "aku", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\banda\\b", with: "kamu", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bapa yang sedang (kamu|aku) lakukan\\b", with: "$1 lagi ngapain", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bsedang melakukan apa\\b", with: "lagi ngapain", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bsaat ini\\b", with: "sekarang", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\bmohon tunggu sebentar\\b", with: "tunggu sebentar ya", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\baku sangat merindukanmu\\b", with: "aku kangen banget sama kamu", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\baku merindukanmu\\b", with: "aku kangen kamu", options: [.regularExpression, .caseInsensitive])
            .replacingOccurrences(of: "\\b(baby|babe)\\b", with: "sayang", options: [.regularExpression, .caseInsensitive])

        if stage == .kenalan {
            result = result
                .replacingOccurrences(of: "\\bterima kasih banyak\\b", with: "makasih banyak ya", options: [.regularExpression, .caseInsensitive])
                .replacingOccurrences(of: "\\bterima kasih\\b", with: gender == .male ? "makasih ya" : "makasih yaa", options: [.regularExpression, .caseInsensitive])
        } else {
            result = result
                .replacingOccurrences(of: "\\bterima kasih banyak\\b", with: gender == .male ? "makasih banyak ya" : "makasih banyakk yaa", options: [.regularExpression, .caseInsensitive])
                .replacingOccurrences(of: "\\bterima kasih\\b", with: gender == .male ? "makasih ya" : "makasihh ya", options: [.regularExpression, .caseInsensitive])
        }

        let greetPattern = "^(halo|hai)(?=[,.\\s]|$)"
        if result.range(of: greetPattern, options: [.regularExpression, .caseInsensitive]) != nil {
            let g: String
            switch mood {
            case .chill: g = gender == .male ? "halo" : "haii"
            case .romantic: g = gender == .male
                ? (stage == .gebetan ? "hai sayang" : "hai cantik")
                : (stage == .gebetan ? "haii sayang" : "haii ganteng")
            case .playful: g = gender == .male ? "haloo" : "haiii"
            case .kangen: g = gender == .male ? "halo.." : "haii.."
            case .sedih: g = gender == .male ? "halo..." : "hai..."
            case .kesal: g = gender == .male ? "halo." : "hai."
            }
            result = result.replacingOccurrences(of: greetPattern, with: g, options: [.regularExpression, .caseInsensitive])
        }

        result = result.lowercased()
        if mood == .playful && gender == .female && !result.contains("hehe") {
            result += " hehe"
        } else if mood == .sedih {
            result = result.replacingOccurrences(of: "[!?.]*$", with: "...", options: .regularExpression)
        } else if mood == .kesal {
            result = result.replacingOccurrences(of: "[!?.]*$", with: ".", options: .regularExpression)
        }
        return result.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    private func demoTranslateRaw(_ text: String, sourceLang: String, targetLang: String) -> String {
        if sourceLang == targetLang { return text }
        let low = text.lowercased()
            .replacingOccurrences(of: "[?!.]+$", with: "", options: .regularExpression)
            .trimmingCharacters(in: .whitespacesAndNewlines)
        if sourceLang == "id" && targetLang == "en" {
            return low
                .replacingOccurrences(of: "lagi ngapain", with: "what are you doing")
                .replacingOccurrences(of: "terima kasih", with: "thank you")
                .replacingOccurrences(of: "apa kabar", with: "how are you")
                .replacingOccurrences(of: "tunggu sebentar", with: "please wait a moment")
                .replacingOccurrences(of: "lagi di jalan", with: "on my way")
        }
        if sourceLang == "en" && targetLang == "id" {
            return low
                .replacingOccurrences(of: "what are you doing", with: "kamu lagi ngapain")
                .replacingOccurrences(of: "how are you", with: "apa kabar")
                .replacingOccurrences(of: "thank you so much", with: "terima kasih banyak")
                .replacingOccurrences(of: "thank you", with: "terima kasih")
                .replacingOccurrences(of: "wait a moment", with: "tunggu sebentar")
                .replacingOccurrences(of: "i miss you so much", with: "aku kangen banget sama kamu")
                .replacingOccurrences(of: "i miss you", with: "aku kangen kamu")
                .replacingOccurrences(of: "on my way", with: "lagi di jalan")
        }
        return "[\(targetLang.uppercased())] \(text)"
    }
}
