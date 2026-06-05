package skynet.ds;

import skynet.model.Passenger;
import java.util.ArrayList;
import java.util.List;

/**
 * ADT: Hash Table — maps PNR (String) to Passenger profile.
 *
 * Uses separate chaining to handle collisions.
 *
 * Time Complexity (average case):
 *   put    O(1)
 *   get    O(1)
 *   remove O(1)
 * Space Complexity: O(n)
 *
 * Trade-off: O(1) average access vs. O(n) worst-case if load factor is high.
 * Load factor threshold 0.75 triggers rehashing to keep O(1) amortised.
 */
public class PNRHashTable {

    private static final int   INITIAL_CAPACITY = 16;
    private static final float LOAD_FACTOR      = 0.75f;

    private static class Entry {
        String    key;
        Passenger value;
        Entry     next;

        Entry(String key, Passenger value) {
            this.key   = key;
            this.value = value;
        }
    }

    private Entry[] buckets;
    private int     size;
    private int     capacity;

    @SuppressWarnings("unchecked")
    public PNRHashTable() {
        capacity = INITIAL_CAPACITY;
        buckets  = new Entry[capacity];
        size     = 0;
    }

    // ── Hash function ─────────────────────────────────────────────────────────

    private int hash(String key) {
        int h = key.hashCode();
        // Spread bits to reduce clustering
        h ^= (h >>> 16);
        return Math.abs(h % capacity);
    }

    // ── Core operations ───────────────────────────────────────────────────────

    /** Store or update a passenger by PNR. O(1) amortised. */
    public void put(String pnr, Passenger passenger) {
        if (pnr == null) throw new IllegalArgumentException("PNR key cannot be null.");
        ensureCapacity();

        int   idx   = hash(pnr);
        Entry entry = buckets[idx];

        // Update if key exists in chain
        while (entry != null) {
            if (entry.key.equals(pnr)) { entry.value = passenger; return; }
            entry = entry.next;
        }

        // Prepend new entry (O(1))
        Entry newEntry = new Entry(pnr, passenger);
        newEntry.next  = buckets[idx];
        buckets[idx]   = newEntry;
        size++;
    }

    /** Retrieve a passenger by PNR. O(1) average. */
    public Passenger get(String pnr) {
        if (pnr == null) return null;
        int   idx   = hash(pnr);
        Entry entry = buckets[idx];
        while (entry != null) {
            if (entry.key.equals(pnr)) return entry.value;
            entry = entry.next;
        }
        return null; // not found
    }

    /** Remove a passenger by PNR. O(1) average. */
    public boolean remove(String pnr) {
        if (pnr == null) return false;
        int   idx  = hash(pnr);
        Entry prev = null;
        Entry curr = buckets[idx];
        while (curr != null) {
            if (curr.key.equals(pnr)) {
                if (prev == null) buckets[idx] = curr.next;
                else              prev.next    = curr.next;
                size--;
                return true;
            }
            prev = curr; curr = curr.next;
        }
        return false;
    }

    public boolean containsKey(String pnr) { return get(pnr) != null; }
    public int     size()                   { return size; }
    public boolean isEmpty()                { return size == 0; }

    /** All passengers stored. O(n). */
    public List<Passenger> values() {
        List<Passenger> result = new ArrayList<>();
        for (Entry bucket : buckets) {
            Entry e = bucket;
            while (e != null) { result.add(e.value); e = e.next; }
        }
        return result;
    }

    /** All PNR keys. O(n). */
    public List<String> keys() {
        List<String> result = new ArrayList<>();
        for (Entry bucket : buckets) {
            Entry e = bucket;
            while (e != null) { result.add(e.key); e = e.next; }
        }
        return result;
    }

    public float loadFactor() { return (float) size / capacity; }

    // ── Rehashing ─────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if ((float) size / capacity < LOAD_FACTOR) return;

        capacity *= 2;
        Entry[] old = buckets;
        buckets = new Entry[capacity];
        size    = 0;

        for (Entry bucket : old) {
            Entry e = bucket;
            while (e != null) {
                put(e.key, e.value);   // re-insert with new hash
                e = e.next;
            }
        }
    }

    @Override
    public String toString() {
        return String.format("PNRHashTable{size=%d, capacity=%d, loadFactor=%.2f}",
                size, capacity, loadFactor());
    }
}
