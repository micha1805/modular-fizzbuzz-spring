package be.plainchamp.fizzbuzz.domain;

/**
 * How many values fell into each rule.
 *
 * @param wordA  multiples of {@code a} only
 * @param wordB  multiples of {@code b} only
 * @param both   multiples of {@code lcm(a, b)}
 * @param number everything else
 */
public record FizzBuzzCounts(int wordA, int wordB, int both, int number) {

    public int total() {
        return wordA + wordB + both + number;
    }
}
