package id.polmed.spacepass.model;

public abstract class Pengguna implements DapatDinonaktifkan {
    private final long id;
    private final String loginId;
    private final String nama;
    private final Role role;
    private final boolean aktif;

    protected Pengguna(long id, String loginId, String nama, Role role, boolean aktif) {
        this.id = id;
        this.loginId = loginId;
        this.nama = nama;
        this.role = role;
        this.aktif = aktif;
    }

    public long getId() { return id; }
    public String getLoginId() { return loginId; }
    public String getNama() { return nama; }
    public Role getRole() { return role; }
    @Override
    public boolean isAktif() { return aktif; }

    public abstract String getJenisPengguna();
}
