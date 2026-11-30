package util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.Locale;

/**
 * Warna, font, dan helper tampilan yang dipakai bersama oleh semua halaman.
 */
public final class Tema {
    private Tema() {}

    public static final Color PRIMARY = Color.decode("#5B7B7A");
    public static final Color BACKGROUND = Color.decode("#E0F2E9");
    public static final Color CARD = new Color(255, 255, 255);
    public static final Color SUCCESS = Color.decode("#3C887E");
    public static final Color DANGER = Color.decode("#A17C6B");
    public static final Color WARNING = Color.decode("#CEB5A7");
    public static final Color BORDER = new Color(195, 218, 207);
    public static final Color SIDEBAR = Color.decode("#46635F");
    public static final Color TEXT_DARK = new Color(45, 65, 64);
    public static final Color TEXT_MUTED = new Color(101, 125, 123);

    public static final Font MAIN = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    /** Contoh: 240000 menjadi "Rp 240.000". */
    public static String rupiah(double nilai) {
        return "Rp " + String.format(new Locale("id", "ID"), "%,.0f", nilai);
    }

    public static void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /** Kartu putih dengan judul di atas, sama seperti kartu di halaman booking. */
    public static JPanel kartu(String judul) {
        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(20, 20, 20, 20)));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(TEXT_DARK);
        card.add(lbl, BorderLayout.NORTH);
        return card;
    }

    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void styleTable(JTable tabel) {
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.setRowHeight(30);
        tabel.setShowVerticalLines(false);
        tabel.setSelectionBackground(BACKGROUND);
        tabel.setSelectionForeground(new Color(30, 45, 45));
        JTableHeader header = tabel.getTableHeader();
        header.setBackground(BACKGROUND);
        header.setForeground(TEXT_DARK);
        header.setFont(BOLD);
        header.setPreferredSize(new Dimension(100, 35));
    }
}
