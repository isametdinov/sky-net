package skynet.ds;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.List;

/**
 * ADT: Stack (LIFO) — used for cargo hold simulation.
 *
 * Formal ADT Specification (Imperative):
 *   State:   items: sequence of T; top: integer
 *
 *   push(x: T) -> void
 *     pre:  true
 *     post: items = old(items) + [x]; top = old(top) + 1
 *
 *   pop() -> T
 *     pre:  !isEmpty()
 *     post: items = old(items)[0..top-2]; top = old(top) - 1
 *     returns: old(items)[top-1]
 *
 *   peek() -> T
 *     pre:  !isEmpty()
 *     post: unchanged
 *     returns: items[top-1]
 *
 *   isEmpty() -> boolean
 *     post: returns (top == 0)
 *
 *   size() -> int
 *     post: returns top
 *
 * Time Complexity:  push O(1)amortised, pop O(1), peek O(1), isEmpty O(1)
 * Space Complexity: O(n)
 */
public class SkyStack<T> {

    private final List<T> items;
    private int top;

    public SkyStack() {
        items = new ArrayList<>();
        top   = 0;
    }

    /** Push element onto the stack. O(1) amortised. */
    public void push(T item) {
        if (item == null) throw new IllegalArgumentException("Null items not allowed in stack.");
        items.add(item);
        top++;
    }

    /** Remove and return the top element. O(1). */
    public T pop() {
        if (isEmpty()) throw new EmptyStackException();
        T item = items.remove(top - 1);
        top--;
        return item;
    }

    /** Return the top element without removing it. O(1). */
    public T peek() {
        if (isEmpty()) throw new EmptyStackException();
        return items.get(top - 1);
    }

    public boolean isEmpty() { return top == 0; }
    public int     size()    { return top; }

    public void clear() {
        items.clear();
        top = 0;
    }

    /** Snapshot of the stack, bottom to top. */
    public List<T> toList() {
        return new ArrayList<>(items);
    }

    @Override
    public String toString() {
        if (isEmpty()) return "Stack []";
        StringBuilder sb = new StringBuilder("Stack (top→) [");
        for (int i = top - 1; i >= 0; i--) {
            sb.append(items.get(i));
            if (i > 0) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }
}
