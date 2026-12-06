# Modular FizzBuzz

[![CI](https://github.com/micha1805/modular-fizzbuzz-spring/actions/workflows/ci.yml/badge.svg)](https://github.com/micha1805/modular-fizzbuzz-spring/actions/workflows/ci.yml)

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

Health, which production also polls after each deploy:

```bash
curl -s http://localhost:8080/actuator/health
```

## Tests

```bash
./mvnw verify
```

That runs the domain unit tests (including lcm overflow, `a == b`, and one divisor dividing the other), MockMvc tests for the page and the JSON API, and a `@SpringBootTest` smoke test that also hits `/actuator/health`. The pipeline below runs the same command.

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

```
Dockerfile           slim JRE 21 runtime, built from the packaged jar
.dockerignore
.github/workflows/ci.yml
.github/scripts/railway-deploy.sh
```

## CI/CD

Pull requests run test, package, and a Docker build, and they do not push an image. A push to `main` does those stages and then pushes `ghcr.io/micha1805/modular-fizzbuzz-spring` tagged `latest` and the commit SHA. The deploy job runs only on `main`, in the GitHub Environment `production`.

```mermaid
flowchart TD
  pr[Pull request] --> test
  main[Push to main] --> test
  test["Test: ./mvnw verify and a test report"] --> package["Package: one boot jar"]
  package --> docker["Docker: JRE image from that jar"]
  docker --> push{Push to main?}
  push -->|Pull request| built[Image built, not pushed]
  push -->|Main| ghcr["GHCR: latest and the commit SHA"]
  ghcr --> ready{Railway settings present?}
  ready -->|No| skip["Deploy stays green and posts a notice"]
  ready -->|Yes| live["redeploy --from-source, then poll health and the home page"]
```

### Why a single artifact

The Package job builds the boot jar once and uploads it. The Docker job downloads that file and wraps it in a JRE image. Maven does not run again inside Docker, so the bytes that were tested and published are the bytes that ship. The jar's SHA-256 is printed on both jobs and stored on the image as the label `com.github.micha1805.artifact.sha256`.

The image still splits that jar with Spring Boot's layered layout, so dependency layers stay cached when only classes change. It is Eclipse Temurin 21 JRE on Alpine, runs as uid 1001, and sizes the heap with `-XX:MaxRAMPercentage=70` and Serial GC. It listens on `PORT`.

```bash
./mvnw package && docker build -t modular-fizzbuzz-spring .
docker run --rm -p 8080:8080 modular-fizzbuzz-spring
```

Deploy does not upload source. The Railway service's source is the GHCR image. The workflow runs `railway redeploy --from-source`, which pulls that image and rolls it out, then polls `PRODUCTION_URL/actuator/health` until the body says `UP` and `PRODUCTION_URL/` returns 200. If either check never succeeds, the job fails.

Until the Railway settings exist, the deploy job prints a notice naming what is missing and succeeds. Pull requests skip the deploy job entirely.

### One-time Railway setup

Do this once, after this pipeline has pushed an image to GHCR (the first push to `main` after the workflow is on `main`).

1. Open the package `ghcr.io/micha1805/modular-fizzbuzz-spring` and set it to **Public**. Hobby Railway can pull public images. Private GHCR needs Railway Pro.
2. In Railway, create a project and a service whose source is the Docker image `ghcr.io/micha1805/modular-fizzbuzz-spring:latest`.
3. Generate a public domain for that service. Optional: set the health check path to `/actuator/health`, and enable app sleeping if you want the Hobby credit to last longer.
4. In the project settings, create a project token for the production environment.
5. In this GitHub repo, under Settings → Secrets and variables → Actions, add:
   - Secret `RAILWAY_TOKEN` — the project token
   - Variable `RAILWAY_SERVICE` — the Railway service name or id (`RAILWAY_SERVICE` as a secret is also accepted)
   - Variable `PRODUCTION_URL` — the public origin, such as `https://your-app.up.railway.app`, with no path
6. Re-run the latest main workflow. The `production` environment shows `PRODUCTION_URL`, and the deploy job rolls out the image and smoke-tests it.

## Built with coding agents

This repository was built with coding agents as a public showcase, then left for a human to review.
