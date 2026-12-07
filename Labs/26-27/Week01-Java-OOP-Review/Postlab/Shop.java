import java.util.Comparator;
import java.util.List;

/**
 * CSE201 Post-Lab 1 - ShopCart.
 *
 * Read TODO.md before you start. Everything you write goes into this file.
 * The declarations below are the ones TODO.md requires; fill in the bodies.
 *
 * Only Shop is public. Do not add a package declaration.
 * All money is whole kurus in long values: no double and no float anywhere.
 * Do not use instanceof, and do not compare category() values.
 */

/** Part 1. */
abstract class Product implements Comparable<Product> {

    private final String sku;
    private String name;
    private long price;
    private int rating;

    public Product(String sku, String name, long price, int rating) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public String getSku() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public long getPrice() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int getRating() {
        throw new UnsupportedOperationException("Not implemented");
    }

    /** The cost of shipping one parcel containing this product. */
    public abstract long shippingCost();

    /** The product category. */
    public abstract String category();

    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public int compareTo(Product o) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("Not implemented");
    }
}

/** Part 2. */
class PhysicalProduct extends Product {

    private final int weightGrams;

    public PhysicalProduct(String sku, String name, long price, int rating, int weightGrams) {
        super(sku, name, price, rating);
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public long shippingCost() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public String category() {
        throw new UnsupportedOperationException("Not implemented");
    }
}

/** Part 2. */
class DigitalProduct extends Product {

    private final int sizeMB;

    public DigitalProduct(String sku, String name, long price, int rating, int sizeMB) {
        super(sku, name, price, rating);
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public long shippingCost() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public String category() {
        throw new UnsupportedOperationException("Not implemented");
    }
}

/** Part 3. */
interface Discount {

    String code();

    long amountOff(long subtotal, int totalQuantity);
}

/** Part 3. */
class PercentOff implements Discount {

    private final String code;
    private final int percent;
    private final long maxOff;

    public PercentOff(String code, int percent, long maxOff) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public String code() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public long amountOff(long subtotal, int totalQuantity) {
        throw new UnsupportedOperationException("Not implemented");
    }
}

/** Part 3. */
class FixedOff implements Discount {

    private final String code;
    private final long amount;
    private final long minSubtotal;

    public FixedOff(String code, long amount, long minSubtotal) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public String code() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public long amountOff(long subtotal, int totalQuantity) {
        throw new UnsupportedOperationException("Not implemented");
    }
}

/**
 * Part 4. A cart of lines. Each line holds one product and a quantity, and the
 * lines stay in the order in which each product was first added.
 *
 * Choose your own storage for the lines; java.util collections are allowed.
 */
class Cart<T extends Product> {

    public void add(T product, int quantity) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean setQuantity(String sku, int quantity) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean remove(String sku) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int lineCount() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int totalQuantity() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<T> products() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public long subtotal() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public long shipping() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public long total(Discount d) {
        throw new UnsupportedOperationException("Not implemented");
    }
}

/** Part 5. */
public class Shop {

    public static Comparator<Product> byPriceAscending() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public static Comparator<Product> byRatingDescending() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public static <T extends Product> List<T> sorted(List<T> items, Comparator<? super T> order) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public static Discount bestDiscount(Cart<?> cart, List<Discount> coupons) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
