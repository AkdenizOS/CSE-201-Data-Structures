import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * CSE201 Post-Lab 7 - your deliverable.
 *
 * Read TODO.md before you start. Write SortedPriorityQueue. Entry and LocEntry
 * at the bottom of this file are provided: do not change them. Do not add a
 * package declaration, and keep every class top-level.
 */
public class SortedPriorityQueue<K extends Comparable<K>, V> {

    LocEntry<K, V> head;
    LocEntry<K, V> tail;
    int size;

    /** An empty queue that uses the keys' natural order. */
    public SortedPriorityQueue() {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** An empty queue that uses comp; a null comp means natural order. */
    public SortedPriorityQueue(Comparator<K> comp) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int size() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isEmpty() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public Entry<K, V> insert(K key, V value) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public Entry<K, V> min() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public Entry<K, V> removeMin() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public V remove(Entry<K, V> e) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public K replaceKey(Entry<K, V> e, K key) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public V replaceValue(Entry<K, V> e, V value) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<Entry<K, V>> toList() {
        throw new UnsupportedOperationException("Not implemented");
    }
}

// ===================================================================
// Provided. Do not modify.
// ===================================================================

interface Entry<K, V> {
    K getKey();
    V getValue();
}

/** A location-aware entry: the entry is also the node of the linked list. */
class LocEntry<K, V> implements Entry<K, V> {
    K key;
    V value;
    LocEntry<K, V> prev;
    LocEntry<K, V> next;
    Object owner;   // the queue that holds this entry, or null once it has been removed

    LocEntry(K key, V value, Object owner) {
        this.key = key;
        this.value = value;
        this.owner = owner;
        this.prev = null;
        this.next = null;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }
}
