import SwiftUI

struct ContentView: View {
    @Binding var requestedSection: String?
    @ObservedObject private var cfg = NexConfigStore.shared
    @State private var testText: String = ""
    @State private var newDictWord: String = ""
    @State private var showPrivacySheet: Bool = false

    private let menus: [(id: String, icon: String, title: String, subtitle: String)] = [
        ("general", "gearshape.2.fill", "Umum", "Ukuran tombol, jarak, bar alat & animasi"),
        ("theme", "paintpalette.fill", "Tampilan & Tema", "12 Tema HD (Dark Glow, White Blue Clean, AMOLED, Astronot, Bunga)"),
        ("typing", "keyboard.fill", "Pengetikan", "Ketik Usap / Coret-Coret, Bubble Huruf, Prediksi Kata"),
        ("translate", "character.book.closed.fill", "Translate", "Bahasa, Gender, Mood, Relasi & Riwayat"),
        ("emoji", "face.smiling.fill", "Emoji, GIF & Stiker", "Panel Emoji modern, GIF & Kaomoji"),
        ("sound", "speaker.wave.2.fill", "Suara & Getaran", "4 efek suara nyata (Klik Lembut, Mekanik, Mesin Tik, Pop Halus)"),
        ("privacy", "lock.shield.fill", "Privasi & Keamanan", "Mode Privat, Kebijakan Privasi & Izin"),
        ("smart", "bolt.fill", "Pintasan & Fitur Cerdas", "Clipboard & Auto Expand"),
        ("about", "info.circle.fill", "Tentang & Hak Cipta", "Nex Keyboard v1.0.0 • © 2026 Indra Dwiky")
    ]

    var body: some View {
        NavigationStack {
            List {
                Section {
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            VStack(alignment: .leading, spacing: 3) {
                                Text("NEX Keyboard")
                                    .font(.title2.bold())
                                Text("Tema: \(NexThemeCatalog.resolve(cfg.themeId).name)")
                                    .font(.caption.weight(.semibold))
                                    .foregroundStyle(.blue)
                            }
                            Spacer()
                            Button("Reset") { cfg.resetAll() }
                                .font(.caption.bold())
                                .buttonStyle(.bordered)
                        }

                        VStack(alignment: .leading, spacing: 6) {
                            Label("1. Buka Pengaturan iPhone → Umum → Papan Ketik", systemImage: "1.circle.fill")
                            Label("2. Pilih Papan Ketik → Tambah Nex Keyboard", systemImage: "2.circle.fill")
                            Label("3. Aktifkan Izinkan Akses Penuh (untuk Translate)", systemImage: "3.circle.fill")
                        }
                        .font(.caption)

                        Button {
                            if let url = URL(string: UIApplication.openSettingsURLString) {
                                UIApplication.shared.open(url)
                            }
                        } label: {
                            Text("Buka Pengaturan iPhone")
                                .fontWeight(.semibold)
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.borderedProminent)
                    }
                    .padding(.vertical, 4)
                }

                Section("Pengaturan Keyboard") {
                    ForEach(menus, id: \.id) { m in
                        NavigationLink {
                            sectionDetailView(m.id, title: m.title)
                        } label: {
                            HStack(spacing: 12) {
                                Image(systemName: m.icon)
                                    .foregroundStyle(.blue)
                                    .frame(width: 26)
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(m.title).font(.subheadline.bold())
                                    Text(m.subtitle).font(.caption).foregroundStyle(.secondary)
                                }
                            }
                        }
                    }
                }

