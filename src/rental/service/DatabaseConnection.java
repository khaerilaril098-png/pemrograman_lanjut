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
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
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

    private record DbEndpoint(String port, String url) {}

    @FunctionalInterface
    interface SqlWork {
        void execute(Connection conn) throws SQLException;
    }

    private static volatile List<DbEndpoint> activeEndpoints = List.of();
    private static volatile String lastConnectionError = null;
    private static final Set<String> ensuredUrls = ConcurrentHashMap.newKeySet();

    private DatabaseConnection() {
    }

    static synchronized List<DbEndpoint> discoverEndpoints() throws SQLException {
        List<DbEndpoint> found = new ArrayList<>();
        List<String> attemptErrors = new ArrayList<>();

        for (String port : AppConfig.getDbPorts()) {
            String candidateUrl = AppConfig.getDbUrl(port);
            try (Connection conn = DriverManager.getConnection(candidateUrl, DB_USER, DB_PASS)) {
                if (isSchemaReady(conn, candidateUrl)) {
                    found.add(new DbEndpoint(port, candidateUrl));
                } else {
                    attemptErrors.add("port " + port + " (terhubung, tetapi tabel skema belum lengkap)");
                }
            } catch (SQLException e) {
                attemptErrors.add("port " + port + " (" + e.getMessage() + ")");
            }
        }

        if (found.isEmpty()) {
            activeEndpoints = List.of();
            String detail = "Database MySQL siap pakai tidak ditemukan pada port " + AppConfig.getDbPorts()
                    + ": " + String.join("; ", attemptErrors);
            lastConnectionError = detail;
            System.err.println("[DatabaseConnection] " + detail);
            throw new SQLException(detail);
        }

        activeEndpoints = List.copyOf(found);
        lastConnectionError = null;
        return activeEndpoints;
    }

    static void refreshActiveEndpoints() throws SQLException {
        discoverEndpoints();
    }

    static Connection getConnection() throws SQLException {
        List<DbEndpoint> endpoints = activeEndpoints;
        if (!endpoints.isEmpty()) {
            for (DbEndpoint ep : endpoints) {
                try {
                    Connection conn = DriverManager.getConnection(ep.url(), DB_USER, DB_PASS);
                    if (!ensuredUrls.contains(ep.url())) {
                        ensureSchemaColumns(conn, ep.url());
                    }
                    lastConnectionError = null;
                    return conn;
                } catch (SQLException ignored) {
                    // Coba endpoint cadangan atau lakukan penemuan ulang
                }
            }
        }

        endpoints = discoverEndpoints();
        DbEndpoint primary = endpoints.get(0);
        Connection conn = DriverManager.getConnection(primary.url(), DB_USER, DB_PASS);
        lastConnectionError = null;
        return conn;
    }

    static void executeWrite(SqlWork work) {
        List<DbEndpoint> endpoints;
        try {
            endpoints = activeEndpoints;
            if (endpoints.isEmpty()) {
                endpoints = discoverEndpoints();
            }
        } catch (SQLException e) {
            throw wrapDbWriteFailure(e);
        }

        try (Connection primaryConn = DriverManager.getConnection(endpoints.get(0).url(), DB_USER, DB_PASS)) {
            work.execute(primaryConn);
        } catch (Exception primaryEx) {
            // Jika primary terputus di tengah sesi, coba refresh endpoint (misal failover ke Laragon)
            try {
                endpoints = discoverEndpoints();
                try (Connection retryConn = DriverManager.getConnection(endpoints.get(0).url(), DB_USER, DB_PASS)) {
                    work.execute(retryConn);
                }
            } catch (Exception retryEx) {
                throw wrapDbWriteFailure(retryEx);
            }
        }

        mirrorEndpoints(endpoints, work);
    }

    static void mirrorToSecondary(SqlWork work) {
        List<DbEndpoint> endpoints = activeEndpoints;
        if (endpoints.size() <= 1) {
            try {
                endpoints = discoverEndpoints();
            } catch (SQLException ignored) {
                return;
            }
        }
        mirrorEndpoints(endpoints, work);
    }

    private static void mirrorEndpoints(List<DbEndpoint> endpoints, SqlWork work) {
        boolean needsRefresh = false;
        for (int i = 1; i < endpoints.size(); i++) {
            DbEndpoint mirror = endpoints.get(i);
            try (Connection mirrorConn = DriverManager.getConnection(mirror.url(), DB_USER, DB_PASS)) {
                work.execute(mirrorConn);
            } catch (Exception ex) {
                needsRefresh = true;
                System.err.println("[DatabaseConnection] Peringatan sinkronisasi ke MySQL port "
                        + mirror.port() + ": " + ex.getMessage());
            }
        }
        if (needsRefresh) {
            try {
                discoverEndpoints();
            } catch (SQLException ignored) {
            }
        }
    }

    static void setLastConnectionError(String detail) {
        lastConnectionError = detail;
    }

    static RuntimeException wrapDbWriteFailure(Exception e) {
        return new IllegalStateException("Gagal menyimpan perubahan ke database MySQL: " + e.getMessage(), e);
    }

    static void executeDelete(String sql, String key) {
        executeWrite(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, key);
                ps.executeUpdate();
            }
        });
    }

    public static String getActivePort() {
        List<DbEndpoint> endpoints = activeEndpoints;
        if (endpoints.isEmpty()) {
            return null;
        }
        if (endpoints.size() == 1) {
            return endpoints.get(0).port();
        }
        List<String> ports = new ArrayList<>(endpoints.size());
        for (DbEndpoint ep : endpoints) {
            ports.add(ep.port());
        }
        return String.join(" + ", ports);
    }

    public static String getLastConnectionError() {
        return lastConnectionError;
    }

    private static boolean isSchemaReady(Connection conn, String url) {
        String[] requiredTables = {"kendaraan", "pelanggan", "transaksi", "admin"};
        try (Statement st = conn.createStatement()) {
            for (String table : requiredTables) {
                try (ResultSet rs = st.executeQuery("SELECT 1 FROM " + table + " LIMIT 1")) {
                    rs.next();
                }
            }
            ensureSchemaColumns(conn, url);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static void ensureSchemaColumns(Connection conn, String url) {
        if (ensuredUrls.contains(url)) {
            return;
        }
        try {
            DatabaseMetaData meta = conn.getMetaData();
            String catalog = conn.getCatalog();
            for (String[] col : REQUIRED_COLUMNS) {
                ensureColumn(conn, meta, catalog, col[0], col[1], col[2]);
            }
            ensurePromoTable(conn);
            ensuredUrls.add(url);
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
