package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzzCounts;
import be.plainchamp.fizzbuzz.domain.FizzBuzzResult;
import be.plainchamp.fizzbuzz.domain.FizzBuzzSpec;

import java.util.List;

/**
 * JSON body for {@code GET /api/fizzbuzz}. Mapped here so the domain records stay free of a wire format.
 */
public record FizzBuzzResponse(
        int a,
        int b,
        String wordA,
        String wordB,
        int from,
        int to,
        int gcd,
        long lcm,
        Counts counts,
        List<Item> items) {

    public static FizzBuzzResponse from(FizzBuzzResult result) {
        FizzBuzzSpec spec = result.spec();
        FizzBuzzCounts counts = result.counts();
        List<Item> items = result.items().stream()
                .map(item -> new Item(item.n(), item.text(), item.category().name()))
                .toList();
        return new FizzBuzzResponse(
                spec.a(),
                spec.b(),
                spec.wordA(),
                spec.wordB(),
                spec.from(),
                spec.to(),
                result.gcd(),
                result.lcm(),
                new Counts(counts.wordA(), counts.wordB(), counts.both(), counts.number()),
                items);
    }

    public record Counts(int wordA, int wordB, int both, int number) {
    }

    public record Item(int n, String value, String category) {
    }
}
