package id.polmed.spacepass.model;

public class Mahasiswa extends Pengguna {
    private final String nim;
    private final String programStudi;

    public Mahasiswa(long id, String nim, String nama, String programStudi,
                     Role role, boolean aktif) {
        super(id, nim, nama, role, aktif);
        this.nim = nim;
        this.programStudi = programStudi;
    }

    public String getNim() { return nim; }
    public String getProgramStudi() { return programStudi; }

    @Override
    public String getJenisPengguna() {
        return getRole() == Role.PENGURUS_HMPS ? "Pengurus HMPS" : "Mahasiswa";
    }
}
