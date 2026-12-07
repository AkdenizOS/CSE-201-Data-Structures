/**
 * CSE201 Post-Lab 10 - a key with a deliberately poor hash code. Provided and
 * complete. Do not modify or submit this file.
 *
 * A WeakKey holds the same signature string as a String key and is equal to
 * another WeakKey with the same text. Its hash code, though, is only the sum
 * of the character codes, so "ad" and "bc" (both 197) always share a chain,
 * whatever the table size. The Hash Inspector uses it to show what a poor hash
 * code does to your chains.
 */
public final class WeakKey {

    final String text;

    WeakKey(String text) {
        this.text = text;
    }

    @Override
    public int hashCode() {
        int sum = 0;
        for (int i = 0; i < text.length(); i++) {
            sum += text.charAt(i);
        }
        return sum;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof WeakKey && text.equals(((WeakKey) other).text);
    }

    @Override
    public String toString() {
        return text;
    }
}
