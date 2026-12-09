package rental.model;

public class Pelanggan {
    private String idPelanggan;
    private String nama;
    private String noHP;
    private String nik;
    private String alamat;

    public Pelanggan(String idPelanggan, String nama, String noHP, String nik, String alamat) {
        if (idPelanggan == null || idPelanggan.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pelanggan wajib diisi.");
        }
        this.idPelanggan = idPelanggan.trim();
        applyData(nama, noHP, nik, alamat);
    }

    public static String normalizeOptional(String value) {
        return (value == null || value.trim().isEmpty()) ? "-" : value.trim();
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getNoHP() { return noHP; }
    public String getNik() { return nik; }
    public String getAlamat() { return alamat; }

    public void ubahData(String nama, String noHP, String nik, String alamat) {
        applyData(nama, noHP, nik, alamat);
    }

    private void applyData(String nama, String noHP, String nik, String alamat) {
        if (nama == null || nama.trim().isEmpty() || noHP == null || noHP.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama dan Nomor HP Pelanggan wajib diisi.");
        }
        this.nama = nama.trim();
        this.noHP = noHP.trim();
        this.nik = normalizeOptional(nik);
        this.alamat = normalizeOptional(alamat);
    }
}
