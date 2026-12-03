import SwiftUI
import UIKit

enum IOSKeyboardMode {
    case qwerty
    case symbols
    case symbolsMore
    case emoji
    case gif
    case theme
    case clipboard
}

private struct KeyFrameItem: Equatable {
    let key: String
    let label: String
    let frame: CGRect
}

private struct KeyFramePreferenceKey: PreferenceKey {
    static var defaultValue: [KeyFrameItem] = []
    static func reduce(value: inout [KeyFrameItem], nextValue: () -> [KeyFrameItem]) {
        value.append(contentsOf: nextValue())
    }
}

struct KeyboardView: View {
    let hasFullAccess: Bool
    let needsGlobeKey: Bool
    let onInsertText: (String) -> Void
    let onDeleteBackward: () -> Void
    let onNextKeyboard: () -> Void
    let onOpenSettings: () -> Void
    let getContextBeforeCursor: () -> String
    let onDeleteCharacters: (Int) -> Void

    @ObservedObject private var cfg = NexConfigStore.shared

    @State private var mode: IOSKeyboardMode = .qwerty
    @State private var isShifted: Bool = false
    @State private var isCapsLock: Bool = false
    @State private var lastShiftTime: Date = .distantPast
    @State private var lastSpaceTime: Date = .distantPast

    @State private var isTranslateOpen: Bool = false
    @State private var isFilterOpen: Bool = false
    @State private var translateInput: String = ""
    @State private var translatedPreview: String = ""
    @State private var debounceTask: Task<Void, Never>?
    @State private var backspaceTask: Task<Void, Never>?

    @State private var emojiCategoryId: String = "all"
    @State private var toastMessage: String? = nil

    // Floating key preview bubble
    @State private var previewBubbleText: String? = nil
    @State private var previewBubbleX: CGFloat = 0
    @State private var previewBubbleY: CGFloat = 0

    // Swipe / Coret-Coret state
    @State private var keyFrames: [KeyFrameItem] = []
    @State private var swipePoints: [CGPoint] = []
    @State private var swipeChars: String = ""
    @State private var swipeStartPoint: CGPoint? = nil
    @State private var isGliding: Bool = false
    @State private var hoveredCharKey: String? = nil

    private let translator = TranslationService()

    private let row1 = ["q","w","e","r","t","y","u","i","o","p"]
    private let row2 = ["a","s","d","f","g","h","j","k","l"]
    private let row3 = ["z","x","c","v","b","n","m"]
    private let sym1 = ["1","2","3","4","5","6","7","8","9","0"]
    private let sym2 = ["@","#","$","_","&","-","+","(",")","/"]
    private let sym3 = ["*","\"","'",":",";","!","?"]
    private let symMore1 = ["~","`","|","•","√","π","÷","×","§","Δ"]
    private let symMore2 = ["£","€","¥","^","°","=","{","}","\\","©"]
    private let symMore3 = ["%","™","®","✓","[","]","<",">"]

    private var theme: NexTheme { NexThemeCatalog.resolve(cfg.themeId) }
    private var gender: ChatGender {
        get { ChatGender(rawValue: cfg.genderRaw) ?? .female }
        nonmutating set { cfg.genderRaw = newValue.rawValue }
    }
    private var stage: RelationStage {
        get { RelationStage(rawValue: cfg.stageRaw) ?? .pdkt }
        nonmutating set { cfg.stageRaw = newValue.rawValue }
    }
    private var mood: TranslateMood {
        get { TranslateMood(rawValue: cfg.moodRaw) ?? .chill }
        nonmutating set { cfg.moodRaw = newValue.rawValue }
    }

    var body: some View {
        ZStack(alignment: .top) {
            ThemeBackdropView(theme: theme)

            VStack(spacing: 6) {
                if cfg.showToolbar {
                    toolbarView
                }

                if isTranslateOpen && cfg.translateEnabled {
                    translateBarView
                }

                if let toast = toastMessage {
                    Text(toast)
                        .font(.caption.bold())
                        .padding(.horizontal, 12)
                        .padding(.vertical, 5)
                        .background(theme.accent)
                        .foregroundStyle(.white)
                        .clipShape(Capsule())
                        .transition(.opacity)
                }

                mainStageView
                    .padding(.horizontal, 4)
            }
            .padding(.bottom, 8)
            .coordinateSpace(name: "kbRoot")

            if cfg.keyPreviewPopup, let bubbleText = previewBubbleText {
                Text(bubbleText)
                    .font(.title2.bold())
                    .frame(width: 46, height: 52)
                    .background(theme.cardBg)
                    .foregroundStyle(theme.textColor)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                    .overlay(
                        RoundedRectangle(cornerRadius: 12)
                            .stroke(theme.accent, lineWidth: 2)
                    )
                    .shadow(color: .black.opacity(0.35), radius: 6, y: 3)
                    .position(x: previewBubbleX, y: max(28, previewBubbleY))
                    .allowsHitTesting(false)
            }
        }
    }

