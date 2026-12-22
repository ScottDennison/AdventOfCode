package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2025;

import uk.co.scottdennison.java.libs.math.Fraction;
import uk.co.scottdennison.java.libs.text.input.LineReader;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.OptionalInt;

public class Day10 implements IPuzzle {
    private static class Matrix<T> {
        private final int rowCount;
        private final int columnCount;
        private final T[][] matrix;

        private Matrix(int rowCount, int columnCount, T[][] matrix) {
            this.rowCount = rowCount;
            this.columnCount = columnCount;
            this.matrix = Matrix.copyArray(rowCount, columnCount, matrix);
        }

        public int getRowCount() {
            return this.rowCount;
        }

        public int getColumnCount() {
            return this.columnCount;
        }

        public T[][] getMatrix() {
            return Matrix.copyArray(this.rowCount, this.columnCount, this.matrix);
        }

        @SuppressWarnings("unchecked")
        private static <T> T[][] copyArray(int rowCount, int columnCount, T[][] matrix) {
            T[][] matrixCopy = (T[][])new Object[rowCount][columnCount];
            for (int row=0; row<rowCount; row++) {
                System.arraycopy(matrix[row], 0, matrixCopy[row], 0, columnCount);
            }
            return matrixCopy;
        }
    }

    private static OptionalInt optionalIntMin(OptionalInt left, OptionalInt right) {
        if (left.isPresent()) {
            if (right.isPresent() && right.getAsInt() < left.getAsInt()) {
                return right;
            }
            return left;
        }
        return right;
    }

    private static OptionalInt recursePartA(int buttonIndex, int buttonCount, int[] buttonLightBitfields, int currentLightStateBitfield, int desiredLightStateBitfield, int pressedButtonCount) {
        if (buttonIndex == buttonCount) {
            if (currentLightStateBitfield == desiredLightStateBitfield) {
                return OptionalInt.of(pressedButtonCount);
            }
            else {
                return OptionalInt.empty();
            }
        }
        else {
            int nextButtonIndex = buttonIndex + 1;
            return optionalIntMin(
                recursePartA(nextButtonIndex, buttonCount, buttonLightBitfields, currentLightStateBitfield, desiredLightStateBitfield, pressedButtonCount),
                recursePartA(nextButtonIndex, buttonCount, buttonLightBitfields, currentLightStateBitfield ^ buttonLightBitfields[buttonIndex], desiredLightStateBitfield, pressedButtonCount + 1)
            );
        }
    }

    private static int solvePartAMachine(boolean[] desiredLightState, int[][] buttons) {
        int lightCount = desiredLightState.length;
        int buttonCount = buttons.length;
        int desiredLightStateBitfield = 0;
        for (int lightIndex=0; lightIndex<lightCount; lightIndex++) {
            if (desiredLightState[lightIndex]) {
                desiredLightStateBitfield |= (1 << lightIndex);
            }
        }
        int[] buttonLightBitfields = new int[buttonCount];
        for (int buttonIndex=0; buttonIndex<buttonCount; buttonIndex++) {
            int[] button = buttons[buttonIndex];
            int buttonLightCount = button.length;
            int buttonLightBitfield = 0;
            for (int buttonLightIndex=0; buttonLightIndex<buttonLightCount; buttonLightIndex++) {
                buttonLightBitfield |= (1 << button[buttonLightIndex]);
            }
            buttonLightBitfields[buttonIndex] = buttonLightBitfield;
        }
        OptionalInt result = recursePartA(0, buttonCount, buttonLightBitfields, 0, desiredLightStateBitfield, 0);
        if (!result.isPresent()) {
            throw new IllegalStateException("Could not solve machine");
        }
        return result.getAsInt();
    }

