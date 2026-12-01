# Siberka

Aplikasi Android **native** (Kotlin + Jetpack Compose) untuk belajar aman memakai HP:
simulasi modus penipuan, skor ketangguhan, dan alat perlindungan. Desain dari Figma
"Siberka App - High Fidelity".

> Versi web/Capacitor lama ada di branch [`web`](../../tree/web).

## Unduh APK
Lihat tab **Releases** → `Siberka.apk`. APK dibangun otomatis oleh GitHub Actions
setiap push ke `main` (unit test dijalankan dulu).

## Fitur
| Menu | Isi |
|---|---|
| Onboarding | Splash, 4 pertanyaan profil (disimpan), "Profil Anda Sudah Siap" |
| **Siaga** | 4 simulasi: Telepon Bank Palsu, Telepon Suara AI, APK Undangan Pernikahan, Paket COD Misterius (+ halaman hasil berhasil/gagal) |
| **Berdaya** | Skor Ketangguhan dari jawaban profil + hasil simulasi, kalender aktivitas, pencapaian bulan ini |
| **Kawal** | Cek Link Mencurigakan, Pemindaian APK, Asisten AI (offline), SOS Darurat (buka dialer 110 / relawan) |

## Teknologi
- Kotlin 2.1, Jetpack Compose (Material 3), Navigation Compose
- MVVM: `ViewModel` + `StateFlow`, DI manual (`AppContainer`)
- Room (riwayat simulasi) + DataStore (profil)
- Coil 3 + SVG untuk aset Figma (`app/src/main/assets/img`)
- minSdk 24 (Android 7.0), targetSdk 35
- Tanpa izin berbahaya: SOS memakai `ACTION_DIAL`, semua data di perangkat

## Struktur
```
app/src/main/java/id/ac/ugm/siberka/
  domain/   LinkAnalyzer, ApkAnalyzer, AiResponder, ScoreCalculator (logika murni, diuji)
  data/     Room DB, DataStore, Repository
  ui/       onboarding/, main/ (Siaga, Berdaya, Kawal), kawal/ (fitur), sim/ (4 skenario), components/
```

## Build lokal
```bash
./gradlew testDebugUnitTest   # unit test
./gradlew assembleDebug       # APK debug -> app/build/outputs/apk/debug/
```
Butuh JDK 17+ dan Android SDK 35.
