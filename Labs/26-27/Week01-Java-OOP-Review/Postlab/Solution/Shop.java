import java.util.Comparator;
import java.util.List;
import java.util.*;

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
        if(sku==null||sku.isBlank()){
            throw new IllegalArgumentException("Error");
        }
        if(name==null||name.isBlank()){
            throw new IllegalArgumentException("Error");
        }
        if(price<0){
            throw new IllegalArgumentException("Error");
        }
        if(rating<1||rating>5){
            throw new IllegalArgumentException("Error");
        }
        this.sku=sku;
        this.name=name;
        this.price=price;
        this.rating=rating;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }

    public int getRating() {
        return rating;
    }

    /** The cost of shipping one parcel containing this product. */
    public abstract long shippingCost();

    /** The product category. */
    public abstract String category();

    @Override
    public boolean equals(Object o) {
    if (o == null) {
            return false;
        }  
        //instanceOf kullanmadan yapmak için farklı yerlere bakmak gerekti ama bu instance yazdığı için sayılır mu bilmiyorum
        if (!Product.class.isInstance(o)) {
            return false;
        }
        //o object olduğundan karşılaştırmak için product yapmam gerekti
    Product copy=(Product) o;
    return sku.equals(copy.getSku());
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }

    @Override
    public int compareTo(Product o) {
       if(name.equalsIgnoreCase(o.getName())){
           return sku.compareTo(o.getSku());
       }
       return name.compareToIgnoreCase(o.getName());
    }

    @Override
    public String toString() {
        return "["+getSku()+"] "+getName();
    }
}

/** Part 2. */
class PhysicalProduct extends Product {

    private final int weightGrams;

    public PhysicalProduct(String sku, String name, long price, int rating, int weightGrams) {
        super(sku, name, price, rating);
        if(weightGrams<=0){
            throw new IllegalArgumentException("Error");
        }
        this.weightGrams=weightGrams;
    }

    @Override
    public long shippingCost() {
        int a= 1+((weightGrams-1)/1000);
        int cost=1500+(500*a);
        return cost;
    }

    @Override
    public String category() {
        return "Physical";
    }
}

/** Part 2. */
class DigitalProduct extends Product {

    private final int sizeMB;

    public DigitalProduct(String sku, String name, long price, int rating, int sizeMB) {
        super(sku, name, price, rating);
        if(sizeMB<=0){
            throw new IllegalArgumentException("Error");
        }
        this.sizeMB=sizeMB;
    }

    @Override
    public long shippingCost() {
      return 0;
    }

    @Override
    public String category() {
        return "Digital";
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
        if(percent<1||percent>100){
            throw new IllegalArgumentException("Error");
        }
        if(maxOff<0){
            throw new IllegalArgumentException("Error");
        }
        if(code==null||code.isBlank()){
            throw new IllegalArgumentException("Error");
        }
        this.code=code;
        this.percent=percent;
        this.maxOff=maxOff;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public long amountOff(long subtotal, int totalQuantity) {
     long copyOff=subtotal*percent/100;
     return Math.min(copyOff,maxOff);
    }
}

/** Part 3. */
class FixedOff implements Discount {

    private final String code;
    private final long amount;
    private final long minSubtotal;

    public FixedOff(String code, long amount, long minSubtotal) {
       if(minSubtotal<0){
            throw new IllegalArgumentException("Error");
        }
        if(amount<0){
            throw new IllegalArgumentException("Error");
        }
        if(code==null||code.isBlank()){
            throw new IllegalArgumentException("Error");
        }
        this.code=code;
        this.amount=amount;
        this.minSubtotal=minSubtotal;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public long amountOff(long subtotal, int totalQuantity) {
        if(subtotal>=minSubtotal){
            return Math.min(amount,subtotal);
        }
        return 0;
    }
}

/**
 * Part 4. A cart of lines. Each line holds one product and a quantity, and the
 * lines stay in the order in which each product was first added.
 *
 * Choose your own storage for the lines; java.util collections are allowed.
 */
class Cart<T extends Product> {
    //burada 2 tane map ile tüm ürünleri gezebiliyorum
    //sku ve T ile product un kendisini tutuyorum istediğim bilgiyi çağırabiliyorum
    private Map<String, T> urunler = new LinkedHashMap<>();
    //sku ve sayısını tutyor
    private Map<String, Integer> miktar = new LinkedHashMap<>();
    
