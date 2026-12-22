package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2025;

import uk.co.scottdennison.java.libs.text.input.LineReader;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;

public class Day09 implements IPuzzle {
    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        String[] inputLines = LineReader.stringsArray(inputCharacters, true);
        int entries = inputLines.length;
        long[] x = new long[entries];
        long[] y = new long[entries];
        for (int index=0; index<entries; index++) {
            String inputLine = inputLines[index];
            int commaIndex = inputLine.indexOf(',');
            x[index] = Integer.parseInt(inputLine.substring(0, commaIndex));
            y[index] = Integer.parseInt(inputLine.substring(commaIndex + 1));
        }
        long largestArea = -1;
        for (int index1=0; index1<entries; index1++) {
            long index1x = x[index1];
            long index1y = y[index1];
            for (int index2=index1+1; index2<entries; index2++) {
                long area = (Math.abs(x[index2] - index1x) + 1) * (Math.abs(y[index2] - index1y) + 1);
                if (area > largestArea) {
                    largestArea = area;
                }
            }
        }
        return new BasicPuzzleResults<>(
            largestArea,
            null
        );
    }
}
