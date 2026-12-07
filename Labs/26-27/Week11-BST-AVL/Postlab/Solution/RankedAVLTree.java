import java.util.ArrayList;
import java.util.List;

/**
 * CSE201 Post-Lab 11 - your deliverable.
 *
 * Read TODO.md before you start. The AVL tree below is complete and correct,
 * except that no node's size is ever updated. Part 1: keep every size correct.
 * Parts 2 and 3: write the methods that throw UnsupportedOperationException.
 * MyList, MySearchTree and AVLNode at the bottom of this file are provided:
 * do not change them. Do not add a package declaration, and keep every class
 * top-level.
 */
public class RankedAVLTree<E extends Comparable<E>> implements MySearchTree<E> {
    AVLNode<E> root;
    int size;

    // ---------------------------------------------------------------
    // Public methods (provided)
    // ---------------------------------------------------------------

    public boolean insert(E e) {
        if (e == null || contains(e)) {
            return false;
        }
        root = insertNode(e, root);
        size++;
        return true;
    }

    public boolean remove(E e) {
        if (e == null || !contains(e)) {
            return false;
        }
        root = deleteNode(e, root);
        size--;
        return true;
    }

    public boolean contains(E e) {
        if (e == null) {
            return false;
        }
        AVLNode<E> node = root;
        while (node != null) {
            int c = e.compareTo(node.element);
            if (c == 0) {
                return true;
            }
            node = c < 0 ? node.left : node.right;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int height() {
        return getHeight(root);
    }

    public E min() {
        return root == null ? null : findMin(root).element;
    }

    public E max() {
        if (root == null) {
            return null;
        }
        AVLNode<E> node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.element;
    }

    public List<E> inorder() {
        List<E> out = new ArrayList<>();
        inorder(root, out);
        return out;
    }

    public List<E> preorder() {
        List<E> out = new ArrayList<>();
        preorder(root, out);
        return out;
    }

    private void inorder(AVLNode<E> node, List<E> out) {
        if (node == null) {
            return;
        }
        inorder(node.left, out);
        out.add(node.element);
        inorder(node.right, out);
    }

    private void preorder(AVLNode<E> node, List<E> out) {
        if (node == null) {
            return;
        }
        out.add(node.element);
        preorder(node.left, out);
        preorder(node.right, out);
    }

    // ---------------------------------------------------------------
    // Part 2: navigation
    // ---------------------------------------------------------------

    public E floor(E e) {
        if (e == null) {
            throw new IllegalArgumentException("null");
        }
        E best = null;
        AVLNode<E> node = root;
        while (node != null) {
            int c = e.compareTo(node.element);
            if (c == 0) {
                return node.element;
            } else if (c > 0) {          // node < e: candidate, look right
                best = node.element;
                node = node.right;
            } else {                     // node > e: too large
                node = node.left;
            }
        }
        return best;
    }

    public E ceiling(E e) {
        if (e == null) {
            throw new IllegalArgumentException("null");
        }
        E best = null;
        AVLNode<E> node = root;
        while (node != null) {
            int c = e.compareTo(node.element);
            if (c == 0) {
                return node.element;
            } else if (c < 0) {          // node > e: candidate, look left
                best = node.element;
                node = node.left;
            } else {                     // node < e: too small
                node = node.right;
            }
        }
        return best;
    }

    public E lower(E e) {
        if (e == null) {
            throw new IllegalArgumentException("null");
        }
        E best = null;
        AVLNode<E> node = root;
        while (node != null) {
            if (node.element.compareTo(e) < 0) {   // node < e: candidate
                best = node.element;
                node = node.right;
            } else {                               // node >= e
                node = node.left;
            }
        }
        return best;
    }

    public E higher(E e) {
        if (e == null) {
            throw new IllegalArgumentException("null");
        }
        E best = null;
        AVLNode<E> node = root;
        while (node != null) {
            if (node.element.compareTo(e) > 0) {   // node > e: candidate
                best = node.element;
                node = node.left;
            } else {                               // node <= e
                node = node.right;
            }
        }
        return best;
    }

    // ---------------------------------------------------------------
    // Part 3: order statistics
    // ---------------------------------------------------------------

    public int rank(E e) {
        if (e == null) {
            throw new IllegalArgumentException("null");
        }
        int r = 0;
        AVLNode<E> node = root;
        while (node != null) {
            int c = e.compareTo(node.element);
            if (c <= 0) {                // e <= node: everything smaller is on the left
                if (c == 0) {
                    return r + getSize(node.left);
                }
                node = node.left;
            } else {                     // going right past node
                r += getSize(node.left) + 1;
                node = node.right;
            }
        }
        return r;
    }

    public E select(int k) {
        if (k < 0 || k >= size) {
            throw new IllegalArgumentException("k out of range: " + k);
        }
        AVLNode<E> node = root;
        while (node != null) {
            int l = getSize(node.left);
            if (k < l) {
                node = node.left;
            } else if (k == l) {
                return node.element;
            } else {
                k = k - l - 1;
                node = node.right;
            }
        }
        return null; // unreachable when sizes are correct
    }

    public int countInRange(E lo, E hi) {
        if (lo == null || hi == null) {
            throw new IllegalArgumentException("null");
        }
        if (lo.compareTo(hi) >= 0) {
            return 0;
        }
        return rank(hi) - rank(lo);
    }

    public List<E> range(E lo, E hi) {
        if (lo == null || hi == null) {
            throw new IllegalArgumentException("null");
        }
        List<E> out = new ArrayList<>();
        if (lo.compareTo(hi) < 0) {
            range(root, lo, hi, out);
        }
        return out;
    }

    private void range(AVLNode<E> node, E lo, E hi, List<E> out) {
        if (node == null) {
            return;
        }
        if (lo.compareTo(node.element) < 0) {
            range(node.left, lo, hi, out);
        }
        if (lo.compareTo(node.element) <= 0 && node.element.compareTo(hi) < 0) {
            out.add(node.element);
        }
        if (node.element.compareTo(hi) < 0) {
            range(node.right, lo, hi, out);
        }
    }

    // ---------------------------------------------------------------
    // Layer 1: the binary search tree. No heights, no rotations.
    // ---------------------------------------------------------------

    /** data is never a duplicate: insert checked contains first. */
    private AVLNode<E> insertNode(E data, AVLNode<E> node) {
        if (node == null) {
            return new AVLNode<>(data);
        }
        if (data.compareTo(node.element) < 0) {
            node.left = insertNode(data, node.left);
        } else {
            node.right = insertNode(data, node.right);
        }
        return balance(node);
    }

    /** data is always present: remove checked contains first. */
    private AVLNode<E> deleteNode(E data, AVLNode<E> node) {
        int c = data.compareTo(node.element);
        if (c < 0) {
            node.left = deleteNode(data, node.left);
        } else if (c > 0) {
            node.right = deleteNode(data, node.right);
        } else if (node.left == null) {
            return node.right;
        } else if (node.right == null) {
            return node.left;
        } else {
            // Two children: the successor's element moves up, data moves down
            // to the leftmost node of the right subtree, which has no left child.
            swap(node, findMin(node.right));
            node.right = deleteNode(data, node.right);
        }
        return balance(node);
    }

    private AVLNode<E> findMin(AVLNode<E> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private void swap(AVLNode<E> a, AVLNode<E> b) {
        E t = a.element;
        a.element = b.element;
        b.element = t;
    }

    // ---------------------------------------------------------------
    // Layer 2: AVL balancing. The only code that touches heights.
    // ---------------------------------------------------------------

    private int getHeight(AVLNode<E> node) {
        return node == null ? -1 : node.height;
    }

    private void updateHeight(AVLNode<E> node) {
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
    }

    private int getSize(AVLNode<E> node) {
        return node == null ? 0 : node.size;
    }

    private void updateSize(AVLNode<E> node) {
        node.size = 1 + getSize(node.left) + getSize(node.right);
    }

    private int balanceFactor(AVLNode<E> node) {
        return getHeight(node.left) - getHeight(node.right);
    }

    private AVLNode<E> rotateRight(AVLNode<E> z) {
        AVLNode<E> y = z.left;
        z.left = y.right;
        y.right = z;
        updateHeight(z);   // z is now below y, so z first
        updateSize(z);
        updateHeight(y);
        updateSize(y);
        return y;
    }

    private AVLNode<E> rotateLeft(AVLNode<E> z) {
        AVLNode<E> y = z.right;
        z.right = y.left;
        y.left = z;
        updateHeight(z);
        updateSize(z);
        updateHeight(y);
        updateSize(y);
        return y;
    }

    /** A child balance factor of 0 (deletion only) takes the single rotation. */
    private AVLNode<E> balance(AVLNode<E> node) {
        updateHeight(node);
        updateSize(node);
        if (balanceFactor(node) > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (balanceFactor(node) < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }
}

// ===================================================================
// Provided. Do not modify.
// ===================================================================

interface MyList<E> {
    int size();
    boolean isEmpty();
}

interface MySearchTree<E extends Comparable<E>> extends MyList<E> {
    boolean insert(E e);
    boolean remove(E e);
    boolean contains(E e);
    E min();
    E max();
    int height();
    List<E> inorder();
    List<E> preorder();
}

class AVLNode<E> {
    E element;
    AVLNode<E> left;
    AVLNode<E> right;
    int height;   // empty subtree -1, leaf 0
    int size;     // nodes in this subtree, including this one

    AVLNode(E element) {
        this.element = element;
        this.height = 0;
        this.size = 1;
    }
}