    public void add(T product, int quantity) {
       if (product == null || quantity <= 0) {
            throw new IllegalArgumentException("Error");
        }
        
        int mevcutm = 0;
        //eğer zaten varsa miktarına ekliyorum
        if (miktar.containsKey(product.getSku())) {
            mevcutm = miktar.get(product.getSku());
        }
        
        int yeniMiktar = mevcutm + quantity;
        if (yeniMiktar > 99) {
            throw new IllegalArgumentException("Error");
        }
        //yoksa yaratıyorum
        if (!urunler.containsKey(product.getSku())) {
            urunler.put(product.getSku(), product);
        }
        //son sonda map e koyuyorum
        miktar.put(product.getSku(), yeniMiktar);
        
    }

    public boolean setQuantity(String sku, int quantity) {
        if(quantity<0||quantity>99){
            throw new IllegalArgumentException("Error");
        }
        if(!urunler.containsKey(sku)){
            return false;
        }
        
        if(quantity==0){
            urunler.remove(sku);
            miktar.remove(sku);
            return true;
        }
        miktar.put(sku,quantity);
        return true;
    }

    public boolean remove(String sku) {
      if(!urunler.containsKey(sku)){
          return false;
      }
      urunler.remove(sku);
      miktar.remove(sku);
      return true;
    }

    public int lineCount() {
    return urunler.size();
    }

    public int totalQuantity() {
        int total=0;
       for(int miktar : miktar.values()) {
            total += miktar;
        }
       return total;
       
    }

    public List<T> products() {
        //bendn tüm T leri istiyor
        return new ArrayList<>(urunler.values());
    }

    public long subtotal() {
        long total=0;
        for(String a:urunler.keySet()){
            total+= urunler.get(a).getPrice()*miktar.get(a);
        }
        return total; 
    }

    public long shipping() {
        if(subtotal()>=200000){
            return 0;
        }
        long max=0;
        for (String a : urunler.keySet()) {
            if (urunler.get(a).shippingCost() > max) {
                max = urunler.get(a).shippingCost();
            }
        }
        return max;

    }

    public long total(Discount d) {
        long indirim = 0;
        
        if (d != null) {
            indirim = d.amountOff(subtotal(), totalQuantity());
        }
        
        return subtotal() - indirim + shipping();
    }
}

/** Part 5. */
public class Shop {
    
    
    public static Comparator<Product> byPriceAscending() {
        //ilk a ve b diye bir rastgele nesne aldım
         return (a,b) -> {
        //sonra karşılaştırma ile -1 0 1 çıkmalarını bekledim
        //-1 b daha büyük 0 eşit 1 a daha büyük
            int result = Long.compare(a.getPrice(), b.getPrice());
            //çıkan sonuç eşit olmadığı sürece işime yarayacağı için ayıklama yapıp return ettim
            if(result!=0) {
                return result;
            }
            //eğer eşit ise compareTo ile dediği natural order(isime göre) yaptım
            return a.compareTo(b);
        };
    }

    public static Comparator<Product> byRatingDescending() {
        return (a,b)->{
            //aynı şekilde a ve b diye bir rastgele nesne aldım
            int result = Integer.compare(b.getRating(), a.getRating());
            //-1 0 1 karşılatırması
            //0 değil ise gönder
            if(result!=0) {
                return result;
            }
            //0 ise natual order 
            return a.compareTo(b);
        };
    }

    public static <T extends Product> List<T> sorted(List<T> items, Comparator<? super T> order) {
        List<T> copy = new ArrayList<>(items);
        if (order == null) {
            //copy listesini order null olduğu için ilk yaptığımız isim e göre 
            //yani klasik natural order a göre sıralıyor
           Collections.sort(copy);
        } else {
            //copy list ini order kuralına göre sıralıyor
            Collections.sort(copy, order);
        }
        return copy;
    }

   public static Discount bestDiscount(Cart<?> cart, List<Discount> coupons) {
        if (coupons == null || coupons.isEmpty()) {
            return null;
        }
        long maxDiscount = 0;
        Discount best = null;
        long subt = cart.subtotal();
        int quan = cart.totalQuantity();

        for (Discount coup : coupons) {
            long disamount = coup.amountOff(subt, quan);
            if (disamount > maxDiscount) {
                maxDiscount = disamount;
                best = coup;
            }
        }
        return best;
    }
}





