package sigalon.model;

import java.time.LocalDateTime;

public class Pesanan {
    private int idPesanan, jumlah;
    private LocalDateTime tanggal;
    private String idPelanggan, namaPelanggan, alamatAntar, catatan, status;

    public int getIdPesanan() { return idPesanan; }
    public void setIdPesanan(int v) { idPesanan = v; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int v) { jumlah = v; }
    public LocalDateTime getTanggal() { return tanggal; }
    public void setTanggal(LocalDateTime v) { tanggal = v; }
    public String getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(String v) { idPelanggan = v; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String v) { namaPelanggan = v; }
    public String getAlamatAntar() { return alamatAntar; }
    public void setAlamatAntar(String v) { alamatAntar = v; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String v) { catatan = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
}