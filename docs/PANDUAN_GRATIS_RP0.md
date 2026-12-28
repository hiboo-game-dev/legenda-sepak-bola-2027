# Panduan Publikasi 100% GRATIS (Rp0) dari HP Android — LEGENDA SEPAK BOLA 2027

**Developer:** `hiboo`  
**Biaya Awal Hosting/Domain:** **Rp0 (GRATIS)** menggunakan GitHub Pages!

---

## Langkah 1 — Dapatkan Link Game Publik GRATIS (Bisa Langsung dari HP!)

Di proyek ini sudah tersedia:
- **Portal & Halaman Download:** `docs/landing_page/index.html`
- **Game Web 11 vs 11 yang Bisa Langsung Dimainkan:** `docs/landing_page/play.html`
- **Workflow Deploy Otomatis Gratis:** `.github/workflows/deploy-web.yml`

Cara mengaktifkan link publik asli (`https://USERNAME-ANDA.github.io/NAMA-REPO/`):
1. Di halaman AI Studio, tekan tombol **GitHub** (muncul di chat) lalu hubungkan/push proyek ini ke akun GitHub gratis Anda (`https://github.com/signup`).
2. Buka repositori Anda di browser Chrome HP Android.
3. Ketuk **Settings → Pages**.
4. Di bagian **Build and deployment → Source**, pilih **GitHub Actions**.
5. Tunggu ±1 menit — GitHub akan menjalankan workflow `Deploy Web Game to GitHub Pages (Free)` dan memberikan **link HTTPS publik gratis** yang bisa langsung dibuka dan dimainkan di HP siapa saja!

> **Alternatif 1-Klik tanpa GitHub:** Buka `https://app.netlify.com/drop` di HP/PC, lalu unggah folder `docs/landing_page` untuk langsung mendapatkan link `https://...netlify.app` gratis!

---

## Langkah 2 — Membangun APK & AAB Release Bertanda Tangan (Aman & Gratis)

Jangan gunakan APK debug untuk dibagikan secara resmi. Buat keystore pribadi Anda sekali saja:
1. Di komputer / Termux Android (gratis):
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
   Simpan file `my-upload-key.jks` dan passwordnya dengan aman.
2. Set environment variable (jangan ditulis permanen di kode!) lalu build:
   ```bash
   export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
   export STORE_PASSWORD="PASSWORD_ANDA"
   export KEY_PASSWORD="PASSWORD_ANDA"
   ./gradlew :app:assembleRelease :app:bundleRelease
   ```
3. Hasil file resmi:
   - **APK Release:** `app/build/outputs/apk/release/app-release.apk`
   - **AAB Release (Google Play):** `app/build/outputs/bundle/release/app-release.aab`
4. Unggah `app-release.apk` ke **GitHub Releases** repositori Anda (gratis!), lalu tempel link unduhan aslinya ke tombol Download di `docs/landing_page/index.html`!

---

## Langkah 3 — Status Biaya & Monetisasi (Jujur & Transparan)

| Kebutuhan | Biaya | Keterangan |
|---|---|---|
| Link Web Game (GitHub Pages / Netlify Free) | **Rp0** | Gratis selamanya untuk traffic standar |
| Google AdMob (Daftar & SDK) | **Rp0** | Gratis mendaftar; penghasilan cair setelah saldo minimum & verifikasi PIN/rekening |
| GitHub Releases (Hosting File APK) | **Rp0** | Gratis untuk repositori publik |
| Google Play Console *(Opsional untuk tampil di Play Store)* | **USD $25** (1x bayar) | Satu-satunya biaya resmi dari Google jika ingin terbit di Play Store |

> **Status Iklan Saat Ini:** Kode masih menggunakan **Google AdMob Test Ads** (`ca-app-pub-3940256099942544~3347511713`) dan belum menghasilkan uang sungguhan sampai Anda mendaftar akun AdMob resmi dan mengganti ID unit produksi.
