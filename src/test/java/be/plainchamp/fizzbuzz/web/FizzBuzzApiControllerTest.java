package be.plainchamp.fizzbuzz.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {FizzBuzzPageController.class, FizzBuzzApiController.class})
class FizzBuzzApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsTheSequenceLcmAndCounts() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz")
                        .param("a", "5")
                        .param("b", "7")
                        .param("from", "1")
                        .param("to", "35"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.a").value(5))
                .andExpect(jsonPath("$.b").value(7))
                .andExpect(jsonPath("$.wordA").value("Fizz"))
                .andExpect(jsonPath("$.wordB").value("Buzz"))
                .andExpect(jsonPath("$.gcd").value(1))
                .andExpect(jsonPath("$.lcm").value(35))
                .andExpect(jsonPath("$.counts.wordA").value(6))
                .andExpect(jsonPath("$.counts.wordB").value(4))
                .andExpect(jsonPath("$.counts.both").value(1))
                .andExpect(jsonPath("$.counts.number").value(24))
                .andExpect(jsonPath("$.items.length()").value(35))
                .andExpect(jsonPath("$.items[34].n").value(35))
                .andExpect(jsonPath("$.items[34].value").value("FizzBuzz"))
                .andExpect(jsonPath("$.items[34].category").value("BOTH"));
    }

    @Test
    void fourAndSixUsesLcm12() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz")
                        .param("a", "4")
                        .param("b", "6")
                        .param("from", "1")
                        .param("to", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gcd").value(2))
                .andExpect(jsonPath("$.lcm").value(12))
                .andExpect(jsonPath("$.items[3].category").value("WORD_A"))
                .andExpect(jsonPath("$.items[5].category").value("WORD_B"))
                .andExpect(jsonPath("$.items[11].n").value(12))
                .andExpect(jsonPath("$.items[11].value").value("FizzBuzz"))
                .andExpect(jsonPath("$.items[11].category").value("BOTH"))
                .andExpect(jsonPath("$.counts.wordB").value(1));
    }

    @Test
    void equalDivisorsHaveNoPureWord() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz")
                        .param("a", "4")
                        .param("b", "4")
                        .param("from", "1")
                        .param("to", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lcm").value(4))
                .andExpect(jsonPath("$.counts.wordA").value(0))
                .andExpect(jsonPath("$.counts.wordB").value(0))
                .andExpect(jsonPath("$.counts.both").value(2));
    }

    @Test
    void omittedBoundsAndWordsUseTheDefaults() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz").param("a", "3").param("b", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(1))
                .andExpect(jsonPath("$.to").value(100))
                .andExpect(jsonPath("$.wordA").value("Fizz"))
                .andExpect(jsonPath("$.wordB").value("Buzz"))
                .andExpect(jsonPath("$.items.length()").value(100))
                .andExpect(jsonPath("$.lcm").value(15));
    }

    @Test
    void customWordsAreJoined() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz")
                        .param("a", "2")
                        .param("b", "4")
                        .param("wordA", "Ping")
                        .param("wordB", "Pong")
                        .param("from", "4")
                        .param("to", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].value").value("PingPong"))
                .andExpect(jsonPath("$.items[0].category").value("BOTH"));
    }

    @Test
    void invalidInputIsAProblemDetail() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz").param("a", "0").param("b", "nope"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid FizzBuzz request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/fizzbuzz"))
                .andExpect(jsonPath("$.errors[*].field", contains("a", "b")))
                .andExpect(jsonPath("$.errors[*].message", contains(
                        "Divisor a must be a positive integer.",
                        "Divisor b must be an integer.")));
    }

    @Test
    void aMissingDivisorIsRejected() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz").param("b", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("a"))
                .andExpect(jsonPath("$.errors[0].message").value("Divisor a is required."));
    }

    @Test
    void aRangePastTheCapIsRejected() throws Exception {
        mockMvc.perform(get("/api/fizzbuzz")
                        .param("a", "3")
                        .param("b", "5")
                        .param("from", "1")
                        .param("to", "10001"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("range"))
                .andExpect(jsonPath("$.detail").value("The range must contain at most 10000 numbers."));
    }
}
