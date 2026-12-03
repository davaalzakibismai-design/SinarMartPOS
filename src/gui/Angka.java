package gui;

/**
 * Pembaca angka yang menerima format Indonesia (60.000) maupun desimal
 * biasa (60000.0).
 */
public final class Angka {

    private Angka() {
    }

    public static double uang(String teks) {
        String nilai = teks == null ? "" : teks.trim();

        if (nilai.matches("\\d{1,3}(\\.\\d{3})+")) {
            nilai = nilai.replace(".", "");
        } else if (nilai.contains(",")) {
            nilai = nilai.replace(".", "").replace(",", ".");
        }

        return Double.parseDouble(nilai);
    }

    public static int bulat(String teks) {
        String nilai = teks == null ? "" : teks.trim();

        if (nilai.matches("\\d{1,3}(\\.\\d{3})+")) {
            nilai = nilai.replace(".", "");
        } else if (nilai.contains(",")) {
            nilai = nilai.replace(",", ".");
        }

        return (int) Double.parseDouble(nilai);
    }

    public static String tanpaDesimal(double nilai) {
        return String.format(java.util.Locale.US, "%.0f", nilai);
    }
}
