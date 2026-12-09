# Rental Bormmm - Java Swing GUI (MySQL Edition) 🚗💨

Aplikasi antarmuka grafis (**Java Swing**) untuk sistem manajemen rental kendaraan (**Rental Bormmm Makassar**) dengan tema visual **Biru & Putih** yang bersih, bebas dari karakter/tulisan rusak (*anti-aliasing & UTF-8*), terintegrasi dengan database **MySQL** (melalui **Docker**, **Laragon**, maupun **XAMPP**), serta dilengkapi dengan **Panel Login Admin**.

---

## 🔑 Akun Login Default Admin
- **Username:** `admin`
- **Password:** `admin123`

*(Data akun ini tersimpan di tabel `admin` pada database MySQL dan dapat diubah sesuai kebutuhan).*

---

## 🐳 Opsi Database Menggunakan Docker (Rekomendasi Tanpa XAMPP/Laragon)

Jika laptop Anda memiliki **Docker Desktop**, Anda tidak perlu menginstal atau membuka XAMPP/Laragon sama sekali:

1. **Nyalakan Database:**
   ```bash
   docker compose up -d
   ```
   MySQL 8.4 dan phpMyAdmin akan otomatis berjalan, dan database `rental_bormmm` langsung terimpor otomatis.
2. **Kelola Database via Web Browser (Opsional):**
   - Kunjungi: [http://localhost:8080](http://localhost:8080) (phpMyAdmin web UI).
3. **Matikan Database (Jika sudah selesai):**
   ```bash
   docker compose down
   ```

---

## 🛠️ Opsi Database Menggunakan XAMPP / Laragon

Ikuti langkah mudah berikut untuk menghubungkan aplikasi ke MySQL lokal di XAMPP atau Laragon:

### 1. Jalankan Service MySQL
- **Laragon:** Buka Laragon dan klik **`Start All`** (atau jalankan service **MySQL** pada port `3306`).
- **XAMPP:** Buka **XAMPP Control Panel** (`C:\xampp\xampp-control.exe`), lalu klik **`Start`** pada baris **MySQL** (dan opsional **Apache** jika ingin membuka phpMyAdmin web).

### 2. Buat & Impor Database `rental_bormmm`
Pilih salah satu dari 2 cara termudah berikut:

- **Cara A (Otomatis 1-Klik - Disarankan):**  
  Cukup klik 2x file **`setup_database.bat`** di folder ini. Script akan otomatis mendeteksi container Docker yang aktif atau MySQL lokal (Laragon/XAMPP/PATH), lalu membuat database `rental_bormmm` dan mengimpor seluruh tabel beserta data awal.

- **Cara B (Manual via phpMyAdmin di Browser):**  
  1. Buka browser dan kunjungi: [http://localhost/phpmyadmin/](http://localhost/phpmyadmin/)
  2. Klik menu **New** (Baru) di bilah kiri, beri nama basis data: `rental_bormmm`, lalu klik **Create**.
  3. Pilih database `rental_bormmm`, lalu klik tab **Import** di bagian atas.
  4. Klik **Choose File** / Telusuri file, lalu pilih file `database.sql` yang ada di folder ini.
  5. Gulir ke bawah dan klik tombol **Import** / **Go**.

---

## 🚀 Cara Menjalankan Aplikasi

1. **Jalankan Aplikasi:**
   - Cukup klik 2x file **`run.bat`**, atau
   - Klik 2x file **`RentalBormmm.jar`**.
2. **Masuk ke Sistem:**
   - Jendela **Login Admin** akan muncul.
   - Masukkan Username: `admin` dan Password: `admin123`.
   - Klik **Masuk ke Sistem**.
3. **Mulai Mengelola Rental:**
   - **Dashboard** menampilkan ringkasan armada, transaksi aktif, dan total pendapatan.
   - Gunakan menu operasional **Kasir & Sewa Baru** (`KasirPanel`) dan **Transaksi & Pengembalian** (`TransaksiPanel`), serta menu data master **Data Kendaraan** (`KendaraanPanel`), **Data Pelanggan** (`PelangganPanel`), dan **Promo & Diskon** (`PromoPanel`).
   - Tersedia juga tombol **Ubah Password** dan **Logout** di bagian bawah sidebar kiri.

---

## ⚙️ Konfigurasi Environment & Aplikasi (`.env` & `config.properties`)

Pengaturan koneksi database dan aplikasi dipusatkan pada dua file konfigurasi:
- **`.env`** *(template tersedia di `.env.example`)*: Menyimpan kredensial dan port (`DB_HOST`, `DB_PORT=3308|3306`, `DOCKER_DB_PORT=3308`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `MYSQL_ALLOW_EMPTY_PASSWORD`, `PMA_PORT`).
  - **Auto-deteksi Port (`3308|3306`)**: Aplikasi memprioritaskan **Docker** (`3308`) dan otomatis fallback ke **Laragon/XAMPP** (`3306`) jika aktif — tanpa bentrok port dan tanpa perlu edit `.env` saat berpindah.
- **`config.properties`**: Menyimpan pengaturan aplikasi dan parameter JDBC tambahan (`app.name`, `app.address`, `db.useSSL`, `db.allowPublicKeyRetrieval`, `db.serverTimezone`).

---

## 🗂️ Struktur File Proyek
```text
pemrograman_lanjut/
├── backups/                      # Snapshot backup SQL database
├── bin/                          # Bytecode Java (.class)
├── lib/
│   └── mysql-connector-j.jar     # Driver JDBC MySQL
├── src/
│   └── rental/
│       ├── Main.java             # Entry Point & inisialisasi antialiasing
│       ├── config/               # AppConfig (Pembaca .env & config.properties)
│       ├── model/                # Kendaraan, Mobil, Motor, Pelanggan, PromoDiskon, TransaksiRental
│       ├── service/              # DatabaseConnection, AuthService, RentalRepository, RentalManager
│       └── gui/                  # AppTheme, LoginFrame, MainFrame, DashboardPanel, KasirPanel, KendaraanPanel, PelangganPanel, PromoPanel, TransaksiPanel
├── uploads/                      # Folder gambar kendaraan (uploads/kendaraan/)
├── .env                          # Variabel environment (DB & Docker)
├── .env.example                  # Template variabel environment
├── .gitignore                    # Daftar file/folder yang diabaikan Git
├── config.properties             # Konfigurasi aplikasi & parameter JDBC
├── docker-compose.yml            # Konfigurasi kontainer MySQL & phpMyAdmin
├── database.sql                  # Skema database & tabel MySQL
├── setup_database.bat            # Script otomatis impor database ke Docker / Laragon / XAMPP
├── build.bat                     # Script kompilasi ulang project (UTF-8)
├── run.bat                       # Script menjalankan aplikasi
├── RentalBormmm.jar              # Standalone executable JAR (hasil build)
└── README.md
```
