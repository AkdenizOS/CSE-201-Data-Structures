/**
 * CSE201 Post-Lab 3 - your deliverable.
 *
 * Read TODO.md before you start. FastSnakeBody must behave exactly like
 * SlowSnakeBody, but size, isEmpty, getHead, getTail, addHead, removeTail and
 * contains must all take the same amount of time no matter how long the snake
 * is. Only toArray and clear may depend on the length.
 *
 * No java.util collection may be used. Arrays and your own node class are
 * allowed, and both must be declared in this file.
 *
 * How it is made fast:
 *
 *   1. The segments are kept in a doubly linked list with a reference to both
 *      ends. getTail reads the tail reference directly, and removeTail steps
 *      back once with tail.prev, so nothing walks the list any more.
 *
 *   2. An int array with one counter per board cell records how many segments
 *      are on that cell. contains only looks at one counter. It is a counter
 *      and not a boolean because the same cell can be in the body twice (the
 *      head moves into the cell the tail is about to leave): 2 -> 1 after
 *      removeTail, so contains is still true.
 */
public class FastSnakeBody implements SnakeBody {

    private final int columns;
    private final int rows;

    /** occupied[row * columns + col] = number of segments on that cell. */
    private final int[] occupied;

    private Node head;
    private Node tail;
    private int size;

    public FastSnakeBody(int columns, int rows) {
        if (columns <= 0 || rows <= 0) {
            throw new IllegalArgumentException(
                "the board must have at least one column and one row");
        }
        this.columns = columns;
        this.rows = rows;
        this.occupied = new int[columns * rows];
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Position getHead() {
        if (head == null) {
            return null;
        }
        return head.position;
    }

    @Override
    public Position getTail() {
        if (tail == null) {
            return null;
        }
        return tail.position;
    }

    @Override
    public void addHead(Position p) {
        if (p == null) {
            return;
        }
        if (!onBoard(p)) {
            throw new IllegalArgumentException("position is not on the board: " + p);
        }
        Node node = new Node(p);
        if (head == null) {
            // first segment: it is the head and the tail at the same time
            head = node;
            tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }
        occupied[indexOf(p)]++;
        size++;
    }

    @Override
    public Position removeTail() {
        if (tail == null) {
            return null;
        }
        Position last = tail.position;
        if (head == tail) {
            // removing the last remaining segment
            head = null;
            tail = null;
        } else {
            Node beforeLast = tail.prev;
            beforeLast.next = null;
            tail.prev = null;
            tail = beforeLast;
        }
        occupied[indexOf(last)]--;
        size--;
        return last;
    }

    @Override
    public boolean contains(Position p) {
        if (p == null || !onBoard(p)) {
            return false;
        }
        return occupied[indexOf(p)] > 0;
    }

    @Override
    public Position[] toArray() {
        Position[] all = new Position[size];
        int i = 0;
        for (Node node = head; node != null; node = node.next) {
            all[i] = node.position;
            i++;
        }
        return all;
    }

    /**
     * Walks the body once and takes every segment off its cell counter, so the
     * work depends on the length of the snake and not on the size of the board.
     */
    @Override
    public void clear() {
        for (Node node = head; node != null; node = node.next) {
            occupied[indexOf(node.position)]--;
        }
        head = null;
        tail = null;
        size = 0;
    }

    private boolean onBoard(Position p) {
        return p.col() >= 0 && p.col() < columns && p.row() >= 0 && p.row() < rows;
    }

    /** The place of an on-board position in the occupied array. */
    private int indexOf(Position p) {
        return p.row() * columns + p.col();
    }
}

/**
 * One segment of a FastSnakeBody. next points toward the tail and prev points
 * toward the head. It is a top-level class, like every class in this course.
 */
class Node {

    final Position position;
    Node prev;
    Node next;

    Node(Position position) {
        this.position = position;
    }
}
