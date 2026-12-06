package be.plainchamp.fizzbuzz.domain;

import java.util.List;

/**
 * One complete run: the inputs, the arithmetic a reader needs, and the sequence.
 */
public record FizzBuzzResult(
        FizzBuzzSpec spec,
        int gcd,
        long lcm,
        List<FizzBuzzItem> items,
        FizzBuzzCounts counts) {

    public FizzBuzzResult {
        if (spec == null || items == null || counts == null) {
            throw new IllegalArgumentException("result parts are required");
        }
        items = List.copyOf(items);
        if (gcd < 1) {
            throw new IllegalArgumentException("gcd must be positive");
        }
        if (lcm < 1) {
            throw new IllegalArgumentException("lcm must be positive");
        }
        if (counts.total() != items.size()) {
            throw new IllegalArgumentException("counts must match the sequence");
        }
    }

    public long product() {
        return (long) spec.a() * spec.b();
    }
}
