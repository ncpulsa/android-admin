# Aturan Versi NcPulsa Admin APK

Dokumen ini wajib diikuti untuk setiap perubahan aplikasi. Tujuannya mencegah APK tertukar, downgrade tidak sengaja, hilangnya fitur, dan rilis yang belum teruji.

## 1. Identitas aplikasi yang tidak boleh berubah sembarangan

- Nama aplikasi: **NcPulsa Admin**
- Application ID: `id.ncpulsa.admin`
- Platform: Android native, Kotlin + Jetpack Compose (bukan WebView)
- Backend: API NcPulsa yang sudah ada; integrasi harus kompatibel dan tidak mengubah produksi tanpa persetujuan.
- Acuan UI: foto konsep NcPulsa Admin Console yang disetujui pengguna pada 21 Desember 2026. Terapkan warna teal-putih, kartu ringkasan, navigasi mudah, daftar yang terbaca, status yang jelas, dan tombol tindakan konsisten.

Perubahan Application ID, backend produksi, skema database, izin sensitif, atau alur autentikasi wajib ditinjau dan mendapat persetujuan terlebih dahulu.

## 2. Pola penomoran versi

Gunakan **MAJOR.MINOR.PATCH** untuk `versionName`, misalnya `0.1.0`.

- **MAJOR**: perubahan besar yang memutus kompatibilitas atau perubahan arsitektur utama. Naikkan hanya setelah rencana migrasi dan persetujuan.
- **MINOR**: penambahan fitur atau modul baru yang tetap kompatibel. Contoh: `0.2.0` menjadi `0.3.0`.
- **PATCH**: perbaikan bug, keamanan, tampilan, aksesibilitas, atau penyempurnaan tanpa menghapus fitur. Contoh: `0.1.0` menjadi `0.1.1`.

Versi baseline source saat ini adalah `0.1.1-design` dengan `versionCode 2`. Setelah setiap perubahan yang dipaketkan menjadi APK, naikkan PATCH atau MINOR sesuai jenis perubahan. Workflow manual menghasilkan suffix build unik dan kode numerik unik untuk setiap run/attempt. Jangan pernah menurunkan nomor versi.

## 3. versionCode wajib selalu naik

- `versionCode` adalah bilangan bulat dan harus lebih besar dari seluruh APK yang pernah dibagikan.
- Jangan menggunakan ulang `versionCode`, meskipun isi APK berubah.
- Setiap eksekusi build manual, termasuk rerun workflow, wajib menghasilkan pasangan versi baru. Workflow menghitung kode unik dari nomor run dan nomor attempt GitHub Actions, lalu menyuntikkannya ke Gradle melalui `NCPULSA_VERSION_CODE` dan `NCPULSA_VERSION_NAME`.
- Build lokal tanpa variabel workflow memakai baseline source saat ini; sebelum membagikan APK lokal, pengembang wajib menaikkan kedua nilai tersebut terlebih dahulu.
- Setiap APK debug/internal/beta/produksi yang dibagikan harus memiliki catatan versi dan commit sumber.
- Sebelum build, periksa `versionCode` terakhir di branch dan riwayat rilis/artifact. Jika riwayat belum diketahui, jangan menebak nomor rilis; verifikasi dahulu.
- Contoh urutan: `versionName 0.1.0` / `versionCode 1`, lalu `0.1.1` / `2`, lalu `0.2.0` / `3`. Angka ini contoh urutan, bukan izin untuk mengulang kode versi yang sudah terpakai.

## 4. Jenis build dan penamaan APK

Pisahkan status build dengan jelas:
- **DESIGN/DEBUG**: untuk pengembangan dan pemeriksaan internal; bukan rilis operasional.
- **BETA**: untuk uji perangkat dan alur fitur; belum dianggap siap produksi.
- **RELEASE**: hanya setelah seluruh pemeriksaan lulus dan disetujui.

Nama artifact harus memuat versi dan kode versi, misalnya:
`NcPulsa-Admin-v0.1.1-code2-debug.apk`.

Jangan menyebut APK tersedia atau berhasil dibuat sebelum workflow selesai sukses dan artifact benar-benar dapat diakses.

## 5. Prosedur wajib setiap update

1. Catat tujuan perubahan dan layar/modul yang terdampak.
2. Buat perubahan pada branch fitur; jangan langsung mengubah branch utama.
3. Pastikan acuan desain tetap konsisten dan semua fitur lama tetap tersedia.
4. Perbarui `versionName` dan `versionCode` sesuai aturan.
5. Tambahkan catatan ke `CHANGELOG.md`: versi, tanggal WIB, ringkasan, modul terdampak, dan commit.
6. Jalankan build Android dan periksa hasilnya.
7. Uji minimal: aplikasi terpasang dan terbuka, login/logout (jika sudah terintegrasi), navigasi, layar yang diubah, rotasi/perubahan ukuran bila relevan, serta tidak ada crash.
8. Periksa regresi: fitur lama tidak hilang, tombol tidak inert, data tidak palsu, dan tidak ada permintaan yang mengubah transaksi nyata.
9. Tinjau diff dan hasil build sebelum membuat/menyetujui PR.
10. Merge atau rilis hanya setelah persetujuan pengguna. Tidak ada deploy atau perubahan backend/database produksi secara otomatis.

## 6. Larangan untuk mencegah salah update

- Dilarang downgrade `versionName` atau `versionCode`.
- Dilarang mengganti Application ID sehingga aplikasi terpasang menjadi aplikasi berbeda.
- Dilarang menghapus, menyembunyikan, atau menurunkan fungsi yang sudah ada tanpa persetujuan eksplisit.
- Dilarang menganggap placeholder sebagai fitur yang sudah berfungsi.
- Dilarang menghubungkan tombol ke operasi produksi sebelum autentikasi, otorisasi, konfirmasi, dan penanganan error diuji.
- Dokumen KTP/verifikasi identitas tetap menggunakan Google Drive sesuai arsitektur yang ada; jangan dipindahkan ke R2.
- Semua waktu yang ditampilkan ke admin menggunakan WIB / Asia-Jakarta.

## 7. Format CHANGELOG

Setiap update wajib mencatat:
- Versi aplikasi dan versionCode
- Tanggal dan waktu WIB
- Commit/branch sumber
- Fitur baru
- Perbaikan
- Modul yang diuji
- Hasil build dan pengujian
- Catatan kompatibilitas atau risiko yang masih terbuka

Status yang diperbolehkan: **Direncanakan**, **Dalam pengerjaan**, **Build berhasil**, **Lulus uji**, **Disetujui rilis**. Jangan menyamakan status-status tersebut.
