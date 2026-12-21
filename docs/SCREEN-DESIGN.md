# NcPulsa Admin Native — Screen Design Specification

Dokumen ini menerjemahkan blueprint awal menjadi rancangan layar native Android. Fokus tahap ini adalah desain dan alur UI, belum integrasi API atau perubahan produksi.

## 1. Design system

### Warna
| Token | Nilai | Penggunaan |
|---|---|---|
| Primary | #17A2B8 | App bar, tombol utama, aksen aktif |
| Primary dark | #117A8B | pressed state dan aksen gelap |
| Background | #F4F7F8 | latar halaman |
| Surface | #FFFFFF | kartu, sheet, dialog |
| Text primary | #1F2933 | judul dan isi utama |
| Text secondary | #64748B | label dan keterangan |
| Border | #E2E8F0 | garis pembatas |
| Success | #16845B | status berhasil |
| Warning | #B7791F | status menunggu/peringatan |
| Danger | #C53030 | aksi berbahaya dan status gagal |

Gunakan warna status hanya untuk status/aksi yang relevan. Pastikan kontras tetap terbaca.

### Tipografi dan bentuk
- Judul halaman: 20sp, semibold.
- Judul kartu: 15–16sp, semibold.
- Isi: 14sp.
- Keterangan: 12sp dengan kontras memadai.
- Radius kartu: 14dp; tombol: 12dp; input: 12dp.
- Spasi dasar: kelipatan 4dp.
- Tinggi target sentuh minimal 48dp.

### Komponen bersama
- AdminTopBar: judul, notifikasi, avatar/profil.
- AdminDrawer: seluruh kelompok menu dan indikator menu aktif.
- SummaryCard: label, nilai, ikon, keterangan.
- StatusChip: status dengan warna konsisten.
- SearchFilterBar: pencarian, filter, sortir.
- DataListItem: ringkasan record dan aksi detail.
- EmptyState, LoadingState, ErrorState, OfflineBanner.
- ConfirmActionDialog: konfirmasi aksi berisiko.
- FormField: label, input, validasi inline.
- PaginationBar: navigasi halaman dan jumlah data.

## 2. Navigasi global

### Bottom navigation
Empat tujuan utama:
1. Ringkasan
2. Pengguna
3. Transaksi
4. Lainnya

Tombol Lainnya membuka drawer berisi semua modul. Item yang tidak muat di bottom navigation tetap tersedia di drawer.

### Drawer
- Dashboard: Ringkasan
- Manajemen: Pengguna, Verifikasi Identitas, Komisi
- Live Chat: Chat, Setelan Chat
- Produk: Produk, Kategori, Harga
- Transaksi & Keuangan: Transaksi, Testing Live, Deposit, Rekening Bank, Wallet, Laporan
- Promosi: Promo
- Sistem: Audit Log
- Pengaturan: Provider, Katalog Provider, Keamanan Identitas, Email SMTP, WhatsApp OTP, WhatsApp CS, Google Drive, Manajemen Admin, Permintaan Hapus Akun, Akun Demo Play Store

Daftar ini adalah cakupan desain awal dan harus diverifikasi dengan menu aktual dari panel sumber sebelum dianggap final.

## 3. Layar Dashboard / Ringkasan

### Susunan layar
1. App bar: Ringkasan, notifikasi, profil.
2. Sapaan admin dan tanggal WIB.
3. Kartu ringkasan bisnis dalam grid dua kolom:
   - Total pengguna
   - Transaksi hari ini
   - Deposit menunggu
   - Keuntungan bersih hari ini (hanya jika angka bersih tersedia dari sumber data)
4. Kartu saldo Digiflazz dengan nilai, waktu pembaruan WIB, dan tombol refresh.
5. Ringkasan aktivitas terbaru.
6. Pintasan ke Pengguna, Deposit, Transaksi, dan Chat.

### Perilaku
- Jangan menghitung keuntungan bersih dari angka yang tidak terbukti tersedia. Gunakan definisi/perhitungan yang sama dengan panel.
- Deposit menunggu hanya menampilkan deposit yang benar-benar menunggu persetujuan; status expired tidak termasuk.
- Tombol refresh saldo menampilkan loading per kartu dan hasil sukses/gagal tanpa memblokir seluruh dashboard.
- Jangan melakukan auto-refresh yang tidak diminta. Gunakan pemuatan awal dan refresh manual.
- Kartu statistik dapat membuka daftar terkait jika panel menyediakan navigasi yang setara.

## 4. Layar daftar dan detail

