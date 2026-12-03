# NEX Keyboard

Aplikasi **Custom Keyboard + Instant Translate** lintas platform (Android & iOS) yang terpisah dari aplikasi utama **NEX Attendance**, namun dirancang untuk terhubung ke ekosistem backend NEX (Firebase / Supabase Cloud Functions).

## Struktur Folder

```text
nex-keyboard/
├── README.md                  # Panduan utama & struktur project
├── docs/
│   ├── ARCHITECTURE.md        # Arsitektur Native IME Android & iOS + Backend
│   └── TRANSLATE_API_CONTRACT.md  # Kontrak API Translate (siap sambung ke functions/)
├── shared/
│   └── config/
│       ├── languages.json     # Daftar bahasa yang didukung (sinkron Android, iOS, Preview)
│       └── keyboard-theme.json # Token warna Light & Dark Mode
├── preview/
│   └── index.html             # Interactive UI Preview (bisa langsung dibuka di browser)
├── android/                   # Project Native Android (Kotlin + InputMethodService)
└── ios/                       # Source Native iOS Keyboard Extension (Swift + SwiftUI)
```

## Cara Melihat Tampilan Keyboard Sekarang

1. **Preview Interaktif (Langsung di Browser)**
   Buka file `preview/index.html` di browser untuk mencoba tampilan keyboard (Mode Android & iOS, Light/Dark Mode, QWERTY, `?123`, Emoji, dan fitur **Translate Bar**).

2. **Build Android Native**
   - Buka folder `nex-keyboard/android` di **Android Studio**.
   - Sinkronkan Gradle dan jalankan di HP Android / Emulator.
   - Di halaman utama aplikasi **NEX Keyboard**, tekan **Aktifkan NEX Keyboard** lalu **Pilih NEX Keyboard**.

3. **Build iOS Native (Memerlukan macOS + Xcode)**
   - Ikuti panduan lengkap di `ios/README_IOS.md` untuk membuat project Xcode dengan target `Keyboard Extension` dan menyalin file Swift dari folder `ios/`.

## Integrasi Backend Translate

Secara default, client menggunakan *mock/local demo translator* saat belum dihubungkan ke server agar tampilan & alur UI langsung bisa diuji. Untuk produksi, hubungkan ke endpoint NEX Cloud Functions sesuai spesifikasi di `docs/TRANSLATE_API_CONTRACT.md`.
