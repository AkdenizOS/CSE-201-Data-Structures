/**
 * CSE201 Post-Lab 0 - SplitPal.
 *
 * Read TODO.md before you start. Everything you write goes into this file.
 *
 * All amounts are whole kurus in long values: 12,34 TL is 1234. Do not use
 * double, float or BigDecimal anywhere in this file, and do not use
 * String.format or NumberFormat in formatTL.
 *
 * Only static methods, no package declaration, no printing, and no array that
 * is passed in may be modified.
 */
public class BillSplitter {

    /**
     * Part 1. One share per person: the even share rounded down, with the
     * leftover kurus given one each to the people at the front of the array.
     * The shares must add up exactly to total.
     */
    public static long[] splitEvenly(long total, int people) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Part 2. Shares proportional to the weights, using the largest-remainder
     * method: the leftover kurus go to the largest remainders, and equal
     * remainders are settled by the lower index.
     */
    public static long[] splitByWeights(long total, int[] weights) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Part 3. subtotal x percent / 100, rounded to the nearest kurus, halves up. */
    public static long tipAmount(long subtotal, int percent) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Part 4. paid[i] - owed[i] for every person. */
    public static long[] balances(long[] paid, long[] owed) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Part 4. Transfers {from, to, amount} that bring every balance to zero,
     * built with the exact procedure in TODO.md. The argument is not modified.
     */
    public static long[][] settleUp(long[] balances) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** Part 5. Turkish format, for example 123450 becomes "1.234,50 TL". */
    public static String formatTL(long kurus) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
