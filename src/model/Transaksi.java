package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import pembayaran.Pembayaran;

/**
 * Satu transaksi penjualan. Kunci unik dibuat sekali saat transaksi dibuat dan
 * dipakai oleh antrean kirim agar server dapat mengabaikan kiriman ganda.
 */
public class Transaksi {

    private final String idTransaksi;
    private final String kunciUnik;
    private final LocalDateTime waktu;
    private final List<DetailTransaksi> daftarBarang;
    private double diskon;
    private boolean lunas;
    private String metodePembayaran;
    private double jumlahDibayar;
    private double kembalian;

    public Transaksi(String idTransaksi) {
        if (idTransaksi == null || idTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong");
        }

        this.idTransaksi = idTransaksi;
        this.kunciUnik = UUID.randomUUID().toString();
        this.waktu = LocalDateTime.now();
        this.daftarBarang = new ArrayList<>();
        this.diskon = 0;
    }

    private void pastikanBelumLunas() {
        if (lunas) {
            throw new IllegalStateException(
                    "Transaksi yang sudah lunas tidak boleh diubah atau dihapus"
            );
        }
    }

    /**
     * Menambah barang ke transaksi sekaligus memeriksa dan mengurangi stok.
     */
    public void tambahBarang(DetailTransaksi detail) {
        pastikanBelumLunas();

        if (detail == null) {
            throw new IllegalArgumentException("Detail barang tidak boleh kosong");
        }

        Barang barang = detail.getBarang();
        if (!barang.kurangiStok(detail.getJumlah())) {
            throw new IllegalArgumentException(
                    "Stok " + barang.getNamaBarang() + " tidak mencukupi"
            );
        }

        daftarBarang.add(detail);
    }

    /**
     * Mengubah jumlah barang pada keranjang dan menyesuaikan stok.
     */
    public void ubahJumlah(int index, int jumlahBaru) {
        pastikanBelumLunas();

        if (index < 0 || index >= daftarBarang.size()) {
            throw new IllegalArgumentException("Barang tidak ditemukan di keranjang");
        }
        if (jumlahBaru <= 0) {
            throw new IllegalArgumentException("Jumlah barang minimal 1");
        }

        DetailTransaksi detail = daftarBarang.get(index);
        int jumlahLama = detail.getJumlah();
        int selisih = jumlahBaru - jumlahLama;

        if (selisih > 0) {
            if (!detail.getBarang().kurangiStok(selisih)) {
                throw new IllegalArgumentException(
                        "Stok " + detail.getBarang().getNamaBarang() + " tidak mencukupi"
                );
            }
        } else if (selisih < 0) {
            detail.getBarang().tambahStok(-selisih);
        }

        detail.terapkanJumlah(jumlahBaru);
    }

    /**
     * Membatalkan satu barang dari keranjang dan mengembalikan stoknya.
     */
    public DetailTransaksi hapusBarang(int index) {
        pastikanBelumLunas();

        if (index < 0 || index >= daftarBarang.size()) {
            throw new IllegalArgumentException("Barang tidak ditemukan di keranjang");
        }

        DetailTransaksi detail = daftarBarang.remove(index);
        detail.getBarang().tambahStok(detail.getJumlah());
        return detail;
    }

    public double hitungSubtotal() {
        double subtotal = 0;

        for (DetailTransaksi detail : daftarBarang) {
            subtotal += detail.getSubtotal();
        }

        return subtotal;
    }

    /**
     * Diskon 5% hanya berlaku bila subtotal LEBIH DARI Rp100.000.
     * Tepat Rp100.000 tidak mendapat diskon.
     */
    public double hitungDiskon() {
        double subtotal = hitungSubtotal();

        if (subtotal > 100000) {
            diskon = subtotal * 0.05;
        } else {
            diskon = 0;
        }

        return diskon;
    }

    public double hitungTotal() {
        return hitungSubtotal() - hitungDiskon();
    }

    /**
     * Menyelesaikan pembayaran. Nominal tunai kurang dari total ditolak.
     */
    public void bayar(Pembayaran pembayaran) {
        pastikanBelumLunas();

        if (pembayaran == null) {
            throw new IllegalArgumentException("Pembayaran tidak boleh kosong");
        }

        double total = hitungTotal();
        if (pembayaran.getJumlahBayar() < total) {
            throw new IllegalArgumentException(
                    "Pembayaran tidak mencukupi. Total belanja " + total
            );
        }

        this.metodePembayaran = pembayaran.getMetode();
        this.jumlahDibayar = pembayaran.getJumlahBayar();
        this.kembalian = pembayaran.getJumlahBayar() - total;
        this.lunas = true;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public String getKunciUnik() {
        return kunciUnik;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public List<DetailTransaksi> getDaftarBarang() {
        return new ArrayList<>(daftarBarang);
    }

    public double getDiskon() {
        return diskon;
    }

    public boolean isLunas() {
        return lunas;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public double getJumlahDibayar() {
        return jumlahDibayar;
    }

    public double getKembalian() {
        return kembalian;
    }
}
