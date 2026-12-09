package rental.model;

import java.util.Locale;

public abstract class Kendaraan {
    public static final String STATUS_TERSEDIA = "Tersedia";
    public static final String STATUS_DIGUNAKAN = "Digunakan";

    private String noPlat;
    private String merk;
    private long tarifPerHari;
    private String jenisTransmisi;
    private boolean tersedia;
    private String gambarPath;

    public Kendaraan(String noPlat, String merk, long tarifPerHari, String jenisTransmisi) {
        if (noPlat == null || noPlat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor plat wajib diisi.");
        }
        this.noPlat = noPlat.trim().toUpperCase(Locale.ROOT);
        ubahData(merk, tarifPerHari, jenisTransmisi);
        this.tersedia = true;
    }

    private static void validateEditableFields(String merk, long tarifPerHari, String jenisTransmisi) {
        if (merk == null || merk.trim().isEmpty()) {
            throw new IllegalArgumentException("Merk wajib diisi.");
        }
        if (tarifPerHari <= 0) {
            throw new IllegalArgumentException("Tarif per hari harus lebih dari nol.");
        }
        if (jenisTransmisi == null || jenisTransmisi.trim().isEmpty()) {
            throw new IllegalArgumentException("Transmisi wajib diisi.");
        }
    }

    public String getNoPlat() { return noPlat; }
    public String getMerk() { return merk; }
    public long getTarifPerHari() { return tarifPerHari; }
    public String getJenisTransmisi() { return jenisTransmisi; }
    public boolean isTersedia() { return tersedia; }
    public String getGambarPath() { return gambarPath; }

    public void setGambarPath(String gambarPath) {
        this.gambarPath = (gambarPath == null || gambarPath.trim().isEmpty()) ? null : gambarPath.trim();
    }

    public void ubahData(String merk, long tarifPerHari, String jenisTransmisi) {
        validateEditableFields(merk, tarifPerHari, jenisTransmisi);
        this.merk = merk.trim();
        this.tarifPerHari = tarifPerHari;
        this.jenisTransmisi = jenisTransmisi.trim();
    }

    public void tandaiDisewa() { this.tersedia = false; }
    public void tandaiTersedia() { this.tersedia = true; }
    public String getStatusText() { return tersedia ? STATUS_TERSEDIA : STATUS_DIGUNAKAN; }

    public abstract String getJenis();
    public abstract String getDetailKhusus();
}
