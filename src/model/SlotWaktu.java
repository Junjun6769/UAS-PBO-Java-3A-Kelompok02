package model;

/**
 * Kelas abstrak untuk slot waktu pemesanan.
 * Rumus tarif ditentukan oleh kelas turunan lewat method hitungTarif().
 */
public abstract class SlotWaktu {
    private String hari;
    private String jam;
    private int durasiJam;

    public SlotWaktu(String hari, String jam, int durasiJam) {
        this.hari = hari;
        this.jam = jam;
        this.durasiJam = durasiJam;
    }

    public String getHari() { return hari; }
    public String getJam() { return jam; }
    public int getDurasiJam() { return durasiJam; }

    public abstract double hitungTarif(double hargaDasar);
}
