package view;

import model.Transaksi;
import util.StrukPdf;
import util.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.util.List;

/**
 * Jendela pratinjau struk dengan tombol Simpan PDF dan Cetak.
 */
public class StrukDialog extends JDialog {
    private final Transaksi transaksi;
    private final List<String> baris;

    public StrukDialog(Window owner, Transaksi transaksi) {
        super(owner, "Struk Pemesanan #" + String.format("%05d", transaksi.getId()), ModalityType.APPLICATION_MODAL);
        this.transaksi = transaksi;
        this.baris = StrukPdf.buatBaris(transaksi);

        getContentPane().setBackground(Tema.BACKGROUND);
        setLayout(new BorderLayout(0, 12));

        JTextArea area = new JTextArea(String.join("\n", baris));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        area.setEditable(false);
        area.setBackground(Color.WHITE);
        area.setBorder(new EmptyBorder(18, 20, 18, 20));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDER));

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Tema.BACKGROUND);
        isi.setBorder(new EmptyBorder(18, 18, 0, 18));
        isi.add(scroll, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        JButton btnPdf = new JButton("Simpan PDF");
        Tema.styleButton(btnPdf, Tema.SUCCESS);
        btnPdf.setPreferredSize(new Dimension(130, 38));
        btnPdf.addActionListener(e -> simpanPdf());

        JButton btnCetak = new JButton("Cetak");
        Tema.styleButton(btnCetak, Tema.PRIMARY);
        btnCetak.setPreferredSize(new Dimension(110, 38));
        btnCetak.addActionListener(e -> cetak());

        JButton btnTutup = new JButton("Tutup");
        Tema.styleButton(btnTutup, Tema.DANGER);
        btnTutup.setPreferredSize(new Dimension(110, 38));
        btnTutup.addActionListener(e -> dispose());

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        aksi.setBackground(Tema.BACKGROUND);
        aksi.add(btnPdf);
        aksi.add(btnCetak);
        aksi.add(btnTutup);
        add(aksi, BorderLayout.SOUTH);

        setSize(440, 560);
        setLocationRelativeTo(owner);
    }

    private void simpanPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan struk sebagai PDF");
        chooser.setSelectedFile(new File("struk_" + String.format("%05d", transaksi.getId()) + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        try {
            StrukPdf.simpan(transaksi, file);
            JOptionPane.showMessageDialog(this, "Struk tersimpan di:\n" + file.getAbsolutePath(),
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
            try {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
            } catch (Exception ignored) {
                // PDF sudah tersimpan, gagal membuka viewer tidak masalah
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan PDF: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetak() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Struk #" + transaksi.getId());
        job.setPrintable(new Printable() {
            @Override
            public int print(Graphics g, PageFormat pf, int halaman) {
                if (halaman > 0) return NO_SUCH_PAGE;
                Graphics2D g2 = (Graphics2D) g;
                g2.translate(pf.getImageableX(), pf.getImageableY());
                g2.setColor(Color.BLACK);
                g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
                int y = 16;
                for (String b : baris) {
                    g2.drawString(b, 0, y);
                    y += 13;
                }
                return PAGE_EXISTS;
            }
        });
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
