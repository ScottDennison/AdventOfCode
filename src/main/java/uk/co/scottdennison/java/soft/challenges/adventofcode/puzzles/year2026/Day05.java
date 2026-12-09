package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

import uk.co.scottdennison.java.libs.datastructure.Pair;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.BasicPuzzleResults;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzle;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleConfigProvider;
import uk.co.scottdennison.java.soft.challenges.adventofcode.framework.IPuzzleResults;

import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day05 implements IPuzzle {
    private static final int INITIAL_DISPLAY_VALUE = 0;
    private static final int PART_A_NUM_BUTTONS = 3;
    private static final int PART_B_DISPLAY_MAX_VALUE = 9999;

    private static List<Pair<Pattern, Function<Matcher,IntUnaryOperator>>> BUTTON_PARSERS = Arrays.asList(
        new Pair<>(
            Pattern.compile("\\[(?<digit>[0-9])\\]"),
            matcher -> {
                final int digit = Integer.parseInt(matcher.group("digit"));
                return value -> Math.addExact(Math.multiplyExact(value, 10), digit);
            }
        ),
        new Pair<>(
            Pattern.compile("\\[\\*(?<digit>[0-9])\\]"),
            matcher -> {
                final int digit = Integer.parseInt(matcher.group("digit"));
                return value -> Math.multiplyExact(value, digit);
            }
        ),
        new Pair<>(
            Pattern.compile("\\[/(?<digit>[0-9])\\]"),
            matcher -> {
                final int digit = Integer.parseInt(matcher.group("digit"));
                return value -> value / digit;
            }
        ),
        new Pair<>(
            Pattern.compile("\\[(?<digit1>[0-9])->(?<digit2>[0-9])\\]"),
            matcher -> {
                final char digit1Char = matcher.group("digit1").charAt(0);
                final char digit2Char = matcher.group("digit2").charAt(0);
                return value -> Integer.parseInt(Integer.toString(value).replace(digit1Char, digit2Char));
            }
        ),
        new Pair<>(
            Pattern.compile("\\[oct\\]"),
            matcher -> {
                return value -> Integer.parseInt(Integer.toOctalString(value));
            }
        ),
        new Pair<>(
            Pattern.compile("\\[bksp\\]"),
            matcher -> {
                return value -> value / 10;
            }
        )
    );

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        IntUnaryOperator[] buttons = parseButtons(inputCharacters);
        return new BasicPuzzleResults<>(
            solvePartA(buttons),
            solvePartB(buttons)
        );
    }

    private static IntUnaryOperator[] parseButtons(char[] inputCharacters) {
        String[] buttonStrings = new String(inputCharacters).trim().split(" ");
        int buttonCount = buttonStrings.length;
        IntUnaryOperator[] buttons = new IntUnaryOperator[buttonCount];
        for (int buttonIndex=0; buttonIndex<buttonCount; buttonIndex++) {
            String buttonString = buttonStrings[buttonIndex];
            IntUnaryOperator button = null;
            for (Pair<Pattern, Function<Matcher,IntUnaryOperator>> buttonParser : BUTTON_PARSERS) {
                Matcher matcher = buttonParser.getLeft().matcher(buttonString);
                if (matcher.matches()) {
                    if (button != null) {
                        throw new IllegalStateException("Multiple parsers matched button string.");
                    }
                    button = buttonParser.getRight().apply(matcher);
                }
            }
            if (button == null) {
                throw new IllegalStateException("Could not parse button string.");
            }
            buttons[buttonIndex] = button;
        }
        return buttons;
    }

    private static void recursePartA(IntUnaryOperator[] buttons, int buttonPressNumber, int value, Set<Integer> possibleNumbers) {
        possibleNumbers.add(value);
        if (buttonPressNumber <= PART_A_NUM_BUTTONS) {
            final int nextButtonPressNumber = buttonPressNumber + 1;
            for (IntUnaryOperator button : buttons) {
                recursePartA(buttons, nextButtonPressNumber, button.applyAsInt(value), possibleNumbers);
            }
        }
    }

    private static int solvePartA(IntUnaryOperator[] buttons) {
        Set<Integer> possibleNumbers = new HashSet<>();
        recursePartA(buttons, 1, INITIAL_DISPLAY_VALUE, possibleNumbers);
        return possibleNumbers.stream().mapToInt(Integer::intValue).reduce(0, Math::addExact);
    }

    private static long solvePartB(IntUnaryOperator[] buttons) {
        Set<Integer> processedValues = new HashSet<>();
        Deque<Integer> unprocessedValues = new ArrayDeque<>();
        unprocessedValues.add(INITIAL_DISPLAY_VALUE);
        Integer valueToProcess;
        while ((valueToProcess = unprocessedValues.pollFirst()) != null) {
            if (processedValues.add(valueToProcess)) {
                for (IntUnaryOperator button : buttons) {
                    Integer newValue = button.applyAsInt(valueToProcess);
                    if (newValue <= PART_B_DISPLAY_MAX_VALUE && !processedValues.contains(newValue)) {
                        unprocessedValues.addLast(newValue);
                    }
                }
            }
        }
        return processedValues.stream().mapToLong(Integer::longValue).reduce(0L, Math::addExact);
    }
}
