package uk.co.scottdennison.java.soft.challenges.adventofcode.puzzles.year2026;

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
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day07 implements IPuzzle {
    private static final CoordinateCalculationParser[] PARSERS = {
        new CoordinateCalculationParser(Pattern.compile("^(?<name>[A-Z]+) is at (?<x>[0-9]+),(?<y>[0-9]+)$")) {
            @Override
            protected List<CoordinateCalculaton> parse(Matcher matcher) {
                Coordinate coordinate = new Coordinate(
                    Integer.parseInt(matcher.group("y")),
                    Integer.parseInt(matcher.group("x"))
                );
                return Collections.singletonList(
                    new CoordinateCalculaton(matcher.group("name")) {
                        @Override
                        Optional<Coordinate> calculate(CoordinateCalculationManager coordinateCalculationManager) {
                            return Optional.of(coordinate);
                        }
                    }
                );
            }
        },
        new CoordinateCalculationParser(Pattern.compile("^(?<name1>[A-Z]+) is (?<xOffset>[\\-+][0-9]+),(?<yOffset>[\\-+][0-9]+) from (?<name2>[A-Z]+)$")) {
            private CoordinateCalculaton build(String name, String otherName, int yOffset, int xOffset) {
                return new CoordinateCalculaton(name) {
                    @Override
                    Optional<Coordinate> calculate(CoordinateCalculationManager coordinateCalculationManager) {
                        Optional<Coordinate> optionalOtherCoordinate = coordinateCalculationManager.calculate(otherName);
                        if (!optionalOtherCoordinate.isPresent()) {
                            return Optional.empty();
                        }
                        Coordinate otherCoordinate = optionalOtherCoordinate.get();
                        return Optional.of(
                            new Coordinate(
                                otherCoordinate.getY() + yOffset,
                                otherCoordinate.getX() + xOffset
                            )
                        );
                    }
                };
            }

            @Override
            protected List<CoordinateCalculaton> parse(Matcher matcher) {
                int yOffset = Integer.parseInt(matcher.group("yOffset"));
                int xOffset = Integer.parseInt(matcher.group("xOffset"));
                String name1 = matcher.group("name1");
                String name2 = matcher.group("name2");
                return Arrays.asList(
                    build(name1, name2,  yOffset,  xOffset),
                    build(name2, name1, -yOffset, -xOffset )
                );
            }
        },
        new CoordinateCalculationParser(Pattern.compile("^(?<name>[A-Z]+) is between (?<otherName1>[A-Z]+) and (?<otherName2>[A-Z]+)$")) {
            @Override
            protected List<CoordinateCalculaton> parse(Matcher matcher) {
                String otherName1 = matcher.group("otherName1");
                String otherName2 = matcher.group("otherName2");
                return Collections.singletonList(
                    new CoordinateCalculaton(matcher.group("name")) {
                        @Override
                        Optional<Coordinate> calculate(CoordinateCalculationManager coordinateCalculationManager) {
                            Optional<Coordinate> optionalOtherCoordinate1 = coordinateCalculationManager.calculate(otherName1);
                            if (!optionalOtherCoordinate1.isPresent()) {
                                return Optional.empty();
                            }
                            Optional<Coordinate> optionalOtherCoordinate2 = coordinateCalculationManager.calculate(otherName2);
                            if (!optionalOtherCoordinate2.isPresent()) {
                                return Optional.empty();
                            }
                            Coordinate otherCoordinate1 = optionalOtherCoordinate1.get();
                            Coordinate otherCoordinate2 = optionalOtherCoordinate2.get();
                            int otherCoordinate1Y = otherCoordinate1.getY();
                            int otherCoordinate1X = otherCoordinate1.getX();
                            int yDifference = otherCoordinate2.getY() - otherCoordinate1Y;
                            int xDifference = otherCoordinate2.getX() - otherCoordinate1X;
                            if ((yDifference & 1) != 0 || (xDifference & 1) != 0) {
                                throw new IllegalStateException("No excact half way point.");
                            }
                            return Optional.of(
                                new Coordinate(
                                    otherCoordinate1Y + (yDifference >> 1),
                                    otherCoordinate1X + (xDifference >> 1)
                                )
                            );
                        }
                    }
                );
            }
        }
    };

    private static abstract class CoordinateCalculationParser {
        private final Pattern pattern;

        public CoordinateCalculationParser(Pattern pattern) {
            this.pattern = pattern;
        }

        protected abstract List<CoordinateCalculaton> parse(Matcher matcher);

        public Optional<List<CoordinateCalculaton>> parse(String input) {
            Matcher matcher = pattern.matcher(input);
            if (matcher.matches()) {
                return Optional.of(parse(matcher));
            }
            return Optional.empty();
        }
    }

    private static final class CoordinateCalculationManager {
        private class Holder {
            private final Collection<CoordinateCalculaton> coordinateCalculations;
            private Optional<Coordinate> result = null;

            public Holder(Collection<CoordinateCalculaton> coordinateCalculations) {
                this.coordinateCalculations = coordinateCalculations;
            }

            public Optional<Coordinate> calculate() {
                if (result == null) {
                    if (!CoordinateCalculationManager.this.inFlight.add(this)) {
                        return Optional.empty();
                    }
                    try {
                        Coordinate chosen = null;
                        for (CoordinateCalculaton coordinateCalculaton : coordinateCalculations) {
                            Optional<Coordinate> potentialResult = coordinateCalculaton.calculate(CoordinateCalculationManager.this);
                            if (potentialResult.isPresent()) {
                                Coordinate candidate = potentialResult.get();
                                if (chosen == null) {
                                    chosen = candidate;
                                } else if (chosen.getX() != candidate.getX() || chosen.getY() != candidate.getY()) {
                                    System.err.printf("Conflict on %s: %d,%d vs %d,%d%n",
                                        coordinateCalculaton.name, chosen.getX(), chosen.getY(), candidate.getX(), candidate.getY());
                                }
                            }
                        }
                        if (chosen != null) {
                            result = Optional.of(chosen);
                            return result;
                        }
                        return Optional.empty();
                    }
                    finally {
                        CoordinateCalculationManager.this.inFlight.remove(this);
                    }
                }
                return result;
            }
        }

        private final Map<String, Holder> calculations;
        private final Set<Holder> inFlight = Collections.newSetFromMap(new IdentityHashMap<>());

        private CoordinateCalculationManager(Collection<CoordinateCalculaton> coordinateCalculations) {
            this.calculations =
                coordinateCalculations
                    .stream()
                    .collect(
                        Collectors.groupingBy(
                            CoordinateCalculaton::getName,
                            Collectors.collectingAndThen(
                                Collectors.toList(),
                                Holder::new
                            )
                        )
                    );
        }

        public Optional<Coordinate> calculate(String name) {
            Holder holder = this.calculations.get(name);
            if (holder == null) {
                return Optional.empty();
            }
            return holder.calculate();
        }
    }

    private static abstract class CoordinateCalculaton {
        private final String name;

        private CoordinateCalculaton(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        abstract Optional<Coordinate> calculate(CoordinateCalculationManager coordinateCalculationManager);
    }

    private static final class Coordinate {
        private final int y;
        private final int x;

        public Coordinate(int y, int x) {
            this.y = y;
            this.x = x;
        }

        public int getY() {
            return this.y;
        }

        public int getX() {
            return this.x;
        }
    }

    private static final String solveAndFormat(CoordinateCalculationManager manager, String key, boolean potentiallyUnsolvable) {
        Optional<Coordinate> optionalCoordinate = manager.calculate(key);
        if (!optionalCoordinate.isPresent()) {
            if (potentiallyUnsolvable) {
                return null;
            }
            else {
                throw new IllegalStateException("Could not solve for required key:" + key);
            }
        }
        Coordinate coordinate = optionalCoordinate.get();
        return String.format("%2$d,%1$d", coordinate.getY(), coordinate.getX());
    }

    @Override
    public IPuzzleResults runPuzzle(char[] inputCharacters, IPuzzleConfigProvider configProvider, boolean partBPotentiallyUnsolvable, PrintWriter printWriter) {
        Collection<CoordinateCalculaton> allCoordinateCalculations = new ArrayList<>();
        for (String inputLine : LineReader.strings(inputCharacters)) {
            for (CoordinateCalculationParser parser : PARSERS) {
                Optional<List<CoordinateCalculaton>> potentialCoordinateCalculatons = parser.parse(inputLine);
                if (potentialCoordinateCalculatons.isPresent()) {
                    allCoordinateCalculations.addAll(potentialCoordinateCalculatons.get());
                }
            }
        }
        CoordinateCalculationManager manager = new CoordinateCalculationManager(allCoordinateCalculations);
        return new BasicPuzzleResults<>(
            solveAndFormat(manager, "SHOVEL", false),
            solveAndFormat(manager, "X", partBPotentiallyUnsolvable)
        );
    }
}
