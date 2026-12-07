import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * CSE201 Post-Lab 9 - your deliverable.
 *
 * Read TODO.md before you start. Write AdaptableHeapPQ. Entry and LocEntry
 * at the bottom of this file are provided: do not change them. Do not add a
 * package declaration, and keep every class top-level.
 */
public class AdaptableHeapPQ<K extends Comparable<K>, V> {

    ArrayList<LocEntry<K, V>> heap;
    long nextSeq;

    /** An empty queue that uses the keys' natural order. */
    public AdaptableHeapPQ() {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** An empty queue that uses comp; a null comp means natural order. */
    public AdaptableHeapPQ(Comparator<K> comp) {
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

    public int indexOf(Entry<K, V> e) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<K> keysInArrayOrder() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<V> valuesInArrayOrder() {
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

/** A location-aware entry: it records its current position in the heap. */
class LocEntry<K, V> implements Entry<K, V> {
    K key;
    V value;
    int index;      // the entry's current position in heap, or -1 once it has been removed
    long seq;       // its tie-break number: among equal keys, the smaller seq comes first
    Object owner;   // the queue that holds this entry, or null once it has been removed

    LocEntry(K key, V value, int index, long seq, Object owner) {
        this.key = key;
        this.value = value;
        this.index = index;
        this.seq = seq;
        this.owner = owner;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }
}
