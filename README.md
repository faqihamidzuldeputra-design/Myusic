# Musik — Apple Music x iOS 27 Spatial (Android & PWA)

Aplikasi pemutar musik lokal dengan desain **iOS 27 Liquid Glass**, latar belakang *Dynamic Ambient Mesh 6x6*, transisi *Shared-Element Hero*, dan dukungan pembacaan file audio lokal Android.

## Cara Install di Perangkat Android

### Cara 1: Otomatis Build APK via GitHub Actions (Tanpa PC / Android Studio)
1. Buat repository baru di **GitHub** (misalnya `musik-ios27`).
2. Upload seluruh isi folder proyek ini ke repository tersebut (pastikan folder `.github/workflows/build-apk.yml` ikut ter-upload).
3. Buka tab **Actions** di repository GitHub Anda, lalu tunggu proses **Build Android APK** selesai (sekitar 2–3 menit).
4. Klik hasil workflow yang selesai, lalu unduh **Musik-iOS27-Android-APK** di bagian **Artifacts**, ekstrak, dan install file `app-debug.apk` di HP Android Anda.

### Cara 2: Install Langsung sebagai Aplikasi (PWA) via Chrome Android
1. Aktifkan **GitHub Pages** pada repository ini (pilih branch `main` dan folder `/www` atau root).
2. Buka link GitHub Pages tersebut di **Google Chrome Android**.
3. Ketuk menu titik tiga (`⋮`) di pojok kanan atas -> pilih **Tambahkan ke layar utama / Install aplikasi**.

### Cara 3: Build Manual via Terminal / Android Studio
```bash
npm install
npx cap add android
mkdir -p android/app/src/main/java/com/musik/ios27
cp native-android-plugin/src/main/java/com/musik/ios27/*.java android/app/src/main/java/com/musik/ios27/
npx cap open android
```
*(Tambahkan izin `READ_MEDIA_AUDIO` dan `READ_EXTERNAL_STORAGE` di `AndroidManifest.xml` sebelum menekan tombol Run).*
