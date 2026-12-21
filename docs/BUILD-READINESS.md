# Pemeriksaan Kesiapan Build APK Admin

Tanggal pemeriksaan: 22 Desember 2026 (WIB)

## Ringkasan

Status: **belum siap dinyatakan build-ready**. Source dan konfigurasi aplikasi telah ditinjau secara statis, tetapi ada prasyarat proyek yang belum lengkap dan kompilasi belum diverifikasi.

## Sudah diperiksa

- Konfigurasi Gradle Kotlin DSL menggunakan Android Gradle Plugin 8.7.3 dan Kotlin 2.0.21.
- Target toolchain: JDK 17 dan Android SDK 35; `minSdk 24`, `targetSdk 35`.
- `google-services.json` valid sebagai JSON dan package Android yang terdaftar cocok dengan `id.ncpulsa.admin`. Nilai API key tidak disalin ke dokumentasi.
- Manifest memiliki izin internet/notifikasi dan deklarasi service FCM.
- API client memakai HTTPS, batas timeout, cookie sesi terenkripsi pada Android Keystore, dan menutup response HTTP.
- Logout mengirim cookie sesi; token FCM lokal dibersihkan melalui `finally`.
- Kegagalan registrasi FCM tidak memblokir login, dan pembatalan coroutine diteruskan.
- Notifikasi native memakai teks generik; payload notification otomatis dari Firebase saat background tetap harus dipastikan generik di sisi server.
- Live Chat teks saja; tidak ada upload atau lampiran.
- Testing Live tidak menghubungkan endpoint submit yang dapat mendebit saldo.
- Batas isolasi produksi dipertahankan.

## Penghalang sebelum build standar

1. Gradle Wrapper belum ada: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties`, dan `gradle-wrapper.jar` belum tersedia.
2. Belum ada hasil compile/debug APK maupun unit test. Pemeriksaan source statis tidak dapat membuktikan bahwa semua Kotlin/Compose source berhasil dikompilasi.
3. Endpoint registrasi/pencabutan token FCM khusus admin belum tersedia/diaktifkan pada backend yang diaudit. Notifikasi push operasional belum dapat dianggap aktif end-to-end; login tetap dirancang tidak gagal karena hal ini.
4. Sesi admin backend bersifat stateless dan logout server belum menyediakan pencabutan sesi individual. Penghapusan cookie lokal tidak membatalkan token yang sudah dicuri sebelum kedaluwarsa.

## Checklist sebelum build pertama

- [ ] Lengkapi Gradle Wrapper resmi yang kompatibel dengan AGP 8.7.3 (Gradle 8.9 atau versi kompatibel yang telah diverifikasi).
- [ ] Jalankan pemeriksaan Gradle sync dan `assembleDebug` setelah persetujuan build diberikan.
- [ ] Perbaiki seluruh error compile tanpa menghapus atau menurunkan fitur.
- [ ] Tambahkan dan jalankan unit test untuk formatter privasi, permission policy, session store/API error handling, serta model parser.
- [ ] Uji login, restore sesi, logout, navigasi permission, pagination, chat teks, dan tampilan pada perangkat Android.
- [ ] Uji APK pada Oppo Reno 5 dan Redmi 12 sebelum menyetujui rilis.
- [ ] Periksa ukuran APK, manifest final, permission, serta tidak ada secret server di artefak.
- [ ] Baru setelah hasil uji diterima, siapkan signing/release build dan versionCode/versionName final.

## Batas tindakan

Tidak ada build, workflow GitHub Actions, permintaan API produksi, perubahan backend/Worker/D1, deployment, atau merge PR dalam pemeriksaan ini. Jangan menganggap fitur FCM end-to-end aktif sebelum endpoint backend admin disediakan dan diuji melalui persetujuan terpisah.
