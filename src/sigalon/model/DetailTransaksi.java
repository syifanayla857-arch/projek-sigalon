package sigalon.model;

public class DetailTransaksi {
    private final String idProduk, namaProduk;
    private int jumlah;
    private final int hargaSatuan;

    public DetailTransaksi(String idProduk, String namaProduk, int jumlah, int hargaSatuan) {
        this.idProduk = idProduk; this.namaProduk = namaProduk;
        this.jumlah = jumlah; this.hargaSatuan = hargaSatuan;
    }
    public String getIdProduk() { return idProduk; }
    public String getNamaProduk() { return namaProduk; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int v) { jumlah = v; }
    public int getHargaSatuan() { return hargaSatuan; }
    public int getSubtotal() { return jumlah * hargaSatuan; }
}