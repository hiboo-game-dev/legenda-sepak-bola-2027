# Panduan Rilis Komersial — Legenda Sepak Bola 2027

**© 2027 hiboo. Seluruh hak cipta dilindungi.**

---

## 1. Metadata Google Play Store

- **Nama Aplikasi (maks. 30 karakter):** `Legenda Sepak Bola 2027` *(23 karakter)*
- **Package ID (`applicationId`):** `com.aistudio.footballlegend27.krtvxq`
- **Versi Awal:** `1.0` (`versionCode = 1`)
- **Kategori:** `Game` → `Olahraga (Sports)`
- **Tag:** Sepak Bola, Offline, Olahraga, Arcade, Simulasi
- **Rating Usia (IARC):** Semua Umur (`Everyone` / `3+`) — tidak mengandung kekerasan grafis, judi, atau konten dewasa.
- **Deskripsi Singkat (maks. 80 karakter):**
  `Game sepak bola 11 vs 11 offline lengkap dengan karier, turnamen, dan penalti.` *(77 karakter)*

### Deskripsi Panjang
> **Legenda Sepak Bola 2027** adalah game sepak bola Android 11 vs 11 orisinal yang dirancang khusus untuk pengalaman bermain halus, responsif, dan seru langsung di HP Anda—bahkan tanpa koneksi internet!
>
> **Fitur Utama:**
> - **Pertandingan 11 vs 11 Real-Time:** Lapangan rumput HD bergaris, tribun penonton bergerak, papan LED dinamis, wasit, pemain cadangan, jaring gawang bergetar, tambahan waktu, dan tayangan ulang gol gerak lambat (0.5x).
> - **Kontrol Layar Sentuh Responsif:** Analog virtual multi-sentuh di kiri serta 7 tombol aksi di kanan (`PASS`, `SHOOT`, `THROUGH`, `LOB`, `SPRINT`, `TACKLE`, `SWITCH`).
> - **5 Mode Permainan:** Quick Match, Career Mode (kembangkan statistik pemain & musim), Tournament (piala sistem gugur), Penalty Shootout, dan Training Mode (Dribbling, Passing, Shooting).
> - **AI Cerdas & 4 Kesulitan:** Easy, Normal, Hard, dan Professional, lengkap dengan AI penjaga gawang yang membaca arah bola dan melompat menepis tendangan.
> - **Toko Kosmetik & Kustomisasi:** Buka bola dan kostum spesial menggunakan koin hasil bermain atau iklan reward sukarela.
> - **100% Orisinal & Offline:** Seluruh klub, pemain, stadion, logo, dan efek suara dibuat secara orisinal tanpa merek berhak cipta pihak ketiga.

---

## 2. Daftar Aset Grafis Play Store

Seluruh aset visual sudah tersedia di folder `app/src/main/res/`:
- **Ikon Aplikasi (512×512 PNG):** Ekspor dari `app/src/main/res/drawable/app_icon_football_1798459385772.jpg` (ubah ukuran ke 512×512 PNG di alat grafis).
- **Feature Graphic / Banner Promosi (1024×500 PNG):** `app/src/main/res/drawable/img_feature_banner_1798460214546.jpg`
- **Artwork Stadion & Trofi:**
  - `img_stadium_hero_1798459387569.jpg`
  - `img_stadium_dusk_1798459387874.jpg`
  - `img_trophy_gold_1798459387713.jpg`
- **Screenshot Gameplay (2–8 gambar wajib):** Ambil langsung dari HP Android / emulator Anda saat berada di Menu Utama, Persiapan Pertandingan, Gameplay 11 vs 11, Toko, dan Adu Penalti (landscape 16:9).

---

## 3. Kebijakan Privasi (Siap Dipublikasikan)

