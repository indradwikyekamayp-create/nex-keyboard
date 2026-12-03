# Panduan Build NEX Keyboard untuk iOS (Xcode)

Karena aplikasi iOS hanya dapat dikompilasi di macOS menggunakan Xcode, folder ini menyediakan seluruh source code **Swift + SwiftUI** yang siap dimasukkan ke Xcode.

## Langkah Setup di Xcode (macOS)

1. Buka **Xcode** → **File → New → Project → iOS App**.
   - Product Name: `NexKeyboard`
   - Organization Identifier: `com.nexmedia`
   - Interface: `SwiftUI`, Language: `Swift`
2. Tambahkan Target **Custom Keyboard Extension**:
   - **File → New → Target → Custom Keyboard Extension**
   - Product Name: `NexKeyboardExtension`
3. Salin file dari folder ini:
   - `NexKeyboardApp/ContentView.swift` → ke target `NexKeyboard`
   - Semua file di `NexKeyboardExtension/` → ke target `NexKeyboardExtension`
4. Di target `NexKeyboardExtension` → `Info.plist`:
   - Pastikan `NSExtension → NSExtensionAttributes → RequestsOpenAccess` bernilai **`YES`** (wajib agar fitur Translate online bisa mengakses internet saat user mengaktifkan *Allow Full Access*).
5. (Opsional untuk sinkronisasi akun/pengaturan) Aktifkan **App Groups** (`group.com.nexmedia.keyboard`) di kedua target.
6. Run di iPhone / iOS Simulator → buka **Settings → General → Keyboard → Keyboards → Add New Keyboard → NEX Keyboard** → aktifkan **Allow Full Access**.
