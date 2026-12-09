package rental;

import rental.gui.AppTheme;
import rental.gui.LoginFrame;
import rental.service.DatabaseConnection;
import rental.service.RentalManager;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Konfigurasi Antialiasing agar seluruh teks dan angka tajam dan jernih
        AppTheme.applyAntiAliasing();

        // Terapkan Look and Feel Sistem
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.err.println("Peringatan: Gagal menerapkan Look and Feel sistem (" + e.getMessage() + ")");
        }

        // Inisialisasi Service Manager
        RentalManager manager = new RentalManager();

        // Muat data wajib dari MySQL (tanpa mode dummy offline) dan tampilkan form login
        SwingUtilities.invokeLater(() -> {
            while (!manager.loadFromDatabaseIfAvailable()) {
                StringBuilder msg = new StringBuilder();
                msg.append("Tidak dapat terhubung ke database MySQL.\n");
                msg.append("Pastikan Docker/MySQL sudah dijalankan (jalankan 'docker compose up -d' di folder proyek).\n");
                String detail = DatabaseConnection.getLastConnectionError();
                if (detail != null && !detail.isBlank()) {
                    msg.append("\nDetail: ").append(detail);
                }

                int choice = JOptionPane.showOptionDialog(
                        null,
                        msg.toString(),
                        "Koneksi Database MySQL Gagal",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.ERROR_MESSAGE,
                        null,
                        new Object[]{"Coba Lagi", "Keluar"},
                        "Coba Lagi"
                );
                if (choice != 0) {
                    System.exit(1);
                    return;
                }
            }

            LoginFrame loginFrame = new LoginFrame(manager);
            loginFrame.setVisible(true);
        });
    }
}
