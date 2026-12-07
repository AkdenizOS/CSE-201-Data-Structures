public class Lab05 {
}

// ===================================================================
// Provided interfaces. Do not modify.
// ===================================================================

interface MyList<E> {
    int size();
    boolean isEmpty();
}

interface MyStack<E> extends MyList<E> {
    boolean push(E e);
    E pop();
    E top();
}

interface MyQueue<E> extends MyList<E> {
    boolean enqueue(E e);
    E dequeue();
    E first();
}
