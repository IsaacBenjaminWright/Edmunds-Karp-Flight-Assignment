import java.util.*;

public class Main {
    private static List<String> inputRecords = new ArrayList<>();
    private static int[][] capacityMatrix;
    private static List<Integer>[] adjacencyList;
    private static int totalFlights;
    private static int totalPilots;
    private static List<FlightAssignment<String, int[]>> flightAssignments = new ArrayList<>();
    private static int startNode;
    private static int endNode;
    private static int[][] flowMatrix;

    private static class FlightAssignment<K, V> {
        private K flightCode;
        private V pilotList;
        public FlightAssignment(K flightCode, V pilotList) {
            this.flightCode = flightCode;
            this.pilotList = pilotList;
        }
        public K getFlightCode() { 
        
            return flightCode; 
        }

        public V getPilotList() { 
            return pilotList; 
            
        }
    }

    private static void solveAllocationProblem() {
        totalFlights = flightAssignments.size();
        totalPilots = 10;
        startNode = 0;
        endNode = totalFlights + totalPilots + 1;

        int nodeCount = endNode + 1;
        capacityMatrix = new int[nodeCount][nodeCount];
        flowMatrix = new int[nodeCount][nodeCount];
        
        //not sure why the warning wont go away
        @SuppressWarnings("unchecked")
        List<Integer>[] tempAdjacencyList = (List<Integer>[]) new ArrayList[nodeCount];
        adjacencyList = tempAdjacencyList;

        for (int i = 0; i < nodeCount; i++) {

            adjacencyList[i] = new ArrayList<>();
        }

        Map<Integer, Character> flightRoutes = new HashMap<>();

        for (int i = 0; i < totalFlights; i++) {

            FlightAssignment<String, int[]> assignment = flightAssignments.get(i);
            char route = assignment.getFlightCode().charAt(0);
            int flightNode = i + 1;
            flightRoutes.put(flightNode, route);

            connectNodes(startNode, flightNode, 1);

            int[] availablePilots = assignment.getPilotList();
            Arrays.sort(availablePilots);

            for (int pilot : availablePilots) {

                int pilotNode = totalFlights + 1 + pilot; //order shuold not matter, out of bounds
                connectNodes(flightNode, pilotNode, 1);
            }
        }

        for (int pilot = 0; pilot < totalPilots; pilot++) {

            int pilotNode = totalFlights + 1 + pilot;
            connectNodes(pilotNode, endNode, 1);
        }

        int maxMatching = findMaxFlow();

        if (maxMatching == totalFlights) {
            char[] pilotAssignments = new char[10];
            Arrays.fill(pilotAssignments, '_');
            for (int flightNode = 1; flightNode <= totalFlights; flightNode++) {

                char route = flightRoutes.get(flightNode);
                for (int pilotNode : adjacencyList[flightNode]) {

                    if (flowMatrix[flightNode][pilotNode] > 0) {
                        int pilotIndex = pilotNode - (totalFlights + 1);
                        pilotAssignments[pilotIndex] = route;
                    }
                }
            }

            System.out.println(new String(pilotAssignments));
        } else {
            System.out.println("!");
        }
    }

    private static void connectNodes(int from, int to, int capacity) {
        adjacencyList[from].add(to);
        adjacencyList[to].add(from);

        capacityMatrix[from][to] = capacity;
    }

    private static int findMaxFlow() {
        int maxFlow = 0;
        int[] parentNodes = new int[endNode + 1];

        while (performBFS(parentNodes)) {
            int bottleneck = Integer.MAX_VALUE;
            for (int v = endNode; v != startNode; v = parentNodes[v]) {

                int u = parentNodes[v];
                bottleneck = Math.min(bottleneck, capacityMatrix[u][v] - flowMatrix[u][v]);
            }

            for (int v = endNode; v != startNode; v = parentNodes[v]) {

                int u = parentNodes[v];
                flowMatrix[u][v] += bottleneck;
                flowMatrix[v][u] -= bottleneck;
            }

            maxFlow += bottleneck;
        }
        return maxFlow;
    }

    private static boolean performBFS(int[] parentNodes) {
    Arrays.fill(parentNodes, -1);
        Queue<Integer> queue = new LinkedList<>();
        queue.add(startNode);
        parentNodes[startNode] = startNode;

        while (!queue.isEmpty()) {
            int currentNode = queue.poll();

            for (int neighbor : adjacencyList[currentNode]) {

                if (parentNodes[neighbor] == -1 && capacityMatrix[currentNode][neighbor] > flowMatrix[currentNode][neighbor]) {
                    parentNodes[neighbor] = currentNode;
                    if (neighbor == endNode) return true;
                    queue.add(neighbor);
                }
            }
        }
        return false;
    }

    private static void processInputData(List<String> data) {
        int index = 0;
        while (index < data.size()) {

            flightAssignments.clear();
            while (index < data.size() && !data.get(index).isEmpty()) {

                String line = data.get(index++);
                String[] parts = line.split("\\s+");
                if (parts.length < 2) continue;

                String flightDetails = parts[0];
                String pilotDetails = parts[1].replace(";", "");

                char route = flightDetails.charAt(0);
                int flightCount = Character.getNumericValue(flightDetails.charAt(1));

                int[] pilotNumbers = new int[pilotDetails.length()];
                for (int j = 0; j < pilotDetails.length(); j++) {

                    pilotNumbers[j] = Character.getNumericValue(pilotDetails.charAt(j));
                }

                for (int k = 0; k < flightCount; k++) {

                    String flightID = route + String.valueOf(k);
                    flightAssignments.add(new FlightAssignment<>(flightID, pilotNumbers));
                }
            }

            if (!flightAssignments.isEmpty()) {
                solveAllocationProblem();
            }

            while (index < data.size() && data.get(index).isEmpty()) {

                index++;
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {

            inputRecords.add(scanner.nextLine());
        }
        scanner.close();
        processInputData(inputRecords);
    }
}
