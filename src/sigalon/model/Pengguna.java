package sigalon.model;

public class Pengguna {
    private String idPengguna, namaPengguna, username, kataSandi, peran;
    private boolean aktif = true;

    public Pengguna() { }
    public Pengguna(String id, String nama, String username, String kataSandi, String peran, boolean aktif) {
        this.idPengguna = id; this.namaPengguna = nama; this.username = username;
        this.kataSandi = kataSandi; this.peran = peran; this.aktif = aktif;
    }
    public String getIdPengguna() { return idPengguna; }
    public void setIdPengguna(String v) { idPengguna = v; }
    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String v) { namaPengguna = v; }
    public String getUsername() { return username; }
    public void setUsername(String v) { username = v; }
    public String getKataSandi() { return kataSandi; }
    public void setKataSandi(String v) { kataSandi = v; }
    public String getPeran() { return peran; }
    public void setPeran(String v) { peran = v; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean v) { aktif = v; }
    public boolean isPemilik() { return "Pemilik".equals(peran); }
    @Override public String toString() { return idPengguna + " - " + namaPengguna; }
}