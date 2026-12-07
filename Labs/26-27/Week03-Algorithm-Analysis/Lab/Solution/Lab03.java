/**
 * CSE201 Lab 3 - Measuring and Classifying Running Time.
 *
 * Read TODO.md before you start.
 *
 * Everything in this file is material to READ. Do not change or delete any of
 * it. Write your own methods inside class Lab03, below the code that is here.
 * Submit this file and nothing else. Do not add a package declaration.
 */

/** The growth classes you may answer with. */
enum Complexity {

    CONSTANT("O(1)"),
    LOGARITHMIC("O(log n)"),
    LINEAR("O(n)"),
    LINEAR_TWO_INPUTS("O(n + m)"),
    LINEARITHMIC("O(n log n)"),
    QUADRATIC("O(n^2)"),
    CUBIC("O(n^3)"),
    EXPONENTIAL("O(2^n)");

    private final String notation;

    Complexity(String notation) {
        this.notation = notation;
    }

    /** For example "O(n log n)". */
    public String notation() {
        return notation;
    }

    @Override
    public String toString() {
        return notation;
    }
}

/** Provided counter for Part 3. Do not modify. */
class OpCounter {

    private long count;

    /** Adds one to the counter. */
    public void tick() {
        count++;
    }

    /** The current count. */
    public long get() {
        return count;
    }

    /** Sets the count back to 0. */
    public void reset() {
        count = 0;
    }
}

public class Lab03 {

    // ===================================================================
    // Part 1: the snippets. Read them and classify them. n is the length of
    // the array parameter, or the value of the integer parameter when the
    // snippet receives a number.
    // ===================================================================

    private static int snippetA(int[] a) {
        int first = a[0];
        int last = a[a.length - 1];
        int middle = a[a.length / 2];
        return first + last + middle;
    }
    //1

    private static int snippetB(int[] a) {
        int total = 0;
        for (int i = 0; i < a.length; i++) {
            total += a[i];
        }
        return total;
    }
    //n
    
