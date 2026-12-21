# Audit Read-only: Integrasi FCM APK Admin

Tanggal audit: 2026-12-22

## Ruang lingkup dan sumber

Audit membaca source repository `ncpulsa/ncpulsa-admin-panel` tanpa mengubah repository atau layanan produksi.

- Workflow `.github/workflows/production-worker-deploy.yml` mengambil source dari branch `main`, menjalankan `npm run typecheck -w backend` dan `npm run test -w backend`, lalu menjalankan Wrangler deploy hanya jika input konfirmasi produksi bernilai true.
- Source branch `main` memuat `backend/src/firebase-push.ts`, `backend/src/index.ts`, `backend/src/member.ts`, `backend/src/security.ts`, dan migration `database/migrations/0008_member_push_tokens.sql`.
- Tidak ada file produksi yang diubah dalam audit ini. Pembacaan source bukan bukti bahwa konfigurasi rahasia atau perilaku Worker live sudah diverifikasi.

## Temuan

### 1. Firebase server sudah ada untuk member

`backend/src/firebase-push.ts`:
- Mengambil OAuth access token dari service-account credentials di environment Worker (`FCM_CLIENT_EMAIL`, `FCM_PRIVATE_KEY`, `FCM_PROJECT_ID`).
- Mengirim FCM HTTP v1 ke project Firebase yang dikonfigurasi di Worker.
- `sendMemberPush` mencari token berdasarkan `user_id` dalam tabel `member_push_tokens`.
- `notifyMember` menulis inbox notifikasi member, kemudian mengirim push.
- `sendBroadcastPush` mengirim ke token member dan bukan target admin.

### 2. Endpoint token yang ada hanya untuk member

`backend/src/member.ts` menyediakan:
- `POST /api/member/push-token`
- `DELETE /api/member/push-token`

Kedua endpoint memakai autentikasi member (Bearer member session). Jangan gunakan endpoint ini dari APK Admin.

Migration `0008_member_push_tokens.sql` membuat tabel dengan foreign key `user_id REFERENCES users(id)`. Token admin tidak boleh dimasukkan ke tabel ini karena identitas admin disimpan pada tabel `admins`, bukan `users`.

### 3. Autentikasi admin berbeda

`backend/src/security.ts`:
- Login admin membuat session audience admin.
- Middleware admin membaca cookie HttpOnly bernama `np_session`.
- Middleware memvalidasi sesi dengan `SESSION_SECRET`, lalu memuat admin aktif dan permission dari D1.

Karena itu, native client perlu menangani cookie sesi dengan aman (termasuk expiry/logout). Jangan mengirim kredensial admin atau session secret ke Firebase. Jangan mengubah model autentikasi menjadi token member.

### 4. Event operasional yang terlihat di source

- Keputusan deposit memanggil `notifyMember` untuk memberi tahu pemilik deposit. Ini adalah push ke member, bukan admin.
- Balasan admin/AI pada tiket support memanggil `notifyMember` untuk memberi tahu member.
- Belum ditemukan mekanisme push yang mengirim event operasional ke perangkat admin.
- Verifikasi dan event deposit perlu ditinjau per alur sebelum menetapkan penerima admin agar data sensitif tidak disebarkan ke semua perangkat.

## Rancangan awal (kemudian diimplementasikan pada branch terpisah)

1. Buat tabel terpisah `admin_push_tokens` dengan foreign key ke `admins(id)`, token unik, platform, dan timestamp.
2. Tambahkan route admin yang hanya menerima sesi admin valid:
   - `POST /api/admin/push-token` untuk registrasi/perbarui token perangkat milik admin yang sedang login.
   - `DELETE /api/admin/push-token` untuk melepas token perangkat saat logout.
