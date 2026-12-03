package server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.AntreanKirim;

/**
 * Simulasi Layanan Server. Server menyimpan kunci unik yang sudah diterima;
 * kiriman dengan kunci yang sama diabaikan sehingga transaksi tidak tercatat
 * dua kali meskipun respons sebelumnya hilang dan kasir mengirim ulang.
 */
public class LayananServer {

    private static final Path FILE_KUNCI = Path.of("data", "server_kunci.txt");

    private final Set<String> kunciDiterima = new HashSet<>();
    private final List<String> log = new ArrayList<>();
    private boolean online = true;

    public LayananServer() {
        muatKunci();
    }

    public synchronized boolean terima(AntreanKirim.Item item) {
        if (!online) {
            log.add("OFFLINE - kiriman ditunda: " + item.getId());
            return false;
        }

        if (kunciDiterima.contains(item.getKunci())) {
            log.add("DUPLIKAT diabaikan: " + item.getId()
                    + " (kunci " + item.getKunciSingkat() + ")");
            return true;
        }

        kunciDiterima.add(item.getKunci());
        log.add("DITERIMA: " + item.getId() + " total " + item.getTotal());
        simpanKunci();
        return true;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
        log.add(online ? "Koneksi tersambung" : "Koneksi terputus");
    }

    public List<String> getLog() {
        return new ArrayList<>(log);
    }

    public int jumlahKunciDiterima() {
        return kunciDiterima.size();
    }

    private void muatKunci() {
        if (!Files.exists(FILE_KUNCI)) {
            return;
        }

        try {
            for (String baris : Files.readAllLines(FILE_KUNCI, StandardCharsets.UTF_8)) {
                if (!baris.isBlank()) {
                    kunciDiterima.add(baris.trim());
                }
            }
        } catch (IOException ex) {
            System.err.println("Gagal membaca kunci server: " + ex.getMessage());
        }
    }

    private void simpanKunci() {
        try {
            Files.createDirectories(FILE_KUNCI.getParent());
            Files.write(FILE_KUNCI, kunciDiterima, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan kunci server: " + ex.getMessage());
        }
    }
}
