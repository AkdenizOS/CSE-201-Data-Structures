/**
 * Student deliverable for CSE201 Post-Lab 2.
 *
 * Complete this file without using arrays or Java collection classes as the
 * internal storage of the list. Do not change the class or method names.
 *
 * Keep DNode and its one-argument constructor exactly as they are. Lab 2 uses
 * a three-argument node constructor; this file does not, and the player
 * depends on the version below.
 */
class DNode<E> {
    E item;
    DNode<E> prev;
    DNode<E> next;

    DNode(E item) {
        this.item = item;
    }
}

public class DoublyCircularLinkedList<E> {
    private DNode<E> head;
    private DNode<E> tail;
    private DNode<E> current;
    private int size;

    public DNode<E> indexBul(int z){
        DNode<E> a=head;
        for(int i=0;i<z;i++){
            a=a.next;
        }
        return a;
    }
    
    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size==0;
    }

    public void clear() {
        head=null;
        tail=null;
        current=null;
        size=0;
    }

    public void addFirst(E item) {
        DNode<E> bas=new DNode<>(item);
        if(isEmpty()){
        head=bas;
        tail = bas;
        current = bas;
        bas.next = bas;
        bas.prev = bas;
        }else{
      bas.next=head;
      head.prev=bas;
      head=bas;
      bas.prev = tail;
      tail.next = bas;
        }
        size++;
    }

    public void addLast(E item) {
        DNode<E> bas=new DNode<>(item);
       if(isEmpty()){
           addFirst(item);
       }else{
           bas.next=head;
           bas.prev=tail;
           tail.next=bas;
           tail=bas;
           head.prev = bas;
           size++;
       }
       
    }

    public E removeFirst() {
        if(isEmpty()){
            return null;
        }
        E rem=head.item;
        if (size==1) {
        head=null;
        tail=null;
        current=null;
        }else{
        if (current==head) {
            current=head.next;
        }
        DNode<E> bas=head.next;
        tail.next=bas;
        bas.prev=tail;
        head.next=null;
        head.prev=null;
        head=bas;
        }
        size--;
        return rem;
    }

    public E removeLast() {
        if(isEmpty()){
            return null;
        }
        E rem=tail.item;
        if (size==1) {
        head=null;
        tail=null;
        current=null;
        }else{
            if (current==tail) {
            current=head;
        }
        DNode<E> bas=tail.prev;
        bas.next=head;
        head.prev=bas;
        tail.next=null;
        tail.prev=null;
        tail=bas;
        }
        size--;
        return rem;        
    }

    public E get(int index) {
        if(index<0||index>=size){
            return null;
        }
        if(index<(size/2)){
            return indexBul(index).item;
        }else{
            DNode<E> bas=tail;
            for(int i=size-1;i>index;i--){
                bas=bas.prev;
            }
            return bas.item;
        }
    }

    public E getCurrent() {
        if(isEmpty()){
            return null;
        }
        return current.item;
    }

    public int currentIndex() {
        if (isEmpty()) {
        return -1; 
    }
       DNode<E> bas=head;
    for (int i = 0; i<size; i++) {
        if (bas == current) {
            return i; 
        }
        bas = bas.next; 
    }
    return -1; 
    }

    public E moveNext() {
       if(isEmpty()){
            return null;
        }
        DNode<E> bas=current.next;
        current=bas;
        return bas.item;
    }

    public E movePrevious() {
        if(isEmpty()){
            return null;
        }
        DNode<E> bas=current.prev;
        current=bas;
        return bas.item;
    }

    /**
     * Removes the current track and returns it. Afterwards current is the
     * track that came after the removed one, wrapping to head when the removed
     * track was the tail. Returns null when the list is empty.
     */
    public E removeCurrent() {
       if(isEmpty()){
            return null;
        }
       if(current==tail){
           current=head;
           return removeLast();
       }
       if(current==head){
           current=head.next;
           return removeFirst();
       }
       DNode<E> ret=current;
       DNode<E> bas=current.prev;
       current=current.next;
       bas.next=current;
       current.prev=bas;
       size--;
       return ret.item;
    }

    /**
     * Makes the track at index current and returns true. An invalid index
     * returns false and leaves current where it was.
     */
    public boolean jumpTo(int index) {
       if(index<0||index>=size){
            return false;
        } 
        DNode<E> at=indexBul(index);
        current=at;
        return true;
        
    }

    private UnsupportedOperationException notImplemented() {
        return new UnsupportedOperationException(
            "Complete DoublyCircularLinkedList.java to enable the music player.");
    }
}