    // MARK: - Toolbar
    private var toolbarView: some View {
        HStack(spacing: 6) {
            Button {
                showToast("Ketik tombol Mic bawaan iOS di pojok bawah untuk Dikte Suara")
            } label: {
                Image(systemName: "mic.fill")
                    .font(.caption.bold())
                    .frame(width: 30, height: 30)
                    .background(theme.accentSoft)
                    .foregroundStyle(theme.accent)
                    .clipShape(Circle())
            }

            if cfg.translateEnabled {
                Button {
                    withAnimation(.easeInOut(duration: 0.16)) {
                        isTranslateOpen.toggle()
                        if !isTranslateOpen {
                            translateInput = ""
                            translatedPreview = ""
                        }
                    }
                } label: {
                    HStack(spacing: 4) {
                        Image(systemName: "character.book.closed")
                            .font(.caption2.bold())
                        Text("Translate")
                            .font(.caption.bold())
                    }
                    .padding(.horizontal, 10)
                    .frame(height: 30)
                    .background(isTranslateOpen ? theme.accent : theme.accentSoft)
                    .foregroundStyle(isTranslateOpen ? Color.white : theme.accent)
                    .clipShape(Capsule())
                }
            }

            Button {
                withAnimation(.easeInOut(duration: 0.14)) {
                    mode = (mode == .emoji) ? .qwerty : .emoji
                }
            } label: {
                HStack(spacing: 4) {
                    Image(systemName: "face.smiling")
                        .font(.caption2.bold())
                    Text(mode == .emoji ? "ABC" : "Emoji")
                        .font(.caption.bold())
                }
                .padding(.horizontal, 10)
                .frame(height: 30)
                .background(mode == .emoji ? theme.accent : theme.specialBg)
                .foregroundStyle(mode == .emoji ? Color.white : theme.textColor)
                .clipShape(Capsule())
                .overlay(Capsule().stroke(theme.keyBorder, lineWidth: 1))
            }

            if cfg.showGif {
                Button {
                    withAnimation(.easeInOut(duration: 0.14)) {
                        mode = (mode == .gif) ? .qwerty : .gif
                    }
                } label: {
                    Text("GIF")
                        .font(.caption2.bold())
                        .padding(.horizontal, 7)
                        .frame(height: 26)
                        .background(mode == .gif ? theme.accent : theme.specialBg)
                        .foregroundStyle(mode == .gif ? Color.white : theme.textColor)
                        .clipShape(RoundedRectangle(cornerRadius: 7))
                        .overlay(RoundedRectangle(cornerRadius: 7).stroke(theme.keyBorder, lineWidth: 1))
                }
            }

            Spacer(minLength: 2)

            if cfg.clipboardEnabled {
                Button {
                    if let str = UIPasteboard.general.string, !str.isEmpty, !cfg.incognitoMode {
                        if !cfg.clipHistory.contains(str) {
                            cfg.clipHistory = [str] + Array(cfg.clipHistory.prefix(11))
                        }
                    }
                    mode = (mode == .clipboard) ? .qwerty : .clipboard
                } label: {
                    Image(systemName: "doc.on.clipboard")
                        .font(.caption.bold())
                        .frame(width: 28, height: 28)
                        .foregroundStyle(mode == .clipboard ? theme.accent : theme.textColor)
                }
            }

            Button {
                mode = (mode == .theme) ? .qwerty : .theme
            } label: {
                Image(systemName: "paintpalette")
                    .font(.caption.bold())
                    .frame(width: 28, height: 28)
                    .foregroundStyle(mode == .theme ? theme.accent : theme.textColor)
            }

            Button {
                onOpenSettings()
            } label: {
                Image(systemName: "gearshape")
                    .font(.caption.bold())
                    .frame(width: 28, height: 28)
                    .foregroundStyle(theme.textColor)
            }
        }
        .padding(.horizontal, 8)
        .frame(height: 40)
        .background(theme.toolbarBg)
        .clipShape(RoundedRectangle(cornerRadius: 18))
        .overlay(RoundedRectangle(cornerRadius: 18).stroke(theme.keyBorder, lineWidth: 1))
        .padding(.horizontal, 6)
        .padding(.top, 5)
    }

