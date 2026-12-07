import java.util.ArrayList;
public class Lab01 {
    public static double calculateFees(LibraryItem[] items, int daysLate){
        if(items==null||daysLate<0){
            throw new IllegalArgumentException("Error");
        }
      
        double total = 0;
        
        for(LibraryItem a:items){
            if(a==null){
                throw new IllegalArgumentException("Error");
            }
            total += a.calculateLateFee(daysLate);
        }
        return total;
        
    }
}

interface Borrowable{
   public boolean borrow();
   public boolean returnItem();
   public boolean isBorrowed();
    
}

abstract class LibraryItem implements Borrowable{
    private final String id;
    private String title;
    private boolean borrowed;
    
    public LibraryItem(String id,String title)throws IllegalArgumentException{
        if(id==null || id.isBlank()){
            throw new IllegalArgumentException("ID error");
        }
        if(title==null || title.isBlank()){
            throw new IllegalArgumentException("Title error");
        }
        this.id=id;
        this.title=title;
        this.borrowed=false;
    }
    
     @Override
     public boolean borrow(){
         if(borrowed==false){
             borrowed=true;
             return true;
         }
        return false;
     }
     
     @Override
     public boolean returnItem(){
         if(borrowed==true){
             borrowed=false;
             return true;
         }
         return false;
     }

    @Override
    public boolean isBorrowed(){
        return borrowed;
    }
    
    public String getId(){
        return id;
    }
    public String getTitle(){
        return title;
    }
    public void setTitle(String title)throws IllegalArgumentException{
        if(title==null || title.isBlank()){
            throw new IllegalArgumentException("Title error");
        }
        this.title=title;
    }
    
    public abstract double calculateLateFee(int daysLate);
    public abstract String getItemType();
}

class Book extends LibraryItem{
    private final String author;
    
    public Book(String id,String title,String author)throws IllegalArgumentException{
        super(id,title);
       if(author==null || author.isBlank()){
            throw new IllegalArgumentException("Author error");
       }
        this.author=author;
    }
    
    public String getAuthor(){
        return author;
    }
    @Override
    public double calculateLateFee(int daysLate)throws IllegalArgumentException{
        if(daysLate<0){
             throw new IllegalArgumentException("Days Late error");
        }
        return daysLate*1.5;
    }
    @Override
    public String getItemType(){
      return "Book";
    }
}

class DVD extends LibraryItem{
    private final int durationMinutes;
    
    public DVD(String id,String title,int durationMinutes)throws IllegalArgumentException{
        super(id,title);
        if(durationMinutes<= 0){
             throw new IllegalArgumentException("Duration Minutes error");
        }
        this.durationMinutes=durationMinutes;
    }
    
    public int getDurationMinutes(){
        return durationMinutes;
    }
    
    @Override
    public double calculateLateFee(int daysLate)throws IllegalArgumentException{
        if(daysLate<0){
             throw new IllegalArgumentException("Days Late error");
        }
      return daysLate*2.0;
     }
    
    @Override
    public String getItemType(){
     return "DVD";   
    }
    
    
    
}

class Catalog <T extends LibraryItem>{
    private final ArrayList<T> items;
    
    public Catalog(){
    this.items=new ArrayList<T>();
    }    
    
    public boolean add(T item){
        if(item==null){
            return false;
        }
        for(T a:items){
            if(a.getId().equals(item.getId())){
         return false;       
            }
        }
        items.add(item);
        return true;
    }
    
    public boolean removeById(String id){
        if(id==null||id.isBlank()){
            return false;
        }
        for(T a:items){
            if(a.getId().equals(id)){
                items.remove(a);
                return true;       
            }
        }
        return false;
    }
    
    public T findById(String id){
        if(id==null||id.isBlank()){
            return null;
        }
        for(T a:items){
            if(a.getId().equals(id)){
                return a;       
            }
        }
        return null;
    }
    
    public T get(int index){
    return items.get(index);
    }
    
    public int size(){
        return items.size();
    }
    
    public int countBorrowedItems(){
        int count=0;
        for(T a:items){
            if(a.isBorrowed()){
                count++;       
            }
        }
        return count;
    }
    
    public double calculateTotalLateFees(int daysLate){
        if(daysLate<0){
            throw new IllegalArgumentException("Error");
        }
        double total=0;
        for(T a:items){
            if(a.isBorrowed()){
                total +=a.calculateLateFee(daysLate);
            }
        }
        return total;
    }
    
}
