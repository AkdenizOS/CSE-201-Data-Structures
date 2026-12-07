import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * CSE201 Post-Lab 10 - your deliverable.
 *
 * Read TODO.md before you start. Write ChainHashMap. MyList, MyMap and
 * ChainNode at the bottom of this file, and nextPrime inside the class, are
 * provided: do not change them. Do not add a package declaration, and keep
 * every class top-level.
 */
public class ChainHashMap<K, V> implements MyMap<K, V> {

    ChainNode<K, V>[] table;
    int size;

    /** An empty map with 11 buckets. */
    public ChainHashMap() {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** An empty map with nextPrime(capacity) buckets. */
    public ChainHashMap(int capacity) {
        throw new UnsupportedOperationException("Not implemented");
    }

    private int hash(K key) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int index(K key) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public double loadFactor() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public V put(K key, V value) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public V get(K key) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public V remove(K key) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean containsKey(K key) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int size() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isEmpty() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int capacity() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int chainLength(int i) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<K> bucketKeys(int i) {
        throw new UnsupportedOperationException("Not implemented");
    }

    private void resize() {
        throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Provided. Do not modify.
     * Returns the smallest prime that is greater than or equal to n, and never less than 2.
     */
    private static int nextPrime(int n) {
        int p = Math.max(n, 2);
        while (true) {
            boolean prime = true;
            for (int d = 2; d <= p / d; d++) {
                if (p % d == 0) {
                    prime = false;
                    break;
                }
            }
            if (prime) {
                return p;
            }
            p++;
        }
    }
}

// ===================================================================
// Provided. Do not modify.
// ===================================================================

interface MyList<K> {
    int size();
    boolean isEmpty();
}

interface MyMap<K, V> extends MyList<K> {
    V put(K key, V value);
    V get(K key);
    V remove(K key);
    boolean containsKey(K key);
}

/** One entry of a chain. */
class ChainNode<K, V> {
    K key;
    V value;
    ChainNode<K, V> next;   // the next node in the same chain, or null

    ChainNode(K key, V value, ChainNode<K, V> next) {
        this.key = key;
        this.value = value;
        this.next = next;
    }
}
