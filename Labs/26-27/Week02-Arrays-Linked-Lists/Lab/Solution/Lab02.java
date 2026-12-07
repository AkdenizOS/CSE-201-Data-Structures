/**
 * CSE201 Lab 2 - Singly, Doubly and Circular Linked Lists (çözüm)
 * MyList.java ayrı dosyada verilir; derlemek için aynı klasörde olmalı.
 */
public class Lab02 {

    // Boş iki elemanı / null'ları güvenle karşılaştırır
    static boolean same(Object a, Object b) {
        return (a == null) ? b == null : a.equals(b);
    }

    public static void main(String[] args) {
        SinglyLinkedList<String> s = new SinglyLinkedList<>();
        s.addLast("B"); s.addFirst("A"); s.addLast("C"); s.insertAt(1, null);
        System.out.println("Singly:   " + s.get(0) + " " + s.get(1) + " " + s.get(2) + " " + s.get(3) + " size=" + s.size());

        DoublyLinkedList<Integer> d = new DoublyLinkedList<>();
        for (int i = 0; i < 5; i++) d.addLast(i);
        d.removeAt(2);
        System.out.println("Doubly:   get(2)=" + d.get(2) + " tail=" + d.getTail().item + " size=" + d.size());

        CircularLinkedList<Integer> c = new CircularLinkedList<>();
        c.addLast(1); c.addLast(2); c.addFirst(0);
        System.out.println("Circular: head=" + c.getTail().next.item + " tail=" + c.getTail().item + " size=" + c.size());
    }
}

// ===================================================================
// Part 1: Node classes
// ===================================================================

class Node<E> {
    E item;
    Node<E> next;

    Node(E item, Node<E> next) {
        this.item = item;
        this.next = next;
    }
}

class DNode<E> {
    E item;
    DNode<E> prev;
    DNode<E> next;

    DNode(E item, DNode<E> prev, DNode<E> next) {
        this.item = item;
        this.prev = prev;
        this.next = next;
    }
}

// ===================================================================
// Part 2: Singly Linked List
// ===================================================================

class SinglyLinkedList<E> implements MyList<E> {
    Node<E> head;
    int size;

    public Node<E> getHead() { return head; }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    public void clear() {
        head = null;
        size = 0;
    }

    public void addFirst(E e) {
        head = new Node<>(e, head);
        size++;
    }

    public void addLast(E e) {
        if (head == null) {
            addFirst(e);
            return;
        }
        Node<E> cur = head;
        while (cur.next != null) cur = cur.next;
        cur.next = new Node<>(e, null);
        size++;
    }

    public void insertAt(int index, E e) {
        if (index < 0 || index > size) return;
        if (index == 0) { addFirst(e); return; }
        Node<E> prev = nodeAt(index - 1);
        prev.next = new Node<>(e, prev.next);
        size++;
    }

    public E removeFirst() {
        if (head == null) return null;
        E old = head.item;
        head = head.next;
        size--;
        return old;
    }

    public E removeLast() {
        if (head == null) return null;
        if (head.next == null) return removeFirst();
        Node<E> prev = head;
        while (prev.next.next != null) prev = prev.next;
        E old = prev.next.item;
        prev.next = null;
        size--;
        return old;
    }

    public E removeAt(int index) {
        if (index < 0 || index >= size) return null;
        if (index == 0) return removeFirst();
        Node<E> prev = nodeAt(index - 1);
        E old = prev.next.item;
        prev.next = prev.next.next;
        size--;
        return old;
    }

    public E get(int index) {
        if (index < 0 || index >= size) return null;
        return nodeAt(index).item;
    }

    public E set(int index, E e) {
        if (index < 0 || index >= size) return null;
        Node<E> n = nodeAt(index);
        E old = n.item;
        n.item = e;
        return old;
    }

    public int indexOf(E o) {
        int i = 0;
        for (Node<E> cur = head; cur != null; cur = cur.next, i++) {
            if (Lab02.same(cur.item, o)) return i;
        }
        return -1;
    }

    public boolean remove(E o) {
        int i = indexOf(o);
        if (i == -1) return false;
        removeAt(i);
        return true;
    }

    // index geçerli varsayılır (0..size-1)
    private Node<E> nodeAt(int index) {
        Node<E> cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur;
    }
}

// ===================================================================
// Part 3: Doubly Linked List
// ===================================================================

class DoublyLinkedList<E> implements MyList<E> {
    DNode<E> head;
    DNode<E> tail;
    int size;

    public DNode<E> getHead() { return head; }

    public DNode<E> getTail() { return tail; }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public void addFirst(E e) {
        DNode<E> n = new DNode<>(e, null, head);
        if (head == null) tail = n;
        else head.prev = n;
        head = n;
        size++;
    }

    public void addLast(E e) {
        DNode<E> n = new DNode<>(e, tail, null);
        if (tail == null) head = n;
        else tail.next = n;
        tail = n;
        size++;
    }

