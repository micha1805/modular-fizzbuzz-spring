package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzzSpec;

/**
 * Raw strings as typed, so an invalid submit can be shown back unchanged.
 */
public record FizzBuzzForm(String a, String b, String wordA, String wordB, String from, String to) {

    public FizzBuzzForm {
        a = empty(a);
        b = empty(b);
        wordA = empty(wordA);
        wordB = empty(wordB);
        from = empty(from);
        to = empty(to);
    }

    public static FizzBuzzForm from(FizzBuzzSpec spec) {
        return new FizzBuzzForm(
                Integer.toString(spec.a()),
                Integer.toString(spec.b()),
                spec.wordA(),
                spec.wordB(),
                Integer.toString(spec.from()),
                Integer.toString(spec.to()));
    }

    private static String empty(String value) {
        return value == null ? "" : value;
    }
}
