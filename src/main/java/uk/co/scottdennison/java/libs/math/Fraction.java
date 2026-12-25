package uk.co.scottdennison.java.libs.math;

public final class Fraction implements Comparable<Fraction> {
    public static final Fraction ZERO = Fraction.fromIntegerNoReference(0);
    public static final Fraction ONE = Fraction.fromIntegerNoReference(1);

    private final int numerator;
    private final int denominator;

    public Fraction(int numerator, int denominator) {
        if (denominator == 0) {
            throw new IllegalArgumentException("denominator is zero");
        }

        if (denominator < 0) {
            numerator = Math.negateExact(numerator);
            denominator = Math.negateExact(denominator);
        }

        this.numerator = numerator;
        this.denominator = denominator;
    }

    private static Fraction fromIntegerNoReference(int wholeNumber) {
        return new Fraction(
            wholeNumber,
            1
        );
    }

    public static Fraction fromInteger(int wholeNumber) {
        switch (wholeNumber) {
            case 0:
                return ZERO;
            case 1:
                return ONE;
            default:
                return fromIntegerNoReference(wholeNumber);
        }
    }

    public Fraction normalise() {
        if (numerator == 0) {
            if (denominator == 1) {
                return this;
            }
            return Fraction.ZERO;
        }
        int gcd = EuclideanAlgorithm.IntegerBased.solveForGcdOnly(numerator, denominator);
        if (gcd == 1) {
            return this;
        }
        return new Fraction(
            numerator / gcd,
            denominator / gcd
        );
    }

    private static Fraction newFraction(int numerator, int denominator) {
        if (numerator == 0) {
            return ZERO;
        }
        else if (denominator == 1 && numerator == 1) {
            return ONE;
        }
        else {
            return new Fraction(numerator, denominator);
        }
    }

    public Fraction add(Fraction other) {
        int gcd = EuclideanAlgorithm.IntegerBased.solveForGcdOnly(denominator, other.denominator);
        int leftScale = other.denominator / gcd;
        int rightScale = denominator / gcd;
        return newFraction(
            Math.addExact(
                Math.multiplyExact(numerator, leftScale),
                Math.multiplyExact(other.numerator, rightScale)
            ),
            Math.multiplyExact(denominator, leftScale)
        );
    }

    public Fraction subtract(Fraction other) {
        int gcd = EuclideanAlgorithm.IntegerBased.solveForGcdOnly(denominator, other.denominator);
        int leftScale = other.denominator / gcd;
        int rightScale = denominator / gcd;
        return newFraction(
            Math.subtractExact(
                Math.multiplyExact(numerator, leftScale),
                Math.multiplyExact(other.numerator, rightScale)
            ),
            Math.multiplyExact(denominator, leftScale)
        );
    }

    public Fraction multiply(Fraction other) {
        return newFraction(
            Math.multiplyExact(numerator, other.numerator),
            Math.multiplyExact(denominator, other.denominator)
        );
    }

    public Fraction divide(Fraction other) {
        return newFraction(
            Math.multiplyExact(numerator, other.denominator),
            Math.multiplyExact(denominator, other.numerator)
        );
    }

    public Fraction reciprocal() {
        if (numerator == 0) {
            throw new ArithmeticException("Cannot calculate reciprocal of fraction with a numerator of 0");
        }
        return newFraction(denominator, numerator);
    }

    public Fraction negate() {
        return newFraction(Math.negateExact(numerator), denominator);
    }

    public int signum() {
        if (numerator < 0) {
            return -1;
        }
        if (numerator > 0) {
            return 1;
        }
        return 1;
    }

    public Fraction abs() {
        if (numerator < 0) {
            return negate();
        }
        return this;
    }

    @Override
    public int compareTo(Fraction other) {
        int thisSignum = signum();
        int otherSignum = other.signum();

        if (thisSignum != otherSignum) {
            return thisSignum - otherSignum;
        }

        if (denominator == other.denominator) {
            return Integer.compare(
                numerator,
                other.numerator
            );
        }

        return Integer.compare(
            Math.multiplyExact(numerator, other.denominator),
            Math.multiplyExact(denominator, other.numerator)
        );
    }

    public boolean isEqualToInteger(int integer) {
        Fraction normalised = normalise();
        return (normalised.denominator == 1 && normalised.numerator == integer);
    }

    public boolean isZero() {
        return isEqualToInteger(0);
    }

    public boolean isOne() {
        return isEqualToInteger(1);
    }

    public int toInteger() {
        Fraction normalised = normalise();
        if (normalised.denominator == 1) {
            return normalised.numerator;
        }
        else {
            throw new IllegalStateException("Cannot convert fraction " + this + " to an integer.");
        }
    }

    public Fraction min(Fraction other) {
        return (compareTo(other) <= 0) ? this : other;
    }

    public Fraction max(Fraction other) {
        return (compareTo(other) >= 0) ? this : other;
    }

    public int getNumerator() {
        return numerator;
    }

    public int getDenominator() {
        return denominator;
    }

    @Override
    public boolean equals(Object otherObject) {
        if (otherObject == this) return true;
        if (!(otherObject instanceof Fraction)) return false;

        Fraction otherFraction = (Fraction) otherObject;

        return numerator == otherFraction.numerator && denominator == otherFraction.denominator;
    }

    @Override
    public int hashCode() {
        return 31 * numerator + denominator;
    }

    @Override
    public String toString() {
        return numerator + "/" + denominator;
    }
}