    private static int snippetC(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a.length; j++) {
                if (a[i] + a[j] > best) {
                    best = a[i] + a[j];
                }
            }
        }
        return best;
    }
    //n^2

    private static int snippetD(int n) {
        int steps = 0;
        int i = 1;
        while (i < n) {
            i = i * 2;
            steps++;
        }
        return steps;
    }
    //logn

    private static int snippetE(int[] a) {
        int total = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = a.length; j > 1; j = j / 2) {
                total += a[i];
            }
        }
        return total;
    }
    //nlogn

    private static int snippetF(int[] a) {
        int total = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a.length; j++) {
                for (int k = 0; k < a.length; k++) {
                    total += a[i] + a[j] + a[k];
                }
            }
        }
        return total;
    }
    //n^3

    private static long snippetG(int n) {
        long total = 0;
        for (long mask = 0; mask < (1L << n); mask++) {
            total += mask;
        }
        return total;
    }
    //2^n  (mask 0'dan 2^n'e kadar sayıyor)

    private static int snippetH(int[] a) {
        int pairs = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = i + 1; j < a.length; j++) {
                if (a[i] == a[j]) {
                    pairs++;
                }
            }
        }
        return pairs;
    }
    //n*(n-1)/2
    private static int snippetI(int[] a, int[] b) {
        int total = 0;
        for (int i = 0; i < a.length; i++) {
            total += a[i];
        }
        for (int j = 0; j < b.length; j++) {
            total += b[j];
        }
        return total;
    }
    //n+m

    private static int snippetJ(int[] a) {
        int total = 0;
        for (int i = 0; i < a.length; i++) {
            for (int round = 0; round < 100; round++) {
                total += a[i] + round;
            }
        }
        return total;
    }
    //100n
    
    //

    // ===================================================================
    // Part 2: the four loops. Each one returns how many times its body ran.
    // Call them from main to see the numbers, then write countLinear,
    // countSquare, countPairs and countHalving to produce the same numbers
    // with a formula instead of a loop.
    // ===================================================================

    /** Counted by countLinear. */
    public static long loopLinear(long n) {
        long bodies = 0;
        for (long i = 0; i < n; i++) {
            bodies++;
        }
        return bodies;
    }
    //n
    /** Counted by countSquare. */
    public static long loopSquare(long n) {
        long bodies = 0;
        for (long i = 0; i < n; i++) {
            for (long j = 0; j < n; j++) {
                bodies++;
            }
        }
        return bodies;
    }
    //n^2
    /** Counted by countPairs. */
    public static long loopPairs(long n) {
        long bodies = 0;
        for (long i = 0; i < n; i++) {
            for (long j = i + 1; j < n; j++) {
                bodies++;
            }
        }
        return bodies;
    }
    //n*(n-1)/2

    /** Counted by countHalving. */
    public static long loopHalving(long n) {
        long bodies = 0;
        long k = n;
        while (k > 1) {
            k = k / 2;
            bodies++;
        }
        return bodies;
    }
    //logn

    // ===================================================================
    // Part 1a: the growth class of each snippet above.
    // Replace null with one of the Complexity values.
    // ===================================================================

    /** Complexity of snippetA. */
    public static Complexity complexityOfSnippetA() {
        return Complexity.CONSTANT;
    }

    /** Complexity of snippetB. */
    public static Complexity complexityOfSnippetB() {
        return Complexity.LINEAR;
    }

    /** Complexity of snippetC. */
    public static Complexity complexityOfSnippetC() {
        return Complexity.QUADRATIC;
    }

    /** Complexity of snippetD. */
    public static Complexity complexityOfSnippetD() {
        return Complexity.LOGARITHMIC;
    }

    /** Complexity of snippetE. */
    public static Complexity complexityOfSnippetE() {
        return Complexity.LINEARITHMIC;
    }

    /** Complexity of snippetF. */
    public static Complexity complexityOfSnippetF() {
        return Complexity.CUBIC;
    }

    /** Complexity of snippetG. */
    // Döngü 1L << n = 2^n kez döner -> üstel
    public static Complexity complexityOfSnippetG() {
        return Complexity.EXPONENTIAL;
    }

    /** Complexity of snippetH. */
    public static Complexity complexityOfSnippetH() {
        return Complexity.QUADRATIC;
    }

    /** Complexity of snippetI. */
    public static Complexity complexityOfSnippetI() {
        return Complexity.LINEAR_TWO_INPUTS;
    }

    /** Complexity of snippetJ. */
    public static Complexity complexityOfSnippetJ() {
        return Complexity.LINEAR;
    }

    // ===================================================================
    // Part 1b: the growth class of each running-time expression.
    // ===================================================================

    /** 5n + 20 */
    public static Complexity dominantTerm1() {
        return Complexity.LINEAR;
    }

    /** 3n^2 + 100n + 500 */
    public static Complexity dominantTerm2() {
        return Complexity.QUADRATIC;
    }

    /** 8 log n + 200 */
    public static Complexity dominantTerm3() {
        return Complexity.LOGARITHMIC;
    }

    /** 2n^3 + 50n^2 + 1000 */
    public static Complexity dominantTerm4() {
        return Complexity.CUBIC;
    }

    /** 7n log n + 4n + 30 */
    public static Complexity dominantTerm5() {
        return Complexity.LINEARITHMIC;
    }

    // ===================================================================
    // Part 2: the same numbers the loops above return, as formulas.
    // No loop, no recursion, no call to a loopX method. Negative n returns -1.
    // ===================================================================

    /** Must equal loopLinear(n) for every n. */
    public static long countLinear(long n) {
        if(n<0) return -1;
        return n;
    }

    /** Must equal loopSquare(n) for every n. */
    public static long countSquare(long n) {
        if(n<0) return -1;
        return n*n;
    }

    /** Must equal loopPairs(n) for every n. */
    public static long countPairs(long n) {
        if(n<0) return -1;
        return n*(n-1)/2;
    }

    /** Must equal loopHalving(n) for every n. Math.log is off by one at exact
     *  powers of two, so this uses an exact bit operation instead. */
    public static long countHalving(long n) {
        if(n<0) return -1;
        if(n<=1) return 0;
        // floor(log2 n): en yüksek 1 bitinin konumu. Math.log kullanılmaz
        // (hem doğal log, hem de 2'nin kuvvetlerinde yuvarlama hatası yapar).
        return 63 - Long.numberOfLeadingZeros(n);
    }

    // ===================================================================
    // Part 3: two ways to answer the same question, with their
    // comparisons counted. Tick once per comparison, nowhere else.
    // ===================================================================

    /** Compares every pair i < j. Stops at the first equal pair. */
    public static boolean hasDuplicateBrute(int[] a, OpCounter c) {
         if(a==null||a.length<2) return false;
        for(int i=0;i<a.length;i++){
            for(int j=i+1;j<a.length;j++){
                c.tick();
                if(a[i]==a[j]){
                    return true;
                }
            }
        }
        return false;
    }

    /** The array is non-decreasing, so equal values are neighbours. */
    public static boolean hasDuplicateSorted(int[] a, OpCounter c) {
        if(a==null||a.length<2) return false;
        for(int i=1;i<a.length;i++){
            c.tick();
            if(a[i-1]==a[i]){
                return true;
            }
        }
        return false;
    }

    /** The worst-case growth class of hasDuplicateSorted. */
    public static Complexity fasterMethodClass() {
        return Complexity.LINEAR;
    }


    /** Free space for your own experiments. Its output is not graded. */
    public static void main(String[] args) {
        long[] ns = {0, 1, 2, 3, 5, 8, 16, 1000, 1024};
        for (long n : ns) {
            System.out.println("n=" + n
                + "  linear " + loopLinear(n) + "/" + countLinear(n)
                + "  square " + loopSquare(n) + "/" + countSquare(n)
                + "  pairs " + loopPairs(n) + "/" + countPairs(n)
                + "  halving " + loopHalving(n) + "/" + countHalving(n));
        }
        OpCounter c = new OpCounter();
        System.out.println(hasDuplicateBrute(new int[]{4, 1, 4, 2}, c) + " ticks=" + c.get()); c.reset();
        System.out.println(hasDuplicateBrute(new int[]{1, 2, 3, 4}, c) + " ticks=" + c.get()); c.reset();
        System.out.println(hasDuplicateSorted(new int[]{1, 2, 2, 3}, c) + " ticks=" + c.get()); c.reset();
        System.out.println(hasDuplicateSorted(new int[]{1, 2, 3, 4}, c) + " ticks=" + c.get());
    }
}