    // MARK: - Translate Panel (Unlimited, Dropdown Languages, No Star Icons)
    private var translateBarView: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 5) {
                Menu {
                    ForEach(NexSupportedLanguages.all) { lang in
                        Button {
                            cfg.sourceLang = lang.code
                            scheduleTranslate()
                        } label: {
                            if cfg.sourceLang == lang.code {
                                Label(lang.name, systemImage: "checkmark")
                            } else {
                                Text(lang.name)
                            }
                        }
                    }
                } label: {
                    Text("\(NexSupportedLanguages.all.first { $0.code == cfg.sourceLang }?.name ?? "Indonesia") ▾")
                        .font(.caption2.bold())
                        .frame(maxWidth: .infinity)
                        .frame(height: 28)
                        .background(theme.specialBg)
                        .foregroundStyle(theme.textColor)
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                        .overlay(RoundedRectangle(cornerRadius: 8).stroke(theme.keyBorder, lineWidth: 1))
                }

                Button("⇄") {
                    if let srcObj = NexSupportedLanguages.all.first(where: { $0.code == cfg.sourceLang }), srcObj.allowAsTarget {
                        let prev = cfg.sourceLang
                        cfg.sourceLang = cfg.targetLang
                        cfg.targetLang = prev
                        scheduleTranslate()
                    }
                }
                .font(.caption.bold())
                .frame(width: 28, height: 28)
                .background(theme.accentSoft)
                .foregroundStyle(theme.accent)
                .clipShape(Circle())

                Menu {
                    ForEach(NexSupportedLanguages.targets) { lang in
                        Button {
                            cfg.targetLang = lang.code
                            scheduleTranslate()
                        } label: {
                            if cfg.targetLang == lang.code {
                                Label(lang.name, systemImage: "checkmark")
                            } else {
                                Text(lang.name)
                            }
                        }
                    }
                } label: {
                    Text("\(NexSupportedLanguages.targets.first { $0.code == cfg.targetLang }?.name ?? "English") ▾")
                        .font(.caption2.bold())
                        .frame(maxWidth: .infinity)
                        .frame(height: 28)
                        .background(theme.specialBg)
                        .foregroundStyle(theme.textColor)
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                        .overlay(RoundedRectangle(cornerRadius: 8).stroke(theme.keyBorder, lineWidth: 1))
                }

                Button(isFilterOpen ? "Filter ▴" : "Filter ▾") {
                    withAnimation(.easeInOut(duration: 0.14)) { isFilterOpen.toggle() }
                }
                .font(.caption2.bold())
                .padding(.horizontal, 8)
                .frame(height: 28)
                .background(isFilterOpen ? theme.accent : theme.specialBg)
                .foregroundStyle(isFilterOpen ? Color.white : theme.accent)
                .clipShape(RoundedRectangle(cornerRadius: 8))

                Button("✕") {
                    isTranslateOpen = false
                    translateInput = ""
                    translatedPreview = ""
                }
                .font(.caption.bold())
                .foregroundStyle(theme.hintColor)
            }

            if isFilterOpen {
                HStack(spacing: 5) {
                    Menu {
                        ForEach(ChatGender.allCases, id: \.rawValue) { g in
                            Button("Gender: \(g.label)") { gender = g; scheduleTranslate() }
                        }
                    } label: {
                        Text("Gender: \(gender.label) ▾")
                            .font(.caption2.bold())
                            .frame(maxWidth: .infinity)
                            .frame(height: 26)
                            .background(theme.accentSoft)
                            .foregroundStyle(theme.accent)
                            .clipShape(Capsule())
                    }

                    Menu {
                        ForEach(TranslateMood.allCases, id: \.rawValue) { m in
                            Button("Mood: \(m.label)") { mood = m; scheduleTranslate() }
                        }
                    } label: {
                        Text("Mood: \(mood.label) ▾")
                            .font(.caption2.bold())
                            .frame(maxWidth: .infinity)
                            .frame(height: 26)
                            .background(theme.accentSoft)
                            .foregroundStyle(theme.accent)
                            .clipShape(Capsule())
                    }

                    Menu {
                        ForEach(RelationStage.allCases, id: \.rawValue) { s in
                            Button("Relasi: \(s.label)") { stage = s; scheduleTranslate() }
                        }
                    } label: {
                        Text("Relasi: \(stage.label) ▾")
                            .font(.caption2.bold())
                            .frame(maxWidth: .infinity)
                            .frame(height: 26)
                            .background(theme.specialBg)
                            .foregroundStyle(theme.textColor)
                            .clipShape(RoundedRectangle(cornerRadius: 8))
                    }
                }
            }

            VStack(alignment: .leading, spacing: 4) {
                HStack {
                    Text("Teks asli")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundStyle(theme.hintColor)
                    Spacer()
                    Text("\(translateInput.count) huruf")
                        .font(.system(size: 10))
                        .foregroundStyle(theme.hintColor)
                    Button("✕") {
                        translateInput = ""
                        translatedPreview = ""
                    }
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(theme.hintColor)
                }
                Text(translateInput.isEmpty ? "Ketik teks untuk diterjemahkan…" : translateInput)
                    .font(.caption)
                    .foregroundStyle(translateInput.isEmpty ? theme.hintColor : theme.textColor)
                    .lineLimit(3)
            }
            .padding(7)
            .background(theme.inputBg)
            .clipShape(RoundedRectangle(cornerRadius: 9))
            .overlay(RoundedRectangle(cornerRadius: 9).stroke(theme.keyBorder, lineWidth: 1))

            HStack(spacing: 6) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Terjemahan")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundStyle(theme.accent)
                    if !translatedPreview.isEmpty {
                        Text(translatedPreview)
                            .font(.caption.bold())
                            .foregroundStyle(theme.accent)
                            .lineLimit(3)
                    } else if !hasFullAccess {
                        Text("Aktifkan Full Access untuk mode online")
                            .font(.caption2)
                            .foregroundStyle(.orange)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)

                Button("Salin") {
                    let copyVal = translatedPreview.isEmpty ? translateInput : translatedPreview
                    if !copyVal.isEmpty {
                        UIPasteboard.general.string = copyVal
                        showToast("Disalin!")
                    }
                }
                .font(.caption2.bold())
                .padding(.horizontal, 8)
                .frame(height: 24)
                .background(theme.specialBg)
                .foregroundStyle(theme.textColor)
                .clipShape(RoundedRectangle(cornerRadius: 6))

                Button("Pakai") {
                    commitTranslated()
                }
                .font(.caption2.bold())
                .padding(.horizontal, 10)
                .frame(height: 24)
                .background(theme.accent)
                .foregroundStyle(.white)
                .clipShape(RoundedRectangle(cornerRadius: 6))
            }
            .padding(7)
            .background(theme.inputBg)
            .clipShape(RoundedRectangle(cornerRadius: 9))
            .overlay(RoundedRectangle(cornerRadius: 9).stroke(theme.keyBorder, lineWidth: 1))

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 5) {
                    Text("Saran Cepat:")
                        .font(.system(size: 10.5, weight: .bold))
                        .foregroundStyle(theme.accent)
                    let phrases = cfg.targetLang == "id"
                        ? ["Apa kabar?", "Lagi ngapain?", "Lagi sibuk nggak?"]
                        : ["How are you?", "What are you doing?", "Are you busy now?"]
                    ForEach(phrases, id: \.self) { phrase in
                        Button(phrase) {
                            onInsertText(phrase + " ")
                        }
                        .font(.system(size: 10.5, weight: .semibold))
                        .padding(.horizontal, 9)
                        .frame(height: 24)
                        .background(theme.specialBg)
                        .foregroundStyle(theme.textColor)
                        .clipShape(Capsule())
                        .overlay(Capsule().stroke(theme.keyBorder, lineWidth: 1))
                    }
                }
            }
        }
        .padding(8)
        .background(theme.cardBg)
        .clipShape(RoundedRectangle(cornerRadius: 12))
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(theme.keyBorder, lineWidth: 1))
        .padding(.horizontal, 6)
    }

    // MARK: - Main Stage
    @ViewBuilder
    private var mainStageView: some View {
        switch mode {
        case .qwerty, .symbols, .symbolsMore:
            ZStack {
                VStack(spacing: 5) {
                    if cfg.wordPrediction && mode == .qwerty && !isTranslateOpen {
                        predictionStripView
                    }
                    keysGridView
                }
                .coordinateSpace(name: "keysStage")
                .onPreferenceChange(KeyFramePreferenceKey.self) { items in
                    keyFrames = items
                }

                if cfg.glideTyping && mode == .qwerty && swipePoints.count >= 2 {
                    Canvas { ctx, _ in
                        var path = Path()
                        path.move(to: swipePoints[0])
                        for p in swipePoints.dropFirst() { path.addLine(to: p) }
                        ctx.stroke(path, with: .color(theme.accent.opacity(0.38)), style: StrokeStyle(lineWidth: 12, lineCap: .round, lineJoin: .round))
                        ctx.stroke(path, with: .color(.white.opacity(0.92)), style: StrokeStyle(lineWidth: 4, lineCap: .round, lineJoin: .round))
                    }
                    .allowsHitTesting(false)
                }
            }
            .simultaneousGesture(
                DragGesture(minimumDistance: 14, coordinateSpace: .named("keysStage"))
                    .onChanged { val in
                        guard cfg.glideTyping && mode == .qwerty else { return }
                        if !isGliding {
                            isGliding = true
                            swipePoints = [val.startLocation, val.location]
                            if let hit = keyFrames.first(where: { $0.frame.contains(val.startLocation) }) {
                                swipeChars = hit.key.lowercased()
                            }
                        } else {
                            swipePoints.append(val.location)
                            if swipePoints.count > 70 { swipePoints.removeFirst() }
                        }
                        if let hit = keyFrames.first(where: { $0.frame.contains(val.location) }) {
                            hoveredCharKey = hit.key
                            let ch = hit.key.lowercased()
                            if !swipeChars.hasSuffix(ch) { swipeChars.append(ch) }
                            if cfg.keyPreviewPopup {
                                previewBubbleText = hit.label
                                previewBubbleX = hit.frame.midX
                                previewBubbleY = hit.frame.minY - 22
                            }
                        }
                    }
                    .onEnded { _ in
                        if isGliding && swipeChars.count >= 2 {
                            var resolved = NexSwipeLexicon.resolve(swipeChars, extraWords: cfg.personalDict)
                            if isCapsLock { resolved = resolved.uppercased() }
                            else if isShifted { resolved = resolved.prefix(1).uppercased() + resolved.dropFirst() }
                            handleChar(resolved + " ")
                            if isShifted && !isCapsLock { isShifted = false }
                        }
                        isGliding = false
                        swipePoints = []
                        swipeChars = ""
                        hoveredCharKey = nil
                        previewBubbleText = nil
                    }
            )
        case .emoji:
            emojiPickerView
        case .gif:
            gifPickerView
        case .theme:
            themeGalleryView
        case .clipboard:
            clipboardView
        }
    }

    private var predictionStripView: some View {
        let before = getContextBeforeCursor()
        let token = String(before.split(whereSeparator: { $0 == " " || $0 == "\n" }).last ?? "")
        let pool = Array(Set(cfg.personalDict + ["Halo", "Makasih", "Semangat", "Baik", "Bisa", "Nanti", "Maaf", "Oke", "Siap"]))
        let matches = token.isEmpty ? Array(pool.prefix(4)) : Array(pool.filter { $0.lowercased().hasPrefix(token.lowercased()) && $0.lowercased() != token.lowercased() }.prefix(4))
        return HStack(spacing: 4) {
            ForEach(matches, id: \.self) { w in
                Button {
                    triggerKeyFeedback()
                    if !token.isEmpty { onDeleteCharacters(token.count) }
                    onInsertText(w + " ")
                } label: {
                    Text(w)
                        .font(.caption.weight(.medium))
                        .frame(maxWidth: .infinity)
                        .frame(height: 26)
                        .background(theme.specialBg)
                        .foregroundStyle(theme.textColor)
                        .clipShape(Capsule())
                        .overlay(Capsule().stroke(theme.keyBorder, lineWidth: 1))
                }
            }
        }
    }

    @ViewBuilder
    private var keysGridView: some View {
        let spacing = CGFloat(cfg.keySpacingDp)
        switch mode {
        case .qwerty:
            VStack(spacing: 5) {
                HStack(spacing: spacing) {
                    ForEach(Array(row1.enumerated()), id: \.offset) { i, k in
                        let lbl = (isShifted || isCapsLock) ? k.uppercased() : k
                        letterKeyButton(key: k, label: lbl, keyIndex: i)
                    }
                }
                HStack(spacing: spacing) {
                    ForEach(Array(row2.enumerated()), id: \.offset) { i, k in
                        let lbl = (isShifted || isCapsLock) ? k.uppercased() : k
                        letterKeyButton(key: k, label: lbl, keyIndex: 11 + i)
                    }
                }
                .padding(.horizontal, 12)

                HStack(spacing: spacing) {
                    specialButton(isCapsLock ? "⇪" : (isShifted ? "⬆" : "⇧"), width: 42, active: isShifted || isCapsLock) {
                        let now = Date()
                        if now.timeIntervalSince(lastShiftTime) < 0.35 && isShifted {
                            isCapsLock = true; isShifted = true
                        } else if isCapsLock {
                            isCapsLock = false; isShifted = false
                        } else {
                            isShifted.toggle()
                        }
                        lastShiftTime = now
                    }
                    ForEach(Array(row3.enumerated()), id: \.offset) { i, k in
                        let lbl = (isShifted || isCapsLock) ? k.uppercased() : k
                        letterKeyButton(key: k, label: lbl, keyIndex: 22 + i)
                    }
                    backspaceButton(width: 42)
                }
                bottomRowView
            }
        case .symbols:
            VStack(spacing: 5) {
                HStack(spacing: spacing) { ForEach(Array(sym1.enumerated()), id: \.offset) { i, k in simpleKeyButton(k, idx: i) } }
                HStack(spacing: spacing) { ForEach(Array(sym2.enumerated()), id: \.offset) { i, k in simpleKeyButton(k, idx: 11 + i) } }
                HStack(spacing: spacing) {
                    specialButton("=\\<", width: 44) { mode = .symbolsMore }
                    ForEach(Array(sym3.enumerated()), id: \.offset) { i, k in simpleKeyButton(k, idx: 22 + i) }
                    backspaceButton(width: 44)
                }
                bottomRowView
            }
        case .symbolsMore:
            VStack(spacing: 5) {
                HStack(spacing: spacing) { ForEach(Array(symMore1.enumerated()), id: \.offset) { i, k in simpleKeyButton(k, idx: i) } }
                HStack(spacing: spacing) { ForEach(Array(symMore2.enumerated()), id: \.offset) { i, k in simpleKeyButton(k, idx: 11 + i) } }
                HStack(spacing: spacing) {
                    specialButton("?123", width: 46) { mode = .symbols }
                    ForEach(Array(symMore3.enumerated()), id: \.offset) { i, k in simpleKeyButton(k, idx: 22 + i) }
                    backspaceButton(width: 44)
                }
                bottomRowView
            }
        default:
            EmptyView()
        }
    }

    private var bottomRowView: some View {
        let spacing = CGFloat(cfg.keySpacingDp)
        return HStack(spacing: spacing) {
            specialButton(mode == .qwerty ? "?123" : "ABC", width: 48) {
                mode = (mode == .qwerty) ? .symbols : .qwerty
            }
            if needsGlobeKey {
                specialButton("🌐", width: 38) { onNextKeyboard() }
            }
            simpleKeyButton(",", idx: 33, fixedWidth: 34)
            Button {
                triggerKeyFeedback()
                handleSpaceTap()
            } label: {
                Text(isTranslateOpen ? "\(cfg.sourceLang.uppercased()) ⇄ \(cfg.targetLang.uppercased())" : "Spasi")
                    .font(.caption.weight(.semibold))
                    .frame(maxWidth: .infinity)
                    .frame(height: CGFloat(cfg.keyHeightDp))
                    .background(KeyPillBackgroundView(theme: theme, keyIndex: 35, radius: cfg.cornerRadius(), isSpecial: false, isPressed: false))
                    .foregroundStyle(theme.hintColor)
            }
            simpleKeyButton(".", idx: 36, fixedWidth: 34)
            Button {
                triggerKeyFeedback()
                if isTranslateOpen && !translateInput.isEmpty {
                    commitTranslated()
                } else {
                    onInsertText("\n")
                }
            } label: {
                Text("↵")
                    .font(.body.bold())
                    .frame(width: 56, height: CGFloat(cfg.keyHeightDp))
                    .background(theme.accent)
                    .foregroundStyle(.white)
                    .clipShape(RoundedRectangle(cornerRadius: cfg.cornerRadius()))
            }
        }
    }

    private func letterKeyButton(key: String, label: String, keyIndex: Int) -> some View {
        let isHovered = hoveredCharKey == key
        return GeometryReader { geo in
            let frameInStage = geo.frame(in: .named("keysStage"))
            Button {
                guard !isGliding else { return }
                triggerKeyFeedback()
                showBubbleTemporarily(label: label, frame: frameInStage)
                handleChar(label)
                if isShifted && !isCapsLock { isShifted = false }
            } label: {
                Text(label)
                    .font(keyFont())
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(KeyPillBackgroundView(theme: theme, keyIndex: keyIndex, radius: cfg.cornerRadius(), isSpecial: false, isPressed: isHovered))
                    .foregroundStyle(theme.textColor)
            }
            .preference(key: KeyFramePreferenceKey.self, value: [KeyFrameItem(key: key, label: label, frame: frameInStage)])
        }
        .frame(height: CGFloat(cfg.keyHeightDp))
    }

    private func simpleKeyButton(_ label: String, idx: Int, fixedWidth: CGFloat? = nil) -> some View {
        Button {
            triggerKeyFeedback()
            handleChar(label)
        } label: {
            Text(label)
                .font(keyFont())
                .frame(maxWidth: fixedWidth == nil ? .infinity : nil)
                .frame(width: fixedWidth, height: CGFloat(cfg.keyHeightDp))
                .background(KeyPillBackgroundView(theme: theme, keyIndex: idx, radius: cfg.cornerRadius(), isSpecial: false, isPressed: false))
                .foregroundStyle(theme.textColor)
        }
    }

    private func specialButton(_ title: String, width: CGFloat, active: Bool = false, action: @escaping () -> Void) -> some View {
        Button {
            triggerKeyFeedback()
            action()
        } label: {
            Text(title)
                .font(.subheadline.bold())
                .frame(width: width, height: CGFloat(cfg.keyHeightDp))
                .background(KeyPillBackgroundView(theme: theme, keyIndex: 99, radius: cfg.cornerRadius(), isSpecial: true, isPressed: active))
                .foregroundStyle(active ? theme.accent : theme.textColor)
        }
    }

    private func backspaceButton(width: CGFloat) -> some View {
        Text("⌫")
            .font(.subheadline.bold())
            .frame(width: width, height: CGFloat(cfg.keyHeightDp))
            .background(KeyPillBackgroundView(theme: theme, keyIndex: 98, radius: cfg.cornerRadius(), isSpecial: true, isPressed: false))
            .foregroundStyle(theme.textColor)
            .gesture(
                DragGesture(minimumDistance: 0)
                    .onChanged { _ in
                        guard backspaceTask == nil else { return }
                        triggerKeyFeedback()
                        handleBackspace()
                        backspaceTask = Task {
                            try? await Task.sleep(nanoseconds: 380_000_000)
                            while !Task.isCancelled {
                                await MainActor.run { handleBackspace() }
                                try? await Task.sleep(nanoseconds: 55_000_000)
                            }
                        }
                    }
                    .onEnded { _ in
                        backspaceTask?.cancel()
                        backspaceTask = nil
                    }
            )
    }

    private struct EmojiCategoryItem: Identifiable {
        let id: String
        let icon: String?
        let title: String
        let list: [String]
    }

    // MARK: - Complete Emoji Picker
    private var emojiPickerView: some View {
        let categories: [EmojiCategoryItem] = [
            EmojiCategoryItem(id: "all", icon: nil, title: "Semua", list: ["😀","😃","😄","😁","😆","😅","🤣","😂","🙂","😉","😊","😇","🥰","😍","🤩","😘","😋","😜","🤪","🤗","🤭","🤔","😏","😌","😔","😪","😴","😎","🥳","🥺","😭","😤","😡","🤯","😱","❤️","🩷","🧡","💛","💚","💙","💜","🖤","🤍","💔","❤️‍🔥","💕","💖","💘","💐","🌹","🌷","🌸","👍","👎","👌","✌️","🤞","🫶","👏","🙌","🤝","🙏","💪","🎉","🎊","🎁","🎂","🥂","🏆","👑","💎","🔥","💯","⚡","⭐","🌟","🌈","☀️","🌙","🍔","🍕","🍜","🍣","🍩","☕","🧋","🚗","✈️","🚀","💡","📱","🎧","🎮","✅","❌","❗","❓","🇮🇩","🇲🇾","🇸🇬","🇯🇵","🇰🇷","🇺🇸","🇬🇧","🇸🇦"]),
            EmojiCategoryItem(id: "faces", icon: "face.smiling", title: "Ekspresi", list: ["😀","😃","😄","😁","😆","😅","🤣","😂","🙂","🙃","😉","😊","😇","🥰","😍","🤩","😘","😋","😛","😜","🤪","🤑","🤗","🤭","🤫","🤔","🤐","🤨","😐","😑","😏","😒","🙄","😬","😌","😔","😪","🤤","😴","😷","😎","🤓","😕","😟","🙁","😮","😯","😲","😳","🥺","🥹","😢","😭","😱","😖","😩","😤","😡","🤬","😈","💀","🤡","👻","🤖"]),
            EmojiCategoryItem(id: "love", icon: "heart", title: "Cinta", list: ["❤️","🩷","🧡","💛","💚","💙","🩵","💜","🤎","🖤","🤍","💔","❤️‍🔥","❣️","💕","💞","💓","💗","💖","💘","💝","💌","💋","🫂","💍","💐","🌹","🌷","🌸","👍","👎","👌","✌️","🤞","🫰","🤟","🤙","👋","👏","🙌","🤝","🙏","🫶","💪"]),
            EmojiCategoryItem(id: "fun", icon: "sparkles", title: "Pesta", list: ["🎉","🎊","🎈","🎁","🎀","🎂","🍰","🧁","🥂","🍾","🎆","🎇","🏆","🥇","👑","💎","🎮","🎯","🎤","🎧","🎵","🎶","⚽","🏀","🐶","🐱","🐰","🦊","🐻","🐼","🦁","🐯","🐸","🦋","🔥","💯","⚡","💥","🌟","⭐","🌙","☀️","🌈","❄️"]),
            EmojiCategoryItem(id: "food", icon: "fork.knife", title: "Makanan", list: ["🍔","🍕","🌭","🥪","🌮","🍟","🍗","🥩","🍳","🧀","🥐","🍜","🍝","🍛","🍣","🍤","🥟","🍚","🍙","🥗","🍿","🍎","🍊","🍌","🍉","🍇","🍓","🥭","🍍","🥑","🍩","🍪","🍫","🍦","🍰","☕","🍵","🧋","🥤","🧃"]),
            EmojiCategoryItem(id: "travel", icon: "car", title: "Travel", list: ["🚗","🚕","🚙","🏎️","🚓","🚑","🚒","🛵","🏍️","🚲","🚂","✈️","🚀","🛸","⛵","🚤","⚓","⛽","🗺️","🧭","🏠","🏢","🏥","🏫","🕌","🏰","🎡","🏖️","🏔️","🗼"]),
            EmojiCategoryItem(id: "objects", icon: "lightbulb", title: "Objek", list: ["💡","📱","💻","⌨️","📷","🎥","🎙️","🔋","⏰","📅","📌","📎","✂️","📝","📚","✉️","📦","🔒","🔑","🔨","⚙️","🛡️","💸","💵","💳","💎","🛍️","💊","🔬","🔭"]),
            EmojiCategoryItem(id: "flags", icon: "flag", title: "Bendera", list: ["🇮🇩","🇲🇾","🇸🇬","🇧🇳","🇹🇭","🇻🇳","🇵🇭","🇯🇵","🇰🇷","🇨🇳","🇮🇳","🇸🇦","🇦🇪","🇹🇷","🇬🇧","🇫🇷","🇩🇪","🇮🇹","🇪🇸","🇳🇱","🇷🇺","🇺🇸","🇨🇦","🇧🇷","🇦🇺","🏁","🚩","🏳️‍🌈"])
        ]
        let active = categories.first { $0.id == emojiCategoryId } ?? categories[0]
        return VStack(spacing: 5) {
            HStack(spacing: 3) {
                ForEach(categories) { cat in
                    let isAct = cat.id == active.id
                    Button {
                        emojiCategoryId = cat.id
                    } label: {
                        if let ic = cat.icon {
                            Image(systemName: ic)
                                .font(.caption.bold())
                                .frame(maxWidth: .infinity)
                                .frame(height: 28)
                                .background(isAct ? theme.accent : Color.clear)
                                .foregroundStyle(isAct ? Color.white : theme.textColor)
                                .clipShape(RoundedRectangle(cornerRadius: 8))
                        } else {
                            Text(cat.title)
                                .font(.caption2.bold())
                                .padding(.horizontal, 8)
                                .frame(height: 28)
                                .background(isAct ? theme.accent : Color.clear)
                                .foregroundStyle(isAct ? Color.white : theme.textColor)
                                .clipShape(RoundedRectangle(cornerRadius: 8))
                        }
                    }
                }
            }
            .padding(3)
            .background(theme.toolbarBg)
            .clipShape(RoundedRectangle(cornerRadius: 14))
            .overlay(RoundedRectangle(cornerRadius: 14).stroke(theme.keyBorder, lineWidth: 1))

            ScrollView {
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 3), count: 8), spacing: 4) {
                    ForEach(active.list, id: \.self) { emo in
                        Button(emo) {
                            triggerKeyFeedback()
                            handleChar(emo)
                            if !cfg.incognitoMode {
                                cfg.recentEmojis = [emo] + Array(cfg.recentEmojis.filter { $0 != emo }.prefix(11))
                            }
                        }
                        .font(.title2)
                        .frame(height: 36)
                    }
                }
            }
            .frame(height: 120)

            HStack(spacing: 6) {
                Text("🕒")
                    .font(.caption)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 6) {
                        ForEach(cfg.recentEmojis, id: \.self) { emo in
                            Button(emo) {
                                triggerKeyFeedback()
                                handleChar(emo)
                            }
                            .font(.title3)
                        }
                    }
                }
            }
            .padding(.horizontal, 6)
            .frame(height: 28)

            HStack(spacing: 6) {
                specialButton("ABC", width: 64) { mode = .qwerty }
                simpleKeyButton("Spasi", idx: 40)
                backspaceButton(width: 64)
            }
        }
    }

    // MARK: - GIF / Stiker Panel
    private var gifPickerView: some View {
        let items = ["(づ｡◕‿‿◕｡)づ", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "¯\\_(ツ)_/¯", "(ง •̀_•́)ง", "(｡♥‿♥｡)", "(✿◠‿◠)", "Semangat!", "❤️ Love U!", "😂 Ngakak!", "🔥 Gaspol!"]
        return VStack(spacing: 6) {
            ScrollView {
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 6) {
                    ForEach(Array(items.enumerated()), id: \.offset) { idx, item in
                        Button {
                            triggerKeyFeedback()
                            handleChar(item + " ")
                        } label: {
                            Text(item)
                                .font(.caption.bold())
                                .frame(maxWidth: .infinity)
                                .frame(height: 36)
                                .background(KeyPillBackgroundView(theme: theme, keyIndex: idx, radius: 10, isSpecial: false, isPressed: false))
                                .foregroundStyle(theme.textColor)
                        }
                    }
                }
            }
            .frame(height: 150)

            HStack(spacing: 6) {
                specialButton("ABC", width: 64) { mode = .qwerty }
                simpleKeyButton("Spasi", idx: 41)
                backspaceButton(width: 64)
            }
        }
    }

    // MARK: - HD Theme Gallery (12 Themes)
    private var themeGalleryView: some View {
        VStack(spacing: 6) {
            HStack {
                Text("🎨 Galeri Tema HD (\(NexThemeCatalog.all.count) Desain)")
                    .font(.caption.bold())
                    .foregroundStyle(theme.textColor)
                Spacer()
                Text("Ketuk untuk terapkan")
                    .font(.caption2)
                    .foregroundStyle(theme.hintColor)
            }
            ScrollView {
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 7) {
                    ForEach(NexThemeCatalog.all) { item in
                        let isAct = item.id == cfg.themeId
                        Button {
                            triggerKeyFeedback()
                            cfg.themeId = item.id
                        } label: {
                            VStack(alignment: .leading, spacing: 5) {
                                ZStack {
                                    ThemeBackdropView(theme: item)
                                    VStack(spacing: 3) {
                                        HStack(spacing: 3) {
                                            ForEach(["Q","W","E","R","T"], id: \.self) { ch in
                                                Text(ch)
                                                    .font(.system(size: 8, weight: .bold))
                                                    .frame(width: 16, height: 15)
                                                    .background(item.keyBg)
                                                    .foregroundStyle(item.textColor)
                                                    .clipShape(RoundedRectangle(cornerRadius: 4))
                                                    .overlay(RoundedRectangle(cornerRadius: 4).stroke(item.keyBorder, lineWidth: 0.8))
                                            }
                                        }
                                        RoundedRectangle(cornerRadius: 4)
                                            .fill(item.accent)
                                            .frame(width: 58, height: 9)
                                    }
                                }
                                .frame(height: 48)
                                .clipShape(RoundedRectangle(cornerRadius: 8))

                                Text((isAct ? "✓ " : "") + item.name)
                                    .font(.caption2.bold())
                                    .foregroundStyle(isAct ? item.accent : item.textColor)
                                    .lineLimit(1)
                                Text(item.tagline)
                                    .font(.system(size: 9))
                                    .foregroundStyle(item.hintColor)
                                    .lineLimit(1)
                            }
                            .padding(7)
                            .background(item.cardBg)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(isAct ? item.accent : item.keyBorder, lineWidth: isAct ? 2 : 1))
                        }
                    }
                }
            }
            .frame(height: 158)

            Button {
                mode = .qwerty
            } label: {
                Text("✓ Selesai • Kembali ke Keyboard")
                    .font(.caption.bold())
                    .frame(maxWidth: .infinity)
                    .frame(height: 32)
                    .background(theme.accent)
                    .foregroundStyle(.white)
                    .clipShape(RoundedRectangle(cornerRadius: 10))
            }
        }
    }

    // MARK: - Clipboard Panel
    private var clipboardView: some View {
        VStack(spacing: 6) {
            HStack {
                Text("📋 Papan Klip & Tempel Cepat")
                    .font(.caption.bold())
                    .foregroundStyle(theme.textColor)
                Spacer()
                Button("Hapus Semua") {
                    cfg.clipHistory = []
                }
                .font(.caption2.bold())
                .foregroundStyle(theme.accent)
            }
            ScrollView {
                VStack(spacing: 5) {
                    if cfg.clipHistory.isEmpty {
                        Text("Belum ada teks tersalin.")
                            .font(.caption)
                            .foregroundStyle(theme.hintColor)
                            .padding(.vertical, 24)
                    } else {
                        ForEach(cfg.clipHistory, id: \.self) { clip in
                            HStack {
                                Text(clip)
                                    .font(.caption)
                                    .foregroundStyle(theme.textColor)
                                    .lineLimit(1)
                                Spacer()
                                Button("Tempel") {
                                    triggerKeyFeedback()
                                    handleChar(clip + " ")
                                    mode = .qwerty
                                }
                                .font(.caption2.bold())
                                .padding(.horizontal, 10)
                                .frame(height: 24)
                                .background(theme.accent)
                                .foregroundStyle(.white)
                                .clipShape(RoundedRectangle(cornerRadius: 7))
                            }
                            .padding(7)
                            .background(theme.cardBg)
                            .clipShape(RoundedRectangle(cornerRadius: 9))
                            .overlay(RoundedRectangle(cornerRadius: 9).stroke(theme.keyBorder, lineWidth: 1))
                        }
                    }
                }
            }
            .frame(height: 145)

            Button("✓ Kembali ke Keyboard") { mode = .qwerty }
                .font(.caption.bold())
                .frame(maxWidth: .infinity)
                .frame(height: 32)
                .background(theme.accent)
                .foregroundStyle(.white)
                .clipShape(RoundedRectangle(cornerRadius: 10))
        }
    }

    // MARK: - Input & Feedback Helpers
    private func keyFont() -> Font {
        let design: Font.Design = cfg.fontStyle == "serif" ? .serif : (cfg.fontStyle == "mono" ? .monospaced : .default)
        return .system(size: 19, weight: .regular, design: design)
    }

    private func triggerKeyFeedback() {
        if cfg.hapticEnabled {
            let gen = UIImpactFeedbackGenerator(style: .light)
            gen.impactOccurred()
        }
        if cfg.soundEnabled && cfg.soundVolumePct > 0 {
            NexKeySoundPlayer.shared.play(effect: cfg.soundEffect, volumePct: cfg.soundVolumePct)
        }
    }

    private func showBubbleTemporarily(label: String, frame: CGRect) {
        guard cfg.keyPreviewPopup, label.count <= 3 else { return }
        previewBubbleText = label
        previewBubbleX = frame.midX
        previewBubbleY = frame.minY - 10
        Task {
            try? await Task.sleep(nanoseconds: 110_000_000)
            await MainActor.run {
                if !isGliding && previewBubbleText == label {
                    previewBubbleText = nil
                }
            }
        }
    }

    private func showToast(_ msg: String) {
        toastMessage = msg
        Task {
            try? await Task.sleep(nanoseconds: 1_800_000_000)
            await MainActor.run { if toastMessage == msg { toastMessage = nil } }
        }
    }

    private func handleSpaceTap() {
        let now = Date()
        if cfg.autoSpacePeriod && !isTranslateOpen && now.timeIntervalSince(lastSpaceTime) < 0.35 {
            let before = getContextBeforeCursor()
            if before.hasSuffix(" ") && !before.trimmingCharacters(in: .whitespaces).isEmpty {
                onDeleteBackward()
                onInsertText(". ")
                lastSpaceTime = .distantPast
                return
            }
        }
        lastSpaceTime = now
        if cfg.autoExpandEnabled && !isTranslateOpen {
            let before = getContextBeforeCursor()
            let token = String(before.split(whereSeparator: { $0 == " " || $0 == "\n" }).last ?? "").lowercased()
            let shortcuts = ["otw": "On the way!", "gws": "Get well soon!", "tysm": "Thank you so much!", "/alamat": "Jl. Merdeka No. 10, Jakarta"]
            if let expanded = shortcuts[token] {
                onDeleteCharacters(token.count)
                onInsertText(expanded + " ")
                return
            }
        }
        handleChar(" ")
    }

    private func handleChar(_ text: String) {
        if isTranslateOpen {
            translateInput.append(text)
            scheduleTranslate()
        } else {
            onInsertText(text)
        }
    }

    private func handleBackspace() {
        if isTranslateOpen {
            if !translateInput.isEmpty {
                translateInput.removeLast()
                scheduleTranslate()
            }
        } else {
            onDeleteBackward()
        }
    }

    private func scheduleTranslate() {
        debounceTask?.cancel()
        let query = translateInput
        debounceTask = Task {
            try? await Task.sleep(nanoseconds: 250_000_000)
            guard !Task.isCancelled else { return }
            let result = await translator.translate(
                text: query,
                sourceLang: cfg.sourceLang,
                targetLang: cfg.targetLang,
                gender: gender,
                stage: stage,
                mood: mood
            )
            await MainActor.run { translatedPreview = result }
        }
    }

    private func commitTranslated() {
        let finalText = translatedPreview.isEmpty ? translateInput : translatedPreview
        guard !finalText.isEmpty else { return }
        onInsertText(finalText)
        if !cfg.incognitoMode {
            cfg.trHistory = ["\(translateInput) → \(finalText)"] + Array(cfg.trHistory.prefix(19))
        }
        translateInput = ""
        translatedPreview = ""
    }
}

