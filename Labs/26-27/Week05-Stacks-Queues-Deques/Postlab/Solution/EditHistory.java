/**
 * CSE201 Post-Lab 5 - your deliverable.
 *
 * Read TODO.md before you start. Write BoundedDeque (Part 1) and EditHistory
 * (Part 2). MyList and EditAction at the bottom of this file are provided: do
 * not change them. Do not use anything from java.util, do not add a package
 * declaration, and keep every class top-level.
 */
public class EditHistory {

    private BoundedDeque<EditAction> undoHistory; // newest = top of the undo stack
    private BoundedDeque<EditAction> redoHistory; // newest = top of the redo stack
    private int limit;

    /** Empty histories that keep at most limit actions. */
    public EditHistory(int limit) {
        if (limit < 1) {
            limit = 1;
        }
        this.limit = limit;
        undoHistory = new BoundedDeque<EditAction>(limit);
        redoHistory = new BoundedDeque<EditAction>(limit);
    }

    public void record(EditAction a) {
        if (a == null) {
            return; // change nothing, not even the redo history
        }
        undoHistory.addLast(a); // forgets the oldest if full
        redoHistory.clear();    // a new change throws the redo history away
    }

    public EditAction undo() {
        EditAction a = undoHistory.removeLast();
        if (a == null) {
            return null;
        }
        redoHistory.addLast(a);
        return a;
    }

    public EditAction redo() {
        EditAction a = redoHistory.removeLast();
        if (a == null) {
            return null;
        }
        undoHistory.addLast(a); // NOT record(): that would empty the redo history
        return a;
    }

    public boolean canUndo() {
        return !undoHistory.isEmpty();
    }

    public boolean canRedo() {
        return !redoHistory.isEmpty();
    }

    public EditAction peekUndo() {
        return undoHistory.peekLast();
    }

    public EditAction peekRedo() {
        return redoHistory.peekLast();
    }

    public int undoSize() {
        return undoHistory.size();
    }

    public int redoSize() {
        return redoHistory.size();
    }

    public int limit() {
        return limit;
    }

    /** The toString() of every undoable action, oldest to newest. */
    public String[] undoLabels() {
        String[] labels = new String[undoHistory.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = undoHistory.get(i).toString();
        }
        return labels;
    }

    public void clear() {
        undoHistory.clear();
        redoHistory.clear();
    }
}

class BoundedDeque<E> implements MyList<E> {

    E[] data;
    int front;
    int size;

    /** An empty deque that can hold capacity elements. */
    @SuppressWarnings("unchecked")
    public BoundedDeque(int capacity) {
        if (capacity < 1) {
            capacity = 1;
        }
        data = (E[]) new Object[capacity];
        front = 0;
        size = 0;
    }

    /** Adds e as the newest element; returns the forgotten oldest element, or null. */
    public E addLast(E e) {
        E forgotten = null;
        if (size == data.length) {
            forgotten = removeFirst(); // make room by forgetting the oldest
        }
        data[(front + size) % data.length] = e;
        size++;
        return forgotten;
    }

    public E removeFirst() {
        if (size == 0) {
            return null;
        }
        E e = data[front];
        data[front] = null;
        front = (front + 1) % data.length;
        size--;
        return e;
    }

    public E removeLast() {
        if (size == 0) {
            return null;
        }
        int last = (front + size - 1) % data.length;
        E e = data[last];
        data[last] = null;
        size--;
        return e;
    }

    public E peekFirst() {
        if (size == 0) {
            return null;
        }
        return data[front];
    }

    public E peekLast() {
        if (size == 0) {
            return null;
        }
        return data[(front + size - 1) % data.length];
    }

    /** Element i, counting from the oldest (0). */
    public E get(int i) {
        if (i < 0 || i >= size) {
            return null;
        }
        return data[(front + i) % data.length];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int capacity() {
        return data.length;
    }

    public void clear() {
        for (int i = 0; i < data.length; i++) {
            data[i] = null;
        }
        front = 0;
        size = 0;
    }
}

// ===================================================================
// Provided. Do not modify.
// ===================================================================

interface MyList<E> {
    int size();
    boolean isEmpty();
}

/**
 * One change to the text: inserting or deleting a piece of text at a position.
 * Immutable. Create one with EditAction.insert or EditAction.delete.
 */
class EditAction {

    private final boolean insert;
    private final int position;
    private final String text;

    private EditAction(boolean insert, int position, String text) {
        this.insert = insert;
        this.position = position;
        this.text = text;
    }

    /** An action that inserts text at position. */
    public static EditAction insert(int position, String text) {
        return new EditAction(true, position, text);
    }

    /** An action that deletes text starting at position. */
    public static EditAction delete(int position, String text) {
        return new EditAction(false, position, text);
    }

    /** True for an insertion, false for a deletion. */
    public boolean isInsert() {
        return insert;
    }

    /** Where the change happens. */
    public int position() {
        return position;
    }

    /** The text inserted or deleted. */
    public String text() {
        return text;
    }

    /** The action that takes this one back. */
    public EditAction inverse() {
        return new EditAction(!insert, position, text);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EditAction)) {
            return false;
        }
        EditAction other = (EditAction) o;
        return insert == other.insert && position == other.position
                && (text == null ? other.text == null : text.equals(other.text));
    }

    @Override
    public int hashCode() {
        int h = insert ? 1 : 0;
        h = 31 * h + position;
        return 31 * h + (text == null ? 0 : text.hashCode());
    }

    /** For example INSERT@12:"hello" or DELETE@3:"abc". */
    @Override
    public String toString() {
        return (insert ? "INSERT" : "DELETE") + "@" + position + ":\"" + text + "\"";
    }
}
