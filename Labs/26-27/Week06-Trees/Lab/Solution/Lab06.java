import java.util.List;
import java.util.ArrayList;
import java.util.ArrayDeque;

public class Lab06 {

    // Worked example'ı iki sınıfta da çalıştırır; sonuçlar aynı olmalı.
    public static void main(String[] args) {
        ArrayCompleteTree<Integer> a = new ArrayCompleteTree<>(10);
        LinkedCompleteTree<Integer> l = new LinkedCompleteTree<>();
        for (int i = 1; i <= 7; i++) { a.insert(i); l.insert(i); }

        System.out.println("pre   " + a.preorder()   + " | " + l.preorder());    // [1, 2, 4, 5, 3, 6, 7]
        System.out.println("in    " + a.inorder()    + " | " + l.inorder());     // [4, 2, 5, 1, 6, 3, 7]
        System.out.println("post  " + a.postorder()  + " | " + l.postorder());   // [4, 5, 2, 6, 7, 3, 1]
        System.out.println("level " + a.levelOrder() + " | " + l.levelOrder());  // [1, 2, 3, 4, 5, 6, 7]
        System.out.println("parentOf 5,6,1: " + a.parentOf(5) + " " + a.parentOf(6) + " " + a.parentOf(1)
                + " | " + l.parentOf(5) + " " + l.parentOf(6) + " " + l.parentOf(1));   // 2 3 null
        System.out.println("height=" + l.height() + " leaves=" + l.countLeaves()
                + " depth(5)=" + l.depth(5) + " depth(1)=" + l.depth(1) + " depth(9)=" + l.depth(9)); // 2 4 2 0 -1

        int[] rem = {2, 1, 9, 5};
        for (int r : rem) {
            System.out.println("remove(" + r + ") " + a.remove(r) + "/" + l.remove(r)
                    + "  " + a.levelOrder() + " | " + l.levelOrder());
        }
        // [1, 7, 3, 4, 5, 6] / [6, 7, 3, 4, 5] / false [6, 7, 3, 4, 5] / [6, 7, 3, 4]
    }
}

// ===================================================================
// Provided interfaces. Do not modify.
// ===================================================================

interface MyList<E> {
    int size();
    boolean isEmpty();
}

interface MyCompleteTree<E> extends MyList<E> {
    boolean insert(E e);
    boolean remove(E e);
    boolean contains(E e);
    E parentOf(E e);
    List<E> preorder();
    List<E> inorder();
    List<E> postorder();
    List<E> levelOrder();
}

// ===================================================================
// Part 1: BinaryNode
// ===================================================================

class BinaryNode<E> {
    E element;
    BinaryNode<E> parent;
    BinaryNode<E> left;
    BinaryNode<E> right;

    BinaryNode(E element, BinaryNode<E> parent) {
        this.element = element;
        this.parent = parent;
        // left ve right başta null
    }
}

// ===================================================================
// Part 2: ArrayCompleteTree
// Konum i -> data[i]. Sol çocuk 2i+1, sağ çocuk 2i+2, ebeveyn (i-1)/2.
// ===================================================================

class ArrayCompleteTree<E> implements MyCompleteTree<E> {
    E[] data;
    int size;

    @SuppressWarnings("unchecked")
    public ArrayCompleteTree(int capacity) {
        if (capacity < 1) capacity = 1;
        data = (E[]) new Object[capacity];
        size = 0;
    }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    public boolean isFull() { return size == data.length; }

    public int capacity() { return data.length; }

    // Sıradaki boş konum = size
    public boolean insert(E e) {
        if (e == null || isFull()) return false;
        data[size] = e;
        size++;
        return true;
    }

    // İlk e'nin yerine SON elemanı kopyala, son hücreyi sil
    public boolean remove(E e) {
        int i = indexOf(e);
        if (i == -1) return false;
        data[i] = data[size - 1];
        data[size - 1] = null;
        size--;
        return true;
    }

    public boolean contains(E e) {
        return indexOf(e) != -1;
    }

    public E parentOf(E e) {
        int i = indexOf(e);
        if (i <= 0) return null;          // bulunamadı (-1) veya kök (0)
        return data[(i - 1) / 2];
    }

    // En düşük indeksli (level order'da ilk) eşleşme
    private int indexOf(E e) {
        if (e == null) return -1;
        for (int i = 0; i < size; i++) {
            if (data[i].equals(e)) return i;
        }
        return -1;
    }

    public List<E> preorder() {
        List<E> out = new ArrayList<>();
        pre(0, out);
        return out;
    }

    private void pre(int i, List<E> out) {
        if (i >= size) return;            // konum ağaçta değil
        out.add(data[i]);
        pre(2 * i + 1, out);
        pre(2 * i + 2, out);
    }

    public List<E> inorder() {
        List<E> out = new ArrayList<>();
        in(0, out);
        return out;
    }

    private void in(int i, List<E> out) {
        if (i >= size) return;
        in(2 * i + 1, out);
        out.add(data[i]);
        in(2 * i + 2, out);
    }

    public List<E> postorder() {
        List<E> out = new ArrayList<>();
        post(0, out);
        return out;
    }

    private void post(int i, List<E> out) {
        if (i >= size) return;
        post(2 * i + 1, out);
        post(2 * i + 2, out);
        out.add(data[i]);
    }

