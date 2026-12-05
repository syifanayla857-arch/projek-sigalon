package sigalon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StokMasuk {
    private int idStok;
    private LocalDate tanggal;
    private String jenis, keterangan, idPengguna;
    private BigDecimal jumlah, biaya;

    public int getIdStok() { return idStok; }
    public void setIdStok(int v) { idStok = v; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate v) { tanggal = v; }
    public String getJenis() { return jenis; }
    public void setJenis(String v) { jenis = v; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String v) { keterangan = v; }
    public String getIdPengguna() { return idPengguna; }
    public void setIdPengguna(String v) { idPengguna = v; }
    public BigDecimal getJumlah() { return jumlah; }
    public void setJumlah(BigDecimal v) { jumlah = v; }
    public BigDecimal getBiaya() { return biaya; }
    public void setBiaya(BigDecimal v) { biaya = v; }
}