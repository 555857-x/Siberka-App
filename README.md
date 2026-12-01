# Siberka

**Solusi Belajar Aman Menggunakan HP Anda** — aplikasi edukasi keamanan siber untuk orang tua, dibuat dari desain Figma *Siberka App*.

## Fitur

| Menu | Isi |
| --- | --- |
| Onboarding | Splash, 4 pertanyaan profil, layar "Profil Anda Sudah Siap" |
| **Siaga** (beranda) | 4 skenario latihan penipuan |
| **Berdaya** | Skor Ketangguhan, rangkuman skor, kalender aktivitas, pencapaian |
| **Kawal** | Cek Link Mencurigakan, Periksa APK, Asisten AI (chat), SOS Darurat |

### Simulasi latihan
- **Skenario A – Telepon Bank Palsu**: telepon masuk, OTP diminta, hasil berhasil/gagal.
- **Skenario B – Telepon Suara AI**: suara mirip keluarga, verifikasi lewat Kontak.
- **Skenario C – APK Undangan Pernikahan**: chat berisi file `.apk`.
- **Skenario D – Paket COD Misterius**: kuis dialog kurir dan ibu.

Cek Link dan Periksa APK memakai aturan sederhana di perangkat (domain aneh, kata pancingan, link pendek, file `.apk`, dll). Hasilnya simulasi edukasi, bukan pemindai antivirus.

## Menjalankan

```bash
npm install
npm run dev      # http://localhost:5173
npm run build    # hasil di dist/
```

Stack: React 19 + TypeScript + Vite, React Router (HashRouter), CSS biasa. Data profil dan hasil simulasi disimpan di `localStorage`.

## Struktur

```
src/
  components.tsx        AppBar, BottomNav, tombol
  store.ts              penyimpanan localStorage
  screens/Onboarding.tsx
  screens/Main.tsx      Kawal, Berdaya, Siaga
  screens/Fitur.tsx     Cek Link, Periksa APK, Bantuan, SOS
  screens/sim/          4 skenario simulasi
  assets/               aset SVG/PNG dari Figma
```
