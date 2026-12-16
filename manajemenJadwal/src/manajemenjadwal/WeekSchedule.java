package manajemenjadwal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Mengelola jadwal mingguan dengan nested singly linked list:
 * DayNode (Senin..Minggu) -> ActivityNode (terurut berdasarkan waktu mulai).
 */
public class WeekSchedule {
    public static final String[] DAY_NAMES =
            {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};

    private DayNode head;

    // 1. Membuat jadwal mingguan
    public void createWeek() {
        head = null;
        DayNode tail = null;
        for (String name : DAY_NAMES) {
            DayNode node = new DayNode(name);
            if (head == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
        }
    }

    public boolean isCreated() {
        return head != null;
    }

    /** Mengambil node hari berdasarkan nomor 1-7 (traversal). */
    public DayNode getDay(int number) {
        if (number < 1) {
            return null;
        }
        DayNode cur = head;
        int i = 1;
        while (cur != null && i < number) {
            cur = cur.next;
            i++;
        }
        return cur;
    }


    // 4. Deteksi benturan waktu
    public ActivityNode findConflict(DayNode day, int start, int end) {
        for (ActivityNode cur = day.head; cur != null; cur = cur.next) {
            if (cur.startMinute >= end) {
                break; // node-node berikutnya pasti dimulai setelah interval baru
            }
            if (cur.endMinute > start) {
                return cur; // start baru < end node DAN start node < end baru
            }
        }
        return null;
    }

    // 2 & 3. Menambah aktivitas dengan sorted insertion
    public ActivityNode addActivity(DayNode day, String name, String sport, int start, int end) {
        ActivityNode conflict = findConflict(day, start, end);
        if (conflict != null) {
            return conflict;
        }
        insertSorted(day, new ActivityNode(name, sport, start, end));
        return null;
    }

    private void insertSorted(DayNode day, ActivityNode node) {
        if (day.head == null || node.startMinute < day.head.startMinute) {
            node.next = day.head;
            day.head = node;
            return;
        }
        ActivityNode prev = day.head;
        while (prev.next != null && prev.next.startMinute <= node.startMinute) {
            prev = prev.next;
        }
        node.next = prev.next;
        prev.next = node;
    }


    // Pencarian & akses node
    public ActivityNode getActivity(DayNode day, int number) {
        if (number < 1) {
            return null;
        }
        ActivityNode cur = day.head;
        int i = 1;
        while (cur != null && i < number) {
            cur = cur.next;
            i++;
        }
        return cur;
    }

    /** Mencari aktivitas (nama atau jenis olahraga mengandung kata kunci) di seluruh minggu. */
    public int search(String keyword) {
        String key = keyword.trim().toLowerCase();
        int found = 0;
        for (DayNode d = head; d != null; d = d.next) {
            for (ActivityNode a = d.head; a != null; a = a.next) {
                if (a.name.toLowerCase().contains(key) || a.sportType.toLowerCase().contains(key)) {
                    System.out.println("  " + d.dayName + " | " + a);
                    found++;
                }
            }
        }
        return found;
    }


    // 6. Ubah & hapus
    public ActivityNode deleteActivity(DayNode day, int number) {
        if (number < 1 || day.head == null) {
            return null;
        }
        if (number == 1) {
            ActivityNode removed = day.head;
            day.head = removed.next;
            removed.next = null;
            return removed;
        }
        ActivityNode prev = day.head;
        int i = 1;
        while (prev.next != null && i < number - 1) {
            prev = prev.next;
            i++;
        }
        ActivityNode removed = prev.next;
        if (removed == null) {
            return null;
        }
        prev.next = removed.next;
        removed.next = null;
        return removed;
    }


    public ActivityNode updateActivity(DayNode day, int number,
                                       String name, String sport, int start, int end) {
        ActivityNode node = deleteActivity(day, number);
        ActivityNode conflict = findConflict(day, start, end);
        if (conflict != null) {
            insertSorted(day, node); // kembalikan data lama
            return conflict;
        }
        node.name = name;
        node.sportType = sport;
        node.startMinute = start;
        node.endMinute = end;
        insertSorted(day, node);
        return null;
    }

    // 5. Menampilkan jadwal (traversal)
    public void printDay(DayNode day) {
        System.out.println("=== " + day.dayName.toUpperCase() + " ===");
        if (day.head == null) {
            System.out.println("  (belum ada aktivitas)");
            return;
        }
        int i = 1;
        for (ActivityNode a = day.head; a != null; a = a.next) {
            System.out.println("  " + i + ". " + a);
            i++;
        }
    }

    public void printWeek() {
        System.out.println("########## JADWAL LATIHAN MINGGUAN ##########");
        for (DayNode d = head; d != null; d = d.next) {
            printDay(d);
        }
        System.out.println("#############################################");
    }

    // Simpan & Muat (file teks, satu baris per aktivitas)
    // Format: nomorHari;nama;jenisOlahraga;mulai;selesai
    /** Menyimpan seluruh jadwal ke file. @return jumlah aktivitas yang disimpan. */
    public int saveToFile(String path) throws IOException {
        int count = 0;
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(path)))) {
            int dayNo = 1;
            for (DayNode d = head; d != null; d = d.next, dayNo++) {
                for (ActivityNode a = d.head; a != null; a = a.next) {
                    out.println(dayNo + ";" + clean(a.name) + ";" + clean(a.sportType) + ";"
                            + ActivityNode.formatTime(a.startMinute) + ";"
                            + ActivityNode.formatTime(a.endMinute));
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Memuat jadwal dari file (jadwal saat ini diganti). Setiap baris dimasukkan lewat
     */
    public int[] loadFromFile(String path) throws IOException {
        int loaded = 0;
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            createWeek();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] p = line.split(";");
                try {
                    if (p.length != 5) {
                        throw new IllegalArgumentException("kolom tidak lengkap");
                    }
                    DayNode day = getDay(Integer.parseInt(p[0].trim()));
                    int start = ActivityNode.parseTime(p[3]);
                    int end = ActivityNode.parseTime(p[4]);
                    if (day == null || end <= start
                            || addActivity(day, p[1].trim(), p[2].trim(), start, end) != null) {
                        throw new IllegalArgumentException("data tidak valid / bentrok");
                    }
                    loaded++;
                } catch (IllegalArgumentException e) {
                    skipped++;
                }
            }
        }
        return new int[]{loaded, skipped};
    }

    private String clean(String s) {
        return s.replace(';', ',');
    }

    /** Data contoh untuk demo. */
    public void loadSampleData() {
        createWeek();
        addActivity(getDay(1), "Lari Pagi", "Olahraga ringan", 6 * 60, 7 * 60);
        addActivity(getDay(1), "Latihan Beban", "Olahraga Berat", 17 * 60, 18 * 60 + 30);
        addActivity(getDay(2), "Renang", "Olahraga Berat", 7 * 60, 8 * 60);
        addActivity(getDay(3), "Yoga", "Olahraga Ringan", 6 * 60 + 30, 7 * 60 + 30);
        addActivity(getDay(3), "Futsal", "Olahraga Berat", 19 * 60, 20 * 60 + 30);
        addActivity(getDay(5), "Bersepeda", "Olahraga Ringan", 5 * 60 + 30, 7 * 60);
        addActivity(getDay(6), "Badminton", "Olahraga Ringan", 16 * 60, 18 * 60);
    }
}