package be.plainchamp.fizzbuzz.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FizzBuzzTest {

    @Test
    void classicRangeFrom1To15() {
        FizzBuzzResult result = generate(3, 5, "Fizz", "Buzz", 1, 15);

        assertThat(result.lcm()).isEqualTo(15);
        assertThat(textAt(result, 1)).isEqualTo("1");
        assertThat(categoryAt(result, 3)).isEqualTo(FizzBuzzCategory.WORD_A);
        assertThat(textAt(result, 3)).isEqualTo("Fizz");
        assertThat(categoryAt(result, 5)).isEqualTo(FizzBuzzCategory.WORD_B);
        assertThat(textAt(result, 5)).isEqualTo("Buzz");
        assertThat(categoryAt(result, 15)).isEqualTo(FizzBuzzCategory.BOTH);
        assertThat(textAt(result, 15)).isEqualTo("FizzBuzz");
    }

    @Test
    void classicCountsFrom1To100() {
        FizzBuzzResult result = FizzBuzz.generate(FizzBuzzSpec.classic());

        assertThat(result.gcd()).isEqualTo(1);
        assertThat(result.lcm()).isEqualTo(15);
        assertThat(result.counts()).isEqualTo(new FizzBuzzCounts(27, 14, 6, 53));
        assertThat(result.counts().total()).isEqualTo(100);
    }

    @Test
    void joinedWordFollowsLeastCommonMultipleRatherThanTheProduct() {
        FizzBuzzResult result = generate(4, 6, "Fizz", "Buzz", 1, 24);

        assertThat(result.gcd()).isEqualTo(2);
        assertThat(result.lcm()).isEqualTo(12);
        assertThat(result.product()).isEqualTo(24);
        assertThat(textAt(result, 4)).isEqualTo("Fizz");
        assertThat(textAt(result, 6)).isEqualTo("Buzz");
        assertThat(textAt(result, 8)).isEqualTo("Fizz");
        assertThat(textAt(result, 12)).isEqualTo("FizzBuzz");
        assertThat(textAt(result, 18)).isEqualTo("Buzz");
        assertThat(textAt(result, 24)).isEqualTo("FizzBuzz");
        assertThat(result.counts()).isEqualTo(new FizzBuzzCounts(4, 2, 2, 16));
    }

    @Test
    void whenTheFirstDivisorDividesTheSecondThereIsNoPureSecondWord() {
        FizzBuzzResult result = generate(4, 8, "Fizz", "Buzz", 1, 16);

        assertThat(result.lcm()).isEqualTo(8);
        assertThat(result.counts().wordB()).isZero();
        assertThat(categoryAt(result, 4)).isEqualTo(FizzBuzzCategory.WORD_A);
        assertThat(categoryAt(result, 8)).isEqualTo(FizzBuzzCategory.BOTH);
        assertThat(categoryAt(result, 16)).isEqualTo(FizzBuzzCategory.BOTH);
    }

    @Test
    void whenTheSecondDivisorDividesTheFirstThereIsNoPureFirstWord() {
        FizzBuzzResult result = generate(8, 4, "Fizz", "Buzz", 1, 16);

        assertThat(result.lcm()).isEqualTo(8);
        assertThat(result.counts().wordA()).isZero();
        assertThat(categoryAt(result, 4)).isEqualTo(FizzBuzzCategory.WORD_B);
        assertThat(categoryAt(result, 8)).isEqualTo(FizzBuzzCategory.BOTH);
    }

    @Test
    void equalDivisorsCollapseEveryHitIntoBothWords() {
        FizzBuzzResult result = generate(5, 5, "Fizz", "Buzz", 1, 10);

        assertThat(result.lcm()).isEqualTo(5);
        assertThat(result.counts().wordA()).isZero();
        assertThat(result.counts().wordB()).isZero();
        assertThat(result.counts().both()).isEqualTo(2);
        assertThat(textAt(result, 5)).isEqualTo("FizzBuzz");
        assertThat(textAt(result, 10)).isEqualTo("FizzBuzz");
    }

    @Test
    void joinsCustomWordsWithoutASeparator() {
        FizzBuzzResult result = generate(2, 4, "Ping", "Pong", 4, 4);

        assertThat(result.lcm()).isEqualTo(4);
        assertThat(textAt(result, 4)).isEqualTo("PingPong");
        assertThat(categoryAt(result, 4)).isEqualTo(FizzBuzzCategory.BOTH);
    }

    @Test
    void zeroIsAMultipleOfBothDivisors() {
        FizzBuzzResult result = generate(3, 5, "Fizz", "Buzz", 0, 0);

        assertThat(result.items()).singleElement().satisfies(item -> {
            assertThat(item.n()).isZero();
            assertThat(item.category()).isEqualTo(FizzBuzzCategory.BOTH);
            assertThat(item.text()).isEqualTo("FizzBuzz");
        });
    }

    @Test
    void negativeMultiplesFollowTheSameRules() {
        FizzBuzzResult result = generate(2, 3, "Fizz", "Buzz", -6, -1);

        assertThat(textAt(result, -6)).isEqualTo("FizzBuzz");
        assertThat(textAt(result, -4)).isEqualTo("Fizz");
        assertThat(textAt(result, -3)).isEqualTo("Buzz");
        assertThat(textAt(result, -1)).isEqualTo("-1");
    }

    @Test
    void generatingUpToIntegerMaxTerminates() {
        int start = Integer.MAX_VALUE - 3;
        FizzBuzzResult result = generate(2, 3, "Fizz", "Buzz", start, Integer.MAX_VALUE);

        assertThat(result.items()).hasSize(4);
        assertThat(result.items().getLast().n()).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void generatingFromIntegerMinTerminates() {
        int end = Integer.MIN_VALUE + 3;
        FizzBuzzResult result = generate(2, 5, "Fizz", "Buzz", Integer.MIN_VALUE, end);

        assertThat(result.items()).hasSize(4);
        assertThat(result.items().getFirst().n()).isEqualTo(Integer.MIN_VALUE);
    }

    private static FizzBuzzResult generate(int a, int b, String wordA, String wordB, int from, int to) {
        return FizzBuzz.generate(new FizzBuzzSpec(a, b, wordA, wordB, from, to));
    }

    private static String textAt(FizzBuzzResult result, int n) {
        return itemAt(result, n).text();
    }

    private static FizzBuzzCategory categoryAt(FizzBuzzResult result, int n) {
        return itemAt(result, n).category();
    }

    private static FizzBuzzItem itemAt(FizzBuzzResult result, int n) {
        return result.items().stream()
                .filter(item -> item.n() == n)
                .findFirst()
                .orElseThrow();
    }
}
