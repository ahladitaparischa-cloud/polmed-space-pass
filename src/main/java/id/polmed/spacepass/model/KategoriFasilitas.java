package id.polmed.spacepass.model;

/** Kelompok fasilitas, misalnya "Laboratorium Komputer" (ruang) atau "Perangkat Jaringan" (alat). */
// Atribusi AI (Claude): kelas domain ini dibuat dengan bantuan AI agar relasi Fasilitas ke kategori
// tampil sebagai objek, bukan hanya kolom tabel.
public class KategoriFasilitas {
    private final long id;
    private final String nama;
    private final String jenis;

    public KategoriFasilitas(long id, String nama, String jenis) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
    }

    public long getId() { return id; }
    public String getNama() { return nama; }
    public String getJenis() { return jenis; }

    /** Dipakai kotak pilihan (JComboBox) di tampilan, sehingga yang terlihat adalah nama kategori. */
    @Override
    public String toString() {
        return nama;
    }
}
