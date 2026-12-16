package manajemenjadwal;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class SportPlan {

    private static final String DEFAULT_FILE = "jadwal_sportplan.txt";

    private static final Scanner in = new Scanner(System.in);
    private static final WeekSchedule schedule = new WeekSchedule();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Pilih menu: ");
            System.out.println();
            switch (choice) {
                case 1:
                    schedule.createWeek();
                    System.out.println("Jadwal mingguan (Senin-Minggu) berhasil dibuat.");
                    break;
                case 2:
                    if (ensureCreated()) addActivity();
                    break;
                case 3:
                    if (ensureCreated()) {
                        DayNode day = pickDay();
                        if (day != null) schedule.printDay(day);
                    }
                    break;
                case 4:
                    if (ensureCreated()) schedule.printWeek();
                    break;
                case 5:
                    if (ensureCreated()) searchActivity();
                    break;
                case 6:
                    if (ensureCreated()) editActivity();
                    break;
                case 7:
                    if (ensureCreated()) deleteActivity();
                    break;
                case 8:
                    if (ensureCreated()) checkSlot();
                    break;
                case 9:
                    schedule.loadSampleData();
                    System.out.println("Data contoh berhasil dimuat.");
                    break;
                case 10:
                    if (ensureCreated()) saveSchedule();
                    break;
                case 11:
                    loadSchedule();
                    break;
                case 0:
                    running = false;
                    System.out.println("Terima kasih telah menggunakan SportPlan!");
                    break;
                default:
                    System.out.println("Menu tidak valid.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("   SPORTPLAN - Jadwal Latihan Mingguan   ");
        System.out.println("=========================================");
        System.out.println("1. Buat jadwal mingguan baru");
        System.out.println("2. Tambah aktivitas");
        System.out.println("3. Tampilkan jadwal per hari");
        System.out.println("4. Tampilkan jadwal seminggu");
        System.out.println("5. Cari aktivitas");
        System.out.println("6. Ubah aktivitas");
        System.out.println("7. Hapus aktivitas");
        System.out.println("8. Cek benturan waktu");
        System.out.println("9. Isi data contoh");
        System.out.println("10. Simpan jadwal ke file");
        System.out.println("11. Muat jadwal dari file");
        System.out.println("0. Keluar");
        System.out.println("-----------------------------------------");
    }

    // ------------------------- fitur -------------------------

    private static void addActivity() {
        DayNode day = pickDay();
        if (day == null) return;
        String name = readNonEmpty("Nama aktivitas  : ");
        String sport = readNonEmpty("Jenis olahraga : ");
        int start = readTime("Waktu mulai (HH:mm)   : ");
        int end = readEndTime("Waktu selesai (HH:mm) : ", start);

        ActivityNode conflict = schedule.addActivity(day, name, sport, start, end);
        if (conflict == null) {
            System.out.println("Aktivitas berhasil ditambahkan dan diurutkan berdasarkan waktu.");
        } else {
            printConflict(conflict);
        }
    }

    private static void searchActivity() {
        String key = readNonEmpty("Kata kunci (nama/jenis olahraga): ");
        System.out.println("Hasil pencarian:");
        int found = schedule.search(key);
        if (found == 0) {
            System.out.println("  Tidak ditemukan.");
        }
    }

    private static void editActivity() {
        DayNode day = pickDay();
        if (day == null) return;
        if (day.head == null) {
            System.out.println("Belum ada aktivitas pada hari " + day.dayName + ".");
            return;
        }
        schedule.printDay(day);
        int number = readInt("Nomor aktivitas yang diubah: ");
        ActivityNode old = schedule.getActivity(day, number);
        if (old == null) {
            System.out.println("Nomor aktivitas tidak ditemukan.");
            return;
        }
        System.out.println("(Kosongkan input lalu Enter untuk mempertahankan nilai lama)");
        String name = readOptional("Nama [" + old.name + "]: ", old.name);
        String sport = readOptional("Jenis olahraga [" + old.sportType + "]: ", old.sportType);
        int start = readOptionalTime("Mulai [" + ActivityNode.formatTime(old.startMinute) + "]: ",
                old.startMinute);
        int end;
        while (true) {
            end = readOptionalTime("Selesai [" + ActivityNode.formatTime(old.endMinute) + "]: ",
                    old.endMinute);
            if (end > start) break;
            System.out.println("Waktu selesai harus setelah waktu mulai.");
        }

        ActivityNode conflict = schedule.updateActivity(day, number, name, sport, start, end);
        if (conflict == null) {
            System.out.println("Aktivitas berhasil diubah.");
        } else {
            printConflict(conflict);
            System.out.println("Perubahan dibatalkan, data lama dipertahankan.");
        }
    }

    private static void deleteActivity() {
        DayNode day = pickDay();
        if (day == null) return;
        if (day.head == null) {
            System.out.println("Belum ada aktivitas pada hari " + day.dayName + ".");
            return;
        }
        schedule.printDay(day);
        int number = readInt("Nomor aktivitas yang dihapus: ");
        ActivityNode removed = schedule.deleteActivity(day, number);
        if (removed == null) {
            System.out.println("Nomor aktivitas tidak ditemukan.");
        } else {
            System.out.println("Aktivitas dihapus: " + removed);
        }
    }

    private static void checkSlot() {
        DayNode day = pickDay();
        if (day == null) return;
        int start = readTime("Waktu mulai (HH:mm)   : ");
        int end = readEndTime("Waktu selesai (HH:mm) : ", start);
        ActivityNode conflict = schedule.findConflict(day, start, end);
        if (conflict == null) {
            System.out.println("Slot waktu tersedia, tidak ada benturan.");
        } else {
            printConflict(conflict);
        }
    }

    private static void saveSchedule() {
        String path = readOptional("Nama file [" + DEFAULT_FILE + "]: ", DEFAULT_FILE);
        try {
            int count = schedule.saveToFile(path);
            System.out.println(count + " aktivitas disimpan ke: " + new File(path).getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Gagal menyimpan file: " + e.getMessage());
        }
    }

    private static void loadSchedule() {
        String path = readOptional("Nama file [" + DEFAULT_FILE + "]: ", DEFAULT_FILE);
        if (!new File(path).exists()) {
            System.out.println("File tidak ditemukan: " + new File(path).getAbsolutePath());
            return;
        }
        if (schedule.isCreated()) {
            String answer = readOptional("Jadwal saat ini akan diganti. Lanjutkan? (y/n) [n]: ", "n");
            if (!answer.equalsIgnoreCase("y")) {
                System.out.println("Pemuatan dibatalkan.");
                return;
            }
        }
        try {
            int[] result = schedule.loadFromFile(path);
            System.out.println(result[0] + " aktivitas berhasil dimuat.");
            if (result[1] > 0) {
                System.out.println(result[1] + " baris dilewati (format salah atau bentrok).");
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca file: " + e.getMessage());
        }
    }

    // ------------------------- helper input -------------------------

    private static boolean ensureCreated() {
        if (!schedule.isCreated()) {
            System.out.println("Jadwal belum dibuat. Pilih menu 1 (atau 9 untuk data contoh) terlebih dahulu.");
            return false;
        }
        return true;
    }

    private static DayNode pickDay() {
        System.out.println("Pilih hari:");
        for (int i = 0; i < WeekSchedule.DAY_NAMES.length; i++) {
            System.out.println("  " + (i + 1) + ". " + WeekSchedule.DAY_NAMES[i]);
        }
        int n = readInt("Nomor hari: ");
        DayNode day = schedule.getDay(n);
        if (day == null || n > WeekSchedule.DAY_NAMES.length) {
            System.out.println("Nomor hari tidak valid.");
            return null;
        }
        return day;
    }

    private static void printConflict(ActivityNode conflict) {
        System.out.println("BENTURAN WAKTU! Bertabrakan dengan:");
        System.out.println("  " + conflict);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang valid.");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Input tidak boleh kosong.");
        }
    }

    private static String readOptional(String prompt, String defaultValue) {
        System.out.print(prompt);
        String line = in.nextLine().trim();
        return line.isEmpty() ? defaultValue : line;
    }

    private static int readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return ActivityNode.parseTime(in.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static int readEndTime(String prompt, int start) {
        while (true) {
            int end = readTime(prompt);
            if (end > start) return end;
            System.out.println("Waktu selesai harus setelah waktu mulai.");
        }
    }

    private static int readOptionalTime(String prompt, int defaultValue) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (line.isEmpty()) return defaultValue;
            try {
                return ActivityNode.parseTime(line);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}