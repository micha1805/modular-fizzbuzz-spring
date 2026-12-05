package be.plainchamp.fizzbuzz.domain;

/**
 * gcd and lcm for the positive divisors accepted by {@link FizzBuzzSpec}.
 * The lcm is a {@code long} so pairs such as {@code 100_000} and {@code 100_001} do not overflow.
 */
public final class IntMath {

    private IntMath() {
    }

    public static int gcd(int a, int b) {
        if (a <= 0 || b <= 0) {
            throw new IllegalArgumentException("gcd is only defined here for positive integers");
        }
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    public static long lcm(int a, int b) {
        int divisor = gcd(a, b);
        return (long) a / divisor * (long) b;
    }
}
