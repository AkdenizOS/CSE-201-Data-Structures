public class Lab10 {

    /**
     * Provided. Do not modify.
     * Returns the smallest prime that is greater than or equal to n, and never less than 2.
     */
    public static int nextPrime(int n) {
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
// Provided interfaces. Do not modify.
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
