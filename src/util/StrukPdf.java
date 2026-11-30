package util;

import model.Transaksi;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Menyusun isi struk dan menulisnya ke file PDF.
 * PDF dibuat langsung dari kode (font Courier bawaan PDF), jadi tidak butuh library tambahan.
 */
public class StrukPdf {
    /** Jumlah karakter per baris struk. */
    private static final int LEBAR = 34;
    private static final int LEBAR_LABEL = 10;

    /** Isi struk, satu elemen per baris. Dipakai oleh preview, PDF, dan printer. */
    public static List<String> buatBaris(Transaksi t) {
        List<String> baris = new ArrayList<>();
        baris.add(tengah("JUNDID SPORTS"));
        baris.add(tengah("Struk Pemesanan Lapangan"));
        baris.add(garis());
        tambah(baris, "Transaksi", String.format("#%05d", t.getId()));
        tambah(baris, "Tanggal", t.getTanggal());
        tambah(baris, "Dicetak", new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()));
        tambah(baris, "Nama", t.getNama());
        tambah(baris, "Lapangan", t.getLapangan());
        tambah(baris, "Hari", t.getHari());
        tambahDaftar(baris, "Jam", t.getJam().split(",\\s*"));   // satu rentang jam per baris
        baris.add(garis());
        tambah(baris, "Total", Tema.rupiah(t.getTotal()));
        tambah(baris, "Dibayar", Tema.rupiah(t.getBayar()));
        tambah(baris, "Sisa", Tema.rupiah(t.getSisa()));
        tambah(baris, "Status", t.getStatus());
        baris.add(garis());
        baris.add(tengah("Terima kasih"));
        baris.add(tengah("Simpan struk ini sebagai bukti"));
        return baris;
    }

    /** Menyimpan struk sebagai file PDF. */
    public static void simpan(Transaksi t, File file) throws IOException {
        byte[] data = buatPdf(buatBaris(t));
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
        }
    }

    // ---------- penyusunan teks ----------

    private static String garis() {
        return "-".repeat(LEBAR);
    }

    private static String tengah(String teks) {
        int spasi = Math.max(0, (LEBAR - teks.length()) / 2);
        return " ".repeat(spasi) + teks;
    }

    private static void tambah(List<String> baris, String label, String nilai) {
        List<String> bagian = bungkus(nilai == null ? "" : nilai, LEBAR - LEBAR_LABEL - 2);
        String awal = String.format("%-" + LEBAR_LABEL + "s: ", label);
        String lanjut = " ".repeat(LEBAR_LABEL + 2);
        for (int i = 0; i < bagian.size(); i++) {
            baris.add((i == 0 ? awal : lanjut) + bagian.get(i));
        }
    }

    private static void tambahDaftar(List<String> baris, String label, String[] item) {
        String lanjut = " ".repeat(LEBAR_LABEL + 2);
        for (int i = 0; i < item.length; i++) {
            String awal = i == 0 ? String.format("%-" + LEBAR_LABEL + "s: ", label) : lanjut;
            baris.add(awal + item[i]);
        }
    }

    /** Memotong teks panjang per kata agar muat dalam satu baris struk. */
    private static List<String> bungkus(String teks, int lebar) {
        List<String> hasil = new ArrayList<>();
        StringBuilder sekarang = new StringBuilder();
        for (String kata : teks.split(" ")) {
            while (kata.length() > lebar) {
                if (sekarang.length() > 0) {
                    hasil.add(sekarang.toString());
                    sekarang.setLength(0);
                }
                hasil.add(kata.substring(0, lebar));
                kata = kata.substring(lebar);
            }
            if (sekarang.length() + kata.length() + (sekarang.length() > 0 ? 1 : 0) > lebar) {
                hasil.add(sekarang.toString());
                sekarang.setLength(0);
            }
            if (sekarang.length() > 0) sekarang.append(' ');
            sekarang.append(kata);
        }
        hasil.add(sekarang.toString());
        return hasil;
    }

    // ---------- penulisan PDF ----------

    private static byte[] buatPdf(List<String> baris) throws IOException {
        final int lebarHalaman = 226;                       // sekitar 80 mm
        final int tinggiHalaman = Math.max(200, baris.size() * 12 + 70);

        StringBuilder isi = new StringBuilder();
        isi.append("BT\n/F1 9 Tf\n12 TL\n14 ").append(tinggiHalaman - 34).append(" Td\n");
        for (String b : baris) {
            isi.append('(').append(escape(b)).append(") Tj\nT*\n");
        }
        isi.append("ET\n");
        byte[] stream = isi.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int[] offset = new int[6];
        tulis(out, "%PDF-1.4\n");

        offset[1] = out.size();
        tulis(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        offset[2] = out.size();
        tulis(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        offset[3] = out.size();
        tulis(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + lebarHalaman + " " + tinggiHalaman
            + "] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");
        offset[4] = out.size();
        tulis(out, "4 0 obj\n<< /Length " + stream.length + " >>\nstream\n");
        out.write(stream);
        tulis(out, "endstream\nendobj\n");
        offset[5] = out.size();
        tulis(out, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>\nendobj\n");

        int xref = out.size();
        tulis(out, "xref\n0 6\n0000000000 65535 f \n");
        for (int i = 1; i <= 5; i++) {
            tulis(out, String.format(Locale.ROOT, "%010d 00000 n \n", offset[i]));
        }
        tulis(out, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void tulis(ByteArrayOutputStream out, String teks) throws IOException {
        out.write(teks.getBytes(StandardCharsets.ISO_8859_1));
    }

    /** Karakter khusus PDF di-escape, karakter non-ASCII diganti "?". */
    private static String escape(String teks) {
        StringBuilder sb = new StringBuilder();
        for (char c : teks.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c < 32 || c > 126) {
                sb.append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
