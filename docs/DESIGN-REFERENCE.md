# Acuan Desain Resmi NcPulsa Admin APK

## Sumber acuan

Mengikuti gambar konsep kolase delapan layar NcPulsa Admin Console yang disetujui pengguna pada 21 Desember 2026. Gambar tersebut adalah acuan visual; bukan bukti bahwa seluruh fitur sudah berjalan.

## Bahasa visual

- Warna utama teal/toska dengan latar putih dan abu-abu sangat muda.
- Teks gelap dengan kontras tinggi; jangan memakai teks pucat untuk informasi penting.
- Kartu ringkasan dengan sudut membulat, jarak konsisten, dan angka yang mudah dibaca.
- Ikon sederhana dan konsisten; setiap ikon tindakan harus punya label/aksesibilitas yang jelas.
- Status memakai label teks dan warna, tidak mengandalkan warna saja.
- Tombol utama mudah dijangkau; tindakan berisiko dipisahkan dan meminta konfirmasi.
- Navigasi bawah untuk area yang sering dipakai; menu lengkap untuk seluruh modul.
- Tata letak wajib nyaman di layar Android kecil dan besar.

## Layar contoh yang menjadi target

1. Login admin: identitas NcPulsa, username/email, password, tampil/sembunyikan password, lupa password, dan indikator keamanan.
2. Dashboard: ringkasan bisnis, saldo provider, deposit menunggu, aktivitas terbaru, serta navigasi cepat.
3. Menu lengkap: seluruh modul panel admin dikelompokkan dengan nama yang jelas.
4. Pengguna: pencarian, filter status, daftar pengguna, pagination, dan detail.
5. Transaksi: filter periode, ringkasan, pencarian, status transaksi, dan ekspor bila didukung backend.
6. Live Chat: tab Pesan Baru, Diproses, Selesai, Ditutup; indikator pesan belum dibaca dan aksi sesuai hak admin.
7. Provider & Pengaturan: status koneksi, saldo, refresh, pengaturan provider, Google Drive, SMTP, WhatsApp OTP/CS, keamanan identitas, dan pengaturan sistem.
8. Detail pengguna: informasi, riwayat, dan tindakan yang dibatasi otorisasi.

## Aturan kesetaraan fitur

- Foto adalah referensi desain, bukan alasan menghapus menu/fungsi yang tidak tampak di foto.
- Inventaris seluruh fitur harus dibandingkan dengan panel web sebelum integrasi dinyatakan lengkap.
- Fitur yang belum tersedia di API harus ditandai belum terintegrasi, bukan diberi data contoh seolah nyata.
- Pertahankan aturan akses, validasi, konfirmasi, pagination, zona waktu WIB, dan perilaku backend yang sudah ada.
- Jangan pindahkan dokumen KTP/verifikasi dari Google Drive ke R2.
