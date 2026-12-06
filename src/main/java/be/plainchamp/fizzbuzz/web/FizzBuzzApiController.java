package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzz;
import be.plainchamp.fizzbuzz.domain.FizzBuzzSpec;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * JSON view of the same rules as the page.
 * {@code GET /api/fizzbuzz?a=5&b=7&from=1&to=100}. Words default to Fizz and Buzz.
 * {@code from} and {@code to} default to 1 and 100. The divisors do not.
 */
@RestController
@RequestMapping(path = "/api/fizzbuzz", produces = MediaType.APPLICATION_JSON_VALUE)
public final class FizzBuzzApiController {

    @GetMapping
    public FizzBuzzResponse generate(
            @RequestParam(required = false) String a,
            @RequestParam(required = false) String b,
            @RequestParam(required = false) String wordA,
            @RequestParam(required = false) String wordB,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        FizzBuzzSpec spec = FizzBuzzSpec.parse(a, b, wordA, wordB, from, to);
        return FizzBuzzResponse.from(FizzBuzz.generate(spec));
    }
}
