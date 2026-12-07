/**
 * CSE201 Post-Lab 7 - the key of a task. Provided and complete.
 * Do not modify or submit this file.
 *
 * A smaller key is more pressing: keys compare by urgency first
 * (1 = critical ... 5 = someday), then by due day (days from today,
 * sooner first). Two tasks with the same urgency and due day have equal
 * keys; the queue's tie rule decides their order.
 */
public final class TaskKey implements Comparable<TaskKey> {

    private final int urgency;
    private final int dueDay;

    public TaskKey(int urgency, int dueDay) {
        this.urgency = urgency;
        this.dueDay = dueDay;
    }

    public int urgency() {
        return urgency;
    }

    public int dueDay() {
        return dueDay;
    }

    @Override
    public int compareTo(TaskKey other) {
        if (urgency != other.urgency) {
            return Integer.compare(urgency, other.urgency);
        }
        return Integer.compare(dueDay, other.dueDay);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TaskKey)) {
            return false;
        }
        TaskKey k = (TaskKey) o;
        return urgency == k.urgency && dueDay == k.dueDay;
    }

    @Override
    public int hashCode() {
        return 31 * urgency + dueDay;
    }

    @Override
    public String toString() {
        return "(urgency " + urgency + ", due day " + dueDay + ")";
    }
}
