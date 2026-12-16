package manajemenjadwal;

/**
 * Node aktivitas olahraga pada singly linked list (di dalam satu hari).
 * Waktu disimpan dalam satuan menit sejak 00:00 agar mudah dibandingkan.
 */
public class ActivityNode {
    String name;
    String sportType;
    int startMinute;
    int endMinute;
    ActivityNode next;

    public ActivityNode(String name, String sportType, int startMinute, int endMinute) {
        this.name = name;
        this.sportType = sportType;
        this.startMinute = startMinute;
        this.endMinute = endMinute;
        this.next = null;
    }

    /** Mengubah menit (mis. 450) menjadi teks "07:30". */
    public static String formatTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    /** Mengubah teks "HH:mm" atau "HH.mm" menjadi menit. Melempar IllegalArgumentException jika tidak valid. */
    public static int parseTime(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Waktu kosong.");
        }
        String[] parts = text.trim().split("[:.]");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Format waktu harus HH:mm (contoh 07:30).");
        }
        try {
            int h = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) {
                throw new IllegalArgumentException("Jam 00-23 dan menit 00-59.");
            }
            return h * 60 + m;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Waktu harus berupa angka (contoh 07:30).");
        }
    }

    @Override
    public String toString() {
        return formatTime(startMinute) + " - " + formatTime(endMinute)
                + " | " + name + " (" + sportType + ")";
    }
}