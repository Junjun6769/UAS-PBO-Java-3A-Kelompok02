package view;

import util.Tema;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Diagram batang sederhana yang digambar dengan Java2D (tanpa library).
 */
public class BarChartPanel extends JPanel {
    private List<String> label = new ArrayList<>();
    private List<Double> nilai = new ArrayList<>();

    public BarChartPanel() {
        setBackground(Tema.CARD);
        setPreferredSize(new Dimension(300, 240));
    }

    public void setData(List<String> label, List<Double> nilai) {
        this.label = label;
        this.nilai = nilai;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int kiri = 56, kanan = 10, atas = 22, bawah = 30;
        int areaW = w - kiri - kanan;
        int areaH = h - atas - bawah;
        if (nilai.isEmpty() || areaW <= 0 || areaH <= 0) {
            g2.dispose();
            return;
        }

        double maks = 0;
        for (double v : nilai) maks = Math.max(maks, v);
        double puncak = puncakBulat(maks);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();

        // garis bantu dan angka sumbu Y
        for (int i = 0; i <= 4; i++) {
            int y = atas + areaH * i / 4;
            g2.setColor(i == 4 ? Tema.BORDER.darker() : Tema.BORDER);
            g2.drawLine(kiri, y, w - kanan, y);
            String teks = singkat(puncak * (4 - i) / 4);
            g2.setColor(Tema.TEXT_MUTED);
            g2.drawString(teks, kiri - 8 - fm.stringWidth(teks), y + fm.getAscent() / 2 - 1);
        }

        int n = nilai.size();
        int slot = areaW / n;
        int lebarBar = Math.max(8, slot * 55 / 100);

        for (int i = 0; i < n; i++) {
            double v = nilai.get(i);
            int tinggiBar = (int) Math.round(areaH * (v / puncak));
            int x = kiri + i * slot + (slot - lebarBar) / 2;
            int y = atas + areaH - tinggiBar;

            if (tinggiBar > 0) {
                g2.setColor(Tema.SUCCESS);
                g2.fillRoundRect(x, y, lebarBar, tinggiBar + 6, 8, 8);
                // tutup sisi bawah yang ikut membulat
                g2.setColor(Tema.CARD);
                g2.fillRect(x - 1, atas + areaH, lebarBar + 2, 8);
                g2.setColor(Tema.BORDER.darker());
                g2.drawLine(kiri, atas + areaH, w - kanan, atas + areaH);

                String teksNilai = singkat(v);
                g2.setColor(Tema.TEXT_DARK);
                g2.drawString(teksNilai, x + (lebarBar - fm.stringWidth(teksNilai)) / 2, y - 5);
            }

            String teksLabel = label.get(i);
            g2.setColor(Tema.TEXT_MUTED);
            g2.drawString(teksLabel, x + (lebarBar - fm.stringWidth(teksLabel)) / 2, atas + areaH + 18);
        }

        if (maks <= 0) {
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            String info = "Belum ada pendapatan pada periode ini";
            int tw = g2.getFontMetrics().stringWidth(info);
            g2.setColor(Tema.TEXT_MUTED);
            g2.drawString(info, kiri + (areaW - tw) / 2, atas + areaH / 2);
        }
        g2.dispose();
    }

    /** Membulatkan nilai maksimum ke 1, 2, 5, atau 10 kali pangkat sepuluh. */
    private static double puncakBulat(double maks) {
        if (maks <= 0) return 100000;
        double pangkat = Math.pow(10, Math.floor(Math.log10(maks)));
        double f = maks / pangkat;
        double bulat = f <= 1 ? 1 : f <= 2 ? 2 : f <= 5 ? 5 : 10;
        return bulat * pangkat;
    }

    private static String singkat(double v) {
        if (v >= 1_000_000) return String.format(Locale.ROOT, "%.1fjt", v / 1_000_000);
        if (v >= 1000) return ((long) (v / 1000)) + "rb";
        return String.valueOf((long) v);
    }
}
