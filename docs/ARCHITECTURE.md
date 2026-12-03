# Arsitektur NEX Keyboard

## 1. Kenapa Dipisah dari NEX Attendance?

- **Stabilitas**: Project `NEX Attendance` (React + Vite + Capacitor + Electron) tetap bersih dan tidak terganggu konfigurasi native IME.
- **Performa & Limit Memori**: Sistem operasi (khususnya iOS Keyboard Extension) membatasi penggunaan RAM sekitar 30–70 MB. Menggunakan Native UI (Kotlin di Android, SwiftUI/UIKit di iOS) memastikan keyboard muncul instan (<100ms) tanpa beban WebView.
- **Shared Backend**: Kedua aplikasi tetap dapat berbagi Firebase Auth, Firestore/Supabase, serta Cloud Functions (`functions/`) untuk API Translate dan kontrol kuota.

## 2. Alur Kerja Fitur Translate

```text
[App Target: WhatsApp / Chat / Browser]
            ▲
            │ commitText(translatedText)
            │
┌───────────┴────────────────────────────────┐
│          NEX Keyboard (Native IME)         │
│  ┌──────────────────────────────────────┐  │
│  │  Translate Bar (ID ⇄ EN | Tone)      │  │
│  │  [Input Teks] ──► [Preview Hasil]    │  │
│  └───────────────┬──────────────────────┘  │
│                  │ HTTPS POST (debounced)  │
└──────────────────┼─────────────────────────┘
                   ▼
     [NEX Backend / Cloud Functions]
       ├── Verifikasi Token / Kuota User
       └── Forward ke Google Translate / Gemini / DeepL
```

## 3. Catatan Khusus Tiap Platform

### Android (`android/`)
- Menggunakan `InputMethodService` (`NexKeyboardService.kt`).
- Dideklarasikan di `AndroidManifest.xml` dengan `BIND_INPUT_METHOD` dan `res/xml/method.xml`.
- Membutuhkan izin `android.permission.INTERNET` untuk panggilan API translate online.

### iOS (`ios/`)
- Terdiri dari 2 target dalam 1 Xcode project:
  1. **Container App (`NexKeyboardApp`)**: Halaman onboarding, pengaturan bahasa/tema, login NEX.
  2. **Keyboard Extension (`NexKeyboardExtension`)**: Subclass `UIInputViewController` yang me-render `KeyboardView` (SwiftUI).
- Wajib mengaktifkan **`RequestsOpenAccess = YES`** di `Info.plist` dan user harus menyalakan **Allow Full Access** di Settings iOS agar extension bisa mengakses jaringan internet.
- Komunikasi pengaturan antara Container App dan Keyboard Extension menggunakan **App Groups** (`UserDefaults(suiteName: "group.com.nexmedia.keyboard")`).

## 4. Privasi & Keamanan

- Teks hanya dikirim ke server saat **Mode Translate** aktif dan user mengetik di kolom Translate Bar (atau menekan tombol Translate).
- Saat mengetik normal (non-translate) atau pada field password (`TYPE_TEXT_VARIATION_PASSWORD` / `isSecureTextEntry`), tidak ada data ketikan yang disimpan maupun dikirim ke server.
