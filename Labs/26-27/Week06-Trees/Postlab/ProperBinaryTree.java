import java.util.ArrayList;
import java.util.List;

/**
 * CSE201 Post-Lab 6 - your deliverable.
 *
 * Read TODO.md before you start. Write ProperBinaryTree. BinaryNode at the
 * bottom of this file is provided: do not change it. Do not add a package
 * declaration, and keep every class top-level.
 */
public class ProperBinaryTree<E> {

    BinaryNode<E> root;
    int size;

    /** A tree with a single node, which holds rootElement. */
    public ProperBinaryTree(E rootElement) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public BinaryNode<E> root() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int size() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean isLeaf(BinaryNode<E> n) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean splitLeaf(BinaryNode<E> leaf, E element, E left, E right) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public boolean removeLeaf(BinaryNode<E> leaf) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public BinaryNode<E> find(E e) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<BinaryNode<E>> pathFromRoot(BinaryNode<E> n) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int depth(BinaryNode<E> n) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int height() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int countLeaves() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<E> leaves() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public int totalLeafDepth() {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<E> preorder() {
        throw new UnsupportedOperationException("Not implemented");
    }
}

// ===================================================================
// Provided. Do not modify.
// ===================================================================

class BinaryNode<E> {
    E element;
    BinaryNode<E> parent;
    BinaryNode<E> left;
    BinaryNode<E> right;

    BinaryNode(E element, BinaryNode<E> parent) {
        this.element = element;
        this.parent = parent;
        this.left = null;
        this.right = null;
    }
}
