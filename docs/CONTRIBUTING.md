# Pedoman Pengembangan NcPulsa Admin Android

Dokumen ini wajib diikuti untuk setiap perubahan source.

## 1. Prinsip file kecil

- Jangan menumpuk banyak tanggung jawab dalam satu file.
- Satu file memiliki satu tujuan utama: satu layar, satu komponen, satu model, satu repository, satu state holder, atau satu kelompok kecil fungsi yang benar-benar berkaitan.
- Tidak ada target jumlah file maksimum. Menambah file baru lebih baik daripada membuat file besar yang sulit dirawat.
- Hindari file umum seperti `Utils.kt` atau `Common.kt` yang menjadi tempat menumpuk fungsi tanpa hubungan.
- Pecah composable besar menjadi bagian kecil yang punya nama dan fungsi jelas.
- Jangan memecah secara berlebihan sampai satu fungsi sederhana menjadi banyak file tanpa manfaat; batas pemisahan adalah tanggung jawab yang jelas.

## 2. Struktur direktori

Semua source saat ini memakai package dasar `id.ncpulsa.admin`.

- `appstate/`: root app dan state UI.
- `navigation/`: definisi menu dan routing/navigasi.
- `ui/login/`: layar login.
- `ui/navigation/`: shell, top bar, bottom bar, drawer/menu.
- `ui/theme/`: warna, typography, shape, dan token desain.
- `ui/components/`: komponen UI reusable lintas fitur.
- `features/<feature>/`: layar, komponen, model, dan state khusus fitur.
- `data/model/`: DTO dan model data.
- `data/remote/`: API service dan sumber data remote setelah audit dan persetujuan.
- `data/repository/`: repository setelah integrasi disetujui.
- `docs/`: dokumentasi, spesifikasi, dan keputusan arsitektur.

Pindahkan file ke direktori fitur yang sesuai saat domain tersebut mulai berkembang. Jangan mencampur semua fitur dalam satu file atau satu direktori besar.

## 3. Batas arsitektur dan keamanan

- Composable tidak boleh memanggil endpoint secara langsung.
- Integrasi API harus melalui data source/repository yang terpisah.
- Audit endpoint dan hak akses harus read-only terlebih dahulu.
- Tidak ada integrasi backend atau aksi tulis tanpa persetujuan eksplisit.
- Jangan menaruh token, password, API key, NIK, nomor rekening, atau data identitas asli di source, test fixture, log, maupun dokumentasi.
- Dokumen KTP/selfie tetap memakai Google Drive; jangan memindahkan ke R2.
- Jangan membuat UI pratinjau seolah-olah data sudah live atau tindakan berhasil.
- State desain sementara tidak boleh dianggap sebagai penyimpanan permanen.

## 4. Aturan perubahan fitur

- Perubahan bersifat additive dan fokus.
- Jangan menghapus, menyembunyikan, menurunkan kualitas, atau mengubah perilaku fitur yang sudah disetujui tanpa persetujuan.
- Pertahankan navigasi dan kontrak fungsi saat refactor.
- Komponen reusable harus memiliki nama dan API yang jelas.
- Gunakan warna, spacing, dan pola komponen dari token/komponen bersama.
- Waktu operasional ditampilkan dalam zona Asia/Jakarta (WIB).
- Daftar data nantinya menggunakan pagination 10 baris dan tidak melakukan auto-refresh kecuali disetujui.

## 5. Pemeriksaan wajib

Sebelum menyatakan perubahan selesai:
1. Periksa semua file baru dan file yang berubah.
2. Periksa package, import, nama fungsi, visibilitas lintas-file, dan referensi pemanggil.
3. Periksa duplikasi fungsi/komponen dan file yang tumbuh terlalu besar.
4. Periksa kurung, blok, dan struktur kode.
5. Perbarui `docs/ARCHITECTURE.md` bila struktur berubah.
6. Tambahkan catatan di bagian paling atas `CHANGELOG.md`.
7. Jelaskan pemeriksaan yang benar-benar dilakukan dan yang belum dilakukan.

Pemeriksaan tekstual bukan pengganti kompilasi. Jangan mengklaim build atau uji perangkat berhasil bila belum dijalankan.

## 6. Build, merge, dan produksi

- Jangan menjalankan build APK sampai pengguna menyatakan source siap dan memberi izin build secara eksplisit.
- Jangan merge draft PR tanpa persetujuan eksplisit.
- Jangan deploy atau mengubah Admin Panel produksi, APK Member, Worker, D1, konfigurasi Cloudflare, maupun Google Drive.
- APK Admin ini merupakan aplikasi native terpisah yang nantinya terhubung ke API NcPulsa setelah audit dan persetujuan.
- Perubahan pada repository ini tidak boleh memicu perubahan pada aplikasi produksi lain.

## 7. Changelog

Setiap perubahan dicatat di bagian paling atas `CHANGELOG.md` dengan:
- tanggal WIB dan label versi/tahap;
- daftar file atau modul yang berubah;
- perilaku yang berubah dan yang sengaja tidak berubah;
- pemeriksaan yang dilakukan;
- status build dan pengujian;
- konfirmasi bahwa batas isolasi produksi tetap dipatuhi.

Riwayat lama tidak boleh dihapus atau ditulis ulang.