Pola standar:
- Judul dan deskripsi singkat.
- Search bar.
- Filter status/tanggal/jenis jika relevan.
- Daftar data dengan status chip.
- Pagination 10 item per halaman bila sesuai perilaku panel.
- Tap item membuka detail.
- Tombol aksi hanya muncul sesuai role dan status record.
- Loading, kosong, error, dan offline memiliki tampilan khusus.

## 5. Rancangan per modul

### Pengguna
- Cari berdasarkan nama/nomor/email sesuai field yang tersedia.
- Filter status dan role.
- Detail profil dan riwayat yang disediakan panel.
- Aksi mengikuti izin server. Hapus permanen wajib menjelaskan dampak dan meminta konfirmasi; jangan tampilkan aksi kepada role yang tidak berhak.

### Verifikasi Identitas
- Daftar permohonan dan status.
- Detail data yang diizinkan untuk role admin.
- Preview dokumen melalui mekanisme Google Drive yang sudah berjalan.
- Jangan mengunduh, menyalin, memindahkan, atau mengunggah ulang dokumen ke R2.

### Komisi
- Ringkasan komisi.
- Daftar reseller, riwayat komisi, dan riwayat penukaran.
- Filter tanggal/status.
- Detail nominal dan referensi transaksi sesuai data backend.

### Live Chat
- Tab/filter Pesan Baru, Diproses, Selesai, Ditutup.
- Daftar percakapan menampilkan identitas, cuplikan pesan, waktu WIB, dan status.
- Ruang percakapan membedakan bubble admin, member, dan AI.
- Status Selesai mengikuti aturan server dan tidak mengizinkan balasan member bila backend menetapkan demikian.
- Penghapusan chat tertutup memerlukan konfirmasi khusus dan hanya tersedia jika role berwenang.

### Produk
- Tab Produk, Kategori, Harga.
- Pencarian dan filter.
- Detail produk dan form edit sesuai field API.
- Tampilkan status aktif/nonaktif dan informasi provider bila tersedia.
- Hindari aksi massal sampai aturan backend terverifikasi.

### Transaksi & Keuangan
- Transaksi: filter tanggal/status/jenis dan detail transaksi.
- Testing Live: hanya fungsi yang memang ada di panel; bedakan data uji dari transaksi nyata.
- Deposit: status, detail, bukti, dan aksi persetujuan sesuai role.
- Rekening Bank dan Wallet: daftar, detail, dan pengelolaan sesuai endpoint.
- Laporan: filter rentang tanggal dan ekspor jika didukung backend.
- Tampilkan nominal rupiah dengan format konsisten.

### Promosi
- Daftar promo, status, periode, dan detail.
- Form tambah/edit mengikuti field dan validasi backend.

### Sistem dan Pengaturan
- Audit Log: daftar aktivitas, pelaku, aksi, dan waktu WIB.
- Provider/Katalog Provider: status dan konfigurasi sesuai izin.
- Keamanan Identitas: hanya pengaturan yang tersedia; jangan mengubah penyimpanan dokumen.
- Email SMTP, WhatsApp OTP, WhatsApp CS, Google Drive: form konfigurasi dengan nilai sensitif dimasking.
- Manajemen Admin: daftar admin, role, dan izin sesuai backend.
- Permintaan Hapus Akun: daftar permintaan dan status proses.
- Akun Demo Play Store: tampilkan kontrol yang tersedia di panel.

## 6. Form, dialog, dan keamanan UX

- Validasi field saat pengguna selesai mengisi atau mengirim form.
- Tombol simpan menampilkan loading dan mencegah pengiriman ganda.
- Secret, password SMTP, API key, dan token dimasking secara default.
- Dialog konfirmasi menampilkan nama objek dan dampak aksi secara jelas.
- Gunakan dialog native, bukan browser alert/confirm.
- Kesalahan jaringan tidak boleh menghapus input form.
- Logout menghapus sesi lokal secara aman.

## 7. Responsif dan aksesibilitas

- Utamakan layout satu kolom pada ponsel.
- Grid dua kolom hanya untuk kartu ringkasan dengan lebar cukup.
- Form panjang menggunakan section dan scroll yang jelas.
- Dukung ukuran font sistem; jangan mengunci tinggi teks.
- Semua ikon aksi memiliki content description.
- Status tidak hanya dibedakan dengan warna, tetapi juga label teks.

## 8. Status implementasi

- Dokumen desain UI dan perilaku layar.
- Belum ada kode Android/Kotlin.
- Belum ada endpoint yang dipanggil.
- Belum ada perubahan backend, D1, Cloudflare, atau aplikasi member.
- Sebelum implementasi, audit source panel dan API untuk memetakan setiap menu ke endpoint, izin, skema data, dan perilaku aktual.
