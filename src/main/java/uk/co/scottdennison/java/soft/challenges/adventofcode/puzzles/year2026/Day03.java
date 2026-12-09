package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.text.input.LineReader;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;

public class Day03 implements IPuzzle {
    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        boolean[][] grid = LineReader.booleanGrid(inputCharacters,'#', '.', LineReader.BooleanGridShape.SQUARE);
        int size = grid.length;
        int partASquares = 0;
        int partBSquares = 0;
        for (int startY=0; startY<size; startY++) {
            for (int startX=0; startX<size; startX++) {
                if (!grid[startY][startX]) {
                    continue;
                }
                int maxHeight = Math.min(size - startY, startX + 1);
                for (int height=0; height<maxHeight; height++) {
                    int minWidth = Math.max(1, height - startX);
                    int maxWidth = Math.min(size - startX, size - startY - height);
                    for (int width=minWidth; width<maxWidth; width++) {
                        if (
                            !grid[startY + height][startX + width]
                            ||
                            !grid[startY + width][startX - height]
                            ||
                            !grid[startY + height + width][startX + width - height]
                        ) {
                            continue;
                        }
                        if (height == 0) {
                            partASquares++;
                        }
                        partBSquares++;
                    }
                }
            }
        }
        return new BasicPuzzleResults<>(
            partASquares,
            partBSquares
        );
    }
}
