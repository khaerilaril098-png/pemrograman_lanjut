package rental.config;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Pengelola konfigurasi terpusat aplikasi.
 * Membaca pengaturan dari file ".env" dan "config.properties",
 * dengan fallback ke nilai default jika file tidak ditemukan.
 */
public final class AppConfig {
    private static final Map<String, String> ENV_VARS = new HashMap<>();
    private static final Properties APP_PROPS = new Properties();

    static {
        loadConfigProperties();
        loadEnvFile();
    }

    private AppConfig() {
        // Utility class
    }

    private static void loadConfigProperties() {
        Path configPath = Paths.get("config.properties");
        if (!Files.exists(configPath)) {
            return;
        }
        try (InputStreamReader reader = new InputStreamReader(
                new FileInputStream(configPath.toFile()), StandardCharsets.UTF_8)) {
            APP_PROPS.load(reader);
        } catch (IOException e) {
            System.err.println("Peringatan: Gagal membaca config.properties (" + e.getMessage() + ")");
        }
    }

    private static void loadEnvFile() {
        Path envPath = Paths.get(".env");
        if (!Files.exists(envPath)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(envPath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eqIdx = trimmed.indexOf('=');
                if (eqIdx <= 0) {
                    continue;
                }
                String key = trimmed.substring(0, eqIdx).trim();
                String val = trimmed.substring(eqIdx + 1).trim();

                // Hapus tanda kutip pembungkus jika ada ("..." atau '...')
                if (val.length() >= 2 &&
                        ((val.startsWith("\"") && val.endsWith("\"")) ||
                        (val.startsWith("'") && val.endsWith("'")))) {
                    val = val.substring(1, val.length() - 1);
                }
                ENV_VARS.put(key, val);
            }
        } catch (IOException e) {
            System.err.println("Peringatan: Gagal membaca .env (" + e.getMessage() + ")");
        }
    }

    private static String getEnv(String key, String defaultValue) {
        String sysEnv = System.getenv(key);
        if (sysEnv != null) {
            return sysEnv;
        }
        if (ENV_VARS.containsKey(key)) {
            return ENV_VARS.get(key);
        }
        return defaultValue;
    }

    private static String getProp(String key, String defaultValue) {
        return APP_PROPS.getProperty(key, defaultValue);
    }

    public static String getDbHost() {
        return getEnv("DB_HOST", "localhost");
    }

    public static String getDbPort() {
        List<String> ports = getDbPorts();
        return ports.isEmpty() ? "3306" : ports.get(0);
    }

    public static List<String> getDbPorts() {
        String rawPorts = getEnv("DB_PORT", "3306|3308");
        List<String> ports = new ArrayList<>();
        for (String part : rawPorts.split("[|,]")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                ports.add(trimmed);
            }
        }
        if (ports.isEmpty()) {
            ports.add("3306");
        }
        return Collections.unmodifiableList(ports);
    }

    public static String getDbName() {
        return getEnv("DB_NAME", "rental_bormmm");
    }

    public static String getDbUser() {
        return getEnv("DB_USER", "root");
    }

    public static String getDbPassword() {
        return getEnv("DB_PASSWORD", "");
    }

    public static String getDbUrl() {
        return getDbUrl(getDbPort());
    }

    public static String getDbUrl(String port) {
        String useSSL = getProp("db.useSSL", "false");
        String allowPublicKeyRetrieval = getProp("db.allowPublicKeyRetrieval", "true");
        String serverTimezone = getProp("db.serverTimezone", "UTC");

        return String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=%s&allowPublicKeyRetrieval=%s&serverTimezone=%s&connectTimeout=1500",
                getDbHost(), port, getDbName(),
                useSSL, allowPublicKeyRetrieval, serverTimezone
        );
    }

    public static String getDefaultAdminUser() {
        return getEnv("DEFAULT_ADMIN_USER", "admin");
    }

    public static String getDefaultAdminPass() {
        return getEnv("DEFAULT_ADMIN_PASS", "admin123");
    }

    public static String getAppName() {
        return getProp("app.name", "Rental Bormmm Makassar");
    }

    public static String getAppAddress() {
        return getProp("app.address", "Jl. Sungai Saddang Baru Makassar");
    }
}
