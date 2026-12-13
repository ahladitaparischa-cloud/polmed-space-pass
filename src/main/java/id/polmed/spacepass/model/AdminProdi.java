package id.polmed.spacepass.model;

public class AdminProdi extends Pengguna {
    public AdminProdi(long id, String username, String nama, boolean aktif) {
        super(id, username, nama, Role.ADMIN_PRODI, aktif);
    }

    @Override
    public String getJenisPengguna() {
        return "Admin Prodi";
    }
}