    public void insertAt(int index, E e) {
        if (index < 0 || index > size) return;
        if (index == 0) { addFirst(e); return; }
        if (index == size) { addLast(e); return; }
        DNode<E> after = nodeAt(index);      // yeni düğüm bunun önüne girer
        DNode<E> before = after.prev;
        DNode<E> n = new DNode<>(e, before, after);
        before.next = n;
        after.prev = n;
        size++;
    }

    public E removeFirst() {
        if (head == null) return null;
        E old = head.item;
        head = head.next;
        if (head == null) tail = null;
        else head.prev = null;
        size--;
        return old;
    }

    public E removeLast() {
        if (tail == null) return null;
        E old = tail.item;
        tail = tail.prev;
        if (tail == null) head = null;
        else tail.next = null;
        size--;
        return old;
    }

    public E removeAt(int index) {
        if (index < 0 || index >= size) return null;
        if (index == 0) return removeFirst();
        if (index == size - 1) return removeLast();
        DNode<E> n = nodeAt(index);
        n.prev.next = n.next;
        n.next.prev = n.prev;
        size--;
        return n.item;
    }

    public E get(int index) {
        if (index < 0 || index >= size) return null;
        return nodeAt(index).item;
    }

    public E set(int index, E e) {
        if (index < 0 || index >= size) return null;
        DNode<E> n = nodeAt(index);
        E old = n.item;
        n.item = e;
        return old;
    }

    public int indexOf(E o) {
        int i = 0;
        for (DNode<E> cur = head; cur != null; cur = cur.next, i++) {
            if (Lab02.same(cur.item, o)) return i;
        }
        return -1;
    }

    public boolean remove(E o) {
        int i = indexOf(o);
        if (i == -1) return false;
        removeAt(i);
        return true;
    }

    // Yakın uçtan başlayarak yürür
    private DNode<E> nodeAt(int index) {
        if (index < size / 2) {
            DNode<E> cur = head;
            for (int i = 0; i < index; i++) cur = cur.next;
            return cur;
        } else {
            DNode<E> cur = tail;
            for (int i = size - 1; i > index; i--) cur = cur.prev;
            return cur;
        }
    }
}

// ===================================================================
// Part 4: Circular Linked List (yalnızca tail tutulur, head = tail.next)
// ===================================================================

class CircularLinkedList<E> implements MyList<E> {
    Node<E> tail;
    int size;

    public Node<E> getTail() { return tail; }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    public void clear() {
        tail = null;
        size = 0;
    }

    public void addFirst(E e) {
        if (tail == null) {
            tail = new Node<>(e, null);
            tail.next = tail;           // tek düğüm kendini gösterir
        } else {
            tail.next = new Node<>(e, tail.next);
        }
        size++;
    }

    public void addLast(E e) {
        addFirst(e);        // yeni düğüm head oldu...
        tail = tail.next;   // ...tail'i bir ilerletince sona geçmiş olur
    }

    public void insertAt(int index, E e) {
        if (index < 0 || index > size) return;
        if (index == 0) { addFirst(e); return; }
        if (index == size) { addLast(e); return; }
        Node<E> prev = nodeAt(index - 1);
        prev.next = new Node<>(e, prev.next);
        size++;
    }

    public E removeFirst() {
        if (tail == null) return null;
        Node<E> head = tail.next;
        if (head == tail) {
            tail = null;
        } else {
            tail.next = head.next;
        }
        size--;
        return head.item;
    }

    public E removeLast() {
        if (tail == null) return null;
        if (size == 1) return removeFirst();
        Node<E> prev = nodeAt(size - 2);
        E old = tail.item;
        prev.next = tail.next;
        tail = prev;
        size--;
        return old;
    }

    public E removeAt(int index) {
        if (index < 0 || index >= size) return null;
        if (index == 0) return removeFirst();
        if (index == size - 1) return removeLast();
        Node<E> prev = nodeAt(index - 1);
        E old = prev.next.item;
        prev.next = prev.next.next;
        size--;
        return old;
    }

    public E get(int index) {
        if (index < 0 || index >= size) return null;
        return nodeAt(index).item;
    }

    public E set(int index, E e) {
        if (index < 0 || index >= size) return null;
        Node<E> n = nodeAt(index);
        E old = n.item;
        n.item = e;
        return old;
    }

    public int indexOf(E o) {
        if (tail == null) return -1;
        Node<E> cur = tail.next;
        for (int i = 0; i < size; i++) {   // döngü size ile sınırlı, null aranmaz
            if (Lab02.same(cur.item, o)) return i;
            cur = cur.next;
        }
        return -1;
    }

    public boolean remove(E o) {
        int i = indexOf(o);
        if (i == -1) return false;
        removeAt(i);
        return true;
    }

    private Node<E> nodeAt(int index) {
        Node<E> cur = tail.next;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur;
    }
}
