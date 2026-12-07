/**
 * CSE201 Post-Lab 7 - one row of the TaskBoard. Provided and complete.
 * Do not modify or submit this file.
 *
 * A row keeps the entry the queue handed out for its task. Complete, Delete
 * and Edit give that entry back to the queue, which reaches the task through
 * it without searching the list.
 */
public class Task {

    private final Entry<TaskKey, String> entry;

    public Task(Entry<TaskKey, String> entry) {
        this.entry = entry;
    }

    public Entry<TaskKey, String> entry() {
        return entry;
    }

    public TaskKey key() {
        return entry.getKey();
    }

    public String title() {
        return entry.getValue();
    }

    @Override
    public String toString() {
        return title();
    }
}
