package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.text.input.LineReader;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day06 implements IPuzzle {
    private static final Pattern LINE_PATTERN = Pattern.compile("^(?<left>[0-9]+)-(?<right>[0-9]+(?:,[0-9]+)*)$");

    private static final class Coordinate {
        private final int x;
        private final int y;

        public Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }
    }

    private static final class KnownCoordinateValue {
        private final int value;
        private final Coordinate knownCoordinate;

        public KnownCoordinateValue(int value, Coordinate knownCoordinate) {
            this.value = value;
            this.knownCoordinate = knownCoordinate;
        }

        public int getValue() {
            return value;
        }

        public Coordinate getKnownCoordinate() {
            return knownCoordinate;
        }
    }



    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        Map<Integer, Set<Integer>> links = parseLinks(inputCharacters);

        int[][] grid = computeGrid(links);
    }

    private static Map<Integer, Set<Integer>> parseLinks(char[] inputCharacters) {
        Map<Integer, Set<Integer>> links = new TreeMap<>();
        for (String inputLine : LineReader.strings(inputCharacters)) {
            Matcher matcher = LINE_PATTERN.matcher(inputLine);
            if (!matcher.matches()) {
                throw new IllegalStateException("Could not parse line");
            }
            int left = Integer.parseInt(matcher.group("left"));
            Set<Integer> leftSet = links.computeIfAbsent(left, __ -> new TreeSet<>());
            for (String rightString : matcher.group("right").split(",")) {
                int right = Integer.parseInt(rightString);
                leftSet.add(right);
                links.computeIfAbsent(right, __ -> new TreeSet<>()).add(left);
            }
        }
        return links;
    }

    private static int[][] computeGrid(Map<Integer, Set<Integer>> links) {
        Map<Integer, Set<Integer>> numbersByLinkCount = links.entrySet().stream().collect(Collectors.groupingBy(entry -> entry.getValue().size(), Collectors.mapping(Map.Entry::getKey, Collectors.toSet())));
        Set<Integer> twoLinkNumbers = numbersByLinkCount.remove(2);
        Set<Integer> threeLinkNumbers = numbersByLinkCount.remove(3);
        Set<Integer> fourLinkNumbers = numbersByLinkCount.remove(4);
        if (!numbersByLinkCount.isEmpty()) {
            throw new IllegalStateException("One or more numbers have an unexpected amount of links.");
        }
        if (twoLinkNumbers.size() != 4) {
            throw new IllegalStateException("Unexpected corner count.");
        }
        int threeLinkCount = threeLinkNumbers.size();
        if (threeLinkCount % 4 != 0) {
            throw new IllegalStateException("Unexpected side count.");
        }
        int gridSize = (threeLinkCount / 4) + 2;
        if (fourLinkNumbers.size() != ((gridSize * gridSize) - ((gridSize - 2) * 4) - 4)) {
            throw new IllegalStateException("Unexpected middle count.");
        }

        int[][] grid = new int[gridSize][gridSize];

        // Pick a random corner
        Iterator<Integer> iterator = twoLinkNumbers.iterator();
        grid[0][0] = iterator.next();
        iterator.remove();

        for (int coord=1; coord<gridSize-1; coord++) {
            grid[0][coord] = findByNeighbours(links, threeLinkNumbers, grid[0][coord - 1]);
            grid[coord][0] = findByNeighbours(links, threeLinkNumbers, grid[coord - 1][0]);
        }
        grid[0][gridSize - 1] = findByNeighbours(links, twoLinkNumbers, grid[0][gridSize - 2]);
        grid[gridSize - 1][0] = findByNeighbours(links, twoLinkNumbers, grid[gridSize - 2][0]);

        Set<Integer> remainingNeighbours = new HashSet<>();
        remainingNeighbours.addAll(twoLinkNumbers);
        remainingNeighbours.addAll(threeLinkNumbers);
        remainingNeighbours.addAll(fourLinkNumbers);

        for (int y=1; y<gridSize; y++) {
            for (int x=1; x<gridSize; x++) {
                grid[y][x] = findByNeighbours(links, remainingNeighbours, grid[y - 1][x], grid[y][x - 1]);
            }
        }

        return grid;
    }

    private static Coordinate find(int[][] grid, int number) {
        for (int y=0; y<grid; y++) {

        }
    }

    private static int findByNeighbours(Map<Integer, Set<Integer>> links, Set<Integer> possibleNumbers, int... neighbours) {
        Iterator<Integer> possibleNumberIterator = possibleNumbers.iterator();
        while (possibleNumberIterator.hasNext()) {
            int possibleNumber = possibleNumberIterator.next();
            boolean match = true;
            Set<Integer> linkNumbers = links.get(possibleNumber);
            for (int neighbour : neighbours) {
                if (!linkNumbers.contains(neighbour)) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return possibleNumber;
            }
        }
        throw new IllegalStateException("Could not find neighbour");
    }

    /*
public class GridOrientationSolver {

    public static void solve(int[][] grid) {
        int n = grid.length; // 41
        int max = n - 1;     // 40

        // 1. Find initial (row, col) of 1, 2, and 3
        int[] p1 = findValue(grid, 1);
        int[] p2 = findValue(grid, 2);
        int[] p3 = findValue(grid, 3);

        String[] names = {
            "0° (Original)",
            "90° Clockwise",
            "180° Clockwise",
            "270° Clockwise",
            "Flip Horizontal",
            "90° Clockwise + Flip Horizontal (Transpose)",
            "180° Clockwise + Flip Horizontal (Flip Vertical)",
            "270° Clockwise + Flip Horizontal"
        };

        // 2. Test all 8 transformations on the 3 points
        for (int state = 0; state < 8; state++) {
            int[] t1 = transformPoint(p1[0], p1[1], max, state);
            int[] t2 = transformPoint(p2[0], p2[1], max, state);
            int[] t3 = transformPoint(p3[0], p3[1], max, state);

            // Convert (row, col) to (x, y) where x = col, y = row
            int x1 = t1[1], y1 = t1[0];
            int x2 = t2[1], y2 = t2[0];
            int x3 = t3[1], y3 = t3[0];

            // Cell 1 is at (x + 18, y)
            int x = x1 - 18;
            int y = y1;

            // Verify Cell 2 is at (x, y + 29) and Cell 3 is at (x + 27, y + 5)
            if (x2 == x && y2 == y + 29 &&
                x3 == x + 27 && y3 == y + 5) {
                System.out.println("Transformation: " + names[state]);
                System.out.println("x = " + x + ", y = " + y);
                return;
            }
        }
        System.out.println("No matching transformation found.");
    }

    // Maps (r, c) into one of the 8 D4 orientations
    private static int[] transformPoint(int r, int c, int max, int state) {
        switch (state) {
            case 0: return new int[]{r, c};               // 0°
            case 1: return new int[]{c, max - r};         // 90° CW
            case 2: return new int[]{max - r, max - c};   // 180° CW
            case 3: return new int[]{max - c, r};         // 270° CW
            case 4: return new int[]{r, max - c};         // Flip H
            case 5: return new int[]{c, r};               // 90° CW + Flip H
            case 6: return new int[]{max - r, c};         // 180° CW + Flip H (Flip V)
            case 7: return new int[]{max - c, max - r};   // 270° CW + Flip H
            default: throw new IllegalArgumentException();
        }
    }

    private static int[] findValue(int[][] grid, int target) {
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] == target) {
                    return new int[]{r, c};
                }
            }
        }
        throw new IllegalArgumentException("Value not found: " + target);
    }
}

     */

    /*
public class SquareGridTransform {

    // Flip horizontally in-place (mirror left-to-right)
    public static void flipHorizontal(int[][] grid) {
        int n = grid.length;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n / 2; c++) {
                int temp = grid[r][c];
                grid[r][c] = grid[r][n - 1 - c];
                grid[r][n - 1 - c] = temp;
            }
        }
    }

    // Flip vertically in-place (mirror top-to-bottom)
    public static void flipVertical(int[][] grid) {
        int n = grid.length;
        for (int r = 0; r < n / 2; r++) {
            int[] tempRow = grid[r];
            grid[r] = grid[n - 1 - r];
            grid[n - 1 - r] = tempRow;
        }
    }

    // Rotate clockwise in-place by any multiple of 90 degrees (e.g., 90, 180, 270, -90)
    public static void rotate90Steps(int[][] grid, int degreesClockwise) {
        int turns = ((degreesClockwise / 90) % 4 + 4) % 4;

        if (turns == 1) {
            transpose(grid);
            flipHorizontal(grid);
        } else if (turns == 2) {
            flipVertical(grid);
            flipHorizontal(grid);
        } else if (turns == 3) {
            transpose(grid);
            flipVertical(grid);
        }
    }

    // Swap elements across the main diagonal
    private static void transpose(int[][] grid) {
        int n = grid.length;
        for (int r = 0; r < n; r++) {
            for (int c = r + 1; c < n; c++) {
                int temp = grid[r][c];
                grid[r][c] = grid[c][r];
                grid[c][r] = temp;
            }
        }
    }

    public static void main(String[] args) {
        int[][] grid = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };

        rotate90Steps(grid, 90);  // Mutates grid in-place to 90° clockwise
        flipHorizontal(grid);     // Mutates grid in-place
    }
}
     */
}
