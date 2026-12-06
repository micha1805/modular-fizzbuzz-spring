package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzzResult;
import be.plainchamp.fizzbuzz.domain.FizzBuzzSpec;
import be.plainchamp.fizzbuzz.domain.FizzBuzzValidationException;

import java.util.List;
import java.util.Set;

/**
 * Everything the page template needs for one render.
 */
public record FizzBuzzPage(
        FizzBuzzForm form,
        List<String> errors,
        Set<String> invalidFields,
        FizzBuzzResult result,
        String explanation) {

    public FizzBuzzPage {
        errors = errors == null ? List.of() : List.copyOf(errors);
        invalidFields = invalidFields == null ? Set.of() : Set.copyOf(invalidFields);
    }

    public static FizzBuzzPage ready(FizzBuzzResult result) {
        return new FizzBuzzPage(
                FizzBuzzForm.from(result.spec()),
                List.of(),
                Set.of(),
                result,
                FizzBuzzExplanations.of(result));
    }

    public static FizzBuzzPage invalid(FizzBuzzForm form, FizzBuzzValidationException exception) {
        return new FizzBuzzPage(form, exception.messages(), exception.invalidFields(), null, null);
    }

    public boolean ready() {
        return result != null;
    }

    public boolean invalid(String field) {
        return invalidFields.contains(field);
    }

    public boolean shows(int a, int b, int from, int to) {
        if (result == null) {
            return false;
        }
        FizzBuzzSpec spec = result.spec();
        return spec.a() == a && spec.b() == b && spec.from() == from && spec.to() == to;
    }
}
