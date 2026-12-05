package sigalon.model;

public class Pelanggan {
    private String idPelanggan, nama, noHp, alamat;
    private boolean punyaAkun;
    private String username;

    public Pelanggan() { }
    public Pelanggan(String id, String nama, String alamat, String noHp, boolean punyaAkun) {
        this.idPelanggan = id; this.nama = nama; this.alamat = alamat;
        this.noHp = noHp; this.punyaAkun = punyaAkun;
    }
    public String getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(String v) { idPelanggan = v; }
    public String getNama() { return nama; }
    public void setNama(String v) { nama = v; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String v) { noHp = v; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String v) { alamat = v; }
    public boolean isPunyaAkun() { return punyaAkun; }
    public String getUsername() { return username; }
    public void setUsername(String v) { username = v; }
    @Override public String toString() { return nama + " (" + idPelanggan + ")"; }
}