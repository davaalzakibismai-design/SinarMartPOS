package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Perhitungan laporan penjualan, laba kotor, barang terlaris, dan stok
 * menipis untuk pemilik (proses P6).
 */
public final class LaporanPenjualan {

    private LaporanPenjualan() {
    }

    public static Ringkasan hitung(List<RiwayatPenjualan.Catatan> catatan,
            List<ReturBarang> retur, List<Barang> barang, LocalDate tanggal) {

        Ringkasan hasil = new Ringkasan();

        for (RiwayatPenjualan.Catatan c : catatan) {
            if (tanggal != null && !c.getWaktu().toLocalDate().equals(tanggal)) {
                continue;
            }

            hasil.totalKotor += c.getTotal();
            hasil.jumlahTransaksi++;

            String metode = c.getMetode() == null ? "Lainnya" : c.getMetode();
            hasil.perMetode.merge(metode, c.getTotal(), Double::sum);

            for (RiwayatPenjualan.Item item : c.getItems()) {
                hasil.labaKotor += item.getLaba();
                hasil.terlaris.merge(item.getNamaBarang(), item.getJumlah(),
                        Integer::sum);
            }
        }

        for (ReturBarang r : retur) {
            if (tanggal != null && !r.getWaktu().toLocalDate().equals(tanggal)) {
                continue;
            }
            hasil.totalRetur += r.getNominal();
            hasil.labaKotor -= r.getLabaHilang();
        }

        hasil.totalBersih = hasil.totalKotor - hasil.totalRetur;

        for (Barang b : barang) {
            if (b.isAktif() && b.stokMenipis()) {
                hasil.stokMenipis.add(b);
            }
        }

        return hasil;
    }

    public static class Ringkasan {

        private double totalKotor;
        private double totalRetur;
        private double totalBersih;
        private double labaKotor;
        private int jumlahTransaksi;
        private final Map<String, Integer> terlaris = new LinkedHashMap<>();
        private final Map<String, Double> perMetode = new LinkedHashMap<>();
        private final List<Barang> stokMenipis = new ArrayList<>();

        public double getTotalKotor() {
            return totalKotor;
        }

        public double getTotalRetur() {
            return totalRetur;
        }

        public double getTotalBersih() {
            return totalBersih;
        }

        public double getLabaKotor() {
            return labaKotor;
        }

        public int getJumlahTransaksi() {
            return jumlahTransaksi;
        }

        public Map<String, Integer> getTerlaris() {
            return new LinkedHashMap<>(terlaris);
        }

        public Map<String, Double> getPerMetode() {
            return new LinkedHashMap<>(perMetode);
        }

        public List<Barang> getStokMenipis() {
            return new ArrayList<>(stokMenipis);
        }
    }
}
