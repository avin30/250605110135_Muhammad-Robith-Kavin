package manajemenjadwal;

/**
 * Node hari pada linked list luar. Setiap hari memiliki linked list aktivitas
 * (nested linked list) yang selalu terurut berdasarkan waktu mulai.
 */
public class DayNode {
    String dayName;
    ActivityNode head; // head linked list aktivitas pada hari ini
    DayNode next;

    public DayNode(String dayName) {
        this.dayName = dayName;
        this.head = null;
        this.next = null;
    }

    public int countActivities() {
        int count = 0;
        for (ActivityNode cur = head; cur != null; cur = cur.next) {
            count++;
        }
        return count;
    }
}