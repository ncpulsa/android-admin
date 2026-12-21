# Rancangan Interaksi dan Komponen UI — NcPulsa Admin

Status: spesifikasi desain/pratinjau. Bukan dokumentasi fitur yang sudah aktif.
Tanggal: 22 Desember 2026 (WIB).

## 1. Prinsip tampilan
- Bahasa Indonesia, format nominal Rupiah, waktu Asia/Jakarta.
- Latar halaman abu sangat muda, permukaan kartu putih, aksen teal NcPulsa, teks utama gelap.
- Kontras teks sekunder tetap terbaca; warna status selalu disertai label teks, tidak hanya warna.
- Area sentuh tombol minimal nyaman untuk ponsel; aksi utama satu baris bila lebar cukup.
- Navigasi bawah untuk Ringkasan, Pengguna, Transaksi, dan Lainnya; menu lengkap tetap tersedia melalui lembar menu.
- Setiap layar memiliki judul yang jelas, tombol kembali bila berupa detail, dan keadaan kosong/loading/error yang konsisten.

## 2. Komponen bersama
| Komponen | Isi dan perilaku desain |
|---|---|
| App bar | Judul modul, tombol menu/kembali, notifikasi dan profil sebagai pratinjau |
| Search field | Placeholder sesuai data yang dicari; ikon pencarian; tombol hapus teks |
| Filter chips | Semua dan status yang relevan; chip terpilih memakai teal lembut |
| Summary card | Label, nilai, ikon sederhana; angka hanya data API saat integrasi |
| Record card | Identitas utama, metadata, status teks, dan affordance untuk membuka detail |
| Status pill | Baru, Diproses, Selesai, Ditutup, Menunggu, Disetujui, Ditolak, Expired, Aktif, Nonaktif |
| Empty state | Ikon netral, judul, penjelasan; tidak menyiratkan data sungguhan |
| Error state | Pesan ringkas, kode/request ID bila aman, tombol coba lagi setelah API tersedia |
| Confirmation sheet | Ringkasan objek, konsekuensi, tombol batal dan aksi; aksi destruktif merah |
| Sensitive field | Tersamarkan secara default; reveal hanya jika role/izin server mengizinkan |
| Pagination | 10 data per halaman, indikator halaman, sebelumnya/berikutnya; tanpa auto-refresh |

## 3. Rincian layar utama

### Pengguna
- Header ringkasan kecil: jumlah total dan status aktif/nonaktif (nilai contoh tidak boleh dianggap nyata).
- Filter Semua / Aktif / Nonaktif.
- Kartu pengguna: nama, email/nomor tersamarkan, tanggal bergabung, status.
- Detail bertab: Profil, Saldo, Transaksi, Komisi, Verifikasi.
- Aksi sensitif dipisah dari tombol navigasi dan memerlukan konfirmasi.

### Verifikasi Identitas
- Tab Menunggu / Disetujui / Ditolak.
- Kartu menampilkan nama, tanggal pengajuan, dan status pemeriksaan.
- Detail berisi identitas tersamarkan, dokumen melalui akses Google Drive resmi, dan catatan pemeriksa.
- Tombol Setujui dan Tolak ditempatkan terpisah; Tolak meminta alasan.
- Jangan cache, ekspor, atau menyimpan file KTP/selfie di aplikasi.

### Deposit
- Filter Semua / Menunggu / Disetujui / Ditolak / Expired.
- Kartu: ID deposit, nama anggota, nominal, metode, tanggal-jam WIB, status.
- Detail: bukti bayar jika tersedia, catatan, dan riwayat status.
- Setujui/Tolak membuka konfirmasi yang menampilkan nominal dan anggota.
- Expired selalu kategori tersendiri dan tidak masuk angka Deposit Menunggu.

### Live Chat
- Tab Pesan Baru / Diproses / Selesai / Ditutup.
- Kartu percakapan: nama anggota, cuplikan, waktu pesan, unread indicator.
- Detail percakapan: bubble anggota netral, admin teal, AI ungu lembut; label pengirim terlihat.
- Composer dinonaktifkan saat status Selesai/Ditutup sesuai kebijakan backend.
- Hapus permanen hanya pada percakapan yang memenuhi syarat; konfirmasi menampilkan bahwa tindakan tidak dapat dibatalkan.

