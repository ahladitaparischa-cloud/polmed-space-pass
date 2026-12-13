package id.polmed.spacepass.model;

/**
 * Alat atau ruang yang dapat dipinjam. Berelasi asosiasi dengan {@link KategoriFasilitas}:
 * satu fasilitas selalu punya tepat satu kategori.
 */
// Atribusi AI (Claude): kelas domain ini dibuat dengan bantuan AI; isinya memindahkan data fasilitas
// yang sebelumnya hanya berupa baris tabel di DashboardFrame menjadi objek.
public class Fasilitas implements DapatDinonaktifkan {
    private final long id;
    private final String kode;
    private final String nama;
    private final String jenis;
    private final KategoriFasilitas kategori;
    private final String lokasi;
    private final int jumlahUnit;
    private final Integer kapasitas;
    private final String kondisi;
    private final boolean aktif;

    /** Fasilitas baru yang belum disimpan memakai id 0. Kapasitas null berarti tidak berlaku (alat). */
    public Fasilitas(long id, String kode, String nama, String jenis, KategoriFasilitas kategori,
                     String lokasi, int jumlahUnit, Integer kapasitas, String kondisi, boolean aktif) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.jenis = jenis;
        this.kategori = kategori;
        this.lokasi = lokasi;
        this.jumlahUnit = jumlahUnit;
        this.kapasitas = kapasitas;
        this.kondisi = kondisi;
        this.aktif = aktif;
    }

    public long getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getJenis() { return jenis; }
    public KategoriFasilitas getKategori() { return kategori; }
    public String getLokasi() { return lokasi; }
    public int getJumlahUnit() { return jumlahUnit; }
    public Integer getKapasitas() { return kapasitas; }
    public String getKondisi() { return kondisi; }

    @Override
    public boolean isAktif() { return aktif; }
}
