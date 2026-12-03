package model;

import java.time.LocalDateTime;

/**
 * Satu catatan retur barang. Nominal adalah uang yang dikembalikan, modal
 * dipakai untuk menghitung pengurangan laba kotor.
 */
public class ReturBarang {

    private final String idRetur;
    private final String idTransaksi;
    private final String kodeBarang;
    private final String namaBarang;
    private final int jumlah;
    private final boolean layakJual;
    private final double nominal;
    private final double modal;
    private final LocalDateTime waktu;

    public ReturBarang(String idRetur, String idTransaksi,
            String kodeBarang, String namaBarang, int jumlah,
            boolean layakJual, double nominal, double modal,
            LocalDateTime waktu) {
        this.idRetur = idRetur;
        this.idTransaksi = idTransaksi;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.layakJual = layakJual;
        this.nominal = nominal;
        this.modal = modal;
        this.waktu = waktu;
    }

    public String getIdRetur() {
        return idRetur;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public boolean isLayakJual() {
        return layakJual;
    }

    public double getNominal() {
        return nominal;
    }

    public double getModal() {
        return modal;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public double getLabaHilang() {
        return nominal - modal;
    }

    public String getKondisi() {
        return layakJual ? "Layak jual (stok kembali)" : "Rusak (kerugian)";
    }
}
