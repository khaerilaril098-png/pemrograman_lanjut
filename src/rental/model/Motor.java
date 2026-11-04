package rental.model;

public class Motor extends Kendaraan {
    private int kapasitasMesin;
    private String jenisTransmisi;

    public Motor(String noPlat, String merk, long tarifPerHari, int kapasitasMesin, String jenisTransmisi) {
        super(noPlat, merk, tarifPerHari);
        if (kapasitasMesin <= 0) {
            throw new IllegalArgumentException("Kapasitas mesin harus lebih dari nol.");
        }
        if (jenisTransmisi == null || jenisTransmisi.trim().isEmpty()) {
            throw new IllegalArgumentException("Transmisi wajib diisi.");
        }
        this.kapasitasMesin = kapasitasMesin;
        this.jenisTransmisi = jenisTransmisi.trim();
    }

    public void ubahData(String merk, long tarifPerHari, int kapasitasMesin, String jenisTransmisi) {
        if (kapasitasMesin <= 0) {
            throw new IllegalArgumentException("Kapasitas mesin harus lebih dari nol.");
        }
        if (jenisTransmisi == null || jenisTransmisi.trim().isEmpty()) {
            throw new IllegalArgumentException("Transmisi wajib diisi.");
        }
        super.ubahData(merk, tarifPerHari);
        this.kapasitasMesin = kapasitasMesin;
        this.jenisTransmisi = jenisTransmisi.trim();
    }

    public int getKapasitasMesin() { return kapasitasMesin; }
    public String getJenisTransmisi() { return jenisTransmisi; }

    @Override
    public String getJenis() { return "Motor"; }

    @Override
    public String getDetailKhusus() {
        return kapasitasMesin + " cc | Transmisi: " + jenisTransmisi;
    }

    @Override
    public String tampilkanInfo() {
        return "[MOTOR] Plat: " + getNoPlat() + " | Merk: " + getMerk() + " | Spesifikasi: " + getDetailKhusus() + " | Tarif: Rp" + getTarifPerHari() + "/hari | Status: " + (isTersedia() ? "Tersedia" : "Sedang Disewa");
    }
}
