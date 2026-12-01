package day08;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * To solve https://adventofcode.com/2025/day/8
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 7092 - Too low
 *         Part 1: 129564
 *         Part 2: 42047840
 * 
 * 
 */
public class Day08 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d miliseconds%n";

    // Variables for this problem
    private ArrayList<JunctionBox> junctionBoxList = new ArrayList<>();
    private int maxCircuits = 0;

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day08(List<String> inputLines) {
        // Parse input here
        inputLines.forEach(line -> {
            String[] parts = line.split(",");
            junctionBoxList.add(new JunctionBox(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2])));
        });

        if (junctionBoxList.size() == 20) {
            maxCircuits = 10;
        } else {
            maxCircuits = 1000;
        }
    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {

        // Create every possibility of JunctionBox pairs
        List<JunctionBoxPair> junctionBoxPairs = getAllJunctionBoxPairsCombinationsSorted();

        // Remove unwanted items (keep only the first maxCircuits pairs)
        if (junctionBoxPairs.size() > maxCircuits) {
            junctionBoxPairs = junctionBoxPairs.subList(0, maxCircuits);
        }

        // Display what we have left
        if (DEBUG) {
            for (JunctionBoxPair pair : junctionBoxPairs) {
                System.out.printf("%s -> ", pair.getA());
                System.out.printf("%s, ", pair.getB());
                System.out.printf("Distance: %d%n", pair.getSeparation());
            }
        }

        // Add each junction box pair to the circuits as needed
        for (JunctionBoxPair pair : junctionBoxPairs) {
            Circuit.mergeInJunctionBoxPair(pair, junctionBoxList);
        }

        // We now have all the date in the right place, we need further processing to
        // report on it.

        // Count up how big each array is using the circuit number as the index
        int[] circuitCounts1 = new int[maxCircuits];
        for (JunctionBox jb : junctionBoxList) {
            if (jb.getCircuit() != null) {
                Integer circuitNumber = jb.getCircuit().getCircuitNumber();
                int currentCircuitCount = circuitCounts1[circuitNumber];
                circuitCounts1[circuitNumber] = currentCircuitCount + 1;
            }
        }

        // Sort circuit counts in asscending order then take the last 3 because Arrays doesn't have a reverse method
        Arrays.sort(circuitCounts1);

        long returnValue = circuitCounts1[maxCircuits - 1] * circuitCounts1[maxCircuits - 2]
                * circuitCounts1[maxCircuits - 3];

        return Long.toString(returnValue);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        long returnValue = 0;

        // Create every possibility of JunctionBox pairs
        List<JunctionBoxPair> junctionBoxPairs = getAllJunctionBoxPairsCombinationsSorted();

        // Add each junction box pair to the circuits as needed
        // Keep going until we have only one circuit left and all junction boxes are assigned
        for (JunctionBoxPair pair : junctionBoxPairs) {
            Circuit.mergeInJunctionBoxPair(pair, junctionBoxList);
            if (Circuit.getNumberOfCircuits() == 1 && Circuit.getJunctionBoxesAssigned() == junctionBoxList.size()) {
                if (DEBUG) {
                    System.out.printf("jb1: %s, jb2: %s%n", pair.getA(), pair.getB());
                }
                
                // Get our result
                returnValue = pair.getA().getX() * pair.getB().getX();
                
                break;
            }
        }

        return Long.toString(returnValue);

    }

    /*
     * *****************************************************************************
     * Other methods
     */

    /**
     * Get all possible combinations of junction box pairs, sorted by distance in
     * ascending order.
     * 
     * @return
     */
    public List<JunctionBoxPair> getAllJunctionBoxPairsCombinationsSorted() {

        // Create every possibility of JunctionBox pairs
        List<JunctionBoxPair> junctionBoxPairs = new ArrayList<>();
        for (int i = 0; i < junctionBoxList.size(); i++) {
            for (int j = i + 1; j < junctionBoxList.size(); j++) {
                junctionBoxPairs.add(new JunctionBoxPair(junctionBoxList.get(i), junctionBoxList.get(j)));
            }
        }

        // Sort the pairs by distance
        junctionBoxPairs.sort(JunctionBoxPair::compareTo);

        return junctionBoxPairs;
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
                .readAllLines(Paths.get(Objects.requireNonNull(Day08.class.getResource(FILENAME)).toURI()));

        Day08 dayObject = new Day08(lines);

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

    private class JunctionBox {

        private int x;
        private int y;
        private int z;
        private Circuit circuit;

        public JunctionBox(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        /**
         * Calculate the straight line distance to another JunctionBox. Technically
         * speaking we should take the square root, but we don't need that for 
         * comparison purposes.
         * 
         * @param other
         * @return
         */
        private long distanceTo(JunctionBox other) {
            long dx = other.x - this.x;
            long dy = other.y - this.y;
            long dz = other.z - this.z;
            return dx * dx + dy * dy + dz * dz;
        }

        @Override
        public String toString() {
            return String.format("JunctionBox(%4d,%4d,%4d)", x, y, z);
        }

        public Circuit getCircuit() {
            return circuit;
        }

        public void setCircuit(Circuit circuit1) {
            this.circuit = circuit1;
        }

        public int getX() {
            return x;
        }
    }

    /**
     * This is the clever bit.  The Circuit class is used as a place holder to
     * ensure that every circuit is unique.  The static methods are where the
     * [limited] magic occurs. They maintain a list of all circuits and track
     * how many junction boxes have been assigned to them.  There is also
     * a method to merge junction box pairs into circuits.
     * 
     * Circuit
     */
    private static class Circuit {
        // Create a List of Circuits for later
        private static List<Circuit> circuits = new ArrayList<>();
        private static int nextCircuitNumber = 0;
        private static int junctionBoxesAssigned = 0;

        // Instance vars
        private int circuitNumber;

        public Circuit() {
            this.circuitNumber = nextCircuitNumber++;
        }

        public int getCircuitNumber() {
            return circuitNumber;
        }

        public static int getNumberOfCircuits() {
            return circuits.size();
        }
        
        public static int getJunctionBoxesAssigned() {
            return junctionBoxesAssigned;
        }

        /**
         * Merge the junction box pair into the appropriate circuit.
         * If both junction boxes are in different circuits, the circuits are merged.
         * If one or both junction boxes are not yet assigned to a circuit, they are added to a new or existing circuit.
         * If both junction boxes are already in the same circuit, nothing is done.
         * 
         * @param pair
         * @param junctionBoxList
         */
        public static void mergeInJunctionBoxPair(JunctionBoxPair pair, List<JunctionBox> junctionBoxList) {

            JunctionBox jb1 = pair.getA();
            JunctionBox jb2 = pair.getB();

            // Both junction boxes are already in the same circuit, nothing to do
            if (jb1.getCircuit() != null && jb2.getCircuit() == jb1.getCircuit()) {
                return;
            }

            // If both are null, create a new circuit and add them
            if (jb1.getCircuit() == null && jb2.getCircuit() == null) {
                Circuit circuit = new Circuit();
                jb1.setCircuit(circuit);
                jb2.setCircuit(circuit);
                circuits.add(circuit);

                junctionBoxesAssigned += 2;
                return;
            }

            // If one is null and the other is not, add the null one to the existing circuit
            if (jb1.getCircuit() == null && jb2.getCircuit() != null) {
                jb1.setCircuit(jb2.getCircuit());
                junctionBoxesAssigned += 1;
                return;
            }

            if (jb2.getCircuit() == null && jb1.getCircuit() != null) {
                jb2.setCircuit(jb1.getCircuit());
                junctionBoxesAssigned += 1;
                return;
            }

            // If both junction boxes are in different circuits, merge the circuits
            if (jb1.getCircuit() != null && jb2.getCircuit() != null && jb1.getCircuit() != jb2.getCircuit()) {
                Circuit circuitToKeep = jb1.getCircuit();
                Circuit circuitToMerge = jb2.getCircuit();
                for (JunctionBox jb : junctionBoxList) {
                    if (jb.getCircuit() == circuitToMerge) {
                        jb.setCircuit(circuitToKeep);
                    }
                }

                // Get rid of the merged circuit from the list of circuits
                circuits.remove(circuitToMerge);
            }
        }
    }

    private record JunctionBoxPair(JunctionBox a, JunctionBox b) implements Comparable<JunctionBoxPair> {
        public JunctionBox getA() {
            return a;
        }

        public JunctionBox getB() {
            return b;
        }

        public long getSeparation() {
            return a.distanceTo(b);
        }

        @Override
        public int compareTo(JunctionBoxPair other) {
            return Long.compare(this.getSeparation(), other.getSeparation());
        }
    }

}
