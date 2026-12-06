package be.plainchamp.fizzbuzz.domain;

/**
 * One integer in a generated sequence.
 *
 * @param n        the integer itself
 * @param text     word, joined words, or the decimal form of {@code n}
 * @param category which rule produced {@code text}
 */
public record FizzBuzzItem(int n, String text, FizzBuzzCategory category) {

    public FizzBuzzItem {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("category is required");
        }
    }
}
