package assignment;

import java.util.*;

// Edmonds-Karp algorithm to find maximum flow in a directed network using BFS
public class EdmondsKarpMaxFlow {

    public static void main(String[] args) {
        // 5 nodes: KTM=0, JA=1, JB=2, PH=3, BS=4
        MaxFlowNetwork network = new MaxFlowNetwork(5);

        // Add edges with capacities between cities
        network.addEdge(0, 1, 10); // KTM -> JA
        network.addEdge(0, 2, 15); // KTM -> JB
        network.addEdge(1, 0, 10); // JA -> KTM
        network.addEdge(1, 3, 8);  // JA -> PH
        network.addEdge(1, 4, 5);  // JA -> BS
        network.addEdge(2, 0, 15); // JB -> KTM
        network.addEdge(2, 1, 4);  // JB -> JA
        network.addEdge(2, 4, 12); // JB -> BS
        network.addEdge(3, 1, 8);  // PH -> JA
        network.addEdge(3, 4, 6);  // PH -> BS
        network.addEdge(4, 1, 5);  // BS -> JA
        network.addEdge(4, 2, 12); // BS -> JB
        network.addEdge(4, 3, 6);  // BS -> PH

        // Max flow from KTM (0) to BS (4) -> expected: 23
        System.out.println(network.computeMaxFlow(0, 4));
    }

    // Represents a directed edge with destination, reverse edge index, and remaining capacity
    static class FlowEdge {
        int destination;
        int reverseIndex;
        int remainingCapacity;

        FlowEdge(int destination, int reverseIndex, int remainingCapacity) {
            this.destination = destination;
            this.reverseIndex = reverseIndex;
            this.remainingCapacity = remainingCapacity;
        }
    }

    // Flow network using adjacency list representation
    static class MaxFlowNetwork {
        List<FlowEdge>[] adjacencyList;

        MaxFlowNetwork(int nodeCount) {
            adjacencyList = new ArrayList[nodeCount];
            for (int i = 0; i < nodeCount; i++) adjacencyList[i] = new ArrayList<>();
        }

        // Adds a forward edge and a reverse edge (for residual graph)
        void addEdge(int source, int target, int capacity) {
            FlowEdge forwardEdge = new FlowEdge(target, adjacencyList[target].size(), capacity);
            FlowEdge reverseEdge = new FlowEdge(source, adjacencyList[source].size(), 0);
            adjacencyList[source].add(forwardEdge);
            adjacencyList[target].add(reverseEdge);
        }

        // Computes max flow using BFS to find augmenting paths
        int computeMaxFlow(int source, int sink) {
            int maxFlow = 0;
            int numNodes = adjacencyList.length;

            while (true) {
                int[] parentTracker = new int[numNodes];      // tracks BFS parent of each node
                int[] parentEdgeIdx = new int[numNodes];  // tracks which edge led to each node
                Arrays.fill(parentTracker, -1);

                // BFS from source to sink
                Queue<Integer> queue = new ArrayDeque<>();
                queue.add(source);
                parentTracker[source] = source;

                while (!queue.isEmpty() && parentTracker[sink] == -1) {
                    int currNode = queue.poll();
                    for (int edgeIdx = 0; edgeIdx < adjacencyList[currNode].size(); edgeIdx++) {
                        FlowEdge edge = adjacencyList[currNode].get(edgeIdx);
                        if (parentTracker[edge.destination] == -1 && edge.remainingCapacity > 0) {
                            parentTracker[edge.destination] = currNode;
                            parentEdgeIdx[edge.destination] = edgeIdx;
                            queue.add(edge.destination);
                        }
                    }
                }

                // No more augmenting paths found
                if (parentTracker[sink] == -1) break;

                // Find bottleneck flow along the path
                int pathCapacity = Integer.MAX_VALUE;
                for (int node = sink; node != source; node = parentTracker[node]) {
                    FlowEdge edge = adjacencyList[parentTracker[node]].get(parentEdgeIdx[node]);
                    pathCapacity = Math.min(pathCapacity, edge.remainingCapacity);
                }

                // Update residual capacities along the path
                for (int node = sink; node != source; node = parentTracker[node]) {
                    FlowEdge edge = adjacencyList[parentTracker[node]].get(parentEdgeIdx[node]);
                    edge.remainingCapacity -= pathCapacity;
                    adjacencyList[node].get(edge.reverseIndex).remainingCapacity += pathCapacity;
                }

                maxFlow += pathCapacity;
            }

            return maxFlow;
        }
    }
}