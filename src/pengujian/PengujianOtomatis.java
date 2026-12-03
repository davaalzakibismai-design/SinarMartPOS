package pengujian;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import model.AntreanKirim;
import model.ArsipPenerimaan;
import model.Barang;
import model.DetailTransaksi;
import model.Gudang;
import model.LaporanPenjualan;
import model.NomorTransaksi;
import model.PenerimaanBarang;
import model.ReturBarang;
import model.ReturService;
import model.RiwayatPenjualan;
import model.Shift;
import model.Struk;
import model.Transaksi;
import pembayaran.Tunai;
import server.LayananServer;

/**
 * Pengujian otomatis tanpa pustaka tambahan.
 * Jalankan kelas ini (Run File) untuk melihat hasil 10 uji.
 */
public class PengujianOtomatis {

    private static int lulus;
    private static int gagal;

    public static void main(String[] args) {
        ujiDiskonTepatSeratusRibu();
        ujiDiskonDiAtasSeratusRibu();
        ujiKembalianTunai();
        ujiTunaiKurangDitolak();
        ujiStokBerkurangDanKembali();
        ujiStokTidakCukup();
        ujiNomorTransaksiBerurutan();
        ujiShiftTunggalDanSelisih();
        ujiTransaksiLunasTidakBisaDiubah();
        ujiKirimUlangTidakMenggandakan();
        ujiFormatStruk();
        ujiGudangSimpanMuat();
        ujiRiwayatDanLaporan();
        ujiReturBarang();
        ujiPenerimaanBarang();

        System.out.println();
        System.out.println("========================================");
        System.out.println("HASIL: " + lulus + " lulus, " + gagal + " gagal");
        System.out.println("========================================");

        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void ujiDiskonTepatSeratusRibu() {
        try {
            Barang barang = barang("UJI-1", 100000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-1");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));

            sama("Diskon tepat Rp100.000", 0,
                    transaksi.hitungDiskon(), 0.001);
            sama("Total tepat Rp100.000", 100000,
                    transaksi.hitungTotal(), 0.001);
        } catch (RuntimeException ex) {
            gagal("Diskon tepat Rp100.000", ex);
        }
    }

    private static void ujiDiskonDiAtasSeratusRibu() {
        try {
            Barang barang = barang("UJI-2", 100001, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-2");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));

            sama("Diskon di atas Rp100.000", 5000.05,
                    transaksi.hitungDiskon(), 0.001);
            sama("Total setelah diskon", 95000.95,
                    transaksi.hitungTotal(), 0.001);
        } catch (RuntimeException ex) {
            gagal("Diskon di atas Rp100.000", ex);
        }
    }

    private static void ujiKembalianTunai() {
        try {
            Barang barang = barang("UJI-3", 50000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-3");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));
            transaksi.bayar(new Tunai(60000));

            sama("Kembalian tunai", 10000, transaksi.getKembalian(), 0.001);
            benar("Transaksi lunas", transaksi.isLunas());
        } catch (RuntimeException ex) {
            gagal("Kembalian tunai", ex);
        }
    }

    private static void ujiTunaiKurangDitolak() {
        try {
            Barang barang = barang("UJI-4", 50000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-4");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));

            harusGagal("Tunai kurang ditolak", () -> transaksi.bayar(new Tunai(40000)));
            benar("Transaksi tetap belum lunas", !transaksi.isLunas());
            lulus("Tunai kurang ditolak");
        } catch (RuntimeException ex) {
            gagal("Tunai kurang ditolak", ex);
        }
    }

    private static void ujiStokBerkurangDanKembali() {
        try {
            Barang barang = barang("UJI-5", 10000, 5);
            Transaksi transaksi = new Transaksi("TRX-UJI-5");
            transaksi.tambahBarang(new DetailTransaksi(barang, 2));

            sama("Stok berkurang saat ditambah", 3, barang.getStok(), 0);
            transaksi.hapusBarang(0);
            sama("Stok kembali saat dibatalkan", 5, barang.getStok(), 0);
            lulus("Stok berkurang dan kembali");
        } catch (RuntimeException ex) {
            gagal("Stok berkurang dan kembali", ex);
        }
    }

    private static void ujiStokTidakCukup() {
        try {
            Barang barang = barang("UJI-6", 10000, 2);
            harusGagal("Stok tidak cukup ditolak",
                    () -> new DetailTransaksi(barang, 3));
            lulus("Stok tidak cukup ditolak");
        } catch (RuntimeException ex) {
            gagal("Stok tidak cukup ditolak", ex);
        }
    }

    private static void ujiNomorTransaksiBerurutan() {
        try {
            String pertama = NomorTransaksi.berikutnya();
            String kedua = NomorTransaksi.berikutnya();

            benar("Format nomor TRX",
                    pertama.matches("TRX-\\d{8}-\\d{4}"));
            benar("Nomor transaksi berurutan",
                    kedua.compareTo(pertama) > 0);
            lulus("Nomor transaksi berurutan");
        } catch (RuntimeException ex) {
            gagal("Nomor transaksi berurutan", ex);
        }
    }

    private static void ujiShiftTunggalDanSelisih() {
        try {
            String kasir = "KasirUji" + System.nanoTime();
            Shift shift = Shift.buka(kasir, 200000);

            assertEquals("Shift tunggal", 200000, shift.uangSeharusnya(), 0.001);

            harusGagal("Shift kedua kasir sama ditolak",
                    () -> Shift.buka(kasir, 100000));

            shift.tutup(200000);
            benar("Shift terkunci setelah ditutup", shift.isTerkunci());
            sama("Selisih shift pas", 0, shift.getSelisih(), 0.001);
            lulus("Shift tunggal dan selisih");
        } catch (RuntimeException ex) {
            gagal("Shift tunggal dan selisih", ex);
        }
    }

    private static void ujiTransaksiLunasTidakBisaDiubah() {
        try {
            Barang barang = barang("UJI-7", 20000, 10);
            Transaksi transaksi = new Transaksi("TRX-UJI-7");
            transaksi.tambahBarang(new DetailTransaksi(barang, 1));
            transaksi.bayar(new Tunai(20000));

            harusGagal("Transaksi lunas tidak bisa ditambah",
                    () -> transaksi.tambahBarang(new DetailTransaksi(barang, 1)));
            harusGagal("Transaksi lunas tidak bisa dihapus",
                    () -> transaksi.hapusBarang(0));
            lulus("Transaksi lunas tidak bisa diubah");
        } catch (RuntimeException ex) {
            gagal("Transaksi lunas tidak bisa diubah", ex);
        }
    }

    private static void ujiKirimUlangTidakMenggandakan() {
        try {
            LayananServer server = new LayananServer();
            server.setOnline(true);
            int sebelum = server.jumlahKunciDiterima();

            AntreanKirim.Item item = new AntreanKirim.Item(
                    "kunci-uji-" + System.nanoTime(),
                    "TRX-UJI-8",
                    50000,
                    "02/12/2026 10:00",
                    AntreanKirim.MENUNGGU
            );

            benar("Kiriman pertama diterima", server.terima(item));
            benar("Kiriman duplikat tetap dianggap selesai", server.terima(item));
            sama("Kunci unik hanya tercatat sekali", sebelum + 1,
                    server.jumlahKunciDiterima(), 0);
            lulus("Kirim ulang tidak menggandakan");
        } catch (RuntimeException ex) {
            gagal("Kirim ulang tidak menggandakan", ex);
        }
    }

    private static void ujiFormatStruk() {
        try {
            Barang barang = barang("UJI-9", 68000, 10);
            Transaksi transaksi = new Transaksi("TRX-20261205-0007");
            transaksi.tambahBarang(new DetailTransaksi(barang, 2));
            transaksi.bayar(new Tunai(150000));

            String struk = Struk.buat(transaksi, "Rina");
            benar("Struk memuat nomor transaksi",
                    struk.contains("TRX-20261205-0007"));
            benar("Struk memuat TOTAL", struk.contains("TOTAL"));
            benar("Struk memuat ucapan terima kasih",
                    struk.contains("Terima kasih"));
            lulus("Format struk");
        } catch (RuntimeException ex) {
            gagal("Format struk", ex);
        }
    }

    private static void ujiGudangSimpanMuat() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-gudang");
            Path file = dir.resolve("barang.json");

            Gudang gudang = new Gudang(file);
            gudang.getDaftar().clear();
            gudang.tambah(new Barang("G1", "Barang Uji", "Uji",
                    "pcs", 1000, 1500, 5, 2));

            Gudang muat = new Gudang(file);
            benar("Gudang memuat barang tersimpan", muat.cari("G1") != null);
            sama("Stok barang tersimpan", 5,
                    muat.cari("G1").getStok(), 0);

            harusGagal("Kode barang ganda ditolak", ()
                    -> gudang.tambah(new Barang("G1", "Duplikat", "Uji",
                            "pcs", 1000, 1500, 1, 1)));
            lulus("Gudang simpan dan muat");
        } catch (Exception ex) {
            gagal("Gudang simpan dan muat", ex);
        }
    }

    private static void ujiRiwayatDanLaporan() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-laporan");
            Barang barang = new Barang("J1", "Beras Uji", "Sembako",
                    "pcs", 60000, 68000, 10, 1);
            Transaksi transaksi = new Transaksi("TRX-20261205-9001");
            transaksi.tambahBarang(new DetailTransaksi(barang, 2));
            transaksi.bayar(new Tunai(150000));

            Path file = dir.resolve("penjualan.txt");
            RiwayatPenjualan riwayat = new RiwayatPenjualan(file);
            riwayat.tambah(transaksi);

            RiwayatPenjualan muat = new RiwayatPenjualan(file);
            sama("Riwayat penjualan tersimpan", 1,
                    muat.getDaftar().size(), 0);

            RiwayatPenjualan.Catatan catatan
                    = muat.cari("TRX-20261205-9001");
            benar("Detail barang pada arsip tersimpan", catatan != null
                    && catatan.getItems().size() == 1);

            LaporanPenjualan.Ringkasan laporan = LaporanPenjualan.hitung(
                    muat.getDaftar(), List.of(), List.of(barang), null);
            sama("Total penjualan laporan", 129200,
                    laporan.getTotalKotor(), 0.001);
            sama("Laba kotor laporan", 16000,
                    laporan.getLabaKotor(), 0.001);
            sama("Jumlah transaksi laporan", 1,
                    laporan.getJumlahTransaksi(), 0);
            lulus("Riwayat dan laporan");
        } catch (Exception ex) {
            gagal("Riwayat dan laporan", ex);
        }
    }

    private static void ujiReturBarang() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-retur");
            Gudang gudang = new Gudang(dir.resolve("barang.json"));
            gudang.getDaftar().clear();
            Barang barang = new Barang("R1", "Teh Uji", "Minuman",
                    "pcs", 3000, 5000, 10, 1);
            gudang.tambah(barang);

            Transaksi transaksi = new Transaksi("TRX-20261205-9002");
            transaksi.tambahBarang(new DetailTransaksi(barang, 3));
            transaksi.bayar(new Tunai(15000));

            RiwayatPenjualan riwayat = new RiwayatPenjualan(
                    dir.resolve("penjualan.txt"));
            riwayat.tambah(transaksi);
            RiwayatPenjualan.Catatan catatan
                    = riwayat.cari("TRX-20261205-9002");
            RiwayatPenjualan.Item item = catatan.getItems().get(0);

            ReturService layanan = new ReturService(dir.resolve("retur.txt"));
            ReturBarang retur = layanan.proses(catatan, item, 2, true, gudang);

            sama("Stok kembali setelah retur layak jual", 9,
                    barang.getStok(), 0);
            sama("Nominal retur", 10000, retur.getNominal(), 0.001);
            sama("Retur tercatat", 1, layanan.getDaftar().size(), 0);

            harusGagal("Retur melebihi sisa ditolak",
                    () -> layanan.proses(catatan, item, 2, true, gudang));

            retur = layanan.proses(catatan, item, 1, false, gudang);
            sama("Barang rusak tidak menambah stok", 9,
                    barang.getStok(), 0);
            benar("Barang rusak ditandai tidak layak jual",
                    !retur.isLayakJual());

            RiwayatPenjualan.Catatan lama = new RiwayatPenjualan.Catatan(
                    "TRX-LAMA", LocalDateTime.now().minusDays(3),
                    5000, 0, "tunai");
            lama.tambahItem(new RiwayatPenjualan.Item(
                    "R1", "Teh Uji", 1, 5000, 3000));

            harusGagal("Retur lebih dari 2 hari ditolak",
                    () -> layanan.proses(lama, lama.getItems().get(0),
                            1, true, gudang));
            lulus("Retur barang");
        } catch (Exception ex) {
            gagal("Retur barang", ex);
        }
    }

    private static void ujiPenerimaanBarang() {
        try {
            Path dir = Files.createTempDirectory("sinarmart-terima");
            Gudang gudang = new Gudang(dir.resolve("barang.json"));
            gudang.getDaftar().clear();
            Barang barang = new Barang("P1", "Air Uji", "Minuman",
                    "botol", 2000, 4000, 2, 1);
            gudang.tambah(barang);

            ArsipPenerimaan arsip = new ArsipPenerimaan(
                    dir.resolve("penerimaan.txt"));
            PenerimaanBarang p = arsip.catat(
                    barang, 5, 2, "PT Sumber Uji", "F-001", gudang);

            sama("Barang baik menambah stok", 5, barang.getStok(), 0);
            sama("Jumlah barang baik", 3, p.getJumlahBaik(), 0);
            sama("Jumlah barang rusak", 2, p.getJumlahRusak(), 0);
            sama("Riwayat penerimaan tersimpan", 1,
                    arsip.getDaftar().size(), 0);
            lulus("Penerimaan barang");
        } catch (Exception ex) {
            gagal("Penerimaan barang", ex);
        }
    }

    // ------------------------------------------------------------------
    // Utilitas pengujian sederhana
    // ------------------------------------------------------------------

    private static Barang barang(String kode, double hargaJual, int stok) {
        return new Barang(kode, "Barang " + kode, "Uji",
                hargaJual * 0.8, hargaJual, stok, 1);
    }

    private static void sama(String nama, double harapan, double aktual,
            double toleransi) {
        if (Math.abs(harapan - aktual) <= toleransi) {
            lulus(nama);
        } else {
            System.out.println("[GAGAL] " + nama + " - harapan " + harapan
                    + ", aktual " + aktual);
            gagal++;
        }
    }

    private static void sama(String nama, int harapan, int aktual,
            double toleransi) {
        sama(nama, (double) harapan, (double) aktual, toleransi);
    }

    private static void assertEquals(String nama, double harapan, double aktual,
            double toleransi) {
        sama(nama, harapan, aktual, toleransi);
    }

    private static void benar(String nama, boolean kondisi) {
        if (kondisi) {
            lulus(nama);
        } else {
            System.out.println("[GAGAL] " + nama);
            gagal++;
        }
    }

    private static void lulus(String nama) {
        System.out.println("[LULUS] " + nama);
        lulus++;
    }

    private static void gagal(String nama, Throwable ex) {
        System.out.println("[GAGAL] " + nama + " - " + ex);
        gagal++;
    }

    private static void harusGagal(String nama, Runnable aksi) {
        try {
            aksi.run();
            System.out.println("[GAGAL] " + nama + " - seharusnya melempar error");
            gagal++;
        } catch (RuntimeException ex) {
            // sesuai harapan
        }
    }
}