// MARK: - HD Theme Backdrop & Per-Pill Theme Artwork Views
struct ThemeBackdropView: View {
    let theme: NexTheme

    var body: some View {
        ZStack {
            LinearGradient(colors: [theme.bgColor, theme.bgEndColor], startPoint: .topLeading, endPoint: .bottomTrailing)
            RadialGradient(colors: [theme.glow1, .clear], center: UnitPoint(x: 0.2, y: 0.25), startRadius: 4, endRadius: 210)
            RadialGradient(colors: [theme.glow2, .clear], center: UnitPoint(x: 0.85, y: 0.80), startRadius: 4, endRadius: 200)

            Canvas { ctx, size in
                let w = size.width
                let h = size.height
                switch theme.pattern {
                case "dark_glow":
                    let orbs: [(CGFloat, CGFloat, Color)] = [
                        (0.16, 0.24, Color(hex: 0x38BDF8, alpha: 0.28)),
                        (0.50, 0.52, Color(hex: 0x818CF8, alpha: 0.24)),
                        (0.84, 0.30, Color(hex: 0x22D3EE, alpha: 0.28)),
                        (0.74, 0.80, Color(hex: 0x3B82F6, alpha: 0.24))
                    ]
                    for (xr, yr, col) in orbs {
                        let r = h * 0.28
                        let rect = CGRect(x: w * xr - r, y: h * yr - r, width: r * 2, height: r * 2)
                        ctx.fill(Path(ellipseIn: rect), with: .radialGradient(Gradient(colors: [col, .clear]), center: CGPoint(x: w * xr, y: h * yr), startRadius: 1, endRadius: r))
                        ctx.fill(Path(ellipseIn: CGRect(x: w * xr - 2, y: h * yr - 2, width: 4, height: 4)), with: .color(.white.opacity(0.65)))
                    }
                case "astronot", "interstellar":
                    for i in 0..<22 {
                        let px = CGFloat((i * 73 + 19) % 97) / 100.0 * w
                        let py = CGFloat((i * 41 + 11) % 89) / 100.0 * h
                        let r = CGFloat(1.2 + Double(i % 3) * 0.7)
                        ctx.fill(Path(ellipseIn: CGRect(x: px, y: py, width: r * 2, height: r * 2)), with: .color(.white.opacity(0.6)))
                    }
                case "rose", "sakura":
                    ctx.fill(Path(ellipseIn: CGRect(x: w * 0.08, y: h * 0.14, width: 42, height: 42)), with: .color(theme.accent.opacity(0.22)))
                    ctx.fill(Path(ellipseIn: CGRect(x: w * 0.82, y: h * 0.68, width: 52, height: 52)), with: .color(theme.accent.opacity(0.18)))
                case "white_blue", "crystal":
                    var p = Path()
                    p.move(to: CGPoint(x: 0, y: h * 0.84))
                    p.addCurve(to: CGPoint(x: w, y: h * 0.70), control1: CGPoint(x: w * 0.35, y: h * 0.66), control2: CGPoint(x: w * 0.65, y: h * 0.94))
                    ctx.stroke(p, with: .color(theme.accent.opacity(0.18)), lineWidth: 2)
                default:
                    break
                }
            }
        }
    }
}

