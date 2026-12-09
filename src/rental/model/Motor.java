package rental.model;

public class Motor extends Kendaraan {
    private int kapasitasMesin;

    public Motor(String noPlat, String merk, long tarifPerHari, int kapasitasMesin, String jenisTransmisi) {
        super(noPlat, merk, tarifPerHari, jenisTransmisi);
        this.kapasitasMesin = validateKapasitasMesin(kapasitasMesin);
    }

    private static int validateKapasitasMesin(int kapasitasMesin) {
        if (kapasitasMesin <= 0) {
            throw new IllegalArgumentException("Kapasitas mesin harus lebih dari nol.");
        }
        return kapasitasMesin;
    }

    public void ubahData(String merk, long tarifPerHari, int kapasitasMesin, String jenisTransmisi) {
        validateKapasitasMesin(kapasitasMesin);
        super.ubahData(merk, tarifPerHari, jenisTransmisi);
        this.kapasitasMesin = kapasitasMesin;
    }

    public int getKapasitasMesin() { return kapasitasMesin; }

    @Override
    public String getJenis() { return "Motor"; }

    @Override
    public String getDetailKhusus() {
        return kapasitasMesin + " cc | Transmisi: " + getJenisTransmisi();
    }
}
