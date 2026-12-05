package sigalon.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Transaksi {
    private String noTransaksi, idPelanggan, namaPelanggan, idPengguna, statusBayar, metode;
    private LocalDate tanggal;
    private int total, dibayar;
    private final List<DetailTransaksi> detail = new ArrayList<>();

    public String getNoTransaksi() { return noTransaksi; }
    public void setNoTransaksi(String v) { noTransaksi = v; }
    public String getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(String v) { idPelanggan = v; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String v) { namaPelanggan = v; }
    public String getIdPengguna() { return idPengguna; }
    public void setIdPengguna(String v) { idPengguna = v; }
    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String v) { statusBayar = v; }
    public String getMetode() { return metode; }
    public void setMetode(String v) { metode = v; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate v) { tanggal = v; }
    public int getTotal() { return total; }
    public void setTotal(int v) { total = v; }
    public int getDibayar() { return dibayar; }
    public void setDibayar(int v) { dibayar = v; }
    public List<DetailTransaksi> getDetail() { return detail; }

    /** Menghitung total dari seluruh baris detail. */
    public int hitungTotal() {
        int t = 0;
        for (DetailTransaksi d : detail) t += d.getSubtotal();
        return t;
    }
}