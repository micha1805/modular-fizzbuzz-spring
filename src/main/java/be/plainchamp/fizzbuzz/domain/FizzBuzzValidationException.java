package be.plainchamp.fizzbuzz.domain;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Every problem found while reading a request, not just the first one.
 */
public final class FizzBuzzValidationException extends RuntimeException {

    /**
     * @param field   stable name: {@code a}, {@code b}, {@code wordA}, {@code wordB}, {@code from}, {@code to}, or {@code range}
     * @param message sentence shown to a person
     */
    public record Rejection(String field, String message) {
    }

    private final List<Rejection> rejections;

    public FizzBuzzValidationException(List<Rejection> rejections) {
        super(detail(rejections));
        this.rejections = List.copyOf(rejections);
    }

    public List<Rejection> rejections() {
        return rejections;
    }

    public List<String> messages() {
        return rejections.stream().map(Rejection::message).toList();
    }

    /**
     * Fields a form should mark. A range problem marks both bounds.
     */
    public Set<String> invalidFields() {
        LinkedHashSet<String> fields = new LinkedHashSet<>();
        for (Rejection rejection : rejections) {
            if ("range".equals(rejection.field())) {
                fields.add("from");
                fields.add("to");
            } else {
                fields.add(rejection.field());
            }
        }
        return Set.copyOf(fields);
    }

    private static String detail(List<Rejection> rejections) {
        if (rejections == null || rejections.isEmpty()) {
            throw new IllegalArgumentException("rejections must not be empty");
        }
        return String.join(" ", rejections.stream().map(Rejection::message).toList());
    }
}
