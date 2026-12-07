public class Lab08 {
}

// ===================================================================
// Provided interfaces. Do not modify.
// ===================================================================

interface MyList<E> {
    int size();
    boolean isEmpty();
}

interface MyPriorityQueue<E extends Comparable<E>> extends MyList<E> {
    boolean insert(E e);
    E min();
    E removeMin();
}
