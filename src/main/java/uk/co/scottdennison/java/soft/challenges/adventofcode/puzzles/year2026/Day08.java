package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day08 implements IPuzzle {
    private static final Pattern PATTERN_INPUT = Pattern.compile("\\ASeed: (?<seed>[a-z]+)(?<newline>(?:\\r\\n)|\\r|\\n)Password start: (?<passwordStart>[0-9]+)\\k<newline>Password length: (?<passwordLength>[0-9]+)(?:\\k<newline>)?\\z");

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        Matcher matcher = PATTERN_INPUT.matcher(new String(inputCharacters));
        if (!matcher.matches()) {
            throw new IllegalStateException("Could not parse input");
        }
        char[] seed = matcher.group("seed").toCharArray();
        long passwordStart = Long.parseLong(matcher.group("passwordStart"));
        int passwordLength = Integer.parseInt(matcher.group("passwordLength"));
        return new BasicPuzzleResults<>(
            solve(seed, passwordStart, passwordLength),
            solve(seed, passwordStart + 100000000000000L, passwordLength)
        );
    }

    private static String solve(char[] seed, long passwordStart, int passwordLength) {
        long seedLength = seed.length;
        char[] password = new char[passwordLength];
        for (int passwordIndex=0; passwordIndex<passwordLength; passwordIndex++) {
            long extendedSeedIndex = passwordStart + passwordIndex - 1;
            while (true) {
                if (extendedSeedIndex < seedLength) {
                    password[passwordIndex] = seed[(int)extendedSeedIndex];
                    break;
                }
                long trianglePatternIndex = extendedSeedIndex - seedLength;
                long nthTrianglePattern = (long)Math.floor(((Math.sqrt((8*trianglePatternIndex)+1))-1)/2);
                // Each triangle pattern starts at 2k and counts down. We can work out how much we need to subtract by working forwards again to get the <triangePattern>th triangle number and see how far away we are it, then simply subtract that away. Some math simplification and we get:
                extendedSeedIndex = ((nthTrianglePattern * (nthTrianglePattern + 5)) / 2) - trianglePatternIndex;
            }
        }
        return new String(password);
    }
}
