package rental.service;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import rental.config.AppConfig;

public final class DatabaseConnection {
    private static final String DB_USER = AppConfig.getDbUser();
    private static final String DB_PASS = AppConfig.getDbPassword();

    private static final String[][] REQUIRED_COLUMNS = {
        {"kendaraan", "gambar", "ALTER TABLE kendaraan ADD COLUMN gambar VARCHAR(255) DEFAULT NULL"},
        {"pelanggan", "nik", "ALTER TABLE pelanggan ADD COLUMN nik VARCHAR(30) DEFAULT '-'"},
        {"pelanggan", "alamat", "ALTER TABLE pelanggan ADD COLUMN alamat VARCHAR(255) DEFAULT '-'"},
        {"transaksi", "tanggal_kembali", "ALTER TABLE transaksi ADD COLUMN tanggal_kembali DATE DEFAULT NULL"},
        {"transaksi", "denda", "ALTER TABLE transaksi ADD COLUMN denda BIGINT NOT NULL DEFAULT 0"},
        {"transaksi", "kode_promo", "ALTER TABLE transaksi ADD COLUMN kode_promo VARCHAR(30) DEFAULT NULL"},
        {"transaksi", "diskon_persen", "ALTER TABLE transaksi ADD COLUMN diskon_persen INT NOT NULL DEFAULT 0"},
        {"transaksi", "nominal_diskon", "ALTER TABLE transaksi ADD COLUMN nominal_diskon BIGINT NOT NULL DEFAULT 0"}
    };

    private static volatile String activeDbUrl = null;
    private static volatile String activePort = null;
    private static volatile String lastConnectionError = null;
    private static volatile boolean schemaColumnsEnsured = false;

    private DatabaseConnection() {
    }

    static Connection getConnection() throws SQLException {
        if (activeDbUrl != null) {
            try {
                Connection conn = DriverManager.getConnection(activeDbUrl, DB_USER, DB_PASS);
                if (!schemaColumnsEnsured) {
                    ensureSchemaColumns(conn);
                }
                lastConnectionError = null;
                return conn;
            } catch (SQLException ignored) {
                activeDbUrl = null;
                activePort = null;
            }
        }

        List<String> attemptErrors = new ArrayList<>();
        for (String port : AppConfig.getDbPorts()) {
            String candidateUrl = AppConfig.getDbUrl(port);
            Connection conn = null;
            try {
                conn = DriverManager.getConnection(candidateUrl, DB_USER, DB_PASS);
                if (isSchemaReady(conn)) {
                    activeDbUrl = candidateUrl;
                    activePort = port;
                    lastConnectionError = null;
                    return conn;
                }
                attemptErrors.add("port " + port + " (terhubung, tetapi tabel skema belum lengkap)");
                conn.close();
            } catch (SQLException e) {
                attemptErrors.add("port " + port + " (" + e.getMessage() + ")");
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException ignoredClose) {
                    }
                }
            }
        }

        String detail = "Database MySQL siap pakai tidak ditemukan pada port " + AppConfig.getDbPorts()
                + ": " + String.join("; ", attemptErrors);
        lastConnectionError = detail;
        System.err.println("[DatabaseConnection] " + detail);
        throw new SQLException(detail);
    }

    static void setLastConnectionError(String detail) {
        lastConnectionError = detail;
    }

    static RuntimeException wrapDbWriteFailure(Exception e) {
        return new IllegalStateException("Gagal menyimpan perubahan ke database MySQL: " + e.getMessage(), e);
    }

    static void executeDelete(String sql, String key) {
        try (Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.executeUpdate();
        } catch (Exception e) {
            throw wrapDbWriteFailure(e);
        }
    }

    public static String getActivePort() {
        return activePort;
    }

    public static String getLastConnectionError() {
        return lastConnectionError;
    }

    private static boolean isSchemaReady(Connection conn) {
        String[] requiredTables = {"kendaraan", "pelanggan", "transaksi", "admin"};
        try (Statement st = conn.createStatement()) {
            for (String table : requiredTables) {
                try (ResultSet rs = st.executeQuery("SELECT 1 FROM " + table + " LIMIT 1")) {
                    rs.next();
                }
            }
            ensureSchemaColumns(conn);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static void ensureSchemaColumns(Connection conn) {
        if (schemaColumnsEnsured) {
            return;
        }
        try {
            DatabaseMetaData meta = conn.getMetaData();
            String catalog = conn.getCatalog();
            for (String[] col : REQUIRED_COLUMNS) {
                ensureColumn(conn, meta, catalog, col[0], col[1], col[2]);
            }
            ensurePromoTable(conn);
            schemaColumnsEnsured = true;
        } catch (SQLException e) {
            System.err.println("Peringatan saat migrasi kolom skema: " + e.getMessage());
        }
    }

    private static boolean columnExists(DatabaseMetaData meta, String catalog, String tableName, String columnName) throws SQLException {
        try (ResultSet rs = meta.getColumns(catalog, null, tableName, columnName)) {
            if (rs.next()) {
                return true;
            }
        }
        try (ResultSet rs = meta.getColumns(catalog, null, tableName.toUpperCase(Locale.ROOT), columnName.toUpperCase(Locale.ROOT))) {
            return rs.next();
        }
    }

    private static void ensureColumn(Connection conn, DatabaseMetaData meta, String catalog,
                                    String tableName, String columnName, String alterSql) throws SQLException {
        if (!columnExists(meta, catalog, tableName, columnName)) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(alterSql);
            }
        }
    }

    private static void ensurePromoTable(Connection conn) throws SQLException {
        String createSql = "CREATE TABLE IF NOT EXISTS `promo` (" +
                "`kode_promo` VARCHAR(30) NOT NULL PRIMARY KEY," +
                "`nama_promo` VARCHAR(100) NOT NULL," +
                "`diskon_persen` INT NOT NULL," +
                "`min_hari` INT NOT NULL DEFAULT 1," +
                "`tanggal_mulai` DATE NOT NULL," +
                "`tanggal_selesai` DATE NOT NULL," +
                "`aktif` TINYINT(1) NOT NULL DEFAULT 1" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(createSql);
        }
    }
}
