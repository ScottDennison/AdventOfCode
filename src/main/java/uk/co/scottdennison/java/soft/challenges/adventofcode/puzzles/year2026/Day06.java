package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.text.input.LineReader;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day06 implements IPuzzle {
    private static final Pattern LINE_PATTERN = Pattern.compile("^(?<left>[0-9]+)-(?<right>[0-9]+(?:,[0-9]+)*)$");
    private static final Pattern DESIRED_LIGHT_ID_COORDINATE_PATTERN = Pattern.compile("^The light with ID (?<id>[0-9]+) goes at coordinates (?<x>[0-9]+),(?<y>[0-9]+)\\.$");

    private static interface Transformation {
        Coordinate transform(Coordinate coordinate, int gridSize);
    }

    private static final class Coordinate {
        private final int y;
        private final int x;

        public Coordinate(int y, int x) {
            this.y = y;
            this.x = x;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        @Override
        public String toString() {
            return "Coordinate{" +
                "y=" + this.y + ", " +
                "x=" + this.x + "}";
        }
    }

    private static final class DesiredLightDetails {
        private final Coordinate coordinate;
        private final int desiredLightID;

        public DesiredLightDetails(Coordinate coordinate, int desiredLightID) {
            this.coordinate = coordinate;
            this.desiredLightID = desiredLightID;
        }

        public Coordinate getCoordinate() {
            return this.coordinate;
        }

        public int getDesiredLightID() {
            return this.desiredLightID;
        }

        @Override
        public String toString() {
            return "DesiredLightIDCordinate{" +
                "coordinate=" + this.coordinate + ", " +
                "desiredLightID=" + this.desiredLightID + "}";
        }
    }

    private static final class LightNode {
        private final int id;
        private Coordinate coordinate;
        private Set<LightNode> neighbours;
        private final Set<LightNode> neighboursView;

        public LightNode(int id) {
            this.id = id;
            this.coordinate = null;
            this.neighbours = new HashSet<>();
            this.neighboursView = Collections.unmodifiableSet(this.neighbours);
        }

        public int getID() {
            return this.id;
        }

        public void addNeighbour(LightNode neighbour) {
            this.neighbours.add(neighbour);
        }

        public Iterator<LightNode> iterateNeighbours() {
            return this.neighboursView.iterator();
        }

        public int countNeighbours() {
            return this.neighbours.size();
        }

        public boolean containsNeighbour(LightNode neighbour) {
            return this.neighbours.contains(neighbour);
        }

        public boolean hasCoordinate() {
            return this.coordinate != null;
        }

        public Coordinate getCoordinate() {
            return this.coordinate;
        }

        public void setCoordinate(Coordinate coordinate) {
            this.coordinate = coordinate;
        }

        @Override
        public String toString() {
            return "LightNode{" +
                "id=" + this.id + ", " +
                "coordinate=" + this.coordinate + ", " +
                "neighbours=" + Arrays.toString(this.neighbours.stream().mapToInt(LightNode::getID).toArray()) + "}";
        }
    }

    private static List<Transformation> TRANSFORMATIONS = Arrays.asList(
        (coordinate, gridSize) -> new Coordinate(coordinate.getY(), coordinate.getX()),                                     // 0°
        (coordinate, gridSize) -> new Coordinate(coordinate.getX(), gridSize - 1 - coordinate.getY()),                   // 90° CW
        (coordinate, gridSize) -> new Coordinate(gridSize - 1 - coordinate.getY(), gridSize - 1 - coordinate.getX()), // 180° CW
        (coordinate, gridSize) -> new Coordinate(gridSize - 1 - coordinate.getX(), coordinate.getY()),                   // 270° CW
        (coordinate, gridSize) -> new Coordinate(coordinate.getY(), gridSize - 1 - coordinate.getX()),                   // Flip H
        (coordinate, gridSize) -> new Coordinate(coordinate.getX(), coordinate.getY()),                                     // 90° CW + Flip H
        (coordinate, gridSize) -> new Coordinate(gridSize - 1 - coordinate.getY(), coordinate.getX()),                   // 180° CW + Flip H (aka Flip V)
        (coordinate, gridSize) -> new Coordinate(gridSize - coordinate.getX(), gridSize - coordinate.getY())          // 270° CW + Flip H
    );

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        Map<Integer, LightNode> lightNodesByID = parseLinks(inputCharacters);
        Collection<DesiredLightDetails> partBDesiredLightDetailsCollection = parseDesiredLightIDCoordinates(configProvider.getPuzzleConfigChars("desired_light_id_coordinates"));
        int partBTargetLightID = Integer.parseInt(new String(configProvider.getPuzzleConfigChars("target_light_id")).trim());
        int gridSize = computeGridSize(lightNodesByID);
        return new BasicPuzzleResults<>(
            computeGridCenter(computeGridPlacement(lightNodesByID, gridSize), gridSize).getID(),
            buildCoordinateResultString(solveTransformationRequirements(lightNodesByID, gridSize, partBDesiredLightDetailsCollection, partBTargetLightID))
        );
    }

    private static Map<Integer, LightNode> parseLinks(char[] inputCharacters) {
        Map<Integer, Set<Integer>> links = new TreeMap<>();
        for (Matcher inputLineMatcher : LineReader.regexes(inputCharacters, LINE_PATTERN)) {
            int leftLightID = Integer.parseInt(inputLineMatcher.group("left"));
            Set<Integer> leftLightNodeSet = links.computeIfAbsent(leftLightID, __ -> new TreeSet<>());
            for (String rightLightIDString : inputLineMatcher.group("right").split(",")) {
                int rightLightID = Integer.parseInt(rightLightIDString);
                leftLightNodeSet.add(rightLightID);
                links.computeIfAbsent(rightLightID, __ -> new TreeSet<>()).add(leftLightID);
            }
        }
        Map<Integer, LightNode> lightNodesByID = new HashMap<>();
        for (Integer lightID : links.keySet()) {
            lightNodesByID.put(lightID, new LightNode(lightID));
        }
        for (Map.Entry<Integer, Set<Integer>> entry : links.entrySet()) {
            LightNode lightNode = lightNodesByID.get(entry.getKey());
            for (Integer neighbourLightID : entry.getValue()) {
                lightNode.addNeighbour(lightNodesByID.get(neighbourLightID));
            }
        }
        return lightNodesByID;
    }

    private static Collection<DesiredLightDetails> parseDesiredLightIDCoordinates(char[] configCharacters) {
        List<DesiredLightDetails> desiredLightIDCoordinates = new ArrayList<>();
        for (Matcher desiredValueCoordinateMatcher : LineReader.regexes(configCharacters, DESIRED_LIGHT_ID_COORDINATE_PATTERN)) {
            desiredLightIDCoordinates.add(
                new DesiredLightDetails(
                    new Coordinate(
                        Integer.parseInt(desiredValueCoordinateMatcher.group("y")),
                        Integer.parseInt(desiredValueCoordinateMatcher.group("x"))
                    ),
                    Integer.parseInt(desiredValueCoordinateMatcher.group("id"))
                )
            );
        }
        return desiredLightIDCoordinates;
    }

    private static int computeGridSize(Map<Integer, LightNode> lightNodesByID) {
        int nodeCount = lightNodesByID.size();
        int gridSize = (int)Math.sqrt(nodeCount);
        if ((gridSize * gridSize) != nodeCount) {
            throw new IllegalStateException("Node count does not result in a square grid.");
        }
        return gridSize;
    }

    private static LightNode computeGridCenter(LightNode[][] grid, int gridSize) {
        if (gridSize % 2 != 1) {
            throw new IllegalStateException("Grid size must be odd for there to be a center node.");
        }
        int centerCoord = gridSize / 2;
        return grid[centerCoord][centerCoord];
    }

    private static LightNode[][] computeGridPlacement(Map<Integer, LightNode> lightNodesByID, int gridSize) {
        LightNode[][] grid = new LightNode[gridSize][gridSize];

        Iterator<LightNode> nodeIterator = lightNodesByID.values().iterator();
        while (nodeIterator.hasNext()) {
            LightNode lightNode = nodeIterator.next();
            if (lightNode.countNeighbours() == 2) {
                setCoordinate(grid, lightNode, 0, 0);
                break;
            }
        }

        for (int coord=1; coord<gridSize-1; coord++) {
            findViableUnassignedLightNode(grid, 0, coord, grid[0][coord - 1], null, 3);
            findViableUnassignedLightNode(grid, coord, 0, grid[coord - 1][0], null, 3);
        }
        findViableUnassignedLightNode(grid, 0, gridSize - 1, grid[0][gridSize - 2], null, 2);
        findViableUnassignedLightNode(grid, gridSize - 1, 0, grid[gridSize - 2][0], null, 2);

        for (int y=1; y<gridSize; y++) {
            for (int x=1; x<gridSize; x++) {
                findViableUnassignedLightNode(grid, y, x, grid[y - 1][x], grid[y][x - 1], null);
            }
        }

        return grid;
    }

    private static void setCoordinate(LightNode[][] grid, LightNode lightNode, int y, int x) {
        lightNode.setCoordinate(new Coordinate(y, x));
        grid[y][x] = lightNode;
    }

    private static void findViableUnassignedLightNode(LightNode[][] grid, int y, int x, LightNode requiredNeighbour1, LightNode requiredNeighbour2, Integer requiredNeighbourCount) {
        Iterator<LightNode> neighbour1NeighbourIterator = requiredNeighbour1.iterateNeighbours();
        while (neighbour1NeighbourIterator.hasNext()) {
            LightNode neighbour1Neighbour = neighbour1NeighbourIterator.next();
            if (neighbour1Neighbour.hasCoordinate()) {
                continue;
            }
            if (requiredNeighbourCount != null && neighbour1Neighbour.countNeighbours() != requiredNeighbourCount) {
                continue;
            }
            if (requiredNeighbour2 != null && !neighbour1Neighbour.containsNeighbour(requiredNeighbour2)) {
                continue;
            }
            setCoordinate(grid, neighbour1Neighbour, y, x);
            return;
        }
        throw new IllegalStateException("Could not find suitable light node.");
    }

    private static Coordinate solveTransformationRequirements(Map<Integer, LightNode> lightNodesByID, int gridSize, Collection<DesiredLightDetails> desiredLightDetailsCollection, int targetLightID) {
        Deque<DesiredLightDetails> desiredLightDetailsLinkedList = new LinkedList<>(desiredLightDetailsCollection);
        DesiredLightDetails firstDesiredLightDetails = desiredLightDetailsLinkedList.removeFirst();
        Coordinate firstDesiredLightDesiredCoordinate = firstDesiredLightDetails.getCoordinate();
        transformationLoop: for (Transformation transformation : TRANSFORMATIONS) {
            Function<DesiredLightDetails,Coordinate> transformationForDesiredLightDetails = desiredLightDetails -> transformation.transform(lightNodesByID.get(desiredLightDetails.getDesiredLightID()).getCoordinate(), gridSize);
            Coordinate firstDesiredRelativeLightTransformedGridCoordinate = transformationForDesiredLightDetails.apply(firstDesiredLightDetails);
            int desiredCoordinateSpaceOffsetY = firstDesiredLightDesiredCoordinate.getY() - firstDesiredRelativeLightTransformedGridCoordinate.getY();
            int desiredCoordinateSpaceOffsetX = firstDesiredLightDesiredCoordinate.getX() - firstDesiredRelativeLightTransformedGridCoordinate.getX();
            for (DesiredLightDetails desiredLightDetails : desiredLightDetailsLinkedList) {
                Coordinate desiredLightTransformedGridCoordinate = transformationForDesiredLightDetails.apply(desiredLightDetails);
                Coordinate desiredLightDesiredCoordinate = desiredLightDetails.getCoordinate();
                if (((desiredLightDesiredCoordinate.getY() - desiredCoordinateSpaceOffsetY) != desiredLightTransformedGridCoordinate.getY()) || ((desiredLightDesiredCoordinate.getX() - desiredCoordinateSpaceOffsetX) != desiredLightTransformedGridCoordinate.getX())) {
                    continue transformationLoop;
                }
            }
            Coordinate targetLightTransformedGridCoordinate = transformation.transform(lightNodesByID.get(targetLightID).getCoordinate(), gridSize);
            return new Coordinate(targetLightTransformedGridCoordinate.getY() + desiredCoordinateSpaceOffsetY, targetLightTransformedGridCoordinate.getX() + desiredCoordinateSpaceOffsetX);
        }
        throw new IllegalStateException("No valid transformation.");
    }

    private static String buildCoordinateResultString(Coordinate coordinate) {
        return String.format("%2$d,%1$d", coordinate.getY(), coordinate.getX());
    }
}
