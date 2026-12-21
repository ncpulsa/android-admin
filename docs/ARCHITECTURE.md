# Arsitektur Kode NcPulsa Admin Android

Dokumen ini menjadi aturan struktur kode agar pengembangan berikutnya mudah dirawat dan diperbarui.

## Prinsip utama

- Aplikasi ini adalah APK Admin native Kotlin + Jetpack Compose, bukan WebView.
- Repository dan branch kerja: `ncpulsa/android-admin` / `feature/native-compose-ui-shell`.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare.
- UI pratinjau tidak boleh berpura-pura mengambil data atau menyimpan perubahan.
- Integrasi API dimulai dengan audit read-only dan persetujuan eksplisit.
- Rahasia tidak boleh ditulis ke source code, log, changelog, atau contoh UI.
- Dokumen KTP/selfie tetap menggunakan Google Drive; tidak dipindahkan ke R2.

## Peta source saat ini

Semua file berada pada package `id.ncpulsa.admin`.

| File | Tanggung jawab |
| --- | --- |
| `MainActivity.kt` | Entry point, state aplikasi, login pratinjau, shell, navigasi utama, menu drawer, token warna bersama. |
| `DashboardScreen.kt` | Dashboard, kartu ringkasan, saldo Digiflazz placeholder, akses cepat, aktivitas terbaru. |
| `ModuleScreens.kt` | Daftar modul, filter/search pratinjau, detail modul, formulir konfigurasi lokal, komponen preview modul. |

## Aturan pemisahan berikutnya

1. Komponen UI umum dipindahkan ke `ui/components/` saat dipakai lintas fitur.
2. Setiap domain besar dapat dipisah menjadi file/feature tersendiri: `users`, `deposits`, `transactions`, `chat`, `providers`, `settings`, dan `security`.
3. Model data tidak dicampur dengan composable layar.
4. Akses API nantinya ditempatkan pada lapisan `data/` (service, DTO, repository); composable tidak memanggil endpoint langsung.
5. State layar dikelola melalui ViewModel setelah integrasi nyata dimulai; jangan menambahkan dependency atau arsitektur setengah jadi hanya untuk preview.
6. Aksi sensitif harus memakai satu alur konfirmasi yang jelas, memeriksa izin, dan menampilkan hasil server yang sebenarnya.
7. Jangan menyalin kredensial, token, NIK, nomor rekening, atau dokumen identitas ke state persisten tanpa rancangan keamanan dan persetujuan.

## Aturan kualitas

- Nama file dan fungsi harus menggambarkan tanggung jawabnya.
- Hindari duplikasi komponen, warna, format waktu, dan aturan masking.
- Jangan membuat satu file raksasa; pecah berdasarkan fitur/tanggung jawab.
- Setiap perubahan harus memperbarui changelog dan dokumentasi bila kontrak/arsitektur berubah.
- Periksa perubahan source dan referensi fungsi setelah refactor.
- Build/compile dan uji perangkat baru dilakukan setelah pengguna memberi izin build.
- Jangan menaikkan versionCode atau versionName desain tanpa keputusan rilis yang disetujui.

## Status saat ini

Refactor awal memisahkan entry/navigation shell, dashboard, dan layar modul menjadi tiga file Kotlin. Ini adalah pemisahan struktur source; kompilasi belum diverifikasi karena build APK tidak dijalankan.
