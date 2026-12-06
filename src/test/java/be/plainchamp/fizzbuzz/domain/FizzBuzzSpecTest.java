package be.plainchamp.fizzbuzz.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FizzBuzzSpecTest {

    @Test
    void blankWordsAndBoundsFallBackToTheClassicDefaults() {
        FizzBuzzSpec spec = FizzBuzzSpec.parse(" 4 ", " 6 ", " ", null, "", "  ");

        assertThat(spec).isEqualTo(new FizzBuzzSpec(4, 6, "Fizz", "Buzz", 1, 100));
    }

    @Test
    void trimsWordsAndNumbers() {
        FizzBuzzSpec spec = FizzBuzzSpec.parse(" 4 ", " 6 ", " Ping ", " Pong ", " 1 ", " 12 ");

        assertThat(spec).isEqualTo(new FizzBuzzSpec(4, 6, "Ping", "Pong", 1, 12));
    }

    @Test
    void acceptsARangeOfExactlyTheMaximumSize() {
        FizzBuzzSpec spec = FizzBuzzSpec.parse("3", "5", null, null, "1", Integer.toString(FizzBuzzSpec.MAX_RANGE_SIZE));

        assertThat(spec.from()).isEqualTo(1);
        assertThat(spec.to()).isEqualTo(FizzBuzzSpec.MAX_RANGE_SIZE);
    }

    @Test
    void acceptsASingleNumberAndEqualDivisors() {
        FizzBuzzSpec spec = FizzBuzzSpec.parse("5", "5", "Fizz", "Buzz", "8", "8");

        assertThat(spec.a()).isEqualTo(spec.b());
        assertThat(spec.from()).isEqualTo(spec.to());
    }

    @Test
    void acceptsAWordAtTheLengthLimit() {
        String word = "a".repeat(FizzBuzzSpec.MAX_WORD_LENGTH);

        FizzBuzzSpec spec = FizzBuzzSpec.parse("3", "5", word, "Buzz", "1", "2");

        assertThat(spec.wordA()).isEqualTo(word);
    }

    @Test
    void reportsEveryProblemRatherThanFailingFast() {
        String longWord = "a".repeat(FizzBuzzSpec.MAX_WORD_LENGTH + 1);

        FizzBuzzValidationException exception = catchParse("", "nope", longWord, "ok", "z", "1");

        assertThat(exception.messages()).containsExactly(
                "Divisor a is required.",
                "Divisor b must be an integer.",
                "Word A must be at most " + FizzBuzzSpec.MAX_WORD_LENGTH + " characters.",
                "From must be an integer.");
        assertThat(exception.invalidFields()).containsExactlyInAnyOrder("a", "b", "wordA", "from");
    }

    @Test
    void rejectsZeroAndNegativeDivisors() {
        assertThat(catchParse("0", "5", null, null, null, null).messages())
                .containsExactly("Divisor a must be a positive integer.");
        assertThat(catchParse("4", "-2", null, null, null, null).messages())
                .containsExactly("Divisor b must be a positive integer.");
    }

    @Test
    void rejectsADivisorPastIntegerMax() {
        assertThat(catchParse("2147483648", "5", null, null, null, null).messages())
                .containsExactly("Divisor a must be a positive integer up to 2147483647.");
    }

    @Test
    void rejectsADecimalDivisor() {
        assertThat(catchParse("1.5", "5", null, null, null, null).messages())
                .containsExactly("Divisor a must be an integer.");
    }

    @Test
    void rejectsAReversedRange() {
        FizzBuzzValidationException exception = catchParse("3", "5", null, null, "10", "1");

        assertThat(exception.messages()).containsExactly("To must be greater than or equal to from.");
        assertThat(exception.invalidFields()).containsExactlyInAnyOrder("from", "to");
    }

    @Test
    void rejectsARangeOnePastTheMaximum() {
        String tooFar = Integer.toString(FizzBuzzSpec.MAX_RANGE_SIZE + 1);

        assertThat(catchParse("3", "5", null, null, "1", tooFar).messages())
                .containsExactly("The range must contain at most " + FizzBuzzSpec.MAX_RANGE_SIZE + " numbers.");
    }

    @Test
    void rejectsABoundOutsideTheIntRange() {
        assertThat(catchParse("3", "5", null, null, "9999999999", "1").messages())
                .containsExactly("From must be an integer between -2147483648 and 2147483647.");
    }

    @Test
    void rejectsAWordWithAControlCharacter() {
        assertThat(catchParse("3", "5", "Fizz\u007f", "Buzz", "1", "10").messages())
                .containsExactly("Word A cannot contain control characters.");
    }

    @Test
    void constructorRejectsAnInvalidSpec() {
        assertThatThrownBy(() -> new FizzBuzzSpec(0, 5, "Fizz", "Buzz", 1, 10))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FizzBuzzSpec(3, 5, "Fizz", "Buzz", 10, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static FizzBuzzValidationException catchParse(
            String a, String b, String wordA, String wordB, String from, String to) {
        try {
            FizzBuzzSpec.parse(a, b, wordA, wordB, from, to);
        } catch (FizzBuzzValidationException exception) {
            return exception;
        }
        throw new AssertionError("expected validation to fail");
    }
}
