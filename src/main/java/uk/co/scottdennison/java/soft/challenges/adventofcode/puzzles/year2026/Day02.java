package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

public class Day02 implements IPuzzle {
    private static char[] WAYPOINT_PATTERN = "roygbv".toCharArray();
    private static final boolean DEBUG = false;

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        int wayPointPatternLength = WAYPOINT_PATTERN.length;
        if (wayPointPatternLength > Byte.MAX_VALUE) {
            throw new IllegalStateException("Too long waypoint pattern");
        }
        byte wayPointPatternLengthByte = (byte)wayPointPatternLength;
        Map<Character, Byte> characterToValueMap = new HashMap<>(wayPointPatternLength);
        for (byte index=0; index<wayPointPatternLengthByte; index++) {
            characterToValueMap.put(WAYPOINT_PATTERN[index], (byte)index);
        }
        char[] inputCharactersTrimmed = new String(inputCharacters).trim().toCharArray();
        int inputCharactersCount = inputCharactersTrimmed.length;
        byte[] inputValues = new byte[inputCharactersCount];
        for (int inputIndex=0; inputIndex<inputCharactersCount; inputIndex++) {
            Byte inputValue = characterToValueMap.get(inputCharactersTrimmed[inputIndex]);
            if (inputValue == null) {
                throw new IllegalStateException("Unrecognized character");
            }
            inputValues[inputIndex] = inputValue;
        }
        return new BasicPuzzleResults<>(
            solvePartA(inputValues, wayPointPatternLengthByte),
            solvePartB(inputValues, wayPointPatternLengthByte, printWriter)
        );
    }

    private static int solvePartA(byte[] inputValues, byte valuePossibilityCount) {
        byte lastValue = 0;
        int distance = 0;
        for (byte inputValue : inputValues) {
            if (inputValue > lastValue) {
                distance += (inputValue - lastValue);
            }
            else {
                distance += ((inputValue + valuePossibilityCount) - lastValue);
            }
            lastValue = inputValue;
        }
        return distance;
    }

    private static int solvePartB(byte[] inputValues, byte valuePossibilityCount, PrintWriter printWriter) {
        int[] remainingCounts = new int[valuePossibilityCount];
        byte[] possibleDistance = new byte[valuePossibilityCount];
        for (byte inputValue : inputValues) {
            remainingCounts[inputValue]++;
        }
        for (byte valuePossibility=0; valuePossibility<valuePossibilityCount; valuePossibility++) {
            possibleDistance[valuePossibility] = valuePossibilityCount;
        }
        int inputValueCount = inputValues.length;
        byte lastValue = 0;
        int distance = 0;
        for (int inputIndex=0; inputIndex<inputValueCount; inputIndex++) {
            byte thisDistance = possibleDistance[lastValue];
            while (true) {
                if (thisDistance < 1) {
                    throw new IllegalStateException("Could not re-arrange");
                }
                byte newValue = (byte)(lastValue + thisDistance);
                if (newValue >= valuePossibilityCount) {
                    newValue -= valuePossibilityCount;
                }
                if (remainingCounts[newValue]-- <= 0) {
                    remainingCounts[newValue]++;
                    possibleDistance[lastValue] = thisDistance -= 1;
                } else {
                    distance += thisDistance;
                    lastValue = newValue;
                    if (DEBUG) {
                        printWriter.print(WAYPOINT_PATTERN[newValue]);
                    }
                    break;
                }
            }
        }
        if (DEBUG) {
            printWriter.println();
        }
        return distance;
    }

}
