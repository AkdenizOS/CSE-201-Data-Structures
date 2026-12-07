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
    public static long[] splitEvenly(long total, int people) throws IllegalArgumentException{
        if (total < 0 || people <= 0) {
            throw new IllegalArgumentException("Error");
        }

        long[] paylasim = new long[people];
        long share=total/people; 
        long left=total % people;  
        for (int i = 0; i < people; i++) {
            paylasim[i] = share;
            if (i < left) {
                paylasim[i]++;
            }
        }
        return paylasim;
    }

    /**
     * Part 2. Shares proportional to the weights, using the largest-remainder
     * method: the leftover kurus go to the largest remainders, and equal
     * remainders are settled by the lower index.
     */
    public static long[] splitByWeights(long total, int[] weights) throws IllegalArgumentException{
        if (total < 0) {
            throw new IllegalArgumentException("Error");
        }
        if (weights == null || weights.length == 0) {
            throw new IllegalArgumentException("Error");
        }
        long totalWeights = 0;
        
        for (int a : weights) {
            if (a < 0) {
                throw new IllegalArgumentException("aError");
            }
            totalWeights += a;
        }
        
        if (totalWeights == 0) {
            throw new IllegalArgumentException("Error");
        }

        long[] shares = new long[weights.length];
        long[] kalanlar = new long[weights.length];
        long verilen = 0;

        for (int i = 0; i < weights.length; i++) {
            shares[i] = (total * weights[i]) / totalWeights;
            kalanlar[i] = (total * weights[i]) % totalWeights;
            verilen += shares[i];
        }

        long artan = total - verilen;

        for (long k = 0; k < artan; k++) {
            int kalanindex = -1;
            long maxkalan = -1;
        
            for (int i = 0; i < weights.length; i++) {
                if (kalanlar[i] > maxkalan) {
                    maxkalan = kalanlar[i];
                    kalanindex = i;
                }
            }
            shares[kalanindex]++;
            kalanlar[kalanindex] = -1; 
        }
        return shares;
    }

    /** Part 3. subtotal x percent / 100, rounded to the nearest kurus, halves up. */
    public static long tipAmount(long subtotal, int percent) {
        if (subtotal < 0 || percent < 0) {
            throw new IllegalArgumentException("Error");
        }

        return (subtotal * percent + 50) / 100;
    }

    /** Part 4. paid[i] - owed[i] for every person. */
    public static long[] balances(long[] paid, long[] owed) throws IllegalArgumentException {
        if (paid == null || owed == null || paid.length != owed.length) {
            throw new IllegalArgumentException("Error");
        }
        
        long[] bal = new long[paid.length];
        for (int i = 0; i < paid.length; i++) {
            bal[i] = paid[i] - owed[i];
        }
        return bal;
    }
    /**
     * Part 4. Transfers {from, to, amount} that bring every balance to zero,
     * built with the exact procedure in TODO.md. The argument is not modified.
     */
    public static long[][] settleUp(long[] balances) {
       if(balances==null){
           throw new IllegalArgumentException("Error");
       }
       
       long[] copy=new long[balances.length];
       long total=0;
       for(int i=0; i < balances.length; i++){
           copy[i]=balances[i];
           total+=balances[i];
       }
       
       if(total!=0){
           throw new IllegalArgumentException("Error");
       }
       boolean esit=false;
       int boyut=0;
       long[][] gecici = new long[balances.length][3];
       while(!esit){
           int ne=-1;
           int poz=-1;
           for(int i = 0; i < copy.length; i++){
               if(ne==-1&&copy[i]<0){
                   ne=i;
               }
               if(poz==-1&&copy[i]>0){
                   poz=i;
               } 
           }
           if (ne== -1 ||poz== -1) {
                esit=true;
                continue;
            }
           long oden=0;
           long borc= -copy[ne];
           long al=copy[poz];
           if(borc>al){
               oden=al;
           }else oden=borc;
           
           gecici[boyut][0]=ne;
           gecici[boyut][1]=poz;
           gecici[boyut][2]=oden;

           copy[ne]=copy[ne]+oden;
           copy[poz]=copy[poz]-oden;
           boyut++;
       }
      long[][] sonuc = new long[boyut][3];
        for (int i = 0; i < boyut; i++) {
            sonuc[i] = gecici[i];
        }
        
        return sonuc;
    }

    /** Part 5. Turkish format, for example 123450 becomes "1.234,50 TL". */
   public static String formatTL(long kurus) {
        boolean eksi = false;
        //negatif ise işlem yapmak için pozitif yapıyoruz
        //ama aynı zamanda sonradan tekrar - koymak için not alıyoruz
        if (kurus < 0) {
            eksi=true;
            kurus= -kurus;
        }
        
        //tl ve kuruş olarak ayırdık
        long fTL= kurus / 100;
        long fkr= kurus % 100;
        
        String kryaz="";
        
        //ilk önce kuruş 10 dan küçükse önüne 0 koymamız lazım yoksa 0.5 olarak geçebilir
        if (fkr < 10) {
            kryaz= "0" + fkr;
        } else {
            //bulduğumuz değeri valueOf ile string e döktük
            kryaz= String.valueOf(fkr);
        }
        
        String fTlstring= String.valueOf(fTL);
        StringBuilder sb= new StringBuilder();
        int sayac = 0;
        //fTlstring.length() - 1 koymamın sebebi 1020,50 gibi bir sayıyı 102.0,50 yapmasın
        //sondan başlasın diye
        for (int i=fTlstring.length() - 1; i >= 0; i--) {
            //sb.append ile sayı sayı koyuyoruz 1.döngü 0 2.döngü 02 
            //3.döngü 020. (. koyuyor ama i==0 değil hala o yüzdn 102,50 gibi bir sayıda sorun çıkarmaz)
            //4.ve sonda 020.1
            sb.append(fTlstring.charAt(i));
            sayac++;
            //sayaç her 3 ün katı olduğunda . koyuyor 
            if (sayac % 3== 0 && i != 0) {
                sb.append(".");
            }
        }
        //sorun şu ki  append hep en sağa koyar o yüzden ters çevirmek lazım
        sb.reverse();
        String sonuc= sb.toString() + "," + kryaz + " TL";
        
        if (eksi) {
            sonuc= "-" + sonuc;
        }
        return sonuc;
    }
}
