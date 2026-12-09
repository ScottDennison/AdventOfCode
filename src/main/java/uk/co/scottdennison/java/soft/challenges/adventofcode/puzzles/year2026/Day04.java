package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.text.input.LineReader;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.Arrays;

public class Day04 implements IPuzzle {
    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        return new BasicPuzzleResults<>(
            LineReader.charArraysStream(inputCharacters).mapToInt(Day04::solveForLine).sum(),
            solveForLine(stripNewlines(inputCharacters))
        );
    }

    private static char[] stripNewlines(char[] inputCharacters) {
        int inputLength = inputCharacters.length;
        int trimmedLength = 0;
        char[] trimmedCharacters = new char[inputLength];
        for (int inputIndex=0; inputIndex<inputLength; inputIndex++) {
            char inputChar = inputCharacters[inputIndex];
            if (!Character.isWhitespace(inputChar)) {
                trimmedCharacters[trimmedLength++] = inputChar;
            }
        }
        return Arrays.copyOf(trimmedCharacters, trimmedLength);
    }

    private static int solveForLine(char[] inputLine) {
        int lineLength = inputLine.length;
        if (lineLength <= 1) {
            return lineLength;
        }
        char[] possibilityArray = new char[lineLength];
        for (int possibleLength=1;;) {
            System.arraycopy(inputLine, 0, possibilityArray, 0, possibleLength);
            for (int inputIndex=possibleLength, possiblityIndex=0;;) {
                char possibleChar = possibilityArray[possiblityIndex];
                char actualChar = inputLine[inputIndex];
                if (actualChar != '?' && possibleChar != actualChar) {
                    if (possibleChar == '?') {
                        possibilityArray[possiblityIndex] = actualChar;
                    }
                    else {
                        break;
                    }
                }
                if (++inputIndex >= lineLength) {
                    return possibleLength;
                }
                if (++possiblityIndex >= possibleLength) {
                    possiblityIndex = 0;
                }
            }
            if (++possibleLength >= lineLength) {
                return lineLength;
            }
        }
    }
}
