package skynet.algorithms;

import skynet.ds.FlightGraph;
import skynet.model.Airport;

import java.util.*;

/**
 * Dijkstra's Algorithm — finds the most cost-effective route between two airports.
 *
 * Time Complexity:  O((V + E) log V)  with a priority queue
 * Space Complexity: O(V)
 *
 * Assumes non-negative edge weights (flight costs).
 */
public class Dijkstra {

    public static class Result {
        public final Map<Airport, Double>  distances;
        public final Map<Airport, Airport> previous;
        public final Map<Airport, String>  prevFlight;
        public final Airport               source;

        Result(Airport source, Map<Airport, Double> distances,
               Map<Airport, Airport> previous, Map<Airport, String> prevFlight) {
            this.source     = source;
            this.distances  = distances;
            this.previous   = previous;
            this.prevFlight = prevFlight;
        }

        /** Reconstruct the path from source to target. */
        public List<Airport> getPath(Airport target) {
            List<Airport> path = new ArrayList<>();
            Airport curr = target;
            while (curr != null) {
                path.add(0, curr);
                curr = previous.get(curr);
            }
            if (path.isEmpty() || !path.get(0).equals(source)) return Collections.emptyList();
            return path;
        }

        /** Get the flight numbers along the path. */
        public List<String> getFlightPath(Airport target) {
            List<Airport> path   = getPath(target);
            List<String>  flights = new ArrayList<>();
            for (int i = 1; i < path.size(); i++) {
                flights.add(prevFlight.getOrDefault(path.get(i), "?"));
            }
            return flights;
        }

        public double getDistance(Airport target) {
            return distances.getOrDefault(target, Double.MAX_VALUE);
        }

        public boolean isReachable(Airport target) {
            return distances.getOrDefault(target, Double.MAX_VALUE) < Double.MAX_VALUE;
        }
    }

    /**
     * Run Dijkstra from {@code source} on the given graph.
     * @param graph  the flight network
     * @param source the departure airport
     * @return Result containing shortest distances and predecessor maps
     */
    public static Result run(FlightGraph graph, Airport source) {
        Map<Airport, Double>  dist       = new HashMap<>();
        Map<Airport, Airport> prev       = new HashMap<>();
        Map<Airport, String>  prevFlight = new HashMap<>();

        // Initialise all distances to ∞
        for (Airport a : graph.getVertices()) dist.put(a, Double.MAX_VALUE);
        dist.put(source, 0.0);

        // Min-heap: (distance, airport)
        PriorityQueue<Airport> pq = new PriorityQueue<>(
                Comparator.comparingDouble(a -> dist.getOrDefault(a, Double.MAX_VALUE)));
        pq.offer(source);

        Set<Airport> visited = new HashSet<>();

        while (!pq.isEmpty()) {
            Airport u = pq.poll();
            if (visited.contains(u)) continue;
            visited.add(u);

            for (FlightGraph.Edge edge : graph.getNeighbours(u)) {
                Airport v    = edge.destination;
                double  newD = dist.get(u) + edge.weight;

                if (newD < dist.getOrDefault(v, Double.MAX_VALUE)) {
                    dist.put(v, newD);
                    prev.put(v, u);
                    prevFlight.put(v, edge.flightNumber);
                    pq.offer(v);
                }
            }
        }

        return new Result(source, dist, prev, prevFlight);
    }

    /**
     * Convenience: find shortest path + cost between two airports.
     */
    public static String shortestPath(FlightGraph graph, Airport from, Airport to) {
        Result r = run(graph, from);
        if (!r.isReachable(to)) {
            return "No route found from " + from.getCode() + " to " + to.getCode();
        }
        List<Airport> path    = r.getPath(to);
        List<String>  flights = r.getFlightPath(to);
        double        cost    = r.getDistance(to);

        StringBuilder sb = new StringBuilder();
        sb.append("Shortest route: ");
        for (int i = 0; i < path.size(); i++) {
            sb.append(path.get(i).getCode());
            if (i < flights.size()) sb.append(" --[").append(flights.get(i)).append("]--> ");
        }
        sb.append(String.format("%n  Total cost: $%.0f", cost));
        return sb.toString();
    }
}
