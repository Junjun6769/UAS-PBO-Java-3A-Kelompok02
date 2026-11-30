package model;

/**
 * Data satu baris transaksi di tabel bookings.
 * Dipakai untuk struk, dashboard, dan halaman riwayat.
 */
public class Transaksi {
    private final int id;
    private final String nama;
    private final String lapangan;
    private final String tanggal;
    private final String hari;
    private final String jam;
    private final String tipe;
    private final String status;
    private final double total;
    private final double bayar;
    private final double sisa;

    public Transaksi(int id, String nama, String lapangan, String tanggal, String hari,
                     String jam, String tipe, String status,
                     double total, double bayar, double sisa) {
        this.id = id;
        this.nama = nama;
        this.lapangan = lapangan;
        this.tanggal = tanggal;
        this.hari = hari;
        this.jam = jam;
        this.tipe = tipe;
        this.status = status;
        this.total = total;
        this.bayar = bayar;
        this.sisa = sisa;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getLapangan() { return lapangan; }
    public String getTanggal() { return tanggal; }
    public String getHari() { return hari; }
    public String getJam() { return jam; }
    public String getTipe() { return tipe; }
    public String getStatus() { return status; }
    public double getTotal() { return total; }
    public double getBayar() { return bayar; }
    public double getSisa() { return sisa; }

    public boolean isLunas() {
        return "LUNAS".equalsIgnoreCase(status);
    }

    /** "Futsal - Lapangan A" menjadi "Futsal". */
    public String getJenis() {
        int i = lapangan.indexOf(" - ");
        return i > 0 ? lapangan.substring(0, i) : lapangan;
    }
}
