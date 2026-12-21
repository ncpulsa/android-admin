# NcPulsa Admin Android — Design Blueprint

## Tujuan
Membangun aplikasi Admin NcPulsa native Android (bukan WebView), terpisah dari aplikasi member, tetapi menggunakan backend/API NcPulsa yang sudah ada. Dokumen ini adalah fondasi desain; belum mengubah backend, database, Cloudflare, atau aplikasi produksi.

## Prinsip wajib
- Pertahankan seluruh fitur dan alur Admin Panel yang sudah ada.
- Tidak menghapus, menyembunyikan, menurunkan versi, atau mengubah perilaku fitur lama.
- Gunakan API dan database NcPulsa yang sudah ada; jangan membuat database baru.
- Hak akses aplikasi mengikuti hak akses admin di server.
- Dokumen KTP/verifikasi tetap menggunakan Google Drive sesuai implementasi sekarang; jangan dipindah ke R2.
- Semua waktu ditampilkan dalam WIB (Asia/Jakarta).
- Gunakan dialog/modal native yang konsisten, bukan browser alert/confirm.
- Desain dahulu; audit API dan implementasi dilakukan sebelum integrasi fitur.
- Tidak ada deploy produksi atau perubahan data tanpa persetujuan eksplisit.

## Teknologi yang direncanakan
- Kotlin + Jetpack Compose (native UI).
- MVVM + Repository.
- Retrofit/OkHttp untuk komunikasi API.
- Encrypted DataStore untuk penyimpanan sesi/token.
- Navigation Compose untuk navigasi.
- Firebase Cloud Messaging bila notifikasi push memang didukung backend.

## Identitas aplikasi
- Nama: NcPulsa Admin
- Package ID yang disarankan: id.ncpulsa.admin
- Tema: teal dan putih, teks gelap dengan kontras tinggi.
- Navigasi: bottom navigation untuk area utama dan navigation drawer untuk seluruh modul.
- Halaman awal: Dashboard / Ringkasan.

## Peta fitur yang harus dipertahankan
### Dashboard
- Ringkasan bisnis dan statistik.
- Saldo Digiflazz serta tombol refresh.
- Ringkasan deposit menunggu dan data operasional yang tersedia pada panel.

### Manajemen
- Pengguna.
- Verifikasi Identitas.
- Komisi / reseller.
- Riwayat komisi.
- Riwayat penukaran komisi ke saldo utama.

### Live Chat
- Daftar chat dan percakapan.
- Status Pesan Baru, Diproses, Selesai, dan Ditutup.
- Setelan chat.
- Tampilan balasan AI dibedakan secara visual.
- Aturan status dan hak balas mengikuti backend yang berlaku.

### Produk
- Produk.
- Kategori.
- Harga.

### Transaksi & Keuangan
- Transaksi.
- Testing Live (sesuai fungsi panel).
- Deposit.
- Rekening Bank.
- Wallet.
- Laporan.

### Promosi
- Promo.

### Sistem
- Audit Log.

### Pengaturan
- Provider.
- Katalog Provider.
- Keamanan Identitas.
- Email SMTP.
- WhatsApp OTP.
- WhatsApp CS.
- Google Drive.
- Manajemen Admin.
- Permintaan Hapus Akun.
- Akun Demo Play Store.

### Fitur pendukung
- Profil admin dan logout.
- Notifikasi.
- Pencarian, filter, detail, dan pagination.
- Ekspor CSV jika endpoint/fitur panel mendukung.
- Indikator koneksi dan status pemuatan.

## Struktur layar utama
1. Splash / pemeriksaan sesi.
2. Login admin.
3. Dashboard.
4. Daftar modul dan pencarian menu.
5. Halaman daftar → filter/pencarian → detail → aksi.
6. Pengaturan dan profil.
7. Dialog konfirmasi dan hasil aksi.

## Pola UI
- App bar teal dengan judul halaman, notifikasi, dan profil.
- Kartu ringkasan putih dengan teks gelap.
- Aksi utama mudah dijangkau; tombol ikon memiliki label aksesibilitas.
- Daftar data memakai kartu atau tabel responsif sesuai kepadatan informasi.
- Form menggunakan validasi inline dan pesan kesalahan yang jelas.
- Loading, empty state, error, dan offline state dibuat konsisten.
- Aksi berisiko (mis. hapus permanen) wajib menampilkan ringkasan dampak dan konfirmasi eksplisit.

## Tahap berikutnya
1. Audit seluruh menu dan endpoint dari Admin Panel sumber utama.
2. Cocokkan setiap fitur dengan endpoint, role permission, request/response, dan dependensi.
3. Buat wireframe tiap layar dan design system Compose.
4. Implementasi bertahap dengan mock data terlebih dahulu.
5. Integrasi API setelah audit selesai.
6. Uji regresi dan uji APK sebelum distribusi.

## Status
Blueprint desain awal. Belum ada kode aplikasi, perubahan backend, perubahan database, atau deployment produksi.
