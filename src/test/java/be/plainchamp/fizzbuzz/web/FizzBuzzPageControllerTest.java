package be.plainchamp.fizzbuzz.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {FizzBuzzPageController.class, FizzBuzzApiController.class})
class FizzBuzzPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void openingThePageShowsTheClassicRun() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Modular FizzBuzz")))
                .andExpect(content().string(containsString("For example, lcm(4, 6) is 12, not 24.")))
                .andExpect(content().string(containsString("value=\"3\"")))
                .andExpect(content().string(containsString("value=\"5\"")))
                .andExpect(content().string(containsString("class=\"lcm-value\">15</strong>")))
                .andExpect(content().string(containsString("share no factors")))
                .andExpect(content().string(containsString("hx-boost=\"true\"")))
                .andExpect(content().string(containsString("class=\"preset is-active\"")));
    }

    @Test
    void fourAndSixShowsTheLeastCommonMultipleRatherThanTheProduct() throws Exception {
        mockMvc.perform(get("/")
                        .param("a", "4")
                        .param("b", "6")
                        .param("wordA", "Fizz")
                        .param("wordB", "Buzz")
                        .param("from", "1")
                        .param("to", "24"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("class=\"lcm-value\">12</strong>")))
                .andExpect(content().string(containsString("not the product 24")))
                .andExpect(content().string(containsString("data-category=\"BOTH\"")))
                .andExpect(content().string(containsString("FizzBuzz")))
                .andExpect(content().string(containsString(">12</span>")));
    }

    @Test
    void equalDivisorsExplainThatEveryHitIsBothWords() throws Exception {
        mockMvc.perform(get("/")
                        .param("a", "4")
                        .param("b", "4")
                        .param("from", "1")
                        .param("to", "8"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("The two divisors are equal")))
                .andExpect(content().string(containsString("class=\"lcm-value\">4</strong>")));
    }

    @Test
    void customWordsAreJoinedOnScreen() throws Exception {
        mockMvc.perform(get("/")
                        .param("a", "2")
                        .param("b", "4")
                        .param("wordA", "Ping")
                        .param("wordB", "Pong")
                        .param("from", "4")
                        .param("to", "4"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PingPong")));
    }

    @Test
    void invalidDivisorKeepsTheFormAndSkipsTheSequence() throws Exception {
        mockMvc.perform(get("/")
                        .param("a", "0")
                        .param("b", "5")
                        .param("from", "1")
                        .param("to", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Divisor a must be a positive integer.")))
                .andExpect(content().string(containsString("class=\"field is-invalid\"")))
                .andExpect(content().string(containsString("aria-invalid=\"true\"")))
                .andExpect(content().string(containsString("value=\"0\"")))
                .andExpect(content().string(not(containsString("lcm-value"))))
                .andExpect(content().string(containsString("Nothing to show yet")));
    }

    @Test
    void aRangePastTheCapIsExplainedOnThePage() throws Exception {
        mockMvc.perform(get("/")
                        .param("a", "3")
                        .param("b", "5")
                        .param("from", "1")
                        .param("to", "10001"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("at most 10000 numbers")));
    }

    @Test
    void anHtmxRequestStillReceivesTheFullDocument() throws Exception {
        mockMvc.perform(get("/")
                        .header("HX-Request", "true")
                        .param("a", "5")
                        .param("b", "7")
                        .param("from", "1")
                        .param("to", "35"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"playground\"")))
                .andExpect(content().string(containsString("class=\"lcm-value\">35</strong>")));
    }
}
