package id.polmed.spacepass.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

/** Tema tampilan seragam (dibuat dengan bantuan AI). */
public final class Tema {
    static final Color WINE = new Color(125, 42, 67), CREAM = new Color(250, 246, 244),
            SOFT = new Color(242, 228, 232), RED = new Color(186, 55, 55), INK = new Color(50, 38, 42);

    private Tema() {}

    public static void pasang() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // tetap memakai tampilan bawaan
        }
        FontUIResource f = new FontUIResource("Segoe UI", Font.PLAIN, 14);
        for (Object k : java.util.Collections.list(UIManager.getDefaults().keys()))
            if (k.toString().endsWith(".font")) UIManager.put(k, f);
        for (String k : new String[]{"Panel", "OptionPane", "TabbedPane", "Viewport"})
            UIManager.put(k + ".background", CREAM);
    }

    // Catatan rancangan: instanceof di sini memeriksa tipe komponen Swing (JButton, JTable, dst.) yang kelasnya
    // milik JDK sehingga tidak bisa diberi method baru. Ini penelusuran pohon tampilan, bukan pemrosesan objek domain.
    static void hias(Component c) {
        if (c instanceof JButton b && b.isContentAreaFilled() && !b.getText().isBlank()) tombol(b);
        if (c instanceof JTable t) tabel(t);
        if (c instanceof JScrollPane sp && sp.getViewport().getView() instanceof JTable t) kosong(sp, t);
        if (c instanceof JTabbedPane t) tab(t);
        if (c instanceof JTextField t)
            t.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(205, 180, 188)),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        if (c instanceof Container k)
            for (Component anak : k.getComponents()) hias(anak);
    }

    private static void tombol(JButton b) {
        boolean netral = b.getText().equals("Muat ulang");
        boolean bahaya = b.getText().matches("Nonaktifkan|Tolak|Batalkan");
        Color dasar = netral ? SOFT : bahaya ? RED : WINE;
        b.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(b.getModel().isRollover() ? (netral ? dasar.darker() : dasar.brighter()) : dasar);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 14, 14);
                g2.dispose();
                super.paint(g, c);
            }
        });
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setForeground(netral ? WINE : Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void kosong(JScrollPane sp, JTable t) {
        JViewport v = new JViewport() {
            @Override
            public void paint(Graphics g) {
                super.paint(g);
                if (t.getRowCount() == 0) {
                    String s = "Belum ada data";
                    g.setColor(new Color(150, 125, 133));
                    g.drawString(s, (getWidth() - g.getFontMetrics().stringWidth(s)) / 2, getHeight() / 2);
                }
            }
        };
        sp.setViewport(v);
        sp.setViewportView(t);
        v.setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(SOFT));
    }

    private static void tabel(JTable t) {
        t.setRowHeight(32);
        t.setShowVerticalLines(false);
        t.setGridColor(SOFT);
        t.setSelectionBackground(SOFT);
        t.setSelectionForeground(INK);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        JTableHeader h = t.getTableHeader();
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setBackground(WINE);
        r.setForeground(Color.WHITE);
        r.setBorder(BorderFactory.createEmptyBorder(9, 8, 9, 8));
        h.setDefaultRenderer(r);
    }

    private static void tab(JTabbedPane t) {
        t.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(10, 18, 10, 18);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(3, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tp, int i, int x, int y, int w, int h, boolean sel) {
                g.setColor(sel ? WINE : SOFT);
                g.fillRect(x + 1, y, w - 2, h);
            }

            @Override
            protected void paintTabBorder(Graphics g, int tp, int i, int x, int y, int w, int h, boolean sel) {
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tp, Rectangle[] r, int i, Rectangle a,
                    Rectangle b, boolean sel) {
            }

            @Override
            protected void paintContentBorder(Graphics g, int tp, int sel) {
            }
        });
        Runnable warnai = () -> {
            for (int i = 0; i < t.getTabCount(); i++)
                t.setForegroundAt(i, i == t.getSelectedIndex() ? Color.WHITE : WINE);
        };
        t.addChangeListener(e -> warnai.run());
        warnai.run();
    }
}