    // Konum numaraları zaten level order: yürümeye gerek yok, diziyi sırayla oku
    public List<E> levelOrder() {
        List<E> out = new ArrayList<>();
        for (int i = 0; i < size; i++) out.add(data[i]);
        return out;
    }
}

// ===================================================================
// Part 3 + 4: LinkedCompleteTree
// Konum numaraları yok; sıradaki boş yeri ve son düğümü level order yürüyerek buluruz.
// ===================================================================

class LinkedCompleteTree<E> implements MyCompleteTree<E> {
    BinaryNode<E> root;
    int size;

    public LinkedCompleteTree() {
        root = null;
        size = 0;
    }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    // Çocuğu eksik olan İLK düğümü bul; yeni düğüm orada sol (yoksa sağ) çocuk olur
    public boolean insert(E e) {
        if (e == null) return false;
        if (root == null) {
            root = new BinaryNode<>(e, null);
            size++;
            return true;
        }
        ArrayDeque<BinaryNode<E>> queue = new ArrayDeque<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            BinaryNode<E> n = queue.poll();
            if (n.left == null) {
                n.left = new BinaryNode<>(e, n);
                size++;
                return true;
            }
            if (n.right == null) {
                n.right = new BinaryNode<>(e, n);
                size++;
                return true;
            }
            queue.offer(n.left);
            queue.offer(n.right);
        }
        return false;   // buraya gelinmez
    }

    // Tek level order yürüyüşünde hem ilk e'yi hem son düğümü buluruz
    public boolean remove(E e) {
        if (e == null || root == null) return false;
        BinaryNode<E> target = null;
        BinaryNode<E> last = null;
        ArrayDeque<BinaryNode<E>> queue = new ArrayDeque<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            BinaryNode<E> n = queue.poll();
            if (target == null && n.element.equals(e)) target = n;   // ilk eşleşme
            last = n;                                                // en son ziyaret edilen = son düğüm
            if (n.left != null) queue.offer(n.left);
            if (n.right != null) queue.offer(n.right);
        }
        if (target == null) return false;

        target.element = last.element;      // son elemanı yerine kopyala
        if (last == root) {
            root = null;                    // son düğüm kökse ağaç boşalır
        } else if (last.parent.left == last) {
            last.parent.left = null;
        } else {
            last.parent.right = null;
        }
        last.parent = null;
        size--;
        return true;
    }

    public boolean contains(E e) {
        return find(e) != null;
    }

    public E parentOf(E e) {
        BinaryNode<E> n = find(e);
        if (n == null || n.parent == null) return null;   // bulunamadı veya kök
        return n.parent.element;
    }

    // Level order'da ilk eşleşen düğüm
    private BinaryNode<E> find(E e) {
        if (e == null || root == null) return null;
        ArrayDeque<BinaryNode<E>> queue = new ArrayDeque<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            BinaryNode<E> n = queue.poll();
            if (n.element.equals(e)) return n;
            if (n.left != null) queue.offer(n.left);
            if (n.right != null) queue.offer(n.right);
        }
        return null;
    }

    public List<E> levelOrder() {
        List<E> out = new ArrayList<>();
        if (root == null) return out;
        ArrayDeque<BinaryNode<E>> queue = new ArrayDeque<>();
        queue.offer(root);                       // kuyruk -> BFS
        while (!queue.isEmpty()) {
            BinaryNode<E> n = queue.poll();
            out.add(n.element);
            if (n.left != null) queue.offer(n.left);
            if (n.right != null) queue.offer(n.right);
        }
        return out;
    }

    // levelOrder'ın kopyası, kuyruk yerine STACK. Önce SAĞ, sonra SOL push edilir:
    // stack son gireni ilk çıkarır, böylece sol çocuk ilk işlenir.
    public List<E> preorder() {
        List<E> out = new ArrayList<>();
        if (root == null) return out;
        ArrayDeque<BinaryNode<E>> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            BinaryNode<E> n = stack.pop();
            out.add(n.element);
            if (n.right != null) stack.push(n.right);
            if (n.left != null) stack.push(n.left);
        }
        return out;
    }

    public List<E> inorder() {
        List<E> out = new ArrayList<>();
        in(root, out);
        return out;
    }

    private void in(BinaryNode<E> n, List<E> out) {
        if (n == null) return;
        in(n.left, out);
        out.add(n.element);
        in(n.right, out);
    }

    public List<E> postorder() {
        List<E> out = new ArrayList<>();
        post(root, out);
        return out;
    }

    private void post(BinaryNode<E> n, List<E> out) {
        if (n == null) return;
        post(n.left, out);
        post(n.right, out);
        out.add(n.element);
    }

    // ---------------- Part 4: ölçümler ----------------

    // Boş ağaç -1, tek düğüm 0
    public int height() {
        return height(root);
    }

    private int height(BinaryNode<E> n) {
        if (n == null) return -1;
        return 1 + Math.max(height(n.left), height(n.right));
    }

    // İlk e'nin derinliği: düğümü bul, parent bağlarıyla köke çık
    public int depth(E e) {
        BinaryNode<E> n = find(e);
        if (n == null) return -1;
        int d = 0;
        while (n.parent != null) {
            n = n.parent;
            d++;
        }
        return d;
    }

    public int countLeaves() {
        return countLeaves(root);
    }

    private int countLeaves(BinaryNode<E> n) {
        if (n == null) return 0;
        if (n.left == null && n.right == null) return 1;
        return countLeaves(n.left) + countLeaves(n.right);
    }
}
