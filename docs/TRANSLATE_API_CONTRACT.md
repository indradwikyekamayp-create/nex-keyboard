# Kontrak API Translate (NEX Backend)

Endpoint ini nantinya dipasang di Firebase Cloud Functions (`functions/`) milik NEX agar API Key (Google Cloud Translation / Gemini / DeepL) tetap aman di server dan tidak tertanam di aplikasi mobile. Mendukung gaya bahasa **NEX Translator** (bahasa slang + penyesuaian gender Cowo/Cewe, relasi, dan mood).

## Endpoint

`POST https://asia-southeast2-<PROJECT_ID>.cloudfunctions.net/keyboardTranslate`

### Deploy di Firebase Functions

```bash
# Opsional: set GEMINI_API_KEY untuk terjemahan AI kontekstual penuh
firebase functions:secrets:set GEMINI_API_KEY
firebase deploy --only functions:keyboardTranslate
```

### Headers

```http
Content-Type: application/json
Authorization: Bearer <NEX_USER_TOKEN>
```

### Request Body

```json
{
  "text": "Halo, kamu lagi ngapain sekarang? Aku kangen banget",
  "sourceLang": "id",
  "targetLang": "en",
  "style": "slang",
  "gender": "male",
  "stage": "pdkt",
  "mood": "romantic"
}
```

| Field | Tipe | Keterangan |
| :--- | :--- | :--- |
| `text` | `string` | Teks yang ingin diterjemahkan (maks 500 karakter per request) |
| `sourceLang` | `string` | Kode bahasa ISO (`"auto"`, `"id"`, `"en"`, `"ja"`, `"ko"`, `"zh"`, `"ar"`, dll) |
| `targetLang` | `string` | Kode bahasa tujuan (`"en"`, `"id"`, `"ja"`, dll) |
| `style` | `string` | Gaya terjemahan: `"slang"` (default NEX Translator) atau `"standard"` |
| `gender` | `string` | Sudut pandang pengirim: `"male"` (Cowo) atau `"female"` (Cewe) |
| `stage` | `string` | Kedekatan relasi: `"kenalan"` (default), `"pdkt"`, atau `"gebetan"` |
| `mood` | `string` | Nada bicara: `"chill"` (Santai), `"romantic"` (Romantis), `"playful"` (Goda), `"kangen"`, `"sedih"`, `"kesal"` |

### Response Body (`200 OK`)

```json
{
  "ok": true,
  "detectedLang": "id",
  "targetLang": "en",
  "translatedText": "heyy gorgeous, wyd rn? i misss u sm",
  "provider": "nex-slang-engine",
  "latencyMs": 280
}
```

### Error Response (`4xx` / `5xx`)

```json
{
  "ok": false,
  "error": "QUOTA_EXCEEDED",
  "message": "Kuota translate harian sudah habis."
}
```