    private static void performGaussJordanElimination(int rowCount, int columnCount, Fraction[][] augmentedMatrix) {
        int[] pivotColumns = new int[rowCount];
        for (int pivotRow=0, pivotColumn=0; pivotRow<rowCount && pivotColumn<columnCount; pivotColumn++) {
            int swapRow = pivotRow;
            Fraction swapRowValue = augmentedMatrix[pivotRow][pivotColumn].abs();
            for (int potentialSwapRow=pivotRow+1; potentialSwapRow<rowCount; potentialSwapRow++) {
                Fraction potentialSawRowValue = augmentedMatrix[potentialSwapRow][pivotColumn].abs();
                if (potentialSawRowValue.compareTo(swapRowValue) > 0) {
                    swapRowValue = potentialSawRowValue;
                    swapRow = potentialSwapRow;
                }
            }
            if (!augmentedMatrix[swapRow][pivotColumn].isZero()) {
                if (swapRow != pivotRow) {
                    Fraction[] pivotRowCopy = augmentedMatrix[swapRow];
                    augmentedMatrix[swapRow] = augmentedMatrix[pivotRow];
                    augmentedMatrix[pivotRow] = pivotRowCopy;
                }
                pivotColumns[pivotRow] = pivotColumn;
                for (int otherRow=pivotRow+1; otherRow<rowCount; otherRow++) {
                    Fraction f = augmentedMatrix[otherRow][pivotColumn].divide(augmentedMatrix[pivotRow][pivotColumn]).normalise();
                    augmentedMatrix[otherRow][pivotColumn] = Fraction.ZERO;
                    for (int otherColumn=pivotColumn+1; otherColumn<columnCount; otherColumn++) {
                        augmentedMatrix[otherRow][otherColumn] = augmentedMatrix[otherRow][otherColumn].subtract(augmentedMatrix[pivotRow][otherColumn].multiply(f)).normalise();
                    }
                }
                pivotRow++;
            }
        }
        for (int pivotRow=rowCount-1; pivotRow>=0; pivotRow--) {
            int row1PivotColumn = pivotColumns[pivotRow];
            Fraction divisor = augmentedMatrix[pivotRow][row1PivotColumn];
            if (!divisor.isZero()) {
                for (int column1=row1PivotColumn; column1<columnCount; column1++) {
                    augmentedMatrix[pivotRow][column1] = augmentedMatrix[pivotRow][column1].divide(divisor).normalise();
                }
                for (int otherRow=pivotRow+1; otherRow<rowCount; otherRow++) {
                    int otherRowPivotColumn = pivotColumns[otherRow];
                    Fraction f = augmentedMatrix[pivotRow][otherRowPivotColumn];
                    for (int otherColumn=otherRowPivotColumn; otherColumn<columnCount; otherColumn++) {
                        augmentedMatrix[pivotRow][otherColumn] = augmentedMatrix[pivotRow][otherColumn].subtract(augmentedMatrix[otherRow][otherColumn].multiply(f)).normalise();
                    }
                }
            }
        }
    }

    private static int countNonZeroRows(int rowCount, int columnCount, Fraction[][] augmentedMatrix) {
        for (int row=0; row<rowCount; row++) {
            boolean rowEmpty = true;
            for (int column=0; column<columnCount; column++) {
                if (!augmentedMatrix[row][column].isZero()) {
                    rowEmpty = false;
                    break;
                }
            }
            if (rowEmpty) {
                return row;
            }
        }
        return rowCount;
    }

    private static int[] identifyFreeVariables(int rowCount, int columnCount, Fraction[][] augmentedMatrix) {
        int unaugmentedMatrixColumnCount = columnCount - 1;

        int[] freeVariables = new int[unaugmentedMatrixColumnCount];
        int freeVariableCount = 0;
        for (int column=0; column<unaugmentedMatrixColumnCount; column++) {
            boolean isFreeColumn = false;
            for (int row=0; row<rowCount; row++) {
                if (augmentedMatrix[row][column].compareTo(row == (column - freeVariableCount) ? Fraction.ONE : Fraction.ZERO) != 0) {
                    isFreeColumn = true;
                    break;
                }
            }
            if (isFreeColumn) {
                freeVariables[freeVariableCount++] = column;
            }
        }

        return Arrays.copyOf(freeVariables, freeVariableCount);
    }

    private static int[] sortFreeVariablesByUsage(int[] freeVariables, int rowCount, int columnCount, Fraction[][] augmentedMatrix) {
        int freeVariablesCount = freeVariables.length;
        for (int )
    }

