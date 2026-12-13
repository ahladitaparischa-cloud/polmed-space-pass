package id.polmed.spacepass.controller;

import id.polmed.spacepass.dao.FasilitasDAO;
import id.polmed.spacepass.exception.DataTidakValidException;
import id.polmed.spacepass.model.DapatDinonaktifkan;
import id.polmed.spacepass.model.Fasilitas;
import id.polmed.spacepass.model.KategoriFasilitas;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Penghubung antara tampilan fasilitas dan data: memvalidasi masukan lalu meneruskannya ke DAO.
 * Tampilan tidak menulis SQL dan tidak mengurai angka sendiri.
 */
// Atribusi AI (Claude): kelas controller ini dibuat dengan bantuan AI untuk memisahkan CRUD fasilitas
// dari DashboardFrame (syarat MVC).
public class FasilitasController {
    private final FasilitasDAO dao;

    public FasilitasController() {
        this(new FasilitasDAO());
    }

    FasilitasController(FasilitasDAO dao) {
        this.dao = dao;
    }

    public List<Fasilitas> daftar() throws SQLException { return dao.semua(); }

    public Optional<Fasilitas> cari(long id) throws SQLException { return dao.cari(id); }

    public List<KategoriFasilitas> kategori() throws SQLException { return dao.semuaKategori(); }

    /** @throws DataTidakValidException bila masukan tidak memenuhi aturan di {@link #validasi} */
    public void simpan(Fasilitas f) throws SQLException {
        validasi(f);
        dao.simpan(f);
    }

    public void nonaktifkan(long id) throws SQLException { dao.nonaktifkan(id); }

    /**
     * Memeriksa fasilitas sebelum disimpan.
     *
     * <p>Aturan yang tidak terlihat dari namanya: jumlah unit minimal 1 (tepat 1 diterima, 0 ditolak),
     * dan kapasitas boleh kosong (alat tidak punya kapasitas) tetapi bila diisi harus minimal 1.
     * Aturan yang sama dijaga oleh CHECK di MySQL, namun pesan dari basis data tidak ramah bagi
     * pengguna awam, jadi dicek lebih dulu di sini.
     */
    public static void validasi(Fasilitas f) {
        if (f.getKode().isBlank()) throw new DataTidakValidException("Kode fasilitas wajib diisi.");
        if (f.getNama().isBlank()) throw new DataTidakValidException("Nama fasilitas wajib diisi.");
        if (f.getLokasi().isBlank()) throw new DataTidakValidException("Lokasi fasilitas wajib diisi.");
        if (f.getKategori() == null) throw new DataTidakValidException("Pilih kategori fasilitas.");
        if (f.getJumlahUnit() < 1) throw new DataTidakValidException("Jumlah unit minimal 1.");
        if (f.getKapasitas() != null && f.getKapasitas() < 1)
            throw new DataTidakValidException("Kapasitas minimal 1, atau kosongkan bila tidak berlaku.");
    }

    /** Mengurai angka bulat dari kolom isian; pesan salahnya menyebut kolom yang bermasalah. */
    public static int angka(String teks, String namaKolom) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new DataTidakValidException(namaKolom + " harus berupa angka bulat.");
        }
    }

    /** Seperti {@link #angka}, tetapi isian kosong menghasilkan null. */
    public static Integer angkaOpsional(String teks, String namaKolom) {
        return teks == null || teks.isBlank() ? null : angka(teks, namaKolom);
    }

    /**
     * Menghitung data yang masih aktif. Menerima kumpulan bertipe interface, jadi daftar campuran
     * Pengguna dan Fasilitas diproses sama tanpa instanceof.
     */
    public static long hitungAktif(Collection<? extends DapatDinonaktifkan> data) {
        return data.stream().filter(DapatDinonaktifkan::isAktif).count();
    }
}
