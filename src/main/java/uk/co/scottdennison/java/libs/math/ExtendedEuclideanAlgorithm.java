package uk.co.scottdennison.java.libs.math;

public class ExtendedEuclideanAlgorithm {
    private ExtendedEuclideanAlgorithm() {}

    public static class IntegerBased {
        private IntegerBased() {
        }

        public static class Result {
            private final int gcd;
            private final int bezoutCoefficientS;
            private final int bezoutCoefficientT;

            public Result(int gcd, int bezoutCoefficientS, int bezoutCoefficientT) {
                this.gcd = gcd;
                this.bezoutCoefficientS = bezoutCoefficientS;
                this.bezoutCoefficientT = bezoutCoefficientT;
            }

            public int getGcd() {
                return this.gcd;
            }

            public int getBezoutCoefficientS() {
                return this.bezoutCoefficientS;
            }

            public int getBezoutCoefficientT() {
                return this.bezoutCoefficientT;
            }
        }

        public static int solveForLcmOnly(int a, int b) {
            return Math.multiplyExact(a, b) / solveForGcdOnly(a, b);
        }

        public static int solveForGcdOnly(int a, int b) {
            return solve(a, b).getGcd();
        }

        // Based on https://en.wikipedia.org/wiki/Extended_Euclidean_algorithm#Pseudocode
        public static Result solve(int a, int b) {
            int s = 0;
            int oldS = 1;
            int r = b;
            int oldR = a;
            while (r != 0) {
                int quotient = oldR / r;
                int temp;
                temp = oldR;
                oldR = r;
                r = temp - quotient * r;
                temp = oldS;
                oldS = s;
                s = temp - quotient * s;
            }
            int bezoutT;
            if (b != 0) {
                bezoutT = (oldR - oldS * a) / b;
            } else {
                bezoutT = 0;
            }
            return new Result(oldR, oldS, bezoutT);
        }
    }

    public static class LongBased {
        private LongBased() {
        }

        public static class Result {
            private final long gcd;
            private final long bezoutCoefficientS;
            private final long bezoutCoefficientT;

            public Result(long gcd, long bezoutCoefficientS, long bezoutCoefficientT) {
                this.gcd = gcd;
                this.bezoutCoefficientS = bezoutCoefficientS;
                this.bezoutCoefficientT = bezoutCoefficientT;
            }

            public long getGcd() {
                return this.gcd;
            }

            public long getBezoutCoefficientS() {
                return this.bezoutCoefficientS;
            }

            public long getBezoutCoefficientT() {
                return this.bezoutCoefficientT;
            }
        }

        public static long solveForLcmOnly(long a, long b) {
            return Math.multiplyExact(a, b) / solveForGcdOnly(a, b);
        }

        public static long solveForGcdOnly(long a, long b) {
            return solve(a, b).getGcd();
        }

        // Based on https://en.wikipedia.org/wiki/Extended_Euclidean_algorithm#Pseudocode
        public static Result solve(long a, long b) {
            long s = 0;
            long oldS = 1;
            long r = b;
            long oldR = a;
            while (r != 0) {
                long quotient = oldR / r;
                long temp;
                temp = oldR;
                oldR = r;
                r = temp - quotient * r;
                temp = oldS;
                oldS = s;
                s = temp - quotient * s;
            }
            long bezoutT;
            if (b != 0) {
                bezoutT = (oldR - oldS * a) / b;
            } else {
                bezoutT = 0;
            }
            return new Result(oldR, oldS, bezoutT);
        }
    }
}