                Section("Area Uji Coba Keyboard") {
                    TextEditor(text: $testText)
                        .frame(height: 110)
                }
            }
            .navigationTitle("NEX Keyboard")
            .sheet(isPresented: $showPrivacySheet) {
                PrivacyLegalView()
            }
        }
    }

    @ViewBuilder
    private func sectionDetailView(_ id: String, title: String) -> some View {
        Form {
            switch id {
            case "general":
                Toggle("Tampilkan Toolbar Atas", isOn: $cfg.showToolbar)
                VStack(alignment: .leading) {
                    Text("Tinggi Tombol: \(Int(cfg.keyHeightDp)) pt")
                    Slider(value: $cfg.keyHeightDp, in: 38...58, step: 1)
                }
                VStack(alignment: .leading) {
                    Text("Jarak Antar Tombol: \(Int(cfg.keySpacingDp)) pt")
                    Slider(value: $cfg.keySpacingDp, in: 2...8, step: 1)
                }
                Toggle("Animasi Halus", isOn: $cfg.animationsEnabled)
            case "theme":
                Picker("Tema Keyboard", selection: $cfg.themeId) {
                    ForEach(NexThemeCatalog.all) { t in
                        Text("\(t.name) — \(t.tagline)").tag(t.id)
                    }
                }
                Picker("Bentuk Tombol", selection: $cfg.keyShape) {
                    Text("Rata").tag("flat")
                    Text("Rounded").tag("rounded")
                    Text("Pill").tag("pill")
                    Text("Bubble").tag("bubble")
                }
                Picker("Gaya Huruf", selection: $cfg.fontStyle) {
                    Text("NEX Sans").tag("sans")
                    Text("Serif").tag("serif")
                    Text("Monospace").tag("mono")
                }
            case "typing":
                Toggle("Ketik Usap / Coret-Coret", isOn: $cfg.glideTyping)
                Toggle("Bubble Huruf Saat Ketik", isOn: $cfg.keyPreviewPopup)
                Toggle("Prediksi Kata (Next Word)", isOn: $cfg.wordPrediction)
                Toggle("Spasi Otomatis (Titik Cepat)", isOn: $cfg.autoSpacePeriod)
                HStack {
                    TextField("Tambah kata kamus pribadi", text: $newDictWord)
                    Button("Tambah") {
                        let clean = newDictWord.trimmingCharacters(in: .whitespacesAndNewlines)
                        if !clean.isEmpty {
                            cfg.personalDict.insert(clean, at: 0)
                            newDictWord = ""
                        }
                    }
                }
            case "translate":
                Toggle("Aktifkan Fitur Translate", isOn: $cfg.translateEnabled)
                Picker("Bahasa Sumber Default", selection: $cfg.sourceLang) {
                    ForEach(NexSupportedLanguages.all) { Text($0.name).tag($0.code) }
                }
                Picker("Bahasa Tujuan Default", selection: $cfg.targetLang) {
                    ForEach(NexSupportedLanguages.targets) { Text($0.name).tag($0.code) }
                }
                Picker("Gender Default", selection: $cfg.genderRaw) {
                    ForEach(ChatGender.allCases, id: \.rawValue) { Text($0.label).tag($0.rawValue) }
                }
                Picker("Mood Default", selection: $cfg.moodRaw) {
                    ForEach(TranslateMood.allCases, id: \.rawValue) { Text($0.label).tag($0.rawValue) }
                }
                Picker("Relasi Default", selection: $cfg.stageRaw) {
                    ForEach(RelationStage.allCases, id: \.rawValue) { Text($0.label).tag($0.rawValue) }
                }
            case "emoji":
                Toggle("Tampilkan Tombol GIF", isOn: $cfg.showGif)
            case "sound":
                Toggle("Suara Tombol", isOn: $cfg.soundEnabled)
                    .onChange(of: cfg.soundEnabled) { enabled in
                        if enabled { NexKeySoundPlayer.shared.play(effect: cfg.soundEffect, volumePct: cfg.soundVolumePct) }
                    }
                Picker("Pilih Efek Suara", selection: $cfg.soundEffect) {
                    Text("Klik Lembut").tag("soft")
                    Text("Mekanik").tag("click")
                    Text("Mesin Tik").tag("type")
                    Text("Pop Halus").tag("bubble")
                }
                .onChange(of: cfg.soundEffect) { fx in
                    NexKeySoundPlayer.shared.play(effect: fx, volumePct: max(45, cfg.soundVolumePct))
                }
                VStack(alignment: .leading) {
                    Text("Volume Suara: \(Int(cfg.soundVolumePct))%")
                    Slider(value: $cfg.soundVolumePct, in: 0...100, step: 5)
                }
                Toggle("Getaran (Haptic Feedback)", isOn: $cfg.hapticEnabled)
            case "privacy":
                Toggle("Mode Privat (Incognito)", isOn: $cfg.incognitoMode)
                Button("Hapus Riwayat & Clipboard", role: .destructive) {
                    cfg.trHistory = []
                    cfg.clipHistory = []
                    cfg.recentEmojis = []
                }
                Button("Baca Kebijakan Privasi & Hak Cipta") {
                    showPrivacySheet = true
                }
            case "smart":
                Toggle("Clipboard Pintar", isOn: $cfg.clipboardEnabled)
                Toggle("Auto Expand (otw → On the way!)", isOn: $cfg.autoExpandEnabled)
            default:
                VStack(alignment: .leading, spacing: 8) {
                    Text("Nex Keyboard v1.0.0").font(.headline)
                    Text("Pengembang & Pemegang Hak Cipta: Indra Dwiky").font(.subheadline)
                    Text("Email Resmi: indrabinaries@gmail.com").font(.subheadline)
                    Text("© 2026 Indra Dwiky. Seluruh Hak Dilindungi.").font(.caption).foregroundStyle(.secondary)
                    Button("Lihat Pemberitahuan Hak Cipta & Kebijakan Privasi") {
                        showPrivacySheet = true
                    }
                    .padding(.top, 6)
                }
            }
        }
        .navigationTitle(title)
    }
}

struct PrivacyLegalView: View {
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text("NEX KEYBOARD — HAK CIPTA & KEBIJAKAN PRIVASI")
                        .font(.headline)
                    Text("Pengembang & Pemegang Hak Cipta: Indra Dwiky\nEmail Resmi: indrabinaries@gmail.com\nTanggal Berlaku: 3 Desember 2026")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                    Divider()
                    Text("Hak Cipta\n© 2026 Indra Dwiky. Seluruh Hak Dilindungi. Nama aplikasi, logo, antarmuka, tata letak, tema, serta kode program Nex Keyboard merupakan hak kekayaan intelektual Indra Dwiky.")
                        .font(.subheadline)
                    Text("Privasi & Pemrosesan Data\nNex Keyboard tidak mewajibkan pembuatan akun. Pengaturan tata letak, tema, kamus pribadi, dan riwayat lokal disimpan langsung di perangkat (App Group). Fitur penerjemahan hanya mengirim teks yang diminta pengguna untuk diterjemahkan. Kolom kata sandi tidak diproses untuk terjemahan atau analisis.")
                        .font(.subheadline)
                }
                .padding(20)
            }
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Tutup") { dismiss() }
                }
            }
        }
    }
}
