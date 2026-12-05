package be.plainchamp.fizzbuzz.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure FizzBuzz. A value divisible by both divisors prints the joined words;
 * that is exactly the multiples of {@code lcm(a, b)}.
 */
public final class FizzBuzz {

    private FizzBuzz() {
    }

    public static FizzBuzzResult generate(FizzBuzzSpec spec) {
        int gcd = IntMath.gcd(spec.a(), spec.b());
        long lcm = IntMath.lcm(spec.a(), spec.b());
        int from = spec.from();
        int to = spec.to();
        int size = (int) ((long) to - from + 1);

        List<FizzBuzzItem> items = new ArrayList<>(size);
        int wordACount = 0;
        int wordBCount = 0;
        int bothCount = 0;
        int numberCount = 0;

        // Stop on equality before incrementing so a range that ends at Integer.MAX_VALUE terminates.
        int n = from;
        while (true) {
            FizzBuzzCategory category = categoryOf(n, spec.a(), spec.b());
            items.add(new FizzBuzzItem(n, textOf(n, category, spec.wordA(), spec.wordB()), category));
            switch (category) {
                case WORD_A -> wordACount++;
                case WORD_B -> wordBCount++;
                case BOTH -> bothCount++;
                case NUMBER -> numberCount++;
            }
            if (n == to) {
                break;
            }
            n++;
        }

        return new FizzBuzzResult(
                spec,
                gcd,
                lcm,
                items,
                new FizzBuzzCounts(wordACount, wordBCount, bothCount, numberCount));
    }

    /**
     * When {@code a == b}, both remainder checks succeed together, so every hit is {@link FizzBuzzCategory#BOTH}.
     */
    private static FizzBuzzCategory categoryOf(int n, int a, int b) {
        boolean multipleOfA = n % a == 0;
        boolean multipleOfB = n % b == 0;
        if (multipleOfA && multipleOfB) {
            return FizzBuzzCategory.BOTH;
        }
        if (multipleOfA) {
            return FizzBuzzCategory.WORD_A;
        }
        if (multipleOfB) {
            return FizzBuzzCategory.WORD_B;
        }
        return FizzBuzzCategory.NUMBER;
    }

    private static String textOf(int n, FizzBuzzCategory category, String wordA, String wordB) {
        return switch (category) {
            case WORD_A -> wordA;
            case WORD_B -> wordB;
            case BOTH -> wordA + wordB;
            case NUMBER -> Integer.toString(n);
        };
    }
}
