package model;

/** Slot akhir pekan (Sabtu dan Minggu): tarif = harga dasar x durasi x 1,2. */
public class WeekendSlot extends SlotWaktu {
    public WeekendSlot(String hari, String jam, int durasiJam) {
        super(hari, jam, durasiJam);
    }

    @Override
    public double hitungTarif(double hargaDasar) {
        return (hargaDasar * getDurasiJam()) * 1.20;
    }
}
