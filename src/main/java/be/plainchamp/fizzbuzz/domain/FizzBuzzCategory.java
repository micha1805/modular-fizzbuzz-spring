package be.plainchamp.fizzbuzz.domain;

/**
 * How a single integer was classified.
 * {@link #BOTH} is a multiple of {@code lcm(a, b)}, which is every multiple when {@code a == b}.
 */
public enum FizzBuzzCategory {
    NUMBER,
    WORD_A,
    WORD_B,
    BOTH
}
