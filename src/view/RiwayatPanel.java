package view;

import model.Transaksi;
import database.DatabaseHelper;
import util.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Riwayat: seluruh transaksi dengan pencarian, filter status dan tanggal,
 * pelunasan DP, cetak struk, dan ekspor CSV.
 */
public class RiwayatPanel extends JPanel {
    private final JTextField txtCari = new JTextField(14);
    private final JTextField txtDari = new JTextField(8);
    private final JTextField txtSampai = new JTextField(8);
    private final JComboBox<String> cbStatus =
        new JComboBox<>(new String[]{"Semua status", "LUNAS", "DP (belum lunas)"});
    private final DefaultTableModel model = Tema.modelTabel(
        "No", "Tanggal", "Nama", "Lapangan", "Hari", "Jam", "Total", "Status");
    private final JTable tabel = new JTable(model);
    private final JLabel lblRingkasan = new JLabel(" ");
    private List<Transaksi> data = new ArrayList<>();

    public RiwayatPanel() {
        setLayout(new BorderLayout());
        setBackground(Tema.BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel kartu = Tema.kartu("Riwayat Transaksi");

        // baris filter
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setBackground(Tema.CARD);
        filter.add(label("Cari:"));
        filter.add(txtCari);
        filter.add(label("Status:"));
        filter.add(cbStatus);
        filter.add(label("Dari:"));
        filter.add(txtDari);
        filter.add(label("Sampai:"));
        filter.add(txtSampai);
        txtDari.setToolTipText("Format yyyy-MM-dd, contoh 2026-11-01");
        txtSampai.setToolTipText("Format yyyy-MM-dd, contoh 2026-11-30");

        JButton btnCari = new JButton("Cari");
        Tema.styleButton(btnCari, Tema.PRIMARY);
        btnCari.setPreferredSize(new Dimension(80, 30));
        btnCari.addActionListener(e -> cari());
        JButton btnReset = new JButton("Reset");
        Tema.styleButton(btnReset, Tema.DANGER);
        btnReset.setPreferredSize(new Dimension(80, 30));
        btnReset.addActionListener(e -> reset());
        filter.add(btnCari);
        filter.add(btnReset);
        txtCari.addActionListener(e -> cari());

        // tabel
        Tema.styleTable(tabel);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(70);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(7).setPreferredWidth(160);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel tengah = new JPanel(new BorderLayout(0, 12));
        tengah.setBackground(Tema.CARD);
        tengah.add(filter, BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);
        kartu.add(tengah, BorderLayout.CENTER);

        // baris aksi
        JButton btnLunasi = new JButton("Lunasi DP Terpilih");
        Tema.styleButton(btnLunasi, Tema.SUCCESS);
        btnLunasi.setPreferredSize(new Dimension(190, 36));
        btnLunasi.addActionListener(e -> lunasi());
        JButton btnStruk = new JButton("Cetak Struk");
        Tema.styleButton(btnStruk, Tema.PRIMARY);
        btnStruk.setPreferredSize(new Dimension(130, 36));
        btnStruk.addActionListener(e -> cetakStruk());
        JButton btnCsv = new JButton("Ekspor CSV");
        Tema.styleButton(btnCsv, Tema.WARNING);
        btnCsv.setForeground(new Color(45, 35, 30));
        btnCsv.setPreferredSize(new Dimension(130, 36));
        btnCsv.addActionListener(e -> eksporCsv());

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aksi.setBackground(Tema.CARD);
        aksi.add(btnLunasi);
        aksi.add(btnStruk);
        aksi.add(btnCsv);

        lblRingkasan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRingkasan.setForeground(Tema.PRIMARY);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setBackground(Tema.CARD);
        bawah.add(lblRingkasan, BorderLayout.NORTH);
        bawah.add(aksi, BorderLayout.SOUTH);
        kartu.add(bawah, BorderLayout.SOUTH);

        add(kartu, BorderLayout.CENTER);
    }

    public void refresh() {
        cari();
    }

    private void cari() {
        String dari = txtDari.getText().trim();
        String sampai = txtSampai.getText().trim();
        if ((!dari.isEmpty() && !dari.matches("\\d{4}-\\d{2}-\\d{2}"))
            || (!sampai.isEmpty() && !sampai.matches("\\d{4}-\\d{2}-\\d{2}"))) {
            JOptionPane.showMessageDialog(this,
                "Format tanggal harus yyyy-MM-dd, contoh 2026-11-25.",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = "SEMUA";
        if (cbStatus.getSelectedIndex() == 1) status = "LUNAS";
        else if (cbStatus.getSelectedIndex() == 2) status = "DP";

        List<Transaksi> hasil = DatabaseHelper.cariTransaksi(
            txtCari.getText().trim(), status,
            dari.isEmpty() ? "1000-01-01" : dari,
            sampai.isEmpty() ? "9999-12-31" : sampai);
        isiTabel(hasil);
    }

    /** Mengisi tabel dari daftar transaksi. Dipisah agar mudah diuji. */
    public void isiTabel(List<Transaksi> hasil) {
        data = hasil;
        model.setRowCount(0);
        double pendapatan = 0;
        for (Transaksi t : data) {
            model.addRow(new Object[]{
                String.format("#%05d", t.getId()), t.getTanggal(), t.getNama(),
                t.getLapangan().replace("Lapangan ", ""), t.getHari(), t.getJam(),
                Tema.rupiah(t.getTotal()), t.getStatus()
            });
            pendapatan += t.getBayar();
        }
        lblRingkasan.setText(data.size() + " transaksi  |  Pendapatan diterima: " + Tema.rupiah(pendapatan));
    }

    private void reset() {
        txtCari.setText("");
        txtDari.setText("");
        txtSampai.setText("");
        cbStatus.setSelectedIndex(0);
        cari();
    }

    private Transaksi terpilih() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris transaksi terlebih dahulu!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return data.get(row);
    }

    private void lunasi() {
        Transaksi t = terpilih();
        if (t == null) return;
        if (t.isLunas()) {
            JOptionPane.showMessageDialog(this, "Transaksi ini sudah berstatus LUNAS!",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Konfirmasi pelunasan untuk:\n" +
            "Nama: " + t.getNama() + "\n" +
            "Lapangan: " + t.getLapangan() + " (" + t.getJam() + ")\n" +
            "Sisa bayar: " + Tema.rupiah(t.getSisa()) + "\n\n" +
            "Ubah status menjadi LUNAS?",
            "Konfirmasi Pelunasan DP", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        if (DatabaseHelper.lunasiBooking(t.getId())) {
            JOptionPane.showMessageDialog(this, "Pelunasan berhasil! Status transaksi sekarang LUNAS.",
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
            cari();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui status pelunasan di database!",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakStruk() {
        Transaksi t = terpilih();
        if (t == null) return;
        new StrukDialog(SwingUtilities.getWindowAncestor(this), t).setVisible(true);
    }

    private void eksporCsv() {
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan riwayat sebagai CSV");
        chooser.setSelectedFile(new File("riwayat_transaksi.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
            out.print('﻿');   // agar Excel membaca UTF-8 dengan benar
            out.println("No,Tanggal,Nama,Lapangan,Hari,Jam,Total,Dibayar,Sisa,Status");
            for (Transaksi t : data) {
                out.println(String.join(",",
                    String.valueOf(t.getId()), csv(t.getTanggal()), csv(t.getNama()),
                    csv(t.getLapangan()), csv(t.getHari()), csv(t.getJam()),
                    String.valueOf((long) t.getTotal()), String.valueOf((long) t.getBayar()),
                    String.valueOf((long) t.getSisa()), csv(t.getStatus())));
            }
            JOptionPane.showMessageDialog(this, "Data tersimpan di:\n" + file.getAbsolutePath(),
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String csv(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"")) + "\"";
    }

    private static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.BOLD);
        l.setForeground(new Color(65, 85, 84));
        return l;
    }
}
