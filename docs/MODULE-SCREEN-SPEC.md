# Spesifikasi Layar Modul NcPulsa Admin APK

Status dokumen: rancangan UI native, belum terhubung ke server. Seluruh pekerjaan hanya untuk repositori APK Admin baru.

## Batas proyek
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare.
- Tidak menjalankan build APK pada tahap desain.
- Semua nilai operasional harus berasal dari API saat integrasi; jangan menampilkan data contoh sebagai data nyata.
- Aksi tulis/berisiko wajib mengikuti otorisasi server, validasi, ringkasan dampak, dan dialog konfirmasi.
- Waktu ditampilkan dalam WIB (Asia/Jakarta). Daftar memakai pagination 10 baris sesuai perilaku panel.
- Dokumen KTP/selfie tetap berada di Google Drive sesuai alur yang sudah ada; jangan migrasi ke R2.

## Pola layar standar
Setiap modul memiliki app bar dengan judul, pencarian bila relevan, filter/chip status, daftar berbentuk kartu yang nyaman untuk layar ponsel, keadaan loading/kosong/error, dan pagination. Detail dibuka sebagai layar tersendiri atau bottom sheet. Tombol tidak boleh tampak aktif bila aksi belum tersedia. Semua form mempertahankan nilai saat validasi gagal dan menampilkan pesan kesalahan dekat field terkait.

## Inventaris layar

### Dashboard / Ringkasan
- Kartu Total Pengguna, Transaksi Hari Ini, Deposit Menunggu, Keuntungan Bersih.
- Deposit Menunggu hanya menghitung status yang benar-benar menunggu persetujuan; status expired tidak dihitung.
- Keuntungan Bersih tidak dihitung di aplikasi sebelum definisi dan sumber angka API dikonfirmasi.
- Saldo Digiflazz ditampilkan sebagai teks/kartu ringkas dengan waktu pembaruan dan tombol Refresh.
- Aktivitas terbaru dan pintasan Pengguna, Deposit, Chat.
- Tidak ada auto-refresh; pengguna memperbarui data secara manual.

### Pengguna
- Pencarian nama/email/nomor sesuai dukungan API; filter Semua/Aktif/Nonaktif.
- Item daftar menampilkan identitas ringkas, status, tanggal bergabung, dan saldo hanya jika API mengizinkan.
- Detail: profil, status, ringkasan saldo, riwayat transaksi, komisi, dan verifikasi.
- Aksi ubah status atau tindakan akun harus memerlukan izin dan konfirmasi.

### Verifikasi Identitas
- Tab status pengajuan, pencarian, detail pemohon, status pemeriksaan, catatan admin.
- Preview dokumen hanya melalui URL/akses Google Drive yang diberikan backend dengan kontrol akses.
- Jangan menyimpan salinan KTP/selfie ke penyimpanan aplikasi atau R2.
- Setujui/tolak harus menampilkan ringkasan dan alasan; hasil berasal dari server.

### Komisi
- Ringkasan komisi, pencarian anggota, periode, status, nominal, dan detail perhitungan.
- Warna kartu dan tipografi konsisten dengan Ringkasan, bukan warna biru terpisah.
- Perubahan/pencairan komisi hanya bila endpoint dan hak akses tersedia.

### Live Chat
- Empat status eksplisit: Pesan Baru, Diproses, Selesai, Ditutup.
- Daftar menampilkan nama pengguna, cuplikan pesan, waktu WIB, dan indikator belum dibaca.
- Ruang percakapan membedakan bubble admin, anggota, dan balasan AI.
- Selesai mengunci balasan anggota sesuai aturan server; Ditutup berbeda dari Selesai.
- Hapus permanen hanya untuk percakapan yang memang memenuhi aturan, dengan tombol merah khusus dan dialog konfirmasi.

### Produk, Kategori, Harga
- Pencarian, filter kategori/status, daftar, detail, tambah/edit sesuai endpoint.
- Harga menampilkan harga modal/jual dan margin hanya jika disediakan backend.
- Perubahan harga atau status wajib memperlihatkan nilai lama dan baru sebelum disimpan.

### Transaksi
- Filter periode WIB dan status Semua/Berhasil/Pending/Gagal.
- Cari ID transaksi, nama/nomor anggota, dan produk sesuai API.
- Detail memuat referensi, nominal, biaya, status provider, waktu, dan jejak perubahan yang tersedia.
- Tidak ada tombol mengulang/refund yang aktif tanpa dukungan endpoint dan izin.

