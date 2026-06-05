package skynet.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * ADT: AVL Tree (self-balancing BST) — stores flight prices for O(log n) range queries.
 *
 * Each node stores a (price, flightNumber) pair.
 * The tree is keyed on price (double).
 *
 * Time Complexity:
 *   insert   O(log n)
 *   search   O(log n)
 *   delete   O(log n)
 *   rangeQuery O(log n + k)  where k = results found
 * Space Complexity: O(n)
 */
public class AVLTree {

    /** Tree node */
    public static class Node {
        double price;
        String flightNumber;
        Node   left, right;
        int    height;

        Node(double price, String flightNumber) {
            this.price        = price;
            this.flightNumber = flightNumber;
            this.height       = 1;
        }
    }

    private Node root;

    // ── Public interface ─────────────────────────────────────────────────────

    public void insert(double price, String flightNumber) {
        root = insert(root, price, flightNumber);
    }

    public boolean contains(double price) {
        return search(root, price) != null;
    }

    public Node search(double price) {
        return search(root, price);
    }

    /** Return all (price, flightNumber) pairs where minPrice <= price <= maxPrice. */
    public List<String> rangeQuery(double minPrice, double maxPrice) {
        List<String> result = new ArrayList<>();
        rangeQuery(root, minPrice, maxPrice, result);
        return result;
    }

    /** In-order traversal (sorted ascending by price). */
    public List<String> inOrder() {
        List<String> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    public boolean isEmpty() { return root == null; }

    // ── AVL insertion ─────────────────────────────────────────────────────────

    private Node insert(Node node, double price, String flightNumber) {
        if (node == null) return new Node(price, flightNumber);

        if      (price < node.price) node.left  = insert(node.left,  price, flightNumber);
        else if (price > node.price) node.right = insert(node.right, price, flightNumber);
        else { node.flightNumber = flightNumber; return node; } // duplicate price: update

        updateHeight(node);
        return rebalance(node);
    }

    // ── AVL rebalancing ───────────────────────────────────────────────────────

    private Node rebalance(Node node) {
        int bf = balanceFactor(node);

        // Left heavy
        if (bf > 1) {
            if (balanceFactor(node.left) < 0) node.left = rotateLeft(node.left); // LR
            return rotateRight(node);
        }
        // Right heavy
        if (bf < -1) {
            if (balanceFactor(node.right) > 0) node.right = rotateRight(node.right); // RL
            return rotateLeft(node);
        }
        return node;
    }

    private Node rotateRight(Node y) {
        Node x  = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left  = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y  = x.right;
        Node T2 = y.left;
        y.left  = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int height(Node n)        { return n == null ? 0 : n.height; }
    private int balanceFactor(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }

    // ── Search & traversal ────────────────────────────────────────────────────

    private Node search(Node node, double price) {
        if (node == null)        return null;
        if (price == node.price) return node;
        if (price < node.price)  return search(node.left,  price);
        return                          search(node.right, price);
    }

    private void rangeQuery(Node node, double min, double max, List<String> result) {
        if (node == null) return;
        if (node.price > min) rangeQuery(node.left, min, max, result);
        if (node.price >= min && node.price <= max)
            result.add(String.format("$%.0f → %s", node.price, node.flightNumber));
        if (node.price < max) rangeQuery(node.right, min, max, result);
    }

    private void inOrder(Node node, List<String> result) {
        if (node == null) return;
        inOrder(node.left, result);
        result.add(String.format("$%.0f → %s", node.price, node.flightNumber));
        inOrder(node.right, result);
    }

    public int getHeight() { return height(root); }
}
