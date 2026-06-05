package skynet.algorithms;

import skynet.ds.FlightGraph;
import skynet.model.Airport;

import java.util.*;

/**
 * Recursive Backtracking — alternative flight path finder.
 *
 * Used when a primary hub is unavailable (airspace closure).
 * Explores ALL possible paths from source to destination avoiding blocked airports.
 *
 * Time Complexity:  O(V!) worst case (explores all permutations)
 *                   In practice much better due to pruning.
 * Space Complexity: O(V) recursion stack + O(V) visited set
 *
 * Backtracking strategy:
 *   1. At each airport, try all unvisited neighbours.
 *   2. If destination reached → record path.
 *   3. If dead-end → backtrack (unmark visited, remove from path).
 *   4. Skip any airport in the blockedAirports set.
 */
public class BacktrackingRerouter {

    public static class RerouteResult {
        public final List<List<Airport>> allPaths;
        public final List<Airport>       shortestPath; // by hop count
        public final Set<Airport>        blockedAirports;

        RerouteResult(List<List<Airport>> allPaths,
                      List<Airport> shortestPath,
                      Set<Airport> blockedAirports) {
            this.allPaths        = allPaths;
            this.shortestPath    = shortestPath;
            this.blockedAirports = blockedAirports;
        }
    }

    /**
     * Find all alternative paths from {@code source} to {@code destination}
     * while avoiding {@code blocked} airports.
     *
     * @param graph   the flight network
     * @param source  departure airport
     * @param dest    destination airport
     * @param blocked airports that are unavailable (e.g. closed hub)
     * @param maxPaths stop after finding this many paths (prevents combinatorial explosion)
     */
    public static RerouteResult findAlternativePaths(FlightGraph graph,
                                                      Airport     source,
                                                      Airport     dest,
                                                      Set<Airport> blocked,
                                                      int maxPaths) {
        List<List<Airport>> allPaths = new ArrayList<>();
        Set<Airport>        visited  = new HashSet<>();
        List<Airport>       current  = new ArrayList<>();

        // Mark blocked airports as pre-visited so they're never explored
        visited.addAll(blocked);

        current.add(source);
        visited.add(source);

        backtrack(graph, source, dest, visited, current, allPaths, maxPaths);

        // Find shortest by hop count
        List<Airport> shortest = allPaths.stream()
                .min(Comparator.comparingInt(List::size))
                .orElse(Collections.emptyList());

        return new RerouteResult(allPaths, shortest, blocked);
    }

    private static void backtrack(FlightGraph          graph,
                                   Airport              current,
                                   Airport              dest,
                                   Set<Airport>         visited,
                                   List<Airport>        path,
                                   List<List<Airport>>  results,
                                   int                  maxPaths) {
        if (current.equals(dest)) {
            results.add(new ArrayList<>(path)); // found a valid path
            return;
        }
        if (results.size() >= maxPaths) return;  // pruning

        for (FlightGraph.Edge edge : graph.getNeighbours(current)) {
            Airport next = edge.destination;
            if (!visited.contains(next)) {
                visited.add(next);           // mark
                path.add(next);

                backtrack(graph, next, dest, visited, path, results, maxPaths);

                path.remove(path.size() - 1); // ← backtrack
                visited.remove(next);          // ← backtrack
            }
        }
    }

    /** Format result for display. */
    public static String format(RerouteResult r, Airport src, Airport dst) {
        if (r.allPaths.isEmpty()) {
            return String.format("No alternative routes from %s to %s (blocked: %s).",
                    src.getCode(), dst.getCode(),
                    r.blockedAirports.stream()
                            .map(Airport::getCode)
                            .reduce((a,b) -> a + ", " + b).orElse("none"));
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Found %d alternative route(s) from %s to %s:\n",
                r.allPaths.size(), src.getCode(), dst.getCode()));

        for (int i = 0; i < r.allPaths.size(); i++) {
            sb.append(String.format("  Route %d: ", i + 1));
            List<Airport> path = r.allPaths.get(i);
            for (int j = 0; j < path.size(); j++) {
                sb.append(path.get(j).getCode());
                if (j < path.size() - 1) sb.append(" → ");
            }
            sb.append(String.format(" (%d hops)\n", path.size() - 1));
        }

        if (!r.shortestPath.isEmpty()) {
            sb.append("  ★ Recommended (fewest hops): ");
            r.shortestPath.forEach(a -> sb.append(a.getCode()).append(" "));
        }
        return sb.toString().trim();
    }
}
