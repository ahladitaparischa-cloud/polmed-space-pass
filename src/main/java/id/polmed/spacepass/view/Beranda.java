package id.polmed.spacepass.view;

import id.polmed.spacepass.basisdata.KoneksiDB;
import id.polmed.spacepass.model.*;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Halaman ringkasan: kartu angka, alur peminjaman, dan pengajuan terbaru (dibuat dengan bantuan AI). */
class Beranda extends JPanel {
    Beranda(Pengguna u) {
        super(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        boolean admin = u.getRole() == Role.ADMIN_PRODI;
        String milik = admin ? "" : " AND pemohon_id=" + u.getId();

        JPanel kartu = new JPanel(new GridLayout(1, 4, 14, 0));
        kartu.add(kartu("Fasilitas aktif", "SELECT COUNT(*) FROM fasilitas WHERE status_aktif=1",
                new Color(125, 42, 67)));
        kartu.add(kartu("Menunggu persetujuan", "SELECT COUNT(*) FROM peminjaman WHERE status='DIAJUKAN'" + milik,
                new Color(190, 125, 35)));
        kartu.add(kartu("Disetujui", "SELECT COUNT(*) FROM peminjaman WHERE status='DISETUJUI'" + milik,
                new Color(45, 125, 95)));
        kartu.add(kartu("Sedang dipinjam", "SELECT COUNT(*) FROM peminjaman WHERE status='BERLANGSUNG'" + milik,
                new Color(55, 95, 150)));

        JPanel alur = new JPanel(new GridLayout(1, 4, 14, 0));
        String[][] langkah = {{"1. Ajukan", "Pilih fasilitas dan jadwal"}, {"2. Persetujuan", "Admin memeriksa pengajuan"},
                {"3. Serah terima", "Fasilitas diserahkan"}, {"4. Pengembalian", "Kondisi dicatat"}};
        for (String[] l : langkah) {
            JLabel x = new JLabel("<html><b>" + l[0] + "</b><br><font color='#7a666c'>" + l[1] + "</font></html>");
            x.setOpaque(true);
            x.setBackground(Tema.SOFT);
            x.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            alur.add(x);
        }

        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.add(kartu, BorderLayout.NORTH);
        atas.add(alur, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        DefaultTableModel m = new DefaultTableModel(new String[]{"Kode", "Kegiatan", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        try (Connection c = KoneksiDB.getInstance().getConnection(); Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT kode_pengajuan,nama_kegiatan,status FROM peminjaman WHERE 1=1"
                        + milik + " ORDER BY id DESC LIMIT 8")) {
            while (r.next()) m.addRow(new Object[]{r.getString(1), r.getString(2), r.getString(3)});
        } catch (SQLException e) {
            m.addRow(new Object[]{"-", "Gagal memuat: " + e.getMessage(), "-"});
        }
        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        JLabel judul = new JLabel("Pengajuan terbaru");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 17f));
        judul.setForeground(Tema.WINE);
        bawah.add(judul, BorderLayout.NORTH);
        bawah.add(new JScrollPane(new JTable(m)), BorderLayout.CENTER);
        add(bawah, BorderLayout.CENTER);
    }

    private JPanel kartu(String label, String sql, Color warna) {
        String angka = "-";
        try (Connection c = KoneksiDB.getInstance().getConnection(); Statement s = c.createStatement();
                ResultSet r = s.executeQuery(sql)) {
            if (r.next()) angka = r.getString(1);
        } catch (SQLException ignored) {
            // kartu menampilkan "-" jika database tidak tersedia
        }
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 6, 0, 0, warna),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        JLabel a = new JLabel(angka);
        a.setFont(a.getFont().deriveFont(Font.BOLD, 32f));
        a.setForeground(warna);
        p.add(new JLabel(label));
        p.add(a);
        return p;
    }
}
