package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Layanan retur: maksimal 2 hari setelah pembelian, jumlah retur tidak boleh
 * melebihi jumlah yang dibeli, dan stok hanya kembali bila barang layak jual.
 */
public class ReturService {

    private static final Path FILE = Path.of("data", "retur.txt");
    private static final DateTimeFormatter FORMAT_ID
            = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final List<ReturBarang> daftar = new ArrayList<>();
    private final Path file;

    public ReturService() {
        this(FILE);
    }

    public ReturService(Path file) {
        this.file = file;
        muat();
    }

    public ReturBarang proses(RiwayatPenjualan.Catatan catatan,
            RiwayatPenjualan.Item item, int jumlah,
            boolean layakJual, Gudang gudang) {

        if (catatan == null || item == null) {
            throw new IllegalArgumentException("Transaksi dan barang retur harus dipilih");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah retur minimal 1");
        }

        LocalDateTime batas = catatan.getWaktu().plusDays(2);
        if (LocalDateTime.now().isAfter(batas)) {
            throw new IllegalArgumentException(
                    "Retur melewati batas 2 hari. Batas akhir: "
                    + batas.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            );
        }

        int sudah = jumlahSudahRetur(catatan.getIdTransaksi(), item.getKodeBarang());
        int sisa = item.getJumlah() - sudah;
        if (jumlah > sisa) {
            throw new IllegalArgumentException(
                    "Jumlah retur melebihi sisa yang bisa diretur (" + sisa + ")"
            );
        }

        Barang barang = gudang.cari(item.getKodeBarang());
        if (barang == null) {
            throw new IllegalArgumentException(
                    "Barang " + item.getKodeBarang() + " tidak ditemukan di gudang"
            );
        }

        if (layakJual) {
            barang.tambahStok(jumlah);
            gudang.simpan();
        }

        LocalDateTime sekarang = LocalDateTime.now();
        ReturBarang retur = new ReturBarang(
                "RET-" + sekarang.format(FORMAT_ID)
                + "-" + String.format("%03d", daftar.size() + 1),
                catatan.getIdTransaksi(),
                item.getKodeBarang(),
                item.getNamaBarang(),
                jumlah,
                layakJual,
                item.getHargaJual() * jumlah,
                item.getHargaBeli() * jumlah,
                sekarang
        );

        daftar.add(retur);
        simpan();
        return retur;
    }

    public int jumlahSudahRetur(String idTransaksi, String kodeBarang) {
        int jumlah = 0;
        for (ReturBarang retur : daftar) {
            if (retur.getIdTransaksi().equalsIgnoreCase(idTransaksi)
                    && retur.getKodeBarang().equalsIgnoreCase(kodeBarang)) {
                jumlah += retur.getJumlah();
            }
        }
        return jumlah;
    }

    public List<ReturBarang> getDaftar() {
        return new ArrayList<>(daftar);
    }

    private void muat() {
        if (!Files.exists(file)) {
            return;
        }

        try {
            for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (baris.isBlank()) {
                    continue;
                }
                String[] b = baris.split("\t", -1);
                if (b.length < 10) {
                    continue;
                }
                daftar.add(new ReturBarang(
                        b[0],
                        b[1],
                        b[2],
                        b[3],
                        Integer.parseInt(b[4]),
                        Boolean.parseBoolean(b[5]),
                        Double.parseDouble(b[6]),
                        Double.parseDouble(b[7]),
                        LocalDateTime.parse(b[8])
                ));
            }
        } catch (IOException | NumberFormatException
                | java.time.format.DateTimeParseException ex) {
            System.err.println("Gagal membaca data retur: " + ex.getMessage());
        }
    }

    private void simpan() {
        StringBuilder sb = new StringBuilder();
        for (ReturBarang retur : daftar) {
            sb.append(retur.getIdRetur()).append('\t')
                    .append(retur.getIdTransaksi()).append('\t')
                    .append(retur.getKodeBarang()).append('\t')
                    .append(bersih(retur.getNamaBarang())).append('\t')
                    .append(retur.getJumlah()).append('\t')
                    .append(retur.isLayakJual()).append('\t')
                    .append(retur.getNominal()).append('\t')
                    .append(retur.getModal()).append('\t')
                    .append(retur.getWaktu()).append('\t')
                    .append(retur.getKondisi()).append('\n');
        }

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan data retur: " + ex.getMessage());
        }
    }

    private static String bersih(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }
}
