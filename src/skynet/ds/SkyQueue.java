package skynet.ds;

import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.List;

/**
 * ADT: Queue (FIFO) — boarding gate simulation.
 *
 * Formal ADT Specification (Imperative):
 *   State: items: sequence of T; front: int; rear: int; size: int
 *
 *   enqueue(x: T) -> void
 *     pre:  true
 *     post: items appended at rear; size = old(size) + 1
 *
 *   dequeue() -> T
 *     pre:  !isEmpty()
 *     post: items removed from front; size = old(size) - 1
 *     returns: old(items[front])
 *
 *   peek() -> T
 *     pre:  !isEmpty()
 *     post: unchanged
 *     returns: items[front]
 *
 *   isEmpty() -> boolean
 *   size()    -> int
 *
 * Time Complexity: enqueue O(1), dequeue O(1), peek O(1)
 * Space Complexity: O(n)
 */
public class SkyQueue<T> {

    private final LinkedList<T> items;

    public SkyQueue() {
        items = new LinkedList<>();
    }

    /** Add element to the rear of the queue. O(1). */
    public void enqueue(T item) {
        if (item == null) throw new IllegalArgumentException("Null items not allowed in queue.");
        items.addLast(item);
    }

    /** Remove and return element from the front. O(1). */
    public T dequeue() {
        if (isEmpty()) throw new NoSuchElementException("Queue is empty.");
        return items.removeFirst();
    }

    /** Inspect front element without removing. O(1). */
    public T peek() {
        if (isEmpty()) throw new NoSuchElementException("Queue is empty.");
        return items.getFirst();
    }

    public boolean isEmpty() { return items.isEmpty(); }
    public int     size()    { return items.size(); }

    public void clear() { items.clear(); }

    public List<T> toList() {
        return new java.util.ArrayList<>(items);
    }

    @Override
    public String toString() {
        return "Queue (front→rear) " + items.toString();
    }
}
