package view;

import model.Transaksi;
import database.DatabaseHelper;
import util.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Halaman Dashboard: ringkasan angka, diagram pendapatan 7 hari, dan transaksi terbaru.
 */
public class DashboardPanel extends JPanel {
    private final JLabel lblPendapatan = nilaiLabel();
    private final JLabel subPendapatan = subLabel();
    private final JLabel lblBooking = nilaiLabel();
    private final JLabel subBooking = subLabel();
    private final JLabel lblDp = nilaiLabel();
    private final JLabel subDp = subLabel();
    private final JLabel lblJenis = nilaiLabel();
    private final JLabel subJenis = subLabel();

    private final BarChartPanel chart = new BarChartPanel();
    private final DefaultTableModel modelTerbaru =
        Tema.modelTabel("Tanggal", "Nama", "Lapangan", "Status");

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Tema.BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel ringkasan = new JPanel(new GridLayout(1, 4, 20, 0));
        ringkasan.setBackground(Tema.BACKGROUND);
        ringkasan.add(statCard("Pendapatan Hari Ini", lblPendapatan, subPendapatan, Tema.SUCCESS));
        ringkasan.add(statCard("Booking Hari Ini", lblBooking, subBooking, Tema.PRIMARY));
        ringkasan.add(statCard("DP Belum Lunas", lblDp, subDp, Tema.DANGER));
        ringkasan.add(statCard("Futsal / Badminton", lblJenis, subJenis, Tema.WARNING));
        add(ringkasan, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new GridLayout(1, 2, 20, 0));
        tengah.setBackground(Tema.BACKGROUND);

        JPanel kartuChart = Tema.kartu("Pendapatan 7 Hari Terakhir");
        kartuChart.add(chart, BorderLayout.CENTER);
        tengah.add(kartuChart);

        JPanel kartuTerbaru = Tema.kartu("Transaksi Terbaru");
        JTable tabel = new JTable(modelTerbaru);
        Tema.styleTable(tabel);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        kartuTerbaru.add(scroll, BorderLayout.CENTER);
        tengah.add(kartuTerbaru);

        add(tengah, BorderLayout.CENTER);
    }

    /** Mengambil data terbaru dari database lalu menampilkannya. */
    public void refresh() {
        List<Transaksi> semua = DatabaseHelper.cariTransaksi("", "SEMUA", "1000-01-01", "9999-12-31");
        tampilkan(semua, LocalDate.now());
    }

    /** Menghitung ringkasan dari daftar transaksi. Dipisah dari refresh() agar mudah diuji. */
    public void tampilkan(List<Transaksi> semua, LocalDate hariIni) {
        String hariIniStr = hariIni.toString();
        double pendapatanHariIni = 0, totalSemua = 0, sisaDp = 0;
        int bookingHariIni = 0, jumlahDp = 0, futsal = 0, badminton = 0;
        Map<String, Double> perHari = new HashMap<>();

        for (Transaksi t : semua) {
            totalSemua += t.getBayar();
            perHari.merge(t.getTanggal(), t.getBayar(), Double::sum);
            if (t.getTanggal().equals(hariIniStr)) {
                pendapatanHariIni += t.getBayar();
                bookingHariIni++;
            }
            if (!t.isLunas()) {
                jumlahDp++;
                sisaDp += t.getSisa();
            }
            if ("Futsal".equals(t.getJenis())) futsal++; else badminton++;
        }

        lblPendapatan.setText(Tema.rupiah(pendapatanHariIni));
        subPendapatan.setText("Total keseluruhan " + Tema.rupiah(totalSemua));
        lblBooking.setText(bookingHariIni + " transaksi");
        subBooking.setText(semua.size() + " transaksi seluruhnya");
        lblDp.setText(jumlahDp + " transaksi");
        subDp.setText("Sisa tagihan " + Tema.rupiah(sisaDp));
        lblJenis.setText(futsal + " / " + badminton);
        subJenis.setText("Jumlah booking per olahraga");

        List<String> label = new ArrayList<>();
        List<Double> nilai = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
        for (int i = 6; i >= 0; i--) {
            LocalDate d = hariIni.minusDays(i);
            label.add(d.format(fmt));
            nilai.add(perHari.getOrDefault(d.toString(), 0.0));
        }
        chart.setData(label, nilai);

        modelTerbaru.setRowCount(0);
        for (int i = 0; i < Math.min(5, semua.size()); i++) {
            Transaksi t = semua.get(i);
            modelTerbaru.addRow(new Object[]{
                t.getTanggal(), t.getNama(), t.getLapangan().replace("Lapangan ", ""),
                t.isLunas() ? "LUNAS" : "DP"
            });
        }
    }

    private JPanel statCard(String judul, JLabel nilai, JLabel sub, Color aksen) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Tema.CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDER, 1),
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, aksen),
                new EmptyBorder(16, 18, 16, 18))));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblJudul.setForeground(Tema.TEXT_MUTED);
        p.add(lblJudul, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        p.add(sub, BorderLayout.SOUTH);
        return p;
    }

    private static JLabel nilaiLabel() {
        JLabel l = new JLabel("-");
        l.setFont(new Font("Segoe UI", Font.BOLD, 24));
        l.setForeground(Tema.TEXT_DARK);
        return l;
    }

    private static JLabel subLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(Tema.TEXT_MUTED);
        return l;
    }
}
