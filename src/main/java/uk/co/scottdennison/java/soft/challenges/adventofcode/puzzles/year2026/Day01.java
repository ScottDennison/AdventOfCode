package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.text.input.LineReader;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

public class Day01 implements IPuzzle {
    private static final int ITEM_COUNT = 3;

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        long[] input = LineReader.stringsStream(inputCharacters).mapToLong(Long::parseLong).toArray();
        return new BasicPuzzleResults<>(
            solve(input, true),
            solve(input, false)
        );
    }

    private static long solve(long[] input, boolean mostFrequent) {
        LongStream longStream;
        int length = input.length;
        if (length < ITEM_COUNT) {
            throw new IllegalStateException("Not enough items");
        }
        if (input.length < ITEM_COUNT) {
            longStream = Arrays.stream(input);
        }
        else {
            Comparator<Map.Entry<Long, Long>> comparator = Map.Entry.comparingByValue();
            if (mostFrequent) {
                comparator = comparator.reversed();
            }
            List<Map.Entry<Long, Long>> candidates =
                Arrays.stream(input)
                    .boxed()
                    .collect(
                        Collectors.groupingBy(
                            Function.identity(),
                            Collectors.counting()
                        )
                    )
                    .entrySet()
                    .stream()
                    .sorted(comparator)
                    .limit(ITEM_COUNT + 1)
                    .collect(Collectors.toList());
            if (candidates.get(ITEM_COUNT - 1).getValue() == candidates.get(ITEM_COUNT).getValue()) {
                throw new IllegalStateException("No clear answer");
            }
            longStream =
                candidates
                    .stream()
                    .limit(ITEM_COUNT)
                    .mapToLong(Map.Entry::getKey);

        }
        return longStream.reduce(1L, Math::multiplyExact);
    }
}
