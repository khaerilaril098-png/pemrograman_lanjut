package rental.model;

public class Mobil extends Kendaraan {
    private int jumlahKursi;

    public Mobil(String noPlat, String merk, long tarifPerHari, int jumlahKursi, String jenisTransmisi) {
        super(noPlat, merk, tarifPerHari, jenisTransmisi);
        this.jumlahKursi = validateJumlahKursi(jumlahKursi);
    }

    private static int validateJumlahKursi(int jumlahKursi) {
        if (jumlahKursi <= 0) {
            throw new IllegalArgumentException("Jumlah kursi harus lebih dari nol.");
        }
        return jumlahKursi;
    }

    public void ubahData(String merk, long tarifPerHari, int jumlahKursi, String jenisTransmisi) {
        validateJumlahKursi(jumlahKursi);
        super.ubahData(merk, tarifPerHari, jenisTransmisi);
        this.jumlahKursi = jumlahKursi;
    }

    public int getJumlahKursi() { return jumlahKursi; }

    @Override
    public String getJenis() { return "Mobil"; }

    @Override
    public String getDetailKhusus() {
        return jumlahKursi + " Kursi | Transmisi: " + getJenisTransmisi();
    }
}
