package uk.co.scottdennison.java.libs.math;

public class GaussJordanElimination {
    private GaussJordanElimination() {}

    /**
     * Perform gauss jordan elimination in-place.
     * @param rowCount row count
     * @param coefficientColumnCount number of coefficient columns, which can contain pivots
     * @param constantColumnCount number of constant columns.
     * @param augmentedMatrix augmented matrix.
     */
    public static void run(int rowCount, int coefficientColumnCount, int constantColumnCount, Fraction[][] augmentedMatrix) {
        int totalColumnCount = coefficientColumnCount + constantColumnCount;
        int[] pivotColumns = new int[rowCount];
        for (int pivotRow=0, pivotColumn=0; pivotRow<rowCount && pivotColumn<coefficientColumnCount; pivotColumn++) {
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
                    Fraction entry = augmentedMatrix[otherRow][pivotColumn];
                    if (entry.isZero()) {
                        continue;
                    }
                    Fraction f = entry.divide(augmentedMatrix[pivotRow][pivotColumn]).normalise();
                    augmentedMatrix[otherRow][pivotColumn] = Fraction.ZERO;
                    for (int otherColumn=pivotColumn+1; otherColumn<totalColumnCount; otherColumn++) {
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
                for (int column1=row1PivotColumn; column1<totalColumnCount; column1++) {
                    augmentedMatrix[pivotRow][column1] = augmentedMatrix[pivotRow][column1].divide(divisor).normalise();
                }
                for (int otherRow=pivotRow+1; otherRow<rowCount; otherRow++) {
                    int otherRowPivotColumn = pivotColumns[otherRow];
                    Fraction f = augmentedMatrix[pivotRow][otherRowPivotColumn];
                    if (f.isZero()) {
                        continue;
                    }
                    for (int otherColumn=otherRowPivotColumn; otherColumn<totalColumnCount; otherColumn++) {
                        augmentedMatrix[pivotRow][otherColumn] = augmentedMatrix[pivotRow][otherColumn].subtract(augmentedMatrix[otherRow][otherColumn].multiply(f)).normalise();
                    }
                }
            }
        }
    }
}
