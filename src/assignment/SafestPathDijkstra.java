package assignment;

import java.util.*;

// Finds the safest path between cities using modified Dijkstra's algorithm
// Uses -log(probability) transformation to convert product-maximization to sum-minimization
public class SafestPathDijkstra {

    // Computes safety probability from source city to every other city
    public static Map<String, Double> safestFrom(String sourceCity, Map<String, List<CityEdge>> graph) {
        // distance = -log(probability), so minimizing sum = maximizing product
        Map<String, Double> distMap = new HashMap<>();
        for (String city : graph.keySet()) distMap.put(city, Double.POSITIVE_INFINITY);
        distMap.put(sourceCity, 0.0);

        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingDouble(distMap::get));
        pq.add(sourceCity);

        while (!pq.isEmpty()) {
            String currCity = pq.poll();
            double currDist = distMap.get(currCity);

            for (CityEdge edge : graph.getOrDefault(currCity, List.of())) {
                double weight = -Math.log(edge.safetyProbability);
                double newDist = currDist + weight;

                // Relax edge if shorter path found
                if (newDist < distMap.getOrDefault(edge.destinationCity, Double.POSITIVE_INFINITY)) {
                    distMap.put(edge.destinationCity, newDist);
                    pq.add(edge.destinationCity);
                }
            }
        }

        // Convert back: probability = exp(-distance)
        Map<String, Double> safestProbMap = new HashMap<>();
        for (Map.Entry<String, Double> entry : distMap.entrySet()) {
            double distance = entry.getValue();
            safestProbMap.put(entry.getKey(), Double.isInfinite(distance) ? 0.0 : Math.exp(-distance));
        }
        return safestProbMap;
    }

    public static void main(String[] args) {
        // Build sample road network with safety probabilities
        Map<String, List<CityEdge>> graph = new HashMap<>();
        addEdge(graph, "KTM", "JA", 0.90);
        addEdge(graph, "KTM", "JB", 0.80);
        addEdge(graph, "JA", "KTM", 0.90);
        addEdge(graph, "JA", "PH", 0.95);
        addEdge(graph, "JA", "BS", 0.70);
        addEdge(graph, "JB", "KTM", 0.80);
        addEdge(graph, "JB", "JA", 0.60);
        addEdge(graph, "JB", "BS", 0.90);
        addEdge(graph, "PH", "JA", 0.95);
        addEdge(graph, "PH", "BS", 0.85);
        addEdge(graph, "BS", "JA", 0.70);
        addEdge(graph, "BS", "JB", 0.90);
        addEdge(graph, "BS", "PH", 0.85);

        System.out.println(safestFrom("KTM", graph));
    }

    // Adds a directed edge and ensures destination exists in graph
    private static void addEdge(Map<String, List<CityEdge>> graph, String fromCity, String toCity, double safetyProbability) {
        graph.computeIfAbsent(fromCity, key -> new ArrayList<>()).add(new CityEdge(toCity, safetyProbability));
        graph.putIfAbsent(toCity, new ArrayList<>());
    }

    // Edge with destination city and safety probability (0.0 to 1.0)
    static class CityEdge {
        String destinationCity;
        double safetyProbability;

        CityEdge(String destinationCity, double safetyProbability) {
            this.destinationCity = destinationCity;
            this.safetyProbability = safetyProbability;
        }
    }
}