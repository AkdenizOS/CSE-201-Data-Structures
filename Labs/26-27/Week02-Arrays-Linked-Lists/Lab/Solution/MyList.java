/**
 * CSE201 Lab 2 - provided interface. Do not modify or submit this file.
 *
 * Every list class in Lab02.java implements it. Indices are zero-based, and
 * invalid operations return the stated value instead of throwing.
 */
public interface MyList<E> {

    /** The number of elements currently stored. */
    int size();

    /** True only when the size is 0. */
    boolean isEmpty();

    /** Removes all elements and restores the empty-list state. */
    void clear();

    /** Inserts an element at index 0. */
    void addFirst(E e);

    /** Inserts an element after the current final element. */
    void addLast(E e);

    /** Inserts at an index from 0 through size(). Does nothing when invalid. */
    void insertAt(int index, E e);

    /** Removes and returns the first element, or null when empty. */
    E removeFirst();

    /** Removes and returns the final element, or null when empty. */
    E removeLast();

    /** Removes and returns the element at a valid index, or null when invalid. */
    E removeAt(int index);

    /** The element at a valid index, or null when invalid. */
    E get(int index);

    /** Replaces and returns the old element at a valid index, or null. */
    E set(int index, E e);

    /** The index of the first matching element, or -1 when it is absent. */
    int indexOf(E o);

    /** Removes only the first matching element and reports whether it happened. */
    boolean remove(E o);
}
