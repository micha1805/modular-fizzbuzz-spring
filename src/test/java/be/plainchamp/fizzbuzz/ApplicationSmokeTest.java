package be.plainchamp.fizzbuzz;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApplicationSmokeTest {

    @Autowired
    private TestRestTemplate http;

    @Test
    void healthIsUpAndOtherActuatorEndpointsStayHidden() {
        ResponseEntity<String> health = http.getForEntity("/actuator/health", String.class);
        assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(health.getBody()).contains("\"status\":\"UP\"");

        ResponseEntity<String> env = http.getForEntity("/actuator/env", String.class);
        assertThat(env.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void homePageRenders() {
        ResponseEntity<String> home = http.getForEntity("/", String.class);

        assertThat(home.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(home.getBody()).contains("Modular FizzBuzz");
        assertThat(home.getBody()).contains("lcm-value");
    }

    @Test
    void apiAndStaticAssetsAreServed() {
        ResponseEntity<String> api = http.getForEntity("/api/fizzbuzz?a=4&b=6&from=1&to=12", String.class);
        assertThat(api.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(api.getBody()).contains("\"lcm\":12");

        ResponseEntity<String> rejected = http.getForEntity("/api/fizzbuzz?a=0&b=1", String.class);
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(rejected.getHeaders().getContentType()).isNotNull();
        assertThat(rejected.getHeaders().getContentType().toString()).contains("application/problem+json");

        assertThat(http.getForEntity("/css/app.css", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(http.getForEntity("/favicon.svg", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(http.getForEntity("/webjars/htmx.org/2.0.11/dist/htmx.min.js", String.class).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void portDefaultsThroughThePortEnvironmentVariable() throws Exception {
        try (var yaml = getClass().getClassLoader().getResourceAsStream("application.yml")) {
            assertThat(yaml).isNotNull();
            String text = new String(yaml.readAllBytes(), StandardCharsets.UTF_8);
            assertThat(text).contains("${PORT:8080}");
        }
    }
}
