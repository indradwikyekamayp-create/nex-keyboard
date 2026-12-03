# Panduan Build File `.ipa` Gratis & Upload App Store (iPhone)

Folder `nex-keyboard` ini sudah dipisah menjadi repository mandiri agar terpisah dari project lain.

> **Fakta Penting Apple:**
> - **File `.ipa` gratis (Rp 0):** **BISA** dibuat gratis lewat GitHub Actions (`macos-15`) pada repository **Public**, lalu di-install ke iPhone Anda secara gratis memakai **Sideloadly / AltStore / SideStore** dengan Apple ID biasa (*gratis, perlu refresh tiap 7 hari*).
> - **Masuk Apple App Store resmi / TestFlight:** **Tidak gratis** — Apple mewajibkan akun **Apple Developer Program berbayar (\$99/tahun)**.

---

## Cara Gratis Rp 0 — Dapat File `.ipa` Langsung via GitHub Actions

1. Buat **1 repository baru (Public)** di GitHub Anda, misalnya `nex-keyboard`.
   *(File `.gitignore` sudah menyembunyikan file sensitif seperti `*.keystore` agar tidak ikut ter-upload).*
2. Push isi folder `nex-keyboard` ini ke repository baru tersebut:
   ```bash
   cd "e:\File Indra\App\NEX\nex-keyboard"
   git remote add origin https://github.com/USERNAME_ANDA/nex-keyboard.git
   git push -u origin main
   ```
3. Buka tab **Actions** di GitHub → workflow **`Build Nex Keyboard iOS (.ipa Gratis)`** akan otomatis berjalan di mesin cloud macOS (gratis untuk repo Public).
4. Setelah selesai (centang hijau), buka run tersebut lalu download artifact **`NexKeyboard-iOS-unsigned-ipa`** (berisi **`NexKeyboard-iOS-unsigned.ipa`**).
5. Install ke iPhone Anda secara gratis lewat PC/Laptop Windows menggunakan **Sideloadly** atau **AltStore** dengan Apple ID biasa.
6. Di iPhone, buka **Settings → General → Keyboard → Keyboards → Add New Keyboard → Nex Keyboard** dan aktifkan **Allow Full Access**.

---

## Cara Resmi Masuk App Store (Jika Memakai Akun Apple Developer Berbayar)

### Opsi A — Via GitHub Actions Cloud macOS
Tambahkan secrets di **Settings → Secrets and variables → Actions**:
- `APPLE_TEAM_ID`
- `APP_STORE_CONNECT_KEY_ID`
- `APP_STORE_CONNECT_ISSUER_ID`
- `APP_STORE_CONNECT_API_KEY_B64` (file `.p8` di-encode Base64)

Lalu jalankan workflow **`Build Nex Keyboard iOS (.ipa Gratis)`** dengan opsi `upload_to_appstore = true`.

### Opsi B — Via Mac / MacBook Lokal (Xcode)
```bash
brew install xcodegen
cd nex-keyboard/ios
xcodegen generate
open NexKeyboard.xcodeproj
```
Pilih Team Apple Developer di kedua target (`NexKeyboardApp` & `NexKeyboardExtension`) → **Product → Archive → Distribute App → App Store Connect**.
