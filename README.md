# Rental Bormmm - Java Swing GUI + XAMPP MySQL Edition 🚗💨

Aplikasi antarmuka grafis (**Java Swing**) untuk sistem manajemen rental kendaraan (**Rental Bormmm Makassar**) dengan tema visual **Biru & Putih** yang bersih, bebas dari karakter/tulisan rusak (*anti-aliasing & UTF-8*), terintegrasi dengan **MySQL XAMPP**, serta dilengkapi dengan **Panel Login Admin**.

---

## 🔑 Akun Login Default Admin
- **Username:** `admin`
- **Password:** `admin123`

*(Data akun ini tersimpan di tabel `admin` pada database MySQL dan dapat diubah sesuai kebutuhan).*

---

## 🛠️ Langkah-Langkah yang Harus Dilakukan di XAMPP

Ikuti langkah mudah berikut untuk menghubungkan aplikasi ke MySQL di XAMPP:

### 1. Buka XAMPP Control Panel
- Buka aplikasi **XAMPP Control Panel** di laptop Anda (biasanya di `C:\xampp\xampp-control.exe` atau melalui menu Start Windows).

### 2. Jalankan Apache dan MySQL
- Klik tombol **`Start`** pada baris **MySQL** (hingga berstatus warna hijau / port 3306 aktif).
- *(Opsional)* Klik tombol **`Start`** pada baris **Apache** jika Anda ingin membuka antarmuka web phpMyAdmin di browser.

### 3. Buat & Impor Database `rental_bormmm`
Pilih salah satu dari 2 cara termudah berikut:

- **Cara A (Otomatis 1-Klik - Disarankan):**  
  Cukup klik 2x file **`setup_database.bat`** di folder ini. Script akan otomatis membuat database `rental_bormmm` dan mengimpor seluruh tabel beserta data awal.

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
   - Dashboard akan menampilkan ringkasan armada, transaksi, dan total pendapatan.
   - Gunakan menu **Kelola Kendaraan**, **Kelola Pelanggan**, dan **Transaksi Rental** untuk aktivitas operasional.
   - Untuk keluar, klik tombol **Logout (Keluar)** di bagian bawah sidebar kiri.

---

## 🗂️ Struktur File Proyek
```text
pemrograman_lanjut_swing/
├── bin/                          # Bytecode Java (.class)
├── lib/
│   └── mysql-connector-j.jar     # Driver JDBC MySQL
├── src/
│   └── rental/
│       ├── Main.java             # Entry Point & inisialisasi antialiasing
│       ├── model/                # Kendaraan, Mobil, Motor, Pelanggan, TransaksiRental
│       ├── service/              # RentalManager & DatabaseHelper (Koneksi MySQL)
│       └── gui/                  # LoginFrame, MainFrame, Dashboard, Kendaraan, Pelanggan, Transaksi
├── database.sql                  # Skema database & tabel MySQL
├── setup_database.bat            # Script otomatis impor database ke XAMPP
├── build.bat                     # Script kompilasi ulang project (UTF-8)
├── run.bat                       # Script menjalankan aplikasi
├── RentalBormmm.jar              # Standalone executable JAR (siap pakai)
└── README.md
```
