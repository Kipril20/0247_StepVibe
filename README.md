# 25 Desember 2026
## Fondasi & Data Layer

- Menambahkan fungsi SaveSession dan ClearSession ke TokenManager
- Menambahkan TokenManager untuk mengelola token autentikasi dan data sesi pengguna
- Menambahkan model data untuk log langkah, pengingat harian, dan lencana pencapaian
- Menambahkan model data untuk respons API, profil pengguna, dan autentikasi
- Menambahkan izin INTERNET dan POST_NOTIFICATIONS serta mengaktifkan lalu lintas cleartext (HTTP biasa)
- Menambahkan dependensi untuk Navigation, Retrofit, DataStore, dan Coroutines


# 26 Desember 2026
## Lapisan Data (Remote API & Local Storage)

- Kontrak Endpoint Jaringan (API Service): mendefinisikan endpoint auth (register, login, refresh), profil (getProfile, updateProfile), step log CRUD, daily reminders, dan achievement badges.
- Konfigurasi Klien HTTP (RetrofitClient): menyiapkan interceptor autentikasi dan logging untuk koneksi API.
- Penyimpanan & Laporan Lokal (LocalFileHelper): mengelola direktori laporan internal, ekspor CSV step log, daftar file laporan, dan pembacaan isi file (readFileContent).