3. Tambahkan helper `sendAdminPush` terpisah dari `sendMemberPush`.
4. Tetapkan penerima berdasarkan permission/role untuk masing-masing event; hindari mengirim detail KTP, NIK, saldo, atau data transaksi lengkap ke notifikasi lock-screen.
5. Tambahkan event admin secara bertahap: deposit baru menunggu review, chat baru, permintaan verifikasi, dan peringatan keamanan. Push harus non-fatal agar kegagalan FCM tidak menggagalkan proses bisnis.
6. Gunakan FCM HTTP v1 credentials yang sudah dikelola sebagai secret Worker. Jangan menaruh service-account private key di APK, repository, atau `google-services.json`.
7. Tambahkan pengujian untuk otorisasi, token duplikat, token invalid, logout, dan isolasi admin/member.

## Batas keamanan dan persetujuan

- Perubahan backend dan migration sudah ditulis pada branch `feature/admin-fcm-notifications`, tetapi belum merge, belum diterapkan ke D1, dan belum dideploy ke Worker produksi.
- Endpoint admin token belum diuji terhadap Worker live; pengujian integrasi end-to-end masih menunggu environment yang disetujui.
- Persetujuan implementasi server telah diberikan; persetujuan deployment produksi tetap terpisah dan belum diberikan.
- APK Admin tetap menggunakan Firebase client config untuk menerima pesan; konfigurasi client tidak memberikan kewenangan untuk mengirim pesan.
- Build APK dan workflow Actions tidak dijalankan.


## Update implementasi backend (2026-12-22)

Setelah persetujuan eksplisit, implementasi server dibuat pada repository `ncpulsa/ncpulsa-admin-panel`, branch `feature/admin-fcm-notifications` (belum merge dan belum deploy).

- Tidak ada migration atau tabel baru. Token perangkat Admin disimpan pada tabel D1 yang sudah ada, `scheduled_jobs`, dengan `job_type='admin_fcm_token'`.
- Route terpisah: `POST /api/admin/push-token` dan `DELETE /api/admin/push-token`.
- Pengiriman memakai helper `sendAdminPush` dan memisahkan token Admin dari `member_push_tokens` milik Member.
- Event yang sudah dihubungkan: deposit baru pending, chat baru dan pesan chat lanjutan, pengajuan verifikasi identitas, serta pembatasan percobaan login admin.
- Target pengiriman dibatasi ke admin aktif dengan `dashboard.read` atau role Super Admin.
- Isi push dibuat generik tanpa NIK, foto KTP/selfie, saldo, nomor telepon lengkap, OTP, atau kredensial.
- Tidak ada migration yang perlu diterapkan; Worker belum dideploy dan endpoint belum diuji terhadap server live.
- APK Admin sudah dihubungkan di branch client: token didaftarkan setelah login/pemulihan sesi dan saat token berubah, lalu dicabut saat logout.
- Belum ada APK build atau workflow build yang dijalankan.

Dokumentasi implementasi backend: `docs/ADMIN_FCM_NOTIFICATIONS.md` pada branch backend di atas.


## Update integrasi client native (2026-12-22)

- Login native memakai `POST /api/auth/login`; pemulihan sesi memakai `GET /api/auth/me`; logout melepas token dan membersihkan sesi lokal.
- Cookie `np_session` disimpan terenkripsi dengan Android Keystore AES-GCM.
- FCM token didaftarkan ke `POST /api/admin/push-token` setelah login/pemulihan sesi dan saat token berubah; logout mencoba `DELETE /api/admin/push-token`.
- Client menggunakan Worker API NcPulsa dan Origin domain Admin Panel yang sudah ada.
- Event code dari Worker dipetakan ke channel Android. Worker juga mengirim channel ID untuk tampilan notifikasi saat aplikasi berada di background.
- Kode client tersimpan di branch `ncpulsa/android-admin/feature/native-compose-ui-shell`.
- Kode backend tersimpan di branch `ncpulsa/ncpulsa-admin-panel/feature/admin-fcm-notifications`.
- Kedua branch belum merge; Worker belum dideploy. Karena itu notifikasi push belum aktif end-to-end pada produksi.
- Build/compile APK dan pengujian perangkat belum dijalankan.
