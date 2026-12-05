package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzzResult;

/**
 * The sentence under the big lcm figure. Kept out of the template so the wording is tested directly.
 */
public final class FizzBuzzExplanations {

    private FizzBuzzExplanations() {
    }

    public static String of(FizzBuzzResult result) {
        int a = result.spec().a();
        int b = result.spec().b();
        long lcm = result.lcm();
        if (a == b) {
            return "The two divisors are equal, so every multiple prints both words. lcm(%d, %d) = %d."
                    .formatted(a, b, lcm);
        }
        if (result.gcd() == 1) {
            return "gcd(%d, %d) = 1, so the divisors share no factors and lcm(%d, %d) = %d × %d = %d."
                    .formatted(a, b, a, b, a, b, result.product());
        }
        return "gcd(%d, %d) = %d, so lcm(%d, %d) = %d × %d / %d = %d. The joined word follows %d, not the product %d."
                .formatted(a, b, result.gcd(), a, b, a, b, result.gcd(), lcm, lcm, result.product());
    }
}