### Produk, Kategori, dan Harga
- Tab daftar produk/kategori/harga dengan pencarian dan filter.
- Kartu produk: nama, SKU, kategori, status.
- Form edit menampilkan nilai saat ini dan nilai baru; perubahan harga memperlihatkan perbandingan sebelum/sesudah.
- Tombol simpan belum aktif dalam mode desain.

### Transaksi dan Testing Live
- Filter status dan rentang waktu.
- Kartu transaksi: ID, anggota, produk, nominal, waktu WIB, status.
- Detail: referensi provider, biaya, respons ringkas yang aman, dan timeline.
- Testing Live harus menampilkan badge lingkungan dan peringatan jika berpotensi mengirim transaksi sungguhan. Tidak ada pengiriman otomatis.

### Rekening Bank dan Wallet
- Kartu metode pembayaran dengan nama bank/provider dan status.
- Nomor rekening, nomor telepon, dan identitas pemilik disamarkan.
- Detail/edit menampilkan nilai lama dan perubahan yang akan disimpan.
- Penghapusan/nonaktifkan memakai konfirmasi tersendiri.

### Provider dan Katalog Provider
- Daftar provider dengan konektivitas, prioritas, status aktif, dan saldo jika disediakan API.
- Rahasia selalu masked; jangan pernah menampilkan token/API key penuh.
- Katalog memiliki pencarian SKU, kategori, status, dan pemetaan produk.
- Prioritas failover dibaca dari konfigurasi backend; aplikasi tidak membuat aturan sendiri.

### Pengaturan komunikasi
- WhatsApp OTP dan WhatsApp CS berada pada halaman terpisah.
- Kartu provider: nama, mode koneksi, status, prioritas, status QR jika didukung.
- Form generik menampilkan method, URL, header/body yang tersamarkan untuk rahasia, serta petunjuk field.
- Tombol uji kirim meminta nomor tujuan dan konfirmasi sebelum tersedia.
- Email SMTP menampilkan host/port/enkripsi/pengirim; password/token selalu tersamarkan.
- Google Drive menampilkan status koneksi dan folder tujuan; dokumen identitas tetap di Drive.

### Manajemen Admin, Audit Log, Hapus Akun
- Admin: nama, email, role, status; hak akses dijelaskan per kelompok.
- Audit Log: pelaku, aksi, objek, waktu WIB, hasil; hanya baca.
- Permintaan hapus akun: status, alasan, identitas ringkas, pemeriksaan syarat.
- Aksi hapus permanen harus melalui endpoint resmi dan konfirmasi eksplisit; tidak ada aksi database langsung dari aplikasi.

### Promo, Laporan, Akun Demo
- Promo: kode, periode, kuota, status, penggunaan; validasi tanggal dan batas.
- Laporan: periode WIB, jenis, ringkasan, waktu dibuat, ekspor hanya jika API mendukung.
- Akun Demo: status dan petunjuk uji; rahasia login tidak pernah ditampilkan di daftar/log.

## 4. Status interaksi pada tahap desain
- Navigasi dan perpindahan antar-pratinjau boleh berfungsi lokal.
- Pencarian/filter hanya boleh diberi label pratinjau bila belum memakai data.
- Tombol yang akan mengubah data harus nonaktif atau membuka penjelasan “Belum terhubung ke server”.
- Tidak boleh menampilkan toast sukses palsu, angka operasional palsu, atau status server rekaan.
- Semua pratinjau harus jelas membedakan desain dari fitur yang sudah terhubung.

## 5. Kriteria sebelum integrasi
1. Audit API read-only: endpoint, metode, autentikasi, role/permission, bentuk respons, pagination, error.
2. Cocokkan setiap layar dengan endpoint yang benar; jangan mengarang endpoint.
3. Implementasi sesi aman, redaksi log, timeout, retry terbatas, dan penanganan sesi kedaluwarsa.
4. Mulai dari integrasi baca; aksi tulis menunggu persetujuan eksplisit.
5. Uji regresi per modul dan pastikan Admin Panel produksi serta APK Member tetap tidak berubah.
6. Build APK hanya setelah pengguna menyatakan desain/kode siap dan memberi izin build.

## 6. Batas perubahan
Seluruh berkas dalam repositori android-admin dan branch pengembangan saja. Tidak melakukan perubahan pada repositori panel produksi, APK Member, Worker, D1, Google Drive, atau konfigurasi Cloudflare.