    private static int solvePartBMachine(int[][] buttons, int[] desiredJoltages, PrintWriter printWriter) {
        int lightCount = desiredJoltages.length;
        int buttonCount = buttons.length;
        int rowCount = lightCount;
        int columnCount = buttonCount + 1;
        int[] buttonPressLimits = new int[buttonCount];
        Fraction[][] augmentedMatrix = new Fraction[rowCount][columnCount];
        for (int lightIndex=0; lightIndex<lightCount; lightIndex++) {
            for (int buttonIndex=0; buttonIndex<buttonCount; buttonIndex++) {
                augmentedMatrix[lightIndex][buttonIndex] = Fraction.ZERO;
            }
            augmentedMatrix[lightIndex][buttonCount] = Fraction.fromInteger(desiredJoltages[lightIndex]);
        }
        for (int buttonIndex=0; buttonIndex<buttonCount; buttonIndex++) {
            int[] button = buttons[buttonIndex];
            int buttonLightCount = button.length;
            int buttonPressLimit = Integer.MAX_VALUE;
            for (int buttonLightIndex=0; buttonLightIndex<buttonLightCount; buttonLightIndex++) {
                int lightIndex = button[buttonLightIndex];
                buttonPressLimit = Math.max(buttonPressLimit, desiredJoltages[lightIndex]);
                augmentedMatrix[lightIndex][buttonIndex] = Fraction.ONE;
            }
        }

        performGaussJordanElimination(rowCount, columnCount, augmentedMatrix);
        int nonZeroRowCount = countNonZeroRows(rowCount, columnCount, augmentedMatrix);
        int[] freeVariableIndicies = sortFreeVariablesByUsage(identifyFreeVariables(nonZeroRowCount, columnCount, augmentedMatrix), nonZeroRowCount, columnCount, augmentedMatrix);

        printWriter.println(Arrays.deepToString(augmentedMatrix));
        printWriter.println(Arrays.toString(Arrays.copyOf(freeVariables, freeVariableCount)));
        printWriter.println();

/*
work out max presses per button - just min joltage from any that that button is involed in
---
still recurse even if no free variables, there will just be a special case for that and a special case (see below) for being one dimension off
 */

/*
d = 0
	a = 6
	b = -1 NOPE
	c = 5
	d = 0

d = 1
	a = 5
	b = 0
	c = 5
	d = 1

d = 2
	a = 4
	b = 1
	c = 5
	d = 2

sum total for val = 0
sum total for val = max
this tells us if we want to start high or low
do one step in that direction, work out how many more steps are needed based on negative valeus and modulo
 */

        return -1;
    }

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        int partAAllMachineButtonPresses = 0;
        int partBAllMachineButtonPresses = 0;
        for (String inputLine : LineReader.strings(inputCharacters)) {
            String[] inputParts = inputLine.split(" ");
            char[] initialStatePartChars = inputParts[0].toCharArray();
            int lightCount = initialStatePartChars.length - 2;
            boolean[] desiredLightState = new boolean[lightCount];;
            for (int lightIndex=0; lightIndex<lightCount; lightIndex++) {
                boolean desiredLightStateAtCurrentIndex;
                switch (initialStatePartChars[lightIndex + 1]) {
                    case '#':
                        desiredLightStateAtCurrentIndex = true;
                        break;
                    case '.':
                        desiredLightStateAtCurrentIndex = false;
                        break;
                    default:
                        throw new IllegalStateException("Unexpected character");
                }
                desiredLightState[lightIndex] = desiredLightStateAtCurrentIndex;
            }
            int buttonCount = inputParts.length - 2;
            int[][] buttons = new int[buttonCount][];
            for (int buttonIndex=0; buttonIndex<buttonCount; buttonIndex++) {
                String buttonInputPartString = inputParts[buttonIndex + 1];
                String[] buttonInputSubPartStrings = buttonInputPartString.substring(1, buttonInputPartString.length() - 1).split(",");
                int buttonLightCount = buttonInputSubPartStrings.length;
                int[] button = new int[buttonLightCount];
                for (int buttonLightIndex=0; buttonLightIndex<buttonLightCount; buttonLightIndex++) {
                    button[buttonLightIndex] = Integer.parseInt(buttonInputSubPartStrings[buttonLightIndex]);
                }
                buttons[buttonIndex] = button;
            }
            String desiredJoltagesPartString = inputParts[buttonCount + 1];
            String[] desiredJoltagesSubPartStrings = desiredJoltagesPartString.substring(1, desiredJoltagesPartString.length() - 1).split(",");
            if (desiredJoltagesSubPartStrings.length != lightCount) {
                throw new IllegalStateException("Joltage count does not equal light count.");
            }
            int[] desiredJoltages = new int[lightCount];
            for (int lightIndex=0; lightIndex<lightCount; lightIndex++) {
                desiredJoltages[lightIndex] = Integer.parseInt(desiredJoltagesSubPartStrings[lightIndex]);
            }
            partAAllMachineButtonPresses = Math.addExact(partAAllMachineButtonPresses, solvePartAMachine(desiredLightState, buttons));
            partBAllMachineButtonPresses = Math.addExact(partBAllMachineButtonPresses, solvePartBMachine(buttons, desiredJoltages, printWriter));
        }
        return new BasicPuzzleResults<>(
            partAAllMachineButtonPresses,
            partBAllMachineButtonPresses
        );
    }
}
