package be.plainchamp.fizzbuzz.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IntMathTest {

    @Test
    void gcdOfSharedFactors() {
        assertThat(IntMath.gcd(4, 6)).isEqualTo(2);
        assertThat(IntMath.gcd(6, 4)).isEqualTo(2);
        assertThat(IntMath.gcd(8, 12)).isEqualTo(4);
    }

    @Test
    void gcdOfCoprimeAndEqualNumbers() {
        assertThat(IntMath.gcd(5, 7)).isEqualTo(1);
        assertThat(IntMath.gcd(7, 5)).isEqualTo(1);
        assertThat(IntMath.gcd(1, 100)).isEqualTo(1);
        assertThat(IntMath.gcd(6, 6)).isEqualTo(6);
    }

    @Test
    void lcmUsesTheSharedFactorsInsteadOfTheProduct() {
        assertThat(IntMath.lcm(4, 6)).isEqualTo(12);
        assertThat(IntMath.lcm(6, 4)).isEqualTo(12);
        assertThat(IntMath.lcm(5, 7)).isEqualTo(35);
        assertThat(IntMath.lcm(4, 8)).isEqualTo(8);
        assertThat(IntMath.lcm(1, 1)).isEqualTo(1);
        assertThat(IntMath.lcm(3, 5)).isEqualTo(15);
    }

    @Test
    void lcmOfConsecutiveIntegersFitsInALongWhenTheProductDoesNotFitInAnInt() {
        assertThat(IntMath.lcm(100_000, 100_001)).isEqualTo(100_000L * 100_001L);
    }

    @Test
    void lcmWithTheLargestPositiveInt() {
        assertThat(IntMath.lcm(Integer.MAX_VALUE, 1)).isEqualTo(Integer.MAX_VALUE);
        assertThat(IntMath.lcm(Integer.MAX_VALUE, Integer.MAX_VALUE)).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void nonPositiveInputsAreRejected() {
        assertThatThrownBy(() -> IntMath.gcd(0, 5)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> IntMath.lcm(0, 5)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> IntMath.lcm(-4, 6)).isInstanceOf(IllegalArgumentException.class);
    }
}
