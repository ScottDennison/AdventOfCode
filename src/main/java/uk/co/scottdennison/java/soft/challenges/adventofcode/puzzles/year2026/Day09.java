package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.datastructure.MutableInt;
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
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day09 implements IPuzzle {
    private static final boolean DISPLAY_DEBUG = false;

    private static enum Edge {
        NORTH (-1, 0),
        EAST (0, 1),
        SOUTH (1, 0),
        WEST (0, -1);

        private final int yDelta;
        private final int xDelta;
        private Edge opposite;

        static {
            NORTH.opposite = SOUTH;
            EAST.opposite = WEST;
            SOUTH.opposite = NORTH;
            WEST.opposite = EAST;
        }

        public static final Edge[] ALL_EDGES;
        static {
            Edge[] allEdges = Edge.values();
            ALL_EDGES = Arrays.copyOf(allEdges, allEdges.length);
        }

        Edge(int yDelta, int xDelta) {
            this.yDelta = yDelta;
            this.xDelta = xDelta;
        }

        public int getYDelta() {
            return yDelta;
        }

        public int getXDelta() {
            return xDelta;
        }

        public Edge getOpposite() {
            return opposite;
        }
    }

    private static enum SwapStatus {
        NEEDS_SWAPPING,
        CANNOT_SWAP_TO,
        FINAL
    }

    private static enum CellContents {
        DAMAGED_TRACE ('.', '•', 0, SwapStatus.NEEDS_SWAPPING, Edge.NORTH, Edge.EAST, Edge.SOUTH, Edge.WEST),
        OBSTRUCTION ('#', '█', 0, SwapStatus.CANNOT_SWAP_TO),
        VERTICAL_TRACE ('|', '│', 2, SwapStatus.FINAL, Edge.NORTH, Edge.SOUTH),
        HORIZONTAL_TRACE ('-', '─', 3, SwapStatus.FINAL, Edge.EAST, Edge.WEST),
        SE_CORNER_TRACE ('F', '┌', 5, SwapStatus.FINAL, Edge.SOUTH, Edge.EAST),
        SW_CORNER_TRACE ('7', '┐', 7, SwapStatus.FINAL, Edge.SOUTH, Edge.WEST),
        NE_CORNER_TRACE ('L', '└', 11, SwapStatus.FINAL, Edge.NORTH, Edge.EAST),
        NW_CORNER_TRACE ('J', '┘', 13, SwapStatus.FINAL, Edge.NORTH, Edge.WEST);

        private final char inputCharRepresentation;
        private final char displayCharRepresentation;
        private final int cost;
        private final SwapStatus swapStatus;
        private final Set<Edge> edges;

        private static Map<Character, CellContents> INPUT_CHARACTER_TO_CELL_MAP = Arrays.stream(CellContents.values()).collect(Collectors.toMap(cellContents -> cellContents.inputCharRepresentation, Function.identity()));

        public static final List<CellContents> FINAL_ENTRIES = Collections.unmodifiableList(Arrays.stream(CellContents.values()).filter(cell -> cell.getSwapStatus() == SwapStatus.FINAL).collect(Collectors.toList()));

        CellContents(char inputCharRepresentation, char displayCharRepresentation, int cost, SwapStatus swapStatus, Edge... edges) {
            this.inputCharRepresentation = inputCharRepresentation;
            this.displayCharRepresentation = displayCharRepresentation;
            this.cost = cost;
            this.swapStatus = swapStatus;
            this.edges = edges.length == 0 ? EnumSet.noneOf(Edge.class) : EnumSet.copyOf(Arrays.asList(edges));
        }

        public static Optional<CellContents> lookupByInputCharacter(char character) {
            return Optional.ofNullable(INPUT_CHARACTER_TO_CELL_MAP.get(character));
        }

        public char getDisplayCharRepresentation() {
            return displayCharRepresentation;
        }

        public int getCost() {
            return cost;
        }

        public SwapStatus getSwapStatus() {
            return swapStatus;
        }

        public boolean hasEdge(Edge edge) {
            return edges.contains(edge);
        }

        public boolean hasAllOfEdges(Set<Edge> requiredEdges) {
            return edges.containsAll(requiredEdges);
        }

        public boolean hasNoneOfEdges(Set<Edge> forbiddenEdges) {
            return Collections.disjoint(edges, forbiddenEdges);
        }
    }

    private static class Line {
        private final int id;
        private final Collection<Cell> cells;

        public Line(int id, Collection<Cell> initialCells) {
            this.id = id;
            this.cells = new ArrayList<>(initialCells);
        }

        public int getID() {
            return id;
        }

        public void addCell(Cell cell) {
            this.cells.add(cell);
        }

        public Collection<Cell> getCellsView() {
            return Collections.unmodifiableCollection(cells);
        }

        public int getCellCount() {
            return cells.size();
        }
    }

    private static class Cell {
        private CellContents cellContents;
        private Line line;

        public Cell(CellContents cellContents) {
            this.cellContents = cellContents;
        }

        public CellContents getCellContents() {
            return cellContents;
        }

        public void setCellContents(CellContents cellContents) {
            this.cellContents = cellContents;
        }

        public Line getLine() {
            return line;
        }

        public void setLine(Line line) {
            this.line = line;
        }
    }

    private static void checkForLineMergeAfterModification(MutableInt nextLineID, Set<Line> lines, Cell[][] cellGrid, int y, int x) {
        int gridHeight = cellGrid.length;
        int gridWidth = cellGrid[0].length;
        Set<Line> linesToMerge = new HashSet<>();
        Set<Cell> cellsWithoutLines = new HashSet<>();
        Cell currentCell = cellGrid[y][x];
        CellContents currentCellContents = currentCell.getCellContents();
        boolean currentCellNeedsSwapping = currentCellContents.getSwapStatus() == SwapStatus.NEEDS_SWAPPING;
        Line currentCellLine = currentCell.getLine();
        if (currentCellLine == null) {
            cellsWithoutLines.add(currentCell);
        } else {
            linesToMerge.add(currentCellLine);
        }
        for (Edge edge : Edge.ALL_EDGES) {
            if (!currentCellContents.hasEdge(edge)) {
                continue;
            }
            int neighbourY = y + edge.yDelta;
            if (neighbourY < 0 || neighbourY >= gridHeight) {
                continue;
            }
            int neighbourX = x + edge.xDelta;
            if (neighbourX < 0 || neighbourX >= gridWidth) {
                continue;
            }
            Cell neighbourCell = cellGrid[neighbourY][neighbourX];
            if (neighbourCell == null) {
                continue;
            }
            if (!neighbourCell.getCellContents().hasEdge(edge.getOpposite())) {
                continue;
            }
            if (currentCellNeedsSwapping && neighbourCell.getCellContents().getSwapStatus() == SwapStatus.NEEDS_SWAPPING) {
                continue;
            }
            Line neighbourCellLine = neighbourCell.getLine();
            if (neighbourCellLine == null) {
                cellsWithoutLines.add(neighbourCell);
            } else {
                linesToMerge.add(neighbourCellLine);
            }
        }
        switch (linesToMerge.size()) {
            case 0: {
                if (currentCellNeedsSwapping) {
                    return;
                }
                if (cellsWithoutLines.isEmpty()) {
                    return;
                }
                Line line = new Line(nextLineID.getAndIncrement(), cellsWithoutLines);
                for (Cell cell : cellsWithoutLines) {
                    cell.setLine(line);
                }
                lines.add(line);
                return;
            }
            case 1: {
                if (cellsWithoutLines.isEmpty()) {
                    return;
                }
                Line line = linesToMerge.iterator().next();
                for (Cell cell : cellsWithoutLines) {
                    line.addCell(cell);
                    cell.setLine(line);
                }
                return;
            }
            default: {
                Line lineToKeep = null;
                for (Line line : linesToMerge) {
                    if (lineToKeep == null || line.getCellCount() > lineToKeep.getCellCount()) {
                        lineToKeep = line;
                    }
                }
                for (Cell cell : cellsWithoutLines) {
                    lineToKeep.addCell(cell);
                    cell.setLine(lineToKeep);
                }
                for (Line line : linesToMerge) {
                    if (line != lineToKeep) {
                        for (Cell cell : line.getCellsView()) {
                            lineToKeep.addCell(cell);
                            cell.setLine(lineToKeep);
                        }
                        lines.remove(line);
                    }
                }
                return;
            }
        }
    }

    private static long runSolveStage(Cell[][] cellGrid, Set<Line> lines, MutableInt nextLineID, PrintWriter printWriter, boolean completeSolve) {
        int gridHeight = cellGrid.length;
        int gridWidth = cellGrid[0].length;
        boolean changed;
        Set<Edge> requiredEdges = EnumSet.noneOf(Edge.class);
        Set<Edge> forbiddenEdges = EnumSet.noneOf(Edge.class);
        do {
            changed = false;
            for (int y=0; y<gridHeight; y++) {
                for (int x=0; x<gridWidth; x++) {
                    Cell cell = cellGrid[y][x];
                    Line line = cell.getLine();
                    if (cell.getCellContents().getSwapStatus() != SwapStatus.NEEDS_SWAPPING) {
                        continue;
                    }
                    requiredEdges.clear();
                    forbiddenEdges.clear();
                    boolean multipleLines = completeSolve && lines.size() > 1;
                    for (Edge edge : Edge.ALL_EDGES) {
                        int neighbourY = y + edge.yDelta;
                        int neighbourX = x + edge.xDelta;
                        Cell neighbourCell;
                        if (neighbourY < 0 || neighbourY >= gridHeight || neighbourX < 0 || neighbourX >= gridWidth) {
                            neighbourCell = null;
                        }
                        else {
                            neighbourCell = cellGrid[neighbourY][neighbourX];
                        }
                        if (neighbourCell == null) {
                            forbiddenEdges.add(edge);
                        }
                        else {
                            CellContents neighbourCellContents = neighbourCell.getCellContents();
                            if (neighbourCellContents.getSwapStatus() == SwapStatus.NEEDS_SWAPPING) {
                                if (multipleLines && line != null && line == neighbourCell.getLine()) {
                                    forbiddenEdges.add(edge);
                                }
                            }
                            else if (neighbourCellContents.hasEdge(edge.getOpposite())) {
                                requiredEdges.add(edge);
                            }
                            else {
                                forbiddenEdges.add(edge);
                            }
                        }
                    }
                    CellContents viableCellContents = null;
                    for (CellContents cellContents : CellContents.FINAL_ENTRIES) {
                        if (cellContents.hasAllOfEdges(requiredEdges) && cellContents.hasNoneOfEdges(forbiddenEdges)) {
                            if (viableCellContents != null) {
                                viableCellContents = null;
                                break;
                            }
                            viableCellContents = cellContents;
                        }
                    }
                    if (viableCellContents != null) {
                        cell.setCellContents(viableCellContents);
                        checkForLineMergeAfterModification(nextLineID, lines, cellGrid, y, x);
                        changed = true;
                    }
                }
            }
        } while(changed);
        int lineCount = lines.size();
        if (DISPLAY_DEBUG) {
            printWriter.println("Displaying grid after solving with completeSolve=" + completeSolve + " - " + lineCount + (lineCount == 1 ? " line remains.":" lines remain."));
            displayGrid(printWriter, cellGrid);
        }
        if (completeSolve && lineCount != 1) {
            throw new IllegalStateException("Unable to completely solve grid");
        }
        long totalMicroseconds = 0;
        for (int y=0; y<gridHeight; y++) {
            Cell[] cellGridRow = cellGrid[y];
            for (int x=0; x<gridWidth; x++) {
                totalMicroseconds = Math.addExact(totalMicroseconds, Math.multiplyExact(cellGridRow[x].getCellContents().getCost(),(1 + y + (x * 1000))));
            }
        }
        return totalMicroseconds;
    }

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        char[][] inputCharacterGrid = LineReader.charArraysArray(inputCharacters, true);
        int gridHeight = inputCharacterGrid.length;
        int gridWidth = inputCharacterGrid[0].length;
        Cell[][] cellGrid = new Cell[gridHeight][gridHeight];
        Set<Line> lines = new LinkedHashSet<>();
        MutableInt nextLineID = new MutableInt(1);
        for (int y=0; y<gridHeight; y++) {
            char[] inputCharacterGridRow = inputCharacterGrid[y];
            for (int x = 0; x < gridWidth; x++) {
                char charRepresentation = inputCharacterGridRow[x];
                Optional<CellContents> optionalCellContents = CellContents.lookupByInputCharacter(charRepresentation);
                if (!optionalCellContents.isPresent()) {
                    throw new IllegalStateException("Could not match character " + charRepresentation + " at x=" + x + ",y=" + y);
                }
                CellContents cellContents = optionalCellContents.get();
                Cell cell = new Cell(cellContents);
                cellGrid[y][x] = cell;
                if (cellContents != CellContents.OBSTRUCTION) {
                    checkForLineMergeAfterModification(nextLineID, lines, cellGrid, y, x);
                }
            }
        }
        return new BasicPuzzleResults<>(
            runSolveStage(cellGrid, lines, nextLineID, printWriter, false),
            runSolveStage(cellGrid, lines, nextLineID, printWriter, true)
        );
    }

    private static void displayGrid(PrintWriter printWriter, Cell[][] cellGrid) {
        int gridHeight = cellGrid.length;
        int gridWidth = cellGrid[0].length;

        for (int y=0; y<gridHeight; y++) {
            Cell[] cellGridRow = cellGrid[y];
            for (int x=0; x<gridWidth; x++) {
                Cell cell = cellGridRow[x];
                Line line = cell.getLine();
                char displayCharRepresentation = cell.getCellContents().getDisplayCharRepresentation();

                if (line == null) {
                    printWriter.print(displayCharRepresentation);
                } else {
                    float hue = ((line.getID() * 137.50776f) % 360f) / 360f; // Golden Angle
                    int rgb = java.awt.Color.HSBtoRGB(hue, 0.75f, 0.95f);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    printWriter.format("\u001B[38;2;%d;%d;%dm%c\u001B[0m", r, g, b, displayCharRepresentation);
                }
            }
            printWriter.println();
        }
    }
}
