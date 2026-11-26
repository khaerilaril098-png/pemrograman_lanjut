package rental;

import rental.gui.AppTheme;
import rental.gui.LoginFrame;
import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.model.Pelanggan;
import rental.model.PromoDiskon;
import rental.service.RentalManager;

import javax.swing.*;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        // Konfigurasi Antialiasing agar seluruh teks dan angka tajam dan jernih
        AppTheme.applyAntiAliasing();

        // Terapkan Look and Feel Sistem
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ignored) {}

        // Inisialisasi Service Manager
        RentalManager manager = new RentalManager();

        // Coba muat data dari MySQL XAMPP jika database tersedia
        boolean loadedFromDb = manager.loadFromDatabaseIfAvailable();

        // Jika database belum ada isinya atau MySQL belum dinyalakan, gunakan data default
        if (!loadedFromDb && manager.getDaftarKendaraan().isEmpty()) {
            initSampleData(manager);
        }

        // Tampilkan Form Login Admin terlebih dahulu
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(manager);
            loginFrame.setVisible(true);
        });
    }

    private static void addSampleKendaraan(RentalManager manager, Kendaraan k) {
        k.setGambarPath("uploads/kendaraan/" + k.getNoPlat().replace(' ', '_') + ".jpg");
        manager.tambahKendaraan(k);
    }

    private static void initSampleData(RentalManager manager) {
        try {
            // Data Kendaraan Motor
            addSampleKendaraan(manager, new Motor("DD 1234 XY", "Honda Vario 160", 85000, 160, "Matic"));
            addSampleKendaraan(manager, new Motor("DD 2345 AB", "Yamaha NMAX", 100000, 155, "Matic"));
            addSampleKendaraan(manager, new Motor("DD 3456 BC", "Honda Beat", 65000, 110, "Matic"));
            addSampleKendaraan(manager, new Motor("DD 4567 CD", "Honda Supra X", 70000, 125, "Manual"));
            addSampleKendaraan(manager, new Motor("DD 5678 DE", "Kawasaki KLX", 120000, 150, "Manual"));

            // Data Kendaraan Mobil
            addSampleKendaraan(manager, new Mobil("DD 8899 ZZ", "Toyota Avanza", 350000, 7, "Manual"));
            addSampleKendaraan(manager, new Mobil("DD 9900 AA", "Daihatsu Xenia", 325000, 7, "Manual"));
            addSampleKendaraan(manager, new Mobil("DD 1100 BB", "Honda Brio", 300000, 5, "Matic"));
            addSampleKendaraan(manager, new Mobil("DD 2200 CC", "Suzuki Ertiga", 375000, 7, "Manual"));
            addSampleKendaraan(manager, new Mobil("DD 3300 DD", "Toyota Innova", 500000, 7, "Matic"));

            // Data Pelanggan
            manager.tambahPelanggan(new Pelanggan("PLG-01", "Budi Santoso", "081234567890", "7371011205920001", "Jl. Pettarani No. 12, Makassar"));
            manager.tambahPelanggan(new Pelanggan("PLG-02", "Siti Rahma", "081200000002", "7371024808950002", "Jl. Sultan Alauddin No. 45, Makassar"));
            manager.tambahPelanggan(new Pelanggan("PLG-03", "Andi Pratama", "081200000003", "7371031503900003", "Jl. Urip Sumoharjo No. 88, Makassar"));
            manager.tambahPelanggan(new Pelanggan("PLG-04", "Dewi Lestari", "081200000004", "7371046111940004", "Jl. Perintis Kemerdekaan KM 9, Makassar"));
            manager.tambahPelanggan(new Pelanggan("PLG-05", "Rizky Saputra", "081200000005", "7371052207960005", "Jl. Hertasning Baru No. 21, Makassar"));

            // Data Promo & Diskon Berjangka Waktu
            int tahun = LocalDate.now().getYear();
            manager.tambahPromo(new PromoDiskon("SEWA3HR", "Diskon Sewa >= 3 Hari", 10, 3,
                    LocalDate.of(tahun, 1, 1), LocalDate.of(tahun, 12, 31), true));
            manager.tambahPromo(new PromoDiskon("WEEKLY20", "Paket Mingguan >= 7 Hari", 20, 7,
                    LocalDate.of(tahun, 1, 1), LocalDate.of(tahun, 12, 31), true));
            manager.tambahPromo(new PromoDiskon("LIBURAN15", "Promo Libur Akhir Tahun", 15, 1,
                    LocalDate.of(tahun, 12, 20), LocalDate.of(tahun, 12, 31), true));

            // Transaksi Awal (3 Aktif, 2 Selesai)
            manager.buatTransaksi("TRX-01", "PLG-01", "DD 1234 XY", 3);
            manager.buatTransaksi("TRX-02", "PLG-02", "DD 8899 ZZ", 2);
            manager.buatTransaksi("TRX-03", "PLG-03", "DD 2345 AB", 4);
            manager.buatTransaksi("TRX-04", "PLG-04", "DD 9900 AA", 1);
            manager.prosesPengembalian("TRX-04");
            manager.buatTransaksi("TRX-05", "PLG-05", "DD 3456 BC", 2);
            manager.prosesPengembalian("TRX-05");
        } catch (Exception e) {
            System.err.println("Gagal memuat sample data: " + e.getMessage());
        }
    }
}
