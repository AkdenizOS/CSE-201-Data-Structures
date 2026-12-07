import java.util.ArrayList;
import java.util.List;

public class Lab04 {

    /**
     * Provided. Your power method must increase this by one at the start of
     * every call, including every recursive call. Never reset it; the tests
     * do that themselves. Do not rename it, and do not remove it.
     */
    public static int powerCalls;

    // ===================================================================
    // Part 1: Warm-ups
    // ===================================================================

    public static String reverse(String s) {
        if (s == null) return null;
        if (s.length() <= 1) return s;
        // son karakter + geri kalanın tersi
        return s.charAt(s.length() - 1) + reverse(s.substring(0, s.length() - 1));
    }

    public static int sumDigits(int n) {
        if (n < 0) return -1;
        if (n < 10) return n;
        return n % 10 + sumDigits(n / 10);
    }

    public static int gcd(int a, int b) {
        if (a < 0 || b < 0) return -1;
        if (b == 0) return a;
        return gcd(b, a % b);
    }

    // ===================================================================
    // Part 2: Walking a string or an array (index taşıyan helper'lar)
    // ===================================================================

    public static int countOccurrences(int[] a, int x) {
        if (a == null) return 0;
        return countFrom(a, x, 0);
    }

    private static int countFrom(int[] a, int x, int i) {
        if (i == a.length) return 0;
        return (a[i] == x ? 1 : 0) + countFrom(a, x, i + 1);
    }

    public static boolean isPalindrome(String s) {
        if (s == null) return false;
        return isPal(s, 0, s.length() - 1);
    }

    private static boolean isPal(String s, int left, int right) {
        if (left >= right) return true;
        if (s.charAt(left) != s.charAt(right)) return false;
        return isPal(s, left + 1, right - 1);
    }

    public static int binarySearch(int[] a, int target) {
        if (a == null) return -1;
        return search(a, target, 0, a.length - 1);
    }

    private static int search(int[] a, int target, int low, int high) {
        if (low > high) return -1;
        int mid = low + (high - low) / 2;
        if (a[mid] == target) return mid;
        if (target < a[mid]) return search(a, target, low, mid - 1);
        return search(a, target, mid + 1, high);
    }

    // ===================================================================
    // Part 3: Halving
    // ===================================================================

    public static long power(long base, int exp) {
        powerCalls++;
        if (exp == 0) return 1;
        long half = power(base, exp / 2);   // tek bir recursive çağrı
        long result = half * half;
        if (exp % 2 == 1) result *= base;   // tek üs: bir kez daha base ile çarp
        return result;
    }

    // ===================================================================
    // Part 4: Branching
    // ===================================================================

    public static int countPaths(boolean[][] blocked) {
        if (blocked == null || blocked.length == 0 || blocked[0].length == 0) return 0;
        return paths(blocked, 0, 0);
    }

    // (r, c) hücresinden sağ-alt köşeye kaç yol var
    private static int paths(boolean[][] blocked, int r, int c) {
        int rows = blocked.length, cols = blocked[0].length;
        if (r >= rows || c >= cols) return 0;          // ızgaranın dışı
        if (blocked[r][c]) return 0;                    // kapalı hücre
        if (r == rows - 1 && c == cols - 1) return 1;   // hedefe ulaştık
        return paths(blocked, r, c + 1) + paths(blocked, r + 1, c);
    }

    public static List<String> subsets(String letters) {
        List<String> result = new ArrayList<>();
        if (letters == null) return result;
        buildSubsets(letters, 0, "", result);
        return result;
    }

    // Her karakter için önce "almadan", sonra "alarak" devam et
    private static void buildSubsets(String letters, int i, String current, List<String> out) {
        if (i == letters.length()) {
            out.add(current);
            return;
        }
        buildSubsets(letters, i + 1, current, out);                       // dışarıda bırak
        buildSubsets(letters, i + 1, current + letters.charAt(i), out);   // içine al
    }

    public static List<String> hanoi(int n, char from, char to, char spare) {
        List<String> moves = new ArrayList<>();
        moveTower(n, from, to, spare, moves);
        return moves;
    }

    private static void moveTower(int n, char from, char to, char spare, List<String> moves) {
        if (n <= 0) return;
        moveTower(n - 1, from, spare, to, moves);   // 1) üstteki n-1'i spare'e
        moves.add(from + "->" + to);                // 2) en büyüğü hedefe
        moveTower(n - 1, spare, to, from, moves);   // 3) n-1'i spare'den hedefe
    }

    public static void main(String[] args) {
        System.out.println(reverse("stack"));                         // kcats
        System.out.println(sumDigits(9045));                          // 18
        System.out.println(gcd(48, 18));                              // 6
        System.out.println(countOccurrences(new int[]{1, 2, 1, 1}, 1)); // 3
        System.out.println(isPalindrome("racecar"));                  // true
        System.out.println(binarySearch(new int[]{1, 3, 5, 7, 9}, 7)); // 3
        powerCalls = 0;
        System.out.println(power(2, 10) + " calls=" + powerCalls);   // 1024 calls=5
        boolean[][] g = new boolean[3][3];
        System.out.println(countPaths(g));                            // 6
        g[1][1] = true;
        System.out.println(countPaths(g));                            // 2
        System.out.println(subsets("abc"));         // [, c, b, bc, a, ac, ab, abc]
        System.out.println(hanoi(2, 'A', 'C', 'B'));  // [A->B, A->C, B->C]
    }
}