> **Kebijakan Privasi — Legenda Sepak Bola 2027**  
> *Berlaku mulai: 2027*  
>  
> Legenda Sepak Bola 2027 menghormati privasi pemain.  
> 1. **Data Lokal:** Progres karier, turnamen, pengaturan, item kosmetik, dan riwayat pertandingan disimpan secara lokal di perangkat Anda (Room Database) dan tidak dikirim ke server pengembang.  
> 2. **Izin Perangkat:** Aplikasi ini tidak meminta izin kamera, lokasi, mikrofon, kontak, maupun penyimpanan file pribadi.  
> 3. **Iklan & Pembelian (Opsional Saat Dirilis):** Ketika pemilik aplikasi mengaktifkan Google AdMob atau Google Play Billing produksi, penyedia layanan Google dapat memproses Advertising ID dan data transaksi sesuai Kebijakan Privasi Google (`https://policies.google.com/privacy`).  
> 4. **Kontak Pengembang:** `[Email Dukungan Resmi Anda]`

### Jawaban Formulir Keamanan Data (Data Safety) Google Play
- **Apakah aplikasi mengumpulkan/membagikan data di mode offline murni?** Tidak.
- **Jika AdMob diaktifkan di produksi:** Centang *Perkiraan lokasi*, *ID Perangkat/Iklan*, dan *Interaksi aplikasi* → Tujuan: Periklanan/Analitik, terenkripsi saat transit (HTTPS).
- **Jika Google Play Billing diaktifkan:** Centang *Riwayat pembelian* → Tujuan: Fungsi aplikasi & transaksi resmi Google Play.

---

## 4. Tahapan Yang Wajib Dilakukan Pemilik Aplikasi (Jujur & Transparan)

Agar game ini resmi live di Google Play Store dan menghasilkan pendapatan nyata:

1. **Buat Akun Google Play Console** (`https://play.google.com/console`) — biaya registrasi satu kali USD $25 dan verifikasi identitas pengembang.
2. **Buat Keystore Upload Release Milik Anda Sendiri:**
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
   Simpan file `.jks` dan password dengan aman (jangan unggah ke GitHub publik!).
3. **Bangun File `.aab` Release Bertanda Tangan:**
   Di Android Studio: *Build → Generate Signed Bundle / APK → Android App Bundle (AAB)*, atau atur env `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` lalu jalankan:
   ```bash
   ./gradlew :app:bundleRelease
   ```
   Output: `app/build/outputs/bundle/release/app-release.aab`
4. **Host Landing Page & Kebijakan Privasi:**
   Unggah file `docs/landing_page/index.html` ke **GitHub Pages**, **Netlify**, atau **Firebase Hosting** agar Anda memiliki URL Kebijakan Privasi HTTPS resmi untuk diisi di Play Console.
5. **Hubungkan Google AdMob Produksi:**
   - Daftar di `https://admob.google.com` dan tambahkan aplikasi Android.
   - Ganti `TEST_APP_ID` di `AndroidManifest.xml` dengan App ID asli Anda (`ca-app-pub-...~...`).
   - Tambahkan SDK resmi di `app/build.gradle.kts`:
     `implementation("com.google.android.gms:play-services-ads:23.6.0")`
   - Ganti unit uji di `AdConfig.kt` (`TEST_BANNER_UNIT_ID`, `TEST_INTERSTITIAL_UNIT_ID`, `TEST_REWARDED_UNIT_ID`) **hanya setelah** disetujui AdMob.
6. **Aktifkan Google Play Billing (Pembelian Dalam Aplikasi):**
   - Tambahkan dependency: `implementation("com.android.billingclient:billing-ktx:7.1.1")`
   - Daftarkan SKU produk di Play Console (*Monetize → Products → In-app products*):
     - `remove_ads_forever`
     - `starter_coins_1000`
     - `legend_bundle_pro`
   - Hubungkan `BillingClient` ke tombol di `ShopScreen.kt`.
7. **Uji Tertutup (Closed Testing) & Kirim untuk Review:**
   Unggah `.aab`, lengkapi kuesioner Rating Usia, Data Safety, Kebijakan Privasi, dan tunggu persetujuan Google Play.
