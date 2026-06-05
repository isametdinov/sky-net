package skynet.ds;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * ADT: Max-Heap Priority Queue — passenger check-in priority.
 *
 * Elements with higher natural order (Comparable) are dequeued first.
 * Backed by an array-based binary max-heap.
 *
 * Time Complexity:
 *   insert (offer)     O(log n)
 *   extractMax (poll)  O(log n)
 *   peekMax            O(1)
 *   heapify-build      O(n)
 * Space Complexity: O(n)
 */
public class MaxHeapPQ<T extends Comparable<T>> {

    private final List<T> heap;

    public MaxHeapPQ() {
        heap = new ArrayList<>();
    }

    /** Insert a new element. O(log n). */
    public void offer(T item) {
        heap.add(item);
        siftUp(heap.size() - 1);
    }

    /** Remove and return the element with maximum priority. O(log n). */
    public T poll() {
        if (isEmpty()) throw new NoSuchElementException("Priority queue is empty.");
        T max = heap.get(0);
        int last = heap.size() - 1;
        heap.set(0, heap.get(last));
        heap.remove(last);
        if (!isEmpty()) siftDown(0);
        return max;
    }

    /** Return maximum-priority element without removing it. O(1). */
    public T peek() {
        if (isEmpty()) throw new NoSuchElementException("Priority queue is empty.");
        return heap.get(0);
    }

    public boolean isEmpty() { return heap.isEmpty(); }
    public int     size()    { return heap.size(); }

    public void clear() { heap.clear(); }

    /** Snapshot ordered from highest to lowest priority. O(n log n). */
    public List<T> toSortedList() {
        MaxHeapPQ<T> copy = new MaxHeapPQ<>();
        copy.heap.addAll(this.heap);
        List<T> result = new ArrayList<>();
        while (!copy.isEmpty()) result.add(copy.poll());
        return result;
    }

    // ── Heap helpers ──────────────────────────────────────────────────────────

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i).compareTo(heap.get(parent)) > 0) {
                swap(i, parent);
                i = parent;
            } else break;
        }
    }

    private void siftDown(int i) {
        int n = heap.size();
        while (true) {
            int left    = 2 * i + 1;
            int right   = 2 * i + 2;
            int largest = i;

            if (left  < n && heap.get(left).compareTo(heap.get(largest))  > 0) largest = left;
            if (right < n && heap.get(right).compareTo(heap.get(largest)) > 0) largest = right;

            if (largest != i) { swap(i, largest); i = largest; }
            else break;
        }
    }

    private void swap(int a, int b) {
        T tmp = heap.get(a);
        heap.set(a, heap.get(b));
        heap.set(b, tmp);
    }

    /** Raw heap array for display/debugging. */
    public List<T> getRawHeap() {
        return new ArrayList<>(heap);
    }

    @Override
    public String toString() {
        return "MaxHeap " + heap.toString();
    }
}