### Testing Live
- Halaman uji koneksi provider dengan label lingkungan dan hasil pemeriksaan.
- Tidak mengirim transaksi riil secara otomatis; tindakan uji harus menjelaskan apakah memakai mode simulasi atau transaksi nyata.

### Deposit
- Tab Semua/Menunggu/Disetujui/Ditolak/Expired.
- Kartu menampilkan ID, anggota, nominal, metode, waktu, dan status.
- Detail menampilkan bukti pembayaran bila tersedia dan ringkasan keputusan.
- Setujui/tolak memerlukan konfirmasi; expired tidak masuk hitungan menunggu.

### Rekening Bank dan Wallet
- Daftar rekening/metode, status aktif, detail pemilik dan instruksi.
- Data sensitif dimasking secara default.
- Tambah/edit/nonaktifkan hanya bila API mengizinkan; perubahan meminta konfirmasi.

### Laporan
- Pemilihan rentang tanggal WIB, jenis laporan, ringkasan, dan ekspor hanya jika endpoint mendukung.
- Tampilkan waktu pembuatan dan sumber data laporan.

### Promo
- Daftar promo, status, periode berlaku, syarat, dan ringkasan penggunaan.
- Form tambah/edit memvalidasi tanggal, kuota, kode, dan batas pemakaian sesuai backend.

### Audit Log
- Daftar aktivitas admin dengan pelaku, aksi, objek, waktu WIB, dan hasil.
- Filter admin, jenis aksi, dan rentang waktu.
- Log bersifat baca-saja dari aplikasi.

### Provider dan Katalog Provider
- Daftar provider dengan status koneksi, label aktif/nonaktif, dan saldo jika tersedia.
- Detail konfigurasi rahasia selalu dimasking; tidak pernah menampilkan token utuh.
- Failover dan prioritas provider ditampilkan sesuai konfigurasi server, bukan dibuat ulang di klien.
- Katalog provider memiliki pencarian, kategori, status produk, dan pemetaan SKU.

### Keamanan Identitas
- Ringkasan aturan akses, status enkripsi, dan kebijakan penyimpanan yang dibaca dari server.
- Jangan menampilkan NIK penuh atau rahasia; gunakan masking.

### Email SMTP
- Form host, port, keamanan koneksi, pengirim, username, dan password/token tersamarkan.
- Tombol uji kirim hanya aktif setelah endpoint tersedia dan pengguna mengonfirmasi alamat tujuan.

### WhatsApp OTP dan WhatsApp CS
- Pisahkan konfigurasi OTP dari nomor layanan pelanggan.
- Tampilkan provider, status, mode koneksi, prioritas/failover, dan status QR bila provider mendukung.
- Kredensial tersamarkan; QR hanya ditampilkan dari sumber backend yang sah.
- Uji kirim harus meminta konfirmasi dan tidak mengirim berulang tanpa kendali.

### Google Drive
- Status koneksi, folder tujuan, izin, dan status pemeriksaan.
- Alur dokumen identitas tetap menggunakan Google Drive; jangan memindahkan file ke R2.

### Manajemen Admin
- Daftar admin, peran, status, dan waktu aktivitas.
- Hak akses ditampilkan sebagai grup izin; perubahan role memerlukan konfirmasi.
- Tidak menampilkan atau menyimpan password.

### Permintaan Hapus Akun
- Daftar permintaan, identitas ringkas, alasan, status, dan tanggal.
- Detail memuat konsekuensi dan pemeriksaan syarat sebelum tindakan.
- Hapus permanen hanya melalui endpoint resmi, dengan konfirmasi eksplisit dan audit log.

### Akun Demo Play Store
- Status akun demo, masa berlaku/kebijakan, dan petunjuk pengujian.
- Rahasia login tidak ditampilkan di daftar atau log.
- Perubahan akun demo hanya melalui endpoint yang berwenang.

## Tahapan implementasi
1. Selesaikan komponen visual dan layar pratinjau untuk setiap modul.
2. Audit endpoint API, skema respons, autentikasi, dan izin tanpa mengubah backend.
3. Buat lapisan repository/API khusus APK Admin dengan penanganan error dan sesi aman.
4. Integrasikan per modul dan uji baca terlebih dahulu.
5. Uji aksi tulis pada lingkungan aman setelah persetujuan eksplisit.
6. Build APK hanya setelah desain, integrasi, dan pemeriksaan regresi disetujui pengguna.
