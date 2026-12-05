package sigalon.model;

public class Produk {
    private String idProduk, namaProduk, jenis;
    private int harga;
    private Integer stok;           // null untuk layanan (tidak memakai stok)

    public Produk() { }
    public Produk(String id, String nama, String jenis, int harga, Integer stok) {
        this.idProduk = id; this.namaProduk = nama; this.jenis = jenis;
        this.harga = harga; this.stok = stok;
    }
    public String getIdProduk() { return idProduk; }
    public void setIdProduk(String v) { idProduk = v; }
    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String v) { namaProduk = v; }
    public String getJenis() { return jenis; }
    public void setJenis(String v) { jenis = v; }
    public int getHarga() { return harga; }
    public void setHarga(int v) { harga = v; }
    public Integer getStok() { return stok; }
    public void setStok(Integer v) { stok = v; }
    public boolean isBarang() { return "Barang".equals(jenis); }
    @Override public String toString() {
        return namaProduk + " (" + idProduk + ")" + (stok != null ? ", stok " + stok : "");
    }
}