struct KeyPillBackgroundView: View {
    let theme: NexTheme
    let keyIndex: Int
    let radius: CGFloat
    let isSpecial: Bool
    let isPressed: Bool

    var body: some View {
        let base = isPressed ? theme.keyPressed : (isSpecial ? theme.specialBg : theme.keyBg)
        ZStack {
            RoundedRectangle(cornerRadius: radius)
                .fill(base)

            Canvas { ctx, size in
                let w = size.width
                let h = size.height
                let v = keyIndex % 4
                switch theme.pattern {
                case "dark_glow":
                    let cols = [Color(hex: 0x38BDF8), Color(hex: 0x818CF8), Color(hex: 0x22D3EE), Color(hex: 0x60A5FA)]
                    let cx = w * CGFloat(0.24 + Double(v) * 0.18)
                    let cy = h * CGFloat(v % 2 == 0 ? 0.25 : 0.75)
                    let grad = Gradient(colors: [cols[v].opacity(isPressed ? 0.50 : 0.28), .clear])
                    ctx.fill(Path(CGRect(origin: .zero, size: size)), with: .radialGradient(grad, center: CGPoint(x: cx, y: cy), startRadius: 1, endRadius: h * 0.68))
                    ctx.stroke(Path { p in p.move(to: CGPoint(x: w * 0.18, y: 1.5)); p.addLine(to: CGPoint(x: w * 0.82, y: 1.5)) }, with: .color(Color(hex: 0xBAE6FD, alpha: 0.45)), lineWidth: 1.2)
                case "white_blue", "crystal":
                    let cx = v % 2 == 0 ? w * 0.84 : w * 0.16
                    ctx.fill(Path(ellipseIn: CGRect(x: cx - 5, y: h * 0.70, width: 10, height: 10)), with: .color(theme.accent.opacity(0.12)))
                    ctx.stroke(Path { p in p.move(to: CGPoint(x: w * 0.16, y: 1.5)); p.addLine(to: CGPoint(x: w * 0.84, y: 1.5)) }, with: .color(.white.opacity(0.85)), lineWidth: 1.5)
                case "astronot", "interstellar":
                    let sx = w * CGFloat(0.22 + Double(v) * 0.18)
                    ctx.fill(Path(ellipseIn: CGRect(x: sx, y: h * 0.22, width: 2.8, height: 2.8)), with: .color(theme.hintColor.opacity(0.65)))
                    if v == 1 || v == 3 {
                        ctx.stroke(Path(ellipseIn: CGRect(x: w * 0.72, y: h * 0.15, width: 8, height: 8)), with: .color(theme.accent.opacity(0.45)), lineWidth: 1)
                    }
                case "rose", "sakura":
                    let px = v % 2 == 0 ? w * 0.78 : w * 0.15
                    let py = v < 2 ? h * 0.18 : h * 0.72
                    ctx.fill(Path(ellipseIn: CGRect(x: px - 5, y: py - 5, width: 10, height: 10)), with: .color(theme.accent.opacity(0.26)))
                case "cyber":
                    ctx.stroke(Path { p in
                        if v % 2 == 0 { p.move(to: CGPoint(x: 4, y: 12)); p.addLine(to: CGPoint(x: 4, y: 4)); p.addLine(to: CGPoint(x: w * 0.34, y: 4)) }
                        else { p.move(to: CGPoint(x: w - 4, y: h - 12)); p.addLine(to: CGPoint(x: w - 4, y: h - 4)); p.addLine(to: CGPoint(x: w * 0.66, y: h - 4)) }
                    }, with: .color(theme.accent.opacity(0.48)), lineWidth: 1.2)
                case "luxury", "lotus":
                    ctx.stroke(Path { p in p.move(to: CGPoint(x: w * CGFloat(0.1 + Double(v) * 0.12), y: 0)); p.addLine(to: CGPoint(x: w * CGFloat(0.4 + Double(v) * 0.12), y: h)) }, with: .color(theme.accent.opacity(0.32)), lineWidth: 1.2)
                case "aurora":
                    let grad = Gradient(colors: [Color(hex: 0x34D399, alpha: 0.20), Color(hex: 0x38BDF8, alpha: 0.14)])
                    ctx.fill(Path(CGRect(origin: .zero, size: size)), with: .linearGradient(grad, startPoint: .zero, endPoint: CGPoint(x: w, y: h)))
                default:
                    ctx.stroke(Path { p in p.move(to: CGPoint(x: w * 0.18, y: 1.5)); p.addLine(to: CGPoint(x: w * 0.82, y: 1.5)) }, with: .color(theme.accent.opacity(isPressed ? 0.85 : 0.40)), lineWidth: 1.2)
                }
            }
            .clipShape(RoundedRectangle(cornerRadius: radius))

            RoundedRectangle(cornerRadius: radius)
                .stroke(isPressed ? theme.accent : theme.keyBorder, lineWidth: 1)
        }
    }
}
