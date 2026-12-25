package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.math.Fraction;
import uk.co.scottdennison.java.libs.math.GaussJordanElimination;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day07 implements IPuzzle {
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

    private static class MatrixBuilder {
        private static class Row {
            private final Map<String,Integer> coefficients;
            private final int yValue;
            private final int xValue;

            private Row(Map<String, Integer> coefficients, int yValue, int xValue) {
                this.coefficients = coefficients;
                this.yValue = yValue;
                this.xValue = xValue;
            }
        }

        public static class SolvedMatrix {
            private final Map<String, Coordinate> values;

            private SolvedMatrix(Map<String, Coordinate> values) {
                this.values = values;
            }

            public Coordinate getValue(String variable) {
                if (values.containsKey(variable)) {
                    Coordinate value = values.get(variable);
                    if (value == null) {
                        throw new IllegalStateException("Unable to get a constant solution for variable " + variable);
                    }
                    return value;
                }
                else {
                    throw new IllegalStateException("No such variable: " + variable);
                }
            }

            public boolean isCoefficentKnown(String variable) {
                return values.containsKey(variable);
            }
        }

        private List<Row> rows = new ArrayList<>();

        public MatrixBuilder() {}

        public void addRow(Map<String,Integer> coefficients, int yValue, int xValue) {
            this.rows.add(new Row(new HashMap<>(coefficients), yValue, xValue));
        }

        public SolvedMatrix solve() {
            Set<String> uniqueCoefficientNames = rows.stream().flatMap(row -> row.coefficients.keySet().stream()).collect(Collectors.toCollection(LinkedHashSet::new));
            int uniqueCoefficientNameCount = uniqueCoefficientNames.size();
            String[] indexToCoefficientNameArray = new String[uniqueCoefficientNameCount];
            Map<String, Integer> coefficientNameToIndexMap = new HashMap<>();
            int coefficientIndex = 0;
            for (String uniqueCoefficientName : uniqueCoefficientNames) {
                indexToCoefficientNameArray[coefficientIndex] = uniqueCoefficientName;
                coefficientNameToIndexMap.put(uniqueCoefficientName, coefficientIndex);
                coefficientIndex++;
            }

            int height = rows.size();
            int coefficientCount = coefficientNameToIndexMap.size();

            Fraction[][] augmentedMatrix = new Fraction[height][coefficientCount + 2];
            for (int rowIndex=0; rowIndex<height; rowIndex++) {
                Row row = rows.get(rowIndex);
                Fraction[] augmentedMatrixRow = augmentedMatrix[rowIndex];
                for (Map.Entry<String, Integer> coefficient : row.coefficients.entrySet()) {
                    augmentedMatrixRow[coefficientNameToIndexMap.get(coefficient.getKey())] = Fraction.fromInteger(coefficient.getValue());
                }
                for (int columnIndex=0; columnIndex<coefficientCount; columnIndex++) {
                    if (augmentedMatrixRow[columnIndex] == null) {
                        augmentedMatrixRow[columnIndex] = Fraction.ZERO;
                    }
                }
                augmentedMatrixRow[coefficientCount] = Fraction.fromInteger(row.yValue);
                augmentedMatrixRow[coefficientCount+1] = Fraction.fromInteger(row.xValue);
            }

            GaussJordanElimination.run(height, coefficientCount, 2, augmentedMatrix);

            Map<String, Coordinate> values = new HashMap<>();
            int lastPivotColumn = -1;
            for (int rowIndex=0; rowIndex<height; rowIndex++) {
                Fraction[] augmentedMatrixRow = augmentedMatrix[rowIndex];
                int pivotColumn = -1;
                for (int columnIndex=lastPivotColumn+1; columnIndex<coefficientCount; columnIndex++) {
                    Fraction fraction = augmentedMatrixRow[columnIndex];
                    if (fraction.isOne()) {
                        pivotColumn = columnIndex;
                        break;
                    } else if (!fraction.isZero()) {
                        throw new IllegalStateException("Zero entries before pivot column");
                    }
                }
                if (pivotColumn == -1) {
                    for (int remainingRowIndex=rowIndex; remainingRowIndex<height; remainingRowIndex++) {
                        Fraction[] augmentedMatrixRemainingRow = augmentedMatrix[remainingRowIndex];
                        for (int columnIndex=0; columnIndex<coefficientCount; columnIndex++) {
                            if (!augmentedMatrixRemainingRow[columnIndex].isZero()) {
                                throw new IllegalStateException("Expected zero row.");
                            }
                        }
                    }
                    break;
                }
                else {
                    lastPivotColumn = pivotColumn;
                    boolean determined = true;
                    for (int columnIndex=pivotColumn+1; columnIndex<coefficientCount; columnIndex++) {
                        if (!augmentedMatrixRow[columnIndex].isZero()) {
                            determined = false;
                        }
                    }
                    if (determined) {
                        Fraction yFraction = augmentedMatrixRow[coefficientCount].normalise();
                        Fraction xFraction = augmentedMatrixRow[coefficientCount+1].normalise();
                        if (yFraction.getDenominator() == 1 && xFraction.getDenominator() == 1) {
                            values.put(indexToCoefficientNameArray[pivotColumn], new Coordinate(yFraction.getNumerator(), xFraction.getNumerator()));
                        }
                    }
                }
            }
            for (String coefficientName : coefficientNameToIndexMap.keySet()) {
                values.putIfAbsent(coefficientName, null);
            }

            return new SolvedMatrix(values);
        }

    }

    private static final CoordinateCalculationParser[] PARSERS = {
        new CoordinateCalculationParser(Pattern.compile("^(?<name>[A-Z]+) is at (?<x>[0-9]+),(?<y>[0-9]+)$")) {
            @Override
            protected void parse(MatrixBuilder matrixBuilder, Matcher matcher) {
                matrixBuilder.addRow(
                    Collections.singletonMap(matcher.group("name"), 1),
                    Integer.parseInt(matcher.group("y")),
                    Integer.parseInt(matcher.group("x"))
                );
            }
        },
        new CoordinateCalculationParser(Pattern.compile("^(?<name1>[A-Z]+) is (?<xOffset>[\\-+][0-9]+),(?<yOffset>[\\-+][0-9]+) from (?<name2>[A-Z]+)$")) {
            @Override
            protected void parse(MatrixBuilder matrixBuilder, Matcher matcher) {
                Map<String, Integer> coefficients = new HashMap<>();
                coefficients.put(matcher.group("name1"), 1);
                coefficients.put(matcher.group("name2"), -1);
                matrixBuilder.addRow(
                    coefficients,
                    Integer.parseInt(matcher.group("yOffset")),
                    Integer.parseInt(matcher.group("xOffset"))
                );
            }
        },
        new CoordinateCalculationParser(Pattern.compile("^(?<name>[A-Z]+) is between (?<otherName1>[A-Z]+) and (?<otherName2>[A-Z]+)$")) {
            @Override
            protected void parse(MatrixBuilder matrixBuilder, Matcher matcher) {
                Map<String, Integer> coefficients = new HashMap<>();
                coefficients.put(matcher.group("name"), 2);
                coefficients.put(matcher.group("otherName1"), -1);
                coefficients.put(matcher.group("otherName2"), -1);
                matrixBuilder.addRow(
                    coefficients,
                    0,
                    0
                );
            }
        }
    };

    private static abstract class CoordinateCalculationParser {
        private final Pattern pattern;

        public CoordinateCalculationParser(Pattern pattern) {
            this.pattern = pattern;
        }

        protected abstract void parse(MatrixBuilder matrixBuilder, Matcher matcher);

        public boolean parse(MatrixBuilder matrixBuilder, String input) {
            Matcher matcher = pattern.matcher(input);
            if (matcher.matches()) {
                parse(matrixBuilder, matcher);
                return true;
            }
            return false;
        }
    }

    private static String format(MatrixBuilder.SolvedMatrix solvedMatrix, String variable, boolean allowMissing) {
        if (allowMissing && !solvedMatrix.isCoefficentKnown(variable)) {
            return null;
        }
        Coordinate coordinate = solvedMatrix.getValue(variable);
        return String.format("%d,%d", coordinate.getX(), coordinate.getY());
    }

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        MatrixBuilder matrixBuilder = new MatrixBuilder();
        for (String inputLine : LineReader.strings(inputCharacters)) {
            for (CoordinateCalculationParser parser : PARSERS) {
                if (parser.parse(matrixBuilder, inputLine)) {
                    break;
                }
            }
        }
        MatrixBuilder.SolvedMatrix solvedMatrix = matrixBuilder.solve();
        return new BasicPuzzleResults<>(
            format(solvedMatrix, "SHOVEL", false),
            format(solvedMatrix, "X", partBPotentiallyUnsolvable)
        );
    }
}
