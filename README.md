# Modular FizzBuzz

A small Spring Boot web app that plays FizzBuzz with two divisors you choose. Multiples of the first print word A, multiples of the second print word B, and multiples of **both** print the two words joined. The page is server-rendered with Thymeleaf and updated in place with HTMX. The same rules are available as JSON.

The rules themselves are plain Java in `be.plainchamp.fizzbuzz.domain`. Nothing in that package imports Spring, Jakarta, or the web layer (an ArchUnit test keeps it that way), so a later port — for example Quarkus — can reuse them as-is.

![FizzBuzz for divisors 4 and 6, with lcm 12 called out and Fizz, Buzz, and FizzBuzz tiles in three colours](docs/ui.png)

## The rule, and why it is the least common multiple

"Both" does not mean `a × b` once the divisors share a factor.

| Divisors | Product | Least common multiple | First joined word |
| --- | ---: | ---: | --- |
| 3 and 5 | 15 | 15 | 15, because they are coprime |
| 5 and 7 | 35 | 35 | 35 |
| 4 and 6 | 24 | **12** | **12**, not 24 |
| 4 and 8 | 32 | **8** | **8**, because 4 already divides 8 |

`lcm(a, b) = a × b / gcd(a, b)`. A number is a multiple of both `a` and `b` exactly when it is a multiple of that lcm. If `a == b`, every hit is both words, and the lcm is `a` itself. The page prints the lcm and that sentence for whatever you submit. `0` counts as a multiple of both, which is the usual arithmetic.

Words default to Fizz and Buzz (at most 32 characters). The range defaults to 1..100 and is capped at 10&nbsp;000 numbers. Divisors have to be positive integers.

## Run it locally

Java 21. The Maven wrapper is in the repo.

```bash
./mvnw spring-boot:run
```

Open <http://localhost:8080>. The port follows the `PORT` environment variable, and falls back to 8080:

```bash
PORT=9090 ./mvnw spring-boot:run
```

The form works without JavaScript. With HTMX loaded, submitting it replaces the playground instead of reloading the whole page.

Try the case the rule is about:

```bash
curl -s 'http://localhost:8080/api/fizzbuzz?a=4&b=6&from=1&to=12'
```

The body includes every integer in the range. This is the same response with the plain numbers left out:

```json
{
  "a": 4,
  "b": 6,
  "wordA": "Fizz",
  "wordB": "Buzz",
  "from": 1,
  "to": 12,
  "gcd": 2,
  "lcm": 12,
  "counts": { "wordA": 2, "wordB": 1, "both": 1, "number": 8 },
  "items": [
    { "n": 4, "value": "Fizz", "category": "WORD_A" },
    { "n": 6, "value": "Buzz", "category": "WORD_B" },
    { "n": 12, "value": "FizzBuzz", "category": "BOTH" }
  ]
}
```

Invalid query parameters return `400` with an `application/problem+json` body (`ProblemDetail`), including an `errors` array of `{ field, message }`.

Health, for a later deploy check:

```bash
curl -s http://localhost:8080/actuator/health
```

## Tests

```bash
./mvnw verify
```

That runs the domain unit tests (including lcm overflow, `a == b`, and one divisor dividing the other), MockMvc tests for the page and the JSON API, and a `@SpringBootTest` smoke test that also hits `/actuator/health`. GitHub Actions runs the same command on pull requests and on pushes to `main`.

## Project structure

```
src/main/java/be/plainchamp/fizzbuzz
├── ModularFizzbuzzApplication.java
├── domain/          rules, parsing, gcd/lcm — JDK only
└── web/             Thymeleaf page, JSON API, ProblemDetail
src/main/resources
├── application.yml  server.port=${PORT:8080}, actuator health
├── templates/index.html
└── static/css/app.css
```

HTMX 2.0.11 is brought in as a WebJar (BSD-2-Clause), so the page does not depend on a CDN.

## Built with coding agents

This repository was built with coding agents as a public showcase, then left for a human to review. Packaging a container image and deploying it are intentionally not part of this revision.
