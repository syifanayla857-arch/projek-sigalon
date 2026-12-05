package sigalon.model;

public class Piutang {
    private int idPiutang, jumlahPiutang, terbayar;
    private String noTransaksi, namaPelanggan, status;

    public int getIdPiutang() { return idPiutang; }
    public void setIdPiutang(int v) { idPiutang = v; }
    public int getJumlahPiutang() { return jumlahPiutang; }
    public void setJumlahPiutang(int v) { jumlahPiutang = v; }
    public int getTerbayar() { return terbayar; }
    public void setTerbayar(int v) { terbayar = v; }
    public String getNoTransaksi() { return noTransaksi; }
    public void setNoTransaksi(String v) { noTransaksi = v; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String v) { namaPelanggan = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public int getSisa() { return jumlahPiutang - terbayar; }
}