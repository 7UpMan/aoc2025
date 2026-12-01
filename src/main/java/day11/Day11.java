package day11;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * To solve https://adventofcode.com/2025/day/11
 * Solutions:
 * https://www.reddit.com/r/adventofcode/comments/1pjp1rm/2025_day_11_solutions/
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 431 Correct
 *         Part 2: 934138307025 Too low
 *         358458157650450 Correct
 * 
 * 
 */
public class Day11 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    // private static final String FILENAME = "Test2.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d miliseconds%n";

    // Variables for this problem
    private HashMap<String, List<String>> nodeChildren = new HashMap<>();
    private HashMap<String, NodeDetail> nodeDetails = new HashMap<>();

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day11(List<String> inputLines) {
        // Parse input here

        // Add "out" because not in the input file
        nodeDetails.put("out", new NodeDetail(1));

        // Now build graph and inverse graph using the nodes in allNodes
        for (String line : inputLines) {
            String[] parts = line.split(": ");
            String nodeName = parts[0];
            String[] childrenNames = parts[1].split(" ");

            nodeDetails.put(nodeName, new NodeDetail());
            nodeChildren.put(nodeName, List.of(childrenNames));
        }

        // Calculate the parents
        // for (var entry : nodeChildren.entrySet()) {
        //     for (String childName : entry.getValue()) {
        //         nodeDetails.get(childName).addParentName(entry.getKey());
        //     }
        // }

    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {

        long totalRoutesToOutNode = dfs("you", "out");

        return Long.toString(totalRoutesToOutNode);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        long totalRoutesToOutNode;
        // totalRoutesToOutNode = dfsWithCache("fft", "dsp", new HashMap<>());
        totalRoutesToOutNode = topologicalDP("you", "out");

        return Long.toString(totalRoutesToOutNode);
    }

    /*
     * *****************************************************************************
     * Other methods
     */

    private long dfs(String startNodeName, String endNodeName) {

        // Have we found the target
        if (startNodeName.equals(endNodeName)) {
            return 1;
        }

        long totalRoutes = 0;

        for (String child : nodeChildren.getOrDefault(startNodeName, List.of())) {
            totalRoutes += dfs(child, endNodeName);
        }

        return totalRoutes;
    }

    private long dfsWithCache(String startNodeName, String endNodeName, HashMap<String, Long> memo) {

        // Have we found the target
        if (startNodeName.equals(endNodeName)) {
            return 1;
        }

        if (memo.containsKey(startNodeName)) {
            return memo.get(startNodeName);
        }

        long totalRoutes = 0;

        for (String child : nodeChildren.getOrDefault(startNodeName, List.of())) {
            totalRoutes += dfs(child, endNodeName);
        }

        memo.put(startNodeName, totalRoutes);

        return totalRoutes;

    }

    private long topologicalDP(String start, String end) {

        // Step 1: compute in-degrees
        Map<String, Long> indegree = new HashMap<>();
        for (String node : nodeChildren.keySet()) {
            indegree.putIfAbsent(node, 0L);
            for (String child : nodeChildren.get(node)) {
                indegree.put(child, indegree.getOrDefault(child, 0L) + 1);
            }
        }

        // Step 2: topological sort
        Deque<String> queue = new ArrayDeque<>();
        for (var e : indegree.entrySet()) {
            if (e.getValue() == 0) {
                queue.add(e.getKey());
            }
        }

        List<String> topo = new ArrayList<>();
        while (!queue.isEmpty()) {
            String node = queue.remove();
            topo.add(node);
            for (String child : nodeChildren.getOrDefault(node, List.of())) {
                long d = indegree.get(child) - 1;
                indegree.put(child, d);
                if (d == 0)
                    queue.add(child);
            }
        }

        // Step 3: DP from end → start
        Map<String, Long> dp = new HashMap<>();
        for (String node : topo)
            dp.put(node, 0L);
        dp.put(end, 1L);

        // Process in reverse topological order
        for (int i = topo.size() - 1; i >= 0; i--) {
            String node = topo.get(i);
            for (String child : nodeChildren.getOrDefault(node, List.of())) {
                dp.put(node, dp.get(node) + dp.get(child));
            }
        }

        return dp.getOrDefault(start, 0L);
    }

    /**
     * *****************************************************************************
     * Main method with test harness
     * 
     * @param args
     * @throws IOException
     * @throws URISyntaxException
     */
    public static void main(String[] args) throws IOException, URISyntaxException {
        String solve1 = null;
        String solve2 = null;

        // Open and read the input file
        final List<String> lines = Files
                .readAllLines(Paths.get(Objects.requireNonNull(Day11.class.getResource(FILENAME)).toURI()));

        Day11 dayObject = new Day11(lines);

        // Time how long the tests take
        long startTime = System.currentTimeMillis();
        long endTimeSolve1 = startTime;
        long endTimeSolve2 = 0;
        if (PART1) {
            solve1 = dayObject.solve1();
            endTimeSolve1 = System.currentTimeMillis();
            System.out.printf(DISPLAY_TEXT, 1, solve1, endTimeSolve1 - startTime);
        }

        if (PART2) {
            solve2 = dayObject.solve2();
            endTimeSolve2 = System.currentTimeMillis();
            System.out.printf(DISPLAY_TEXT, 2, solve2, endTimeSolve2 - endTimeSolve1);
        }
    }

    /*
     * *****************************************************************************
     * Extra classes and records
     */

    public class NodeDetail {

        private long routesToOut;
        private boolean dacRoute;
        private boolean fftRoute;
        private List<String> parentNames = new ArrayList<>();

        NodeDetail(long routesToOut, boolean dacRoute, boolean fftRoute) {
            this.routesToOut = routesToOut;
            this.dacRoute = dacRoute;
            this.fftRoute = fftRoute;
        }

        public NodeDetail() {
            this(0, false, false);
        }

        public NodeDetail(int routesToOut) {
            // Normalise data here if needed
            this(routesToOut, false, false);
        }

        public void addParentName(String parentName) {
            parentNames.add(parentName);
        }

        public List<String> getParentNames() {
            return parentNames;
        }

        public long getRoutesToOut() {
            return routesToOut;
        }

        public void setRoutesToOut(long routesToOut) {
            this.routesToOut = routesToOut;
        }

        public boolean isDacRoute() {
            return dacRoute;
        }

        public void setDacRoute(boolean hasDac) {
            this.dacRoute = hasDac;
        }

        public boolean isFftRoute() {
            return fftRoute;
        }

        public void setFftRoute(boolean hasFft) {
            this.fftRoute = hasFft;
        }

        public String toString() {
            return String.format("NodeData[count=%d, hasDac=%b, hasFft=%b]", routesToOut, dacRoute, fftRoute);
        }
    }
}
