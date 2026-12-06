package be.plainchamp.fizzbuzz.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Validated inputs for one run.
 * Parsing collects every problem so a form can show them together.
 */
public record FizzBuzzSpec(int a, int b, String wordA, String wordB, int from, int to) {

    public static final int MAX_RANGE_SIZE = 10_000;
    public static final int MAX_WORD_LENGTH = 32;
    public static final String DEFAULT_WORD_A = "Fizz";
    public static final String DEFAULT_WORD_B = "Buzz";
    public static final int DEFAULT_FROM = 1;
    public static final int DEFAULT_TO = 100;

    public FizzBuzzSpec {
        wordA = wordA == null ? null : wordA.trim();
        wordB = wordB == null ? null : wordB.trim();
        if (a < 1 || b < 1) {
            throw new IllegalArgumentException("a and b must be positive");
        }
        if (wordA == null || wordA.isBlank() || wordB == null || wordB.isBlank()) {
            throw new IllegalArgumentException("words must not be blank");
        }
        if (wordA.codePointCount(0, wordA.length()) > MAX_WORD_LENGTH
                || wordB.codePointCount(0, wordB.length()) > MAX_WORD_LENGTH) {
            throw new IllegalArgumentException("words must be at most " + MAX_WORD_LENGTH + " characters");
        }
        if (containsControl(wordA) || containsControl(wordB)) {
            throw new IllegalArgumentException("words must not contain control characters");
        }
        long size = rangeSize(from, to);
        if (size < 1 || size > MAX_RANGE_SIZE) {
            throw new IllegalArgumentException("range size must be between 1 and " + MAX_RANGE_SIZE);
        }
    }

    public static FizzBuzzSpec classic() {
        return new FizzBuzzSpec(3, 5, DEFAULT_WORD_A, DEFAULT_WORD_B, DEFAULT_FROM, DEFAULT_TO);
    }

    /**
     * Blank words fall back to Fizz and Buzz. Blank bounds fall back to 1 and 100.
     * Divisors are required. A blank divisor is an error, not a default.
     */
    public static FizzBuzzSpec parse(String aRaw, String bRaw, String wordARaw, String wordBRaw, String fromRaw, String toRaw) {
        List<FizzBuzzValidationException.Rejection> rejections = new ArrayList<>();
        Integer a = requiredPositive(aRaw, "a", "Divisor a", rejections);
        Integer b = requiredPositive(bRaw, "b", "Divisor b", rejections);
        String wordA = optionalWord(wordARaw, DEFAULT_WORD_A, "wordA", "Word A", rejections);
        String wordB = optionalWord(wordBRaw, DEFAULT_WORD_B, "wordB", "Word B", rejections);
        Integer from = optionalBound(fromRaw, DEFAULT_FROM, "from", "From", rejections);
        Integer to = optionalBound(toRaw, DEFAULT_TO, "to", "To", rejections);
        if (from != null && to != null) {
            long size = rangeSize(from, to);
            if (size < 1) {
                rejections.add(rejection("range", "To must be greater than or equal to from."));
            } else if (size > MAX_RANGE_SIZE) {
                rejections.add(rejection("range", "The range must contain at most " + MAX_RANGE_SIZE + " numbers."));
            }
        }
        if (!rejections.isEmpty()) {
            throw new FizzBuzzValidationException(rejections);
        }
        return new FizzBuzzSpec(a, b, wordA, wordB, from, to);
    }

    private static Integer requiredPositive(
            String raw,
            String field,
            String label,
            List<FizzBuzzValidationException.Rejection> rejections) {
        LongReading reading = readLong(raw);
        return switch (reading.status()) {
            case BLANK -> {
                rejections.add(rejection(field, label + " is required."));
                yield null;
            }
            case INVALID -> {
                rejections.add(rejection(field, label + " must be an integer."));
                yield null;
            }
            case OK -> {
                long value = reading.value();
                if (value < 1) {
                    rejections.add(rejection(field, label + " must be a positive integer."));
                    yield null;
                }
                if (value > Integer.MAX_VALUE) {
                    rejections.add(rejection(field, label + " must be a positive integer up to " + Integer.MAX_VALUE + "."));
                    yield null;
                }
                yield (int) value;
            }
        };
    }

    private static Integer optionalBound(
            String raw,
            int fallback,
            String field,
            String label,
            List<FizzBuzzValidationException.Rejection> rejections) {
        LongReading reading = readLong(raw);
        return switch (reading.status()) {
            case BLANK -> fallback;
            case INVALID -> {
                rejections.add(rejection(field, label + " must be an integer."));
                yield null;
            }
            case OK -> {
                long value = reading.value();
                if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
                    rejections.add(rejection(field, label + " must be an integer between " + Integer.MIN_VALUE + " and " + Integer.MAX_VALUE + "."));
                    yield null;
                }
                yield (int) value;
            }
        };
    }

    private static String optionalWord(
            String raw,
            String fallback,
            String field,
            String label,
            List<FizzBuzzValidationException.Rejection> rejections) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        String word = raw.trim();
        if (containsControl(word)) {
            rejections.add(rejection(field, label + " cannot contain control characters."));
            return null;
        }
        if (word.codePointCount(0, word.length()) > MAX_WORD_LENGTH) {
            rejections.add(rejection(field, label + " must be at most " + MAX_WORD_LENGTH + " characters."));
            return null;
        }
        return word;
    }

    private static LongReading readLong(String raw) {
        if (raw == null || raw.isBlank()) {
            return LongReading.blank();
        }
        String text = raw.trim();
        if (!text.matches("[+-]?\\d+")) {
            return LongReading.invalid();
        }
        try {
            return LongReading.ok(Long.parseLong(text));
        } catch (NumberFormatException ex) {
            // The token is an integer, but it does not fit in a long, so it cannot fit in an int either.
            return LongReading.ok(text.startsWith("-") ? Long.MIN_VALUE : Long.MAX_VALUE);
        }
    }

    private static boolean containsControl(String word) {
        return word.codePoints().anyMatch(Character::isISOControl);
    }

    private static long rangeSize(int from, int to) {
        return (long) to - (long) from + 1;
    }

    private static FizzBuzzValidationException.Rejection rejection(String field, String message) {
        return new FizzBuzzValidationException.Rejection(field, message);
    }

    private record LongReading(Status status, long value) {
        enum Status { BLANK, INVALID, OK }

        static LongReading blank() {
            return new LongReading(Status.BLANK, 0);
        }

        static LongReading invalid() {
            return new LongReading(Status.INVALID, 0);
        }

        static LongReading ok(long value) {
            return new LongReading(Status.OK, value);
        }
    }
}
