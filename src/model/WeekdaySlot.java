package model;

/** Slot hari kerja (Senin sampai Jumat): tarif = harga dasar x durasi. */
public class WeekdaySlot extends SlotWaktu {
    public WeekdaySlot(String hari, String jam, int durasiJam) {
        super(hari, jam, durasiJam);
    }

    @Override
    public double hitungTarif(double hargaDasar) {
        return hargaDasar * getDurasiJam();
    }
}
