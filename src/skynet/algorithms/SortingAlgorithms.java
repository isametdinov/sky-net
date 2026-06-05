package skynet.algorithms;

import skynet.model.Flight;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sorting algorithms for flight schedules.
 *
 * QuickSort
 *   Best/Average: O(n log n)  |  Worst: O(n²) [mitigated by median-of-3 pivot]
 *   Space: O(log n) stack frames
 *   In-place, cache-friendly. Preferred when memory is tight.
 *
 * MergeSort
 *   All cases: O(n log n)
 *   Space: O(n) auxiliary
 *   Stable. Preferred when stability matters or worst-case must be guaranteed.
 *
 * Trade-off:
 *   QuickSort is faster in practice (better cache performance) but MergeSort
 *   guarantees O(n log n). For scheduling (small n, stability needed) MergeSort
 *   is safer; for large daily log files QuickSort is preferred.
 */
public class SortingAlgorithms {

    // ─────────────────────────────────────────────────────────────────────────
    //  QuickSort
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sort flights in-place using QuickSort.
     * @param flights    list to sort
     * @param comparator defines the ordering (e.g. by departure time or fuel efficiency)
     */
    public static void quickSort(List<Flight> flights, Comparator<Flight> comparator) {
        quickSort(flights, comparator, 0, flights.size() - 1);
    }

    private static void quickSort(List<Flight> arr, Comparator<Flight> cmp, int low, int high) {
        if (low < high) {
            int pi = partition(arr, cmp, low, high);
            quickSort(arr, cmp, low,    pi - 1);
            quickSort(arr, cmp, pi + 1, high);
        }
    }

    /** Median-of-three pivot selection for better average performance. */
    private static int partition(List<Flight> arr, Comparator<Flight> cmp, int low, int high) {
        // Median-of-three
        int mid = low + (high - low) / 2;
        if (cmp.compare(arr.get(mid), arr.get(low))  < 0) swap(arr, low, mid);
        if (cmp.compare(arr.get(high), arr.get(low)) < 0) swap(arr, low, high);
        if (cmp.compare(arr.get(mid), arr.get(high)) < 0) swap(arr, mid, high);
        // arr[high] is now the median → use as pivot
        Flight pivot = arr.get(high);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (cmp.compare(arr.get(j), pivot) <= 0) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    private static void swap(List<Flight> arr, int a, int b) {
        Flight tmp = arr.get(a);
        arr.set(a, arr.get(b));
        arr.set(b, tmp);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MergeSort
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sort flights and return a new sorted list using MergeSort (stable).
     */
    public static List<Flight> mergeSort(List<Flight> flights, Comparator<Flight> comparator) {
        if (flights.size() <= 1) return new ArrayList<>(flights);
        int mid   = flights.size() / 2;
        List<Flight> left  = mergeSort(flights.subList(0, mid),    comparator);
        List<Flight> right = mergeSort(flights.subList(mid, flights.size()), comparator);
        return merge(left, right, comparator);
    }

    private static List<Flight> merge(List<Flight> left, List<Flight> right,
                                      Comparator<Flight> cmp) {
        List<Flight> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (cmp.compare(left.get(i), right.get(j)) <= 0) result.add(left.get(i++));
            else                                               result.add(right.get(j++));
        }
        while (i < left.size())  result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Standard comparators
    // ─────────────────────────────────────────────────────────────────────────

    public static final Comparator<Flight> BY_DEPARTURE =
            Comparator.comparing(Flight::getDepartureTime);

    public static final Comparator<Flight> BY_FUEL_EFFICIENCY =
            Comparator.comparingDouble(Flight::getFuelEfficiency).reversed();

    public static final Comparator<Flight> BY_COST =
            Comparator.comparingDouble(Flight::getCost);

    public static final Comparator<Flight> BY_DURATION =
            Comparator.comparingInt(Flight::getDurationMinutes);
}
