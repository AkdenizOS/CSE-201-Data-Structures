import java.util.*;
public class Lab00 {
    
 public static int countOccurrences(int[] a,int x){
    if(a==null){
        return 0;
    }
    int tracker=0;
    for(int i:a){
        if(x==i){
            tracker++;
        }
    }    
     
     return tracker;
 }
 
 public static int secondLargest(int[] a){
     if(a==null||a.length<2){
         throw new IllegalArgumentException("Error");
     }
     int max=Integer.MIN_VALUE;
     int mid=Integer.MIN_VALUE;
     for(int i:a){
        if(i>max){
            mid=max;
            max=i;
        }else if(i>mid&&i<max){
            mid=i;
        }
      }
      return mid;
     }
     
    public static int[] runningSum(int[] a){
        if(a==null){
            throw new IllegalArgumentException("Error");
        }

        int[] arr= new int[a.length];
        
        int tot=0;
        for(int i=0;i<a.length;i++){
            tot+=a[i];
            arr[i]=tot;            
        }
        return arr;
        
    }
    
     //sıkıntılı tekrar et
     public static String reverseWords(String s){
     if(s==null){
         return null;
     }
     if(s.isBlank()){
         return "";
     }
     StringBuilder sb=new StringBuilder();
     int son=s.length()-1;
        while(son>=0){
            //boşlukları atlamak için while koy
            while(son>=0&&s.charAt(son)==' '){
                son--;
            }
            //cümle bitince çık
            if(son<0){
                break;
            }
            int bas=son;
            //boşluğa kadar ilerlemenin while ı(kelimenin sbaşı)
            while(bas>=0&&s.charAt(bas)!=' '){//boşluk görünce durucak 0 zaten bitmiş demek
                bas--;
            }
            //şimdi stringbuilder a koymaya başla ama ilk sadece 1 space koy başa olmasın diye >0 koy
            if(sb.length()>0){
                sb.append(" ");
            }
            sb.append(s.substring(bas+1,son+1));
            
            son=bas-1;
        }
    return sb.toString();
 
     }
     
     
     //sıkıntı
     public static boolean isAnagram(String a, String b){
         if(a==null||b==null){
             return false;
         }
         if(a.length()!=b.length()){
             return false;
         }
         //a yı char char bölüyoruz yani Akdeniz oluyor
         //"a","k","d","e","n","i","z" her harfi böylece kontrol edebiliriz
         ArrayList<String> aSt=new ArrayList<>();
         for(int i=0;i<a.length();i++){
             aSt.add((a.charAt(i)+"").toLowerCase());
         }
         //aynı şeyi b ye de uyguluyoruz
         ArrayList<String> bSt=new ArrayList<>();
         for(int i=0;i<b.length();i++){
             bSt.add((b.charAt(i)+"").toLowerCase());
         }
         
         
         while(aSt.size()>0){
             //her seferinde kullanacağımız harf var mı diye kontrol ediyoruz
             //hep 0 ı kontrol ediyoruz çünkü 0 her seferinde siliniyor değişiyor
             if(!(bSt.contains(aSt.get(0)))){
                 return false;
             }
             //burada bSt.indexOf(aSt.get(0)) kullanarak a daki harfin b deki indeksini buluyoruz
             // sobnra remove ile o indeksi hem a dan hem b den siliyoruz
             //özellikle a nin 0 ıncı indeksi siliniyor ki 0 hep değişsin
             bSt.remove(bSt.indexOf(aSt.get(0)));
             aSt.remove(0);
         }
         return true;
     }
     
     
     public static String compress(String s){
         if(s==null) return null;
         if(s.isEmpty()) return "";
         
         StringBuilder a=new StringBuilder();
          int count=1;
         //for ile tüm kelimeyi dönüyoruz
         for(int i=0; i<s.length();i++){
             //bu if aynı harften kaçtane var sayıyor
             if(i+1<s.length()&&s.charAt(i)==s.charAt(i+1)){
                 count++;
             }else{
                 a.append(s.charAt(i));
                 a.append(count);
                 //diğer harfe geçmeden sıfırlamayı yapıyoruz
                 count=1;
             }
         }
         return a.toString();
     }
     
     public static int[][] transpose(int[][] m){
         if(m==null){
             throw new IllegalArgumentException("Error");
         }
         if(m.length==0||m[0].length==0){
             throw new IllegalArgumentException("Error");
         }
         int sutun=m[0].length;
         int[][] copy=new int[m[0].length][m.length];
         
         for(int i=0;i<m.length;i++){
             if(m[i].length!=sutun){
                 throw new IllegalArgumentException("Error");
             }
         }
         
         for(int i=0;i<m.length;i++){
          for(int j=0;j<m[i].length;j++){   
           copy[j][i]=m[i][j];
          }
         }
         return copy;
     }
     
     public static ArrayList<Integer> primesUpTo(int n){
         ArrayList<Integer> bol=new ArrayList<>();
         if(n<2){
             return bol;
         }
         
         for(int i=2;i<=n;i++){
             boolean asal=true;
             //sayı asal mı kontrolü for ile
             for(int u=2;u*u<=i;u++){
                 if(i%u==0){
                     asal=false;
                     break;
                 }
             }
             if(asal){
                 bol.add(i);
             }   
         }
        return bol; 
     }
     
     
     
 }
 
 
