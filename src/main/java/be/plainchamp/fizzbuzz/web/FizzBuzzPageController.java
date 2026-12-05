package be.plainchamp.fizzbuzz.web;

import be.plainchamp.fizzbuzz.domain.FizzBuzz;
import be.plainchamp.fizzbuzz.domain.FizzBuzzSpec;
import be.plainchamp.fizzbuzz.domain.FizzBuzzValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Server-rendered page. HTMX re-requests this same URL and swaps {@code #playground};
 * without JavaScript the form is an ordinary GET.
 */
@Controller
public final class FizzBuzzPageController {

    @GetMapping("/")
    public String index(
            @RequestParam(required = false) String a,
            @RequestParam(required = false) String b,
            @RequestParam(required = false) String wordA,
            @RequestParam(required = false) String wordB,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            HttpServletRequest request,
            Model model) {
        model.addAttribute("page", pageFor(request.getParameterMap().isEmpty(), a, b, wordA, wordB, from, to));
        return "index";
    }

    private static FizzBuzzPage pageFor(
            boolean untouched,
            String a,
            String b,
            String wordA,
            String wordB,
            String from,
            String to) {
        if (untouched) {
            FizzBuzzSpec spec = FizzBuzzSpec.classic();
            return FizzBuzzPage.ready(FizzBuzz.generate(spec));
        }
        try {
            FizzBuzzSpec spec = FizzBuzzSpec.parse(a, b, wordA, wordB, from, to);
            return FizzBuzzPage.ready(FizzBuzz.generate(spec));
        } catch (FizzBuzzValidationException exception) {
            return FizzBuzzPage.invalid(new FizzBuzzForm(a, b, wordA, wordB, from, to), exception);
        }
    }
}
