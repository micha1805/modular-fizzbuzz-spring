package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzz;
import be.plainchamp.fizzbuzz.domain.FizzBuzzSpec;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FizzBuzzExplanationsTest {

    @Test
    void coprimeDivisorsUseTheProduct() {
        String sentence = FizzBuzzExplanations.of(FizzBuzz.generate(new FizzBuzzSpec(5, 7, "Fizz", "Buzz", 1, 35)));

        assertThat(sentence).isEqualTo("gcd(5, 7) = 1, so the divisors share no factors and lcm(5, 7) = 5 × 7 = 35.");
    }

    @Test
    void sharedFactorsCallOutTheProductTheyAreNot() {
        String sentence = FizzBuzzExplanations.of(FizzBuzz.generate(new FizzBuzzSpec(4, 6, "Fizz", "Buzz", 1, 12)));

        assertThat(sentence).isEqualTo(
                "gcd(4, 6) = 2, so lcm(4, 6) = 4 × 6 / 2 = 12. The joined word follows 12, not the product 24.");
    }

    @Test
    void equalDivisorsSaySo() {
        String sentence = FizzBuzzExplanations.of(FizzBuzz.generate(new FizzBuzzSpec(4, 4, "Fizz", "Buzz", 1, 8)));

        assertThat(sentence).isEqualTo("The two divisors are equal, so every multiple prints both words. lcm(4, 4) = 4.");
    }
}